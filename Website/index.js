// *****************************************************
// <!-- Section 1 : Import Dependencies -->
// *****************************************************

const express = require('express'); // To build an application server or API
const app = express();
const handlebars = require('express-handlebars');
const Handlebars = require('handlebars');
const path = require('path');
const pgp = require('pg-promise')(); // To connect to the Postgres DB from the node server
const bodyParser = require('body-parser');
const session = require('express-session'); // To set the session object. To store or access session data, use the `req.session`, which is (generally) serialized as JSON by the store.
const bcrypt = require('bcryptjs'); //  To hash passwords
const axios = require('axios'); // To make HTTP requests from our server. We'll learn more about it in Part C.
const { response } = require('express');

// *****************************************************
// <!-- Section 2 : Connect to DB -->
// *****************************************************

// create `ExpressHandlebars` instance and configure the layouts and partials dir.
const hbs = handlebars.create({
  extname: 'hbs',
  layoutsDir: __dirname + '/views/layouts',
  partialsDir: __dirname + '/views/partials',
});

app.use(express.static('public'));

const fetch = global.fetch || require('node-fetch'); // Node 18+ has global fetch; otherwise use node-fetch
const UNIT_FETCH_CONCURRENCY = 6; // tune: 6-12 typically good
const CACHE_TTL_MS = 1000 * 60 * 60; // 1 hour TTL for fetched pages

// simple in-memory cache with TTL
const htmlCache = new Map(); // key -> { ts, value }
function cacheGet(key) {
  const rec = htmlCache.get(key);
  if (!rec) return null;
  if (Date.now() - rec.ts > CACHE_TTL_MS) { htmlCache.delete(key); return null; }
  return rec.value;
}
function cacheSet(key, value) { htmlCache.set(key, { ts: Date.now(), value }); }

// simple slugify for wahapedia-style URLs (keeps common replacements from your original)
function makeSlug(name, faction = "") {
  if (!name) return '';
  let s = name.trim();
  s = s.replace(/\s+/g, '-');           // spaces -> -
  s = s.replace(/%20/g, '-');           // handle already-encoded spaces
  s = s.replace(/['",.:()]/g, '');      // remove punctuation that may break slugs
  s = s.replace(/–|—/g, '-');           // dashes
  s = s.replace(/â/g, '-');             // your original handling
  
  s = s.replaceAll('aeldar', 'aeldari');

  s = s.replaceAll(' ',"-");
  s = s.replaceAll('%20',"-");
  s = s.replaceAll('-in-',"-In-");
  s = s.replaceAll('-of-',"-Of-");
  s = s.replaceAll('-with-',"-With-");
  s = s.replaceAll('â',"-");
  s = s.replaceAll('-the-',"-The-");
  if (faction == "World Eaters")
  {
    s = s.replaceAll('Master-Of-Executions',"Master-of-Executions");
    s = s.replaceAll('Daemon-Prince-Of-Khorne',"Daemon-Prince-of-Khorne");
    s = s.replaceAll('With-Wings',"with-Wings");
    s = s.replaceAll('Khorne-Lord-Of-Skulls',"Khorne-Lord-of-Skulls");
    if (s.includes("Knight"))
    {
      s = s.replaceAll('world-eaters',"chaos-knights");
    }
  }
  else if (faction == "Aeldari")
  {
    s = s.replaceAll('Avatar-Of-Khaine',"Avatar-of-Khaine");
  }

      s = s.replaceAll('world-eaters',"chaos-knights");

  s = s.replaceAll('Avatar-Of-Khaine',"Avatar-of-Khaine");
      



  // fix aeldar -> aeldari at faction level instead of here if needed
  return s;
}

// concurrency-limited fetcher: returns array of results matching input urls order
async function fetchAllWithLimit(urls, concurrency = UNIT_FETCH_CONCURRENCY) {
  const out = new Array(urls.length);
  let i = 0;

  const worker = async () => {
    while (true) {
      const idx = i++;
      if (idx >= urls.length) break;
      const url = urls[idx];
      try {
        // check cache first
        const cached = cacheGet(url);
        if (cached) { out[idx] = cached; continue; }

        const resp = await fetch(url, { headers: { 'User-Agent': 'Node.js' } });
        if (!resp.ok) {
          out[idx] = null;
          console.warn('fetch failed', url, resp.status);
          continue;
        }
        const txt = await resp.text();
        cacheSet(url, txt);
        out[idx] = txt;
      } catch (err) {
        console.error('fetch error', url, err);
        out[idx] = null;
      }
    }
  };

  // spawn workers
  const workers = Array(Math.min(concurrency, urls.length)).fill().map(() => worker());
  await Promise.all(workers);
  return out;
}

// parse posted army list into structured data
function parseArmyText(armyText) {
  if (!armyText || !armyText.trim()) return null;
  let lines = armyText.split(/\r?\n/).map(s => s.trim()).filter(Boolean);
  // armyName line may contain parentheses; extract before '('
  let armyNameLine = lines[0] || '';
  const armyName = (armyNameLine.indexOf('(') > -1) ? armyNameLine.substring(0, armyNameLine.indexOf('(')).trim() : armyNameLine;
  let faction = lines[1] || '';
  if (faction.endsWith(' ')) faction = faction.slice(0, -1);
  // normalize faction URL
  let factionUrl = makeSlug(faction).toLowerCase();
  factionUrl = factionUrl.replace(/aeldar/g, 'aeldari');

  let detachment = lines[2] || '';
  if (detachment.includes('(')) detachment = detachment.substring(0, detachment.indexOf('(')).trim();
  ['Onslaught', 'Incursion', 'Strike Force'].forEach(tok => {
    if (detachment.includes(tok)) detachment = detachment.substring(0, detachment.indexOf(tok)).trim();
  });

  // find units starting at index 3 (skip potential extra morph lines)
  let index = 3;
  if (/Strike Force|Onslaught|Incursion/i.test(lines[3] || '')) index++;

  const unitNames = [];
  const unitAttackList = [];
  const unitUrls = [];

  while (index < lines.length) {
    const line = lines[index];
    if (!line) { index++; continue; }
    if (line.includes('Points') && line.includes('(')) {
      // unit header
      const unitName = line.substring(0, line.indexOf('(')).trim();
      unitNames.push(unitName);

      // create unit slug/URL
      let unitSlug = makeSlug(unitName, faction);
      // some heuristics for wahapedia capitalization might be needed; keep it simple
      // example base:
      let unitUrl = `https://wahapedia.ru/wh40k10ed/factions/${factionUrl}/${unitSlug}`;
      if (factionUrl == "world-eaters" || factionUrl == "chaos-space-marines" || factionUrl == "death-guard" || factionUrl == "thousand-sons" || factionUrl == "chaos-daemons" || factionUrl == "emporer-s-children")
      {
        if (unitSlug.includes("Knight"))
        {
          unitUrl = `https://wahapedia.ru/wh40k10ed/factions/chaos-knights/${unitSlug}`;
        }
      }   
      unitUrls.push(unitUrl);

      // collect following attack lines (bullets ◦ or •)
      index++;
      const attacks = [];
      while (index < lines.length && (lines[index].includes('◦') || lines[index].includes('•'))) {
        const bullet = lines[index];
        // attempt to extract text after 'x' like original code did (might fail on different formats)
        const idxX = bullet.indexOf('x');
        const text = (idxX >= 0) ? bullet.substring(idxX + 1).replace(/^[:\)\-\s]+/, '').trim() : bullet.replace(/^[◦•\-\s]*/, '').trim();
        if (text) attacks.push(text);
        index++;
      }
      unitAttackList.push(attacks);
    } else {
      index++;
    }
  }

  // dedupe while preserving order
  const seen = new Set();
  const uniqueUrls = [];
  const uniqueNames = [];
  unitUrls.forEach((u, idx) => {
    if (!seen.has(u)) { seen.add(u); uniqueUrls.push(u); uniqueNames.push(unitNames[idx]); }
  });

  return {
    armyName,
    faction,
    factionUrl,
    detachment,
    unitNames: uniqueNames,
    unitUrls: uniqueUrls,
    unitAttackList
  };
}

// database configuration
const dbConfig = {
  host: 'db', // the database server
  port: 5432, // the database port
  database: process.env.POSTGRES_DB, // the database name
  user: process.env.POSTGRES_USER, // the user account to connect with
  password: process.env.POSTGRES_PASSWORD, // the password of the user account
};

const db = pgp(dbConfig);

// test your database
db.connect()
  .then(obj => {
    console.log('Database connection successful'); // you can view this message in the docker compose logs
    obj.done(); // success, release the connection;
  })
  .catch(error => {
    console.log('ERROR:', error.message || error);
  });

// *****************************************************
// <!-- Section 3 : App Settings -->
// *****************************************************

// Register `hbs` as our view engine using its bound `engine()` function.
app.engine('hbs', hbs.engine);
app.set('view engine', 'hbs');
app.set('views', path.join(__dirname, 'views'));
app.use(bodyParser.json()); // specify the usage of JSON for parsing request body.

// initialize session variables
app.use(
  session({
    secret: process.env.SESSION_SECRET,
    saveUninitialized: false,
    resave: false,
  })
);

app.use(
  bodyParser.urlencoded({
    extended: true,
  })
);

// *****************************************************
// <!-- Section 4 : API Routes -->
// *****************************************************

// TODO - Include your API routes here
app.get('/', (req, res) => 
  {
    res.redirect('/Make-Peeps');
  });
let htmlContent = "";



app.get('/Make-Peeps', (req, res) => 
  {
    res.render('pages/register', {});
  });

  app.get('/sample', (req, res) => 
    {
      var _units = [];

      res.render('pages/login',{armyName: 'Jeff', units: _units, strats: ['<p>FFFFFFFFFFF<\p>']});
    });

app.get('/login', (req, res) => 
  {
    //res.render('pages/login',{});
  });

    // Register

/////////////////////////////////////////////////////////////
// Express route (fast)
/////////////////////////////////////////////////////////////
app.post('/Make-Peeps', async (req, res) => {
  try {
    const armyListText = req.body.army;
    if (!armyListText) return res.status(400).send('No army provided');

    const parsed = parseArmyText(armyListText);
    if (!parsed) return res.status(400).send('Could not parse army list');

    const {
      armyName,
      faction,
      factionUrl,
      detachment,
      unitNames,
      unitUrls,
      unitAttackList
    } = parsed;

    // prepare common URLs
    const armyNameUrl = `https://wahapedia.ru/wh40k10ed/factions/${factionUrl}`;
    const stratsUrl = 'https://wahapedia.ru/wh40k10ed/the-rules/core-rules/';

    // Kick off all fetches in parallel:
    // 1) Fetch unit pages with concurrency limit (caching inside fetchAllWithLimit)
    // 2) Fetch strats and army page in parallel (they're only 2 requests)
    const [unitArray, stratsText, armyPageText] = await Promise.all([
      fetchAllWithLimit(unitUrls, UNIT_FETCH_CONCURRENCY),
      (async () => {
        const cached = cacheGet(stratsUrl);
        if (cached) return cached;
        const r = await fetch(stratsUrl);
        const t = await r.text();
        cacheSet(stratsUrl, t);
        return t;
        
      })(),
      (async () => {
        const cached = cacheGet(armyNameUrl);
        if (cached) return cached;
        const r = await fetch(armyNameUrl);
        const t = await r.text();
        cacheSet(armyNameUrl, t);
        return t;
      })()
    ]);



        _strats = [];

        try 
        {
          let htmlContent = '';
          let response = await fetch("https://wahapedia.ru/wh40k10ed/the-rules/core-rules/");
          htmlContent = await response.text();
          console.log("Fetched Strats");
          
          _strats.push(htmlContent);
        } 
        catch (error) 
        {
          console.error("Error fetching HTML for strats:", error);
        }

        try 
        {
          let htmlContent = '';
          let response = await fetch(armyNameUrl);
          console.log(armyNameUrl);
          htmlContent = await response.text();
          console.log("Fetched Army Rules");
          _strats.push(htmlContent);
        } 
        catch (error) 
        {
          console.error("Error fetching HTML for strats:", error);
        }





    // unitArray is aligned with unitUrls; you may want to post-process HTML here (extract only subparts)
    // Render result
    // Use local variables, do NOT leak global state
    res.render('pages/login', {
      units: unitArray,
      unitNames: unitNames,
      armyName,
      factionName: faction,
      detachmentName: detachment,
      strats: _strats,
      armyRules: [armyPageText],
      detachmentRule: [armyPageText],
      attackList: unitAttackList,
      armyList: armyListText
    });

  } catch (err) {
    console.error('Make-Peeps error', err);
    res.status(500).send('Server error');
  }
});




/*
app.post('/Make-Peeps', async (req, res) => 
{
  var armyList = req.body.army;


  unitNames = [];
  unitUrls = [];





  
  lines = armyList.split('\r\n');
  lines = lines.filter(str => str !== "");
  console.log(lines);
  console.log("LINES IS        " + lines);

  armyName = lines[0];
  armyName = armyName.substring(0,armyName.indexOf("(")-1);


  faction = lines[1];

  console.log("faction.lastIndexOf()");
  console.log(faction.lastIndexOf(" "));
  console.log(faction.length-1);
  console.log("WWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWW");
  if (faction.lastIndexOf(" ") == faction.length-1)
    faction = faction.substring(0,faction.length-1);
  
  console.log(faction);

  factionUrl = faction.replaceAll(' ', '-');
  factionUrl = factionUrl.toLowerCase();
  factionUrl = factionUrl.replaceAll('aeldar', 'aeldari');
  factionUrl = factionUrl.replaceAll('%20', '-');

  console.log(faction);

  armyNameUrl = ('https://wahapedia.ru/wh40k10ed/factions/' + factionUrl);
  
  detachment = lines[2];
  if (detachment.includes("("))
  {
    detachment = detachment.substring(0,detachment.indexOf("(")-1);
  }
  if (detachment.includes("Onslaught"))
  {
    detachment = detachment.substring(0,detachment.indexOf("Onslaught")-1);
  }
  if (detachment.includes("Incursion"))
  {
    detachment = detachment.substring(0,detachment.indexOf("Incursion")-1);
  }
  if (detachment.includes("Strike Force"))
  {
    detachment = detachment.substring(0,detachment.indexOf("Strike Force")-1);
  }

  index = 3;

  line = lines[3];

  if (line.includes("Strike Force") || line.includes("Onslaught") || line.includes("Incursion"))
  {
    index++;
  }
  while (index < lines.length)
  {
    line = lines[index];
    if (line.includes("Points"))
    {
      unitName = line.substring(0,line.indexOf("(")-1);
      unitNames.push(unitName);

      unitNameUrl = unitName.replaceAll(' ',"-");
      unitNameUrl = unitNameUrl.replaceAll('%20',"-");
      unitNameUrl = unitNameUrl.replaceAll('-in-',"-In-");
      unitNameUrl = unitNameUrl.replaceAll('-of-',"-Of-");
      unitNameUrl = unitNameUrl.replaceAll('-with-',"-With-");
      unitNameUrl = unitNameUrl.replaceAll('â',"-");
      unitNameUrl = unitNameUrl.replaceAll('-the-',"-The-");
      if (faction == "World Eaters" && unitNameUrl == "Master-Of-Executions")
      {
        unitNameUrl = "Master-of-Executions";
      }


      unitNameUrl = unitNameUrl.replaceAll('Avatar-Of-Khaine',"Avatar-of-Khaine");
      
      

      console.log('https://wahapedia.ru/wh40k10ed/factions/' + factionUrl + '/' + unitNameUrl);
      unitUrls.push('https://wahapedia.ru/wh40k10ed/factions/' + factionUrl + '/' + unitNameUrl);
      

      index++;
      line = lines[index];
      

      attackNames = [];

      while (index < lines.length && (line.includes("◦") || line.includes("•")))
      {
        //console.log(index);
        if (line.includes("•"))
        {
          if (index+1 == lines.length  || !lines[index+1].includes("◦"))
          {
            attackNames.push(line.substring(line.indexOf('x')+2));
            //console.log(line.substring(line.indexOf('x')+2));
          }
        }
        else if (line.includes("◦"))
        {
          attackNames.push(line.substring(line.indexOf('x')+2));
          //console.log(line.substring(line.indexOf('x')+2));
        }
        
        index++;
        if (index < lines.length)
          line = lines[index];
      }
    }
    else
    {
      index++;
    }
  }
  unitUrls = [...new Set(unitUrls)];
  unitNames = [...new Set(unitNames)];

  //detachment = "Some detachment";
  fetchHTML(unitUrls,unitNames,faction,detachment,armyName,armyNameUrl)
  .then(unitArray => {
    res.render('pages/login',{units: unitArray, unitNames: _unitNames, armyName: _armyName, factionName: _factionName, detachmentName:_detachmentName, strats: _strats, armyRules: _armyRules, detachmentRule: _detachmentRules});
    //res.render('pages/register',{});
  });

});

async function fetchHTML(unitUrls, unitNames, factionName, detachmentName, armyName, armyNameUrl) 
{
  _unitNames = unitNames;
  _armyName = armyName;
  _factionName = factionName;
  _detachmentName = detachmentName;
  try 
  {
    unitArray = [];
    for (i = 0; i < unitUrls.length; i++)
    {
      let htmlContent = '';
      //do
      //{
        let response = await fetch(unitUrls[i]);
        htmlContent = await response.text();
        console.log("WORDS " + i + "       " + unitUrls[i]);
        
  
      //}while (htmlContent.includes('The requested URL was not found'));
        unitArray[i] = htmlContent; 
      //await sleep(2000);
    }
    console.log("HTML fetched successfully!");
    //await sleep(8000);
  } 
  catch (error) 
  {
    console.error("Error fetching HTML:", error);
  }


  _strats = [];

  try 
  {
    let htmlContent = '';
    let response = await fetch("https://wahapedia.ru/wh40k10ed/the-rules/core-rules/");
    htmlContent = await response.text();
    console.log("Fetched Strats");
    
    _strats.push(htmlContent);
  } 
  catch (error) 
  {
    console.error("Error fetching HTML for strats:", error);
  }

  _armyRules = [];
  _detachmentRules = [];

  try 
  {
    let htmlContent = '';
    let response = await fetch(armyNameUrl);
    console.log(armyNameUrl);
    htmlContent = await response.text();
    console.log("Fetched Army Rules");
    
    _armyRules.push(htmlContent);
    _strats.push(htmlContent);
    _detachmentRules.push(htmlContent);
    //_armyRules = [];
  } 
  catch (error) 
  {
    console.error("Error fetching HTML for army rules:", error);
  }
  
  return unitArray;
}


//Login
/*app.post('/login', async (req, res) => {

  const username = req.body.username;
  var query = `SELECT username, password FROM users WHERE username = '${username}';`;
  var redirectPath = '/discover';
  var currentUser = null;
  try 
  {
    currentUser = await db.any(query);
  } 
  catch (err) 
  {
    res.redirect('/login');
  };

  if (currentUser.length == 0)
  {
    res.redirect('/register');
  }
  else
  {
    
    const match = await bcrypt.compare(req.body.password, currentUser[0].password);
    if (match)
    {
      req.session.currentUser = currentUser;
      req.session.save();
      res.redirect(redirectPath);
    }
    else
    {
      res.render('pages/login', {
        error: true,
        message: 'Username and Password do not match. Please try again.',
      });
    }
  }
  });*/

// Authentication middleware.
/*const auth = (req, res, next) => {
  if (!req.session.currentUser) {
    return res.redirect('/login');
  }
  next();
};

app.use(auth);

app.get('/logout', (req, res) => 
  {
    /*
    req.session.user = currentUser;
      req.session.save();
      res.redirect(redirectPath);
    */

/*
    req.session.currentUser = null;
    req.session.destroy();
    res.render('pages/logout',{message: "Logged out successfully!"});
  });*/

app.get('/discover', (req, res) => 
  {
    


    axios({
      url: `https://app.ticketmaster.com/discovery/v2/events.json`,
      method: 'GET',
      dataType: 'json',
      headers: {
        'Accept-Encoding': 'application/json',
      },
      params: {
        apikey: process.env.API_KEY,
        keyword: 'Football', //you can choose any artist/event here
        size: 10 // you can choose the number of events you would like to return
      },
    })
      .then(results => {
        res.render('pages/discover',{events: results.data._embedded.events});
      })
      .catch(error => {
        // Handle errors
        res.render('pages/discover',{events: [], message: 'Error requesting events. Please refresh page.', error: true});
    });
  });









/*app.get('/', (req, res) => 
  {

    res.redirect('/anotherRoute'); //this will call the /anotherRoute route in the API
  });
  */
  app.get('/anotherRoute', (req, res) => {
    //do something
  });

// *****************************************************
// <!-- Section 5 : Start Server-->
// *****************************************************
// starting the server and keeping the connection open to listen for more requests
app.listen(3000);
console.log('Server is listening on port 3000');
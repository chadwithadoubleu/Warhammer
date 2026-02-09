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
const fs = require('fs');
const { JSDOM } = require('jsdom');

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
function makeSlug(name, faction = "") 
{
  if (!name) return '';
  let s = name.trim();
  s = s.replace(/\s+/g, '-');           
  s = s.replace(/%20/g, '-');           
  s = s.replace(/['",.:()]/g, '');   
  s = s.replace(/–|—/g, '-');
  s = s.replace(/â/g, '-');
  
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
  else if (faction == "Chaos Space Marines")
  {
    s = s.replaceAll('Lord-Discordant-on-Helstalker', 'Lord-Discordant-On-Helstalker');
  }
  s = s.replaceAll('world-eaters',"chaos-knights");
  console.log(s);
  s = s.replaceAll('Emperors-Children',"emperor-s-children");
      
  return s;
}

// Format unit HTML by applying styles and hiding unnecessary elements
function formatUnitHtml(html) {
  if (!html) return html;
  try {
    const dom = new JSDOM(html);
    const { document } = dom.window;
    
    // Apply the same style hiding that was done client-side
    const style = document.createElement('style');
    style.textContent = `
      body{background-color: #202020;color: white !important;}
      div{font-size: 14px;}
      .dsCharValue{color:#202020 !important;font-size: 128 !important;}
      .dsCharInvulValue{color:#202020 !important;font-size: 128 !important;}
      .dsOuterFrame {display: block !important;}
      .noprint{display:none;}
      .page_header2{display:none;}
      .dsAbility_noLine{display:none;}
      .s10EnhWrap{display:none;}
      .tooltipArmyList{display:none;}
      .ds2col:nth-of-type(3) {display:none;}
      .ds2col:nth-of-type(4) {display:none;}
      .ds2col:nth-of-type(5) {display:none;}
    `;
    document.head.appendChild(style);
    return dom.serialize();
  } catch (err) {
    console.error('Error formatting unit HTML:', err);
    return html;
  }
}

// Format strategems HTML - keep only Core and matching detachment
function formatStrategems(html, detachmentName) {
  if (!html) return html;
  try {
    const dom = new JSDOM(html);
    const { document } = dom.window;
    const detachmentLower = (detachmentName || '').toLowerCase();
    
    const keepSet = new Set();
    const str10Wraps = document.querySelectorAll('.str10Wrap');
    
    str10Wraps.forEach(el => {
      keepSet.add(el);
      el.querySelectorAll('*').forEach(child => keepSet.add(child));
      
      let ancestor = el.parentElement;
      while (ancestor) {
        const txt = ancestor.textContent.toLowerCase();
        if (txt.includes('core') || txt.includes(detachmentLower)) {
          keepSet.add(ancestor);
        }
        ancestor = ancestor.parentElement;
      }
    });
    
    // Hide non-kept elements
    document.querySelectorAll('*').forEach(el => {
      if (!keepSet.has(el)) {
        el.style.display = 'none';
      }
    });
    
    return dom.serialize();
  } catch (err) {
    console.error('Error formatting strategems:', err);
    return html;
  }
}

// Format army rules HTML - keep only faction-specific rules
function formatArmyRules(html) {
  if (!html) return html;
  try {
    const dom = new JSDOM(html);
    const { document } = dom.window;
    
    const keepSet = new Set();
    const columns2Elements = document.querySelectorAll('.Columns2');
    
    columns2Elements.forEach(el => {
      if (el.textContent.includes('If your Army Faction is')) {
        keepSet.add(el);
        el.querySelectorAll('*').forEach(descendant => keepSet.add(descendant));
        
        let ancestor = el.parentElement;
        while (ancestor) {
          keepSet.add(ancestor);
          ancestor = ancestor.parentElement;
        }
      }
    });
    
    // Hide non-kept elements
    document.querySelectorAll('*').forEach(el => {
      if (!keepSet.has(el)) {
        el.style.display = 'none';
      }
    });
    
    return dom.serialize();
  } catch (err) {
    console.error('Error formatting army rules:', err);
    return html;
  }
}

// Format detachment rules - keep only matching detachment
function formatDetachmentRules(html, detachmentName) {
  if (!html) return html;
  try {
    const dom = new JSDOM(html);
    const { document } = dom.window;
    const detachmentLower = (detachmentName || '').toLowerCase();
    
    const keepSet = new Set();
    const columns2Elements = document.querySelectorAll('.Columns2');
    
    columns2Elements.forEach(el => {
      const parent = el.parentElement;
      if (!parent) return;
      
      const parentText = parent.textContent.toLowerCase();
      if (parentText.includes(detachmentLower) && 
          !el.textContent.includes('If your Army Faction is') &&
          parent.className !== 'BreakInsideAvoid') {
        
        keepSet.add(el);
        el.querySelectorAll('*').forEach(descendant => keepSet.add(descendant));
        
        let ancestor = parent;
        while (ancestor) {
          keepSet.add(ancestor);
          ancestor = ancestor.parentElement;
        }
      }
    });
    
    // Hide non-kept elements
    document.querySelectorAll('*').forEach(el => {
      if (!keepSet.has(el)) {
        el.style.display = 'none';
      }
    });
    
    return dom.serialize();
  } catch (err) {
    console.error('Error formatting detachment rules:', err);
    return html;
  }
}

// Remove text nodes that are direct children of wrapper div, but keep text in nested child divs
// Also remove any nodes with "sCrusadeRules" in the class name
function removeTextInWrapperDiv(html) {
  if (!html) return html;
  try {
    const dom = new JSDOM(html);
    const { document } = dom.window;
    
    // Look for wrapper div (by class, id, or name attribute)
    const wrapperDiv = document.querySelector('div.wrapper') || 
                       document.querySelector('#wrapper') || 
                       document.querySelector('div[name="wrapper"]');
    
    if (wrapperDiv) {
      // Get all direct child nodes of the wrapper div
      const nodesToRemove = [];
      for (let node of wrapperDiv.childNodes) {
        // Only process text nodes
        if (node.nodeType === 3) { // Node.TEXT_NODE
          // Only remove if it has meaningful content (not just whitespace)
          if (node.textContent.trim().length > 0) {
            nodesToRemove.push(node);
          }
        }
      }
      
      // Remove the text nodes
      nodesToRemove.forEach(node => node.remove());
    }
    
    // Find and remove all nodes with "sCrusadeRules" in their class name
    const allElements = document.querySelectorAll('[class*="sCrusadeRules"]');
    allElements.forEach(el => {
      if (el.parentNode) {
        el.remove();
      }
    });
    
    return dom.serialize();
  } catch (err) {
    console.error('Error removing text in wrapper div:', err);
    return html;
  }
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
  factionUrl = factionUrl.replace(/emporers-children/g, 'emperor-s-children');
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
    res.redirect('/Home');
  });
let htmlContent = "";



app.get('/Home', (req, res) => 
  {
    res.render('pages/home', {});
  });

app.post('/Make-Peeps', (req, res) => 
  {
    res.redirect('/Make-Peeps?army=' + encodeURIComponent(req.body.army));
  });

  app.get('/Make-Peeps', async (req, res) => {
  try {
    const armyListText = (req.query && req.query.army) || (req.params && req.params.army) || (req.body && req.body.army);

    console.log('Resolved armyListText length:', armyListText ? armyListText.length : 0);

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

    // Format unit HTML on server-side
    const formattedUnits = unitArray.map(html => html ? removeTextInWrapperDiv(formatUnitHtml(html)) : html);
    
    // Format strategems, army rules, and detachment rules
    const formattedStrats = _strats.map(html => html ? removeTextInWrapperDiv(formatStrategems(html, detachment)) : html);
    const formattedArmyRules = [armyPageText ? removeTextInWrapperDiv(formatArmyRules(armyPageText)) : armyPageText];
    const formattedDetachmentRules = [armyPageText ? removeTextInWrapperDiv(formatDetachmentRules(armyPageText, detachment)) : armyPageText];

    // Use local variables, do NOT leak global state
    res.render('pages/make_peeps', {
      units: formattedUnits,
      unitNames: unitNames,
      armyName,
      factionName: faction,
      detachmentName: detachment,
      strats: formattedStrats,
      armyRules: formattedArmyRules,
      detachmentRule: formattedDetachmentRules,
      attackList: unitAttackList,
      armyList: armyListText,
    });

  } catch (err) {
    console.error('Make-Peeps error', err);
    res.status(500).send('Server error');
  }
});

/*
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

  app.get('/preset', async (req, res) => {
  
  });
  
  app.get('/anotherRoute', async (req, res) => {
 
  });*/

// *****************************************************
// <!-- Section 5 : Start Server-->
// *****************************************************
// starting the server and keeping the connection open to listen for more requests
app.listen(3000);
console.log('Server is listening on port 3000');
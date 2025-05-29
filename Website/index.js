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
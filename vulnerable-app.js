// Vulnerable JavaScript code for code scanning alerts
// Contains various security issues for testing

const express = require('express');
const mysql = require('mysql');
const crypto = require('crypto');
const app = express();

app.use(express.json());

// SQL Injection vulnerability
app.get('/users/:id', (req, res) => {
  const userId = req.params.id;
  const query = `SELECT * FROM users WHERE id = ${userId}`; // Vulnerable to SQL injection
  
  connection.query(query, (error, results) => {
    if (error) throw error;
    res.json(results);
  });
});

// Command Injection vulnerability
app.post('/execute', (req, res) => {
  const { command } = req.body;
  const exec = require('child_process').exec;
  
  // Dangerous: executing user input directly
  exec(command, (error, stdout, stderr) => {
    if (error) {
      res.status(500).send(stderr);
      return;
    }
    res.send(stdout);
  });
});

// Path Traversal vulnerability
app.get('/file', (req, res) => {
  const fs = require('fs');
  const fileName = req.query.name;
  
  // Vulnerable to path traversal attacks
  const filePath = '/var/www/files/' + fileName;
  fs.readFile(filePath, 'utf8', (err, data) => {
    if (err) {
      res.status(404).send('File not found');
      return;
    }
    res.send(data);
  });
});

// XSS vulnerability
app.get('/search', (req, res) => {
  const searchTerm = req.query.q;
  
  // Vulnerable to XSS
  res.send(`<h1>Search results for: ${searchTerm}</h1>`);
});

// Insecure direct object reference
app.get('/document/:docId', (req, res) => {
  const docId = req.params.docId;
  
  // No authorization check - IDOR vulnerability
  const query = `SELECT * FROM documents WHERE id = ?`;
  connection.query(query, [docId], (error, results) => {
    if (error) throw error;
    res.json(results[0]);
  });
});

// Weak cryptography
function encryptData(data) {
  // Using deprecated and weak crypto algorithm
  const cipher = crypto.createCipher('des', 'weak-password');
  let encrypted = cipher.update(data, 'utf8', 'hex');
  encrypted += cipher.final('hex');
  return encrypted;
}

// Hardcoded credentials
const dbConfig = {
  host: 'localhost',
  user: 'admin',
  password: 'admin123', // Hardcoded password
  database: 'myapp'
};

// Insecure random number generation
function generateToken() {
  // Using Math.random for security tokens is insecure
  return Math.random().toString(36).substring(2);
}

// SSRF vulnerability
app.post('/fetch-url', async (req, res) => {
  const { url } = req.body;
  const axios = require('axios');
  
  // Vulnerable to SSRF - no URL validation
  try {
    const response = await axios.get(url);
    res.json(response.data);
  } catch (error) {
    res.status(500).send(error.message);
  }
});

// Prototype pollution
app.post('/merge', (req, res) => {
  const target = {};
  const source = req.body;
  
  // Vulnerable to prototype pollution
  for (let key in source) {
    target[key] = source[key];
  }
  
  res.json(target);
});

// Insecure deserialization
app.post('/deserialize', (req, res) => {
  const serialized = req.body.data;
  
  // Using eval is extremely dangerous
  const obj = eval('(' + serialized + ')');
  res.json(obj);
});

// Missing authentication
app.delete('/users/:id', (req, res) => {
  const userId = req.params.id;
  
  // Critical operation without authentication check
  const query = 'DELETE FROM users WHERE id = ?';
  connection.query(query, [userId], (error, results) => {
    if (error) throw error;
    res.send('User deleted');
  });
});

// NoSQL injection
app.post('/login', (req, res) => {
  const { username, password } = req.body;
  
  // Vulnerable to NoSQL injection
  db.collection('users').findOne({
    username: username,
    password: password
  }, (err, user) => {
    if (user) {
      res.json({ success: true });
    } else {
      res.status(401).json({ success: false });
    }
  });
});

// Regex DoS
app.get('/validate', (req, res) => {
  const input = req.query.input;
  
  // Vulnerable to ReDoS
  const regex = /^(a+)+$/;
  const isValid = regex.test(input);
  
  res.json({ valid: isValid });
});

// Information disclosure
app.get('/error-test', (req, res) => {
  try {
    throw new Error('Database connection failed');
  } catch (error) {
    // Exposing stack trace to users
    res.status(500).json({
      error: error.message,
      stack: error.stack
    });
  }
});

const connection = mysql.createConnection(dbConfig);

app.listen(3000, () => {
  console.log('Vulnerable app running on port 3000');
});

module.exports = app;

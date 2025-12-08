"""
Vulnerable Python application for code scanning alerts
Contains multiple security vulnerabilities for testing
"""

import os
import pickle
import sqlite3
import subprocess
import hashlib
from flask import Flask, request, render_template_string, redirect
import yaml

app = Flask(__name__)

# SQL Injection vulnerability
@app.route('/user/<user_id>')
def get_user(user_id):
    conn = sqlite3.connect('app.db')
    cursor = conn.cursor()
    
    # Vulnerable to SQL injection
    query = f"SELECT * FROM users WHERE id = {user_id}"
    cursor.execute(query)
    
    user = cursor.fetchone()
    conn.close()
    return str(user)

# Command Injection vulnerability
@app.route('/ping', methods=['POST'])
def ping_server():
    host = request.form.get('host')
    
    # Dangerous: executing user input
    result = os.system(f'ping -c 1 {host}')
    return f'Ping result: {result}'

# Path Traversal vulnerability
@app.route('/read-file')
def read_file():
    filename = request.args.get('file')
    
    # Vulnerable to directory traversal
    with open(f'/var/www/uploads/{filename}', 'r') as f:
        content = f.read()
    
    return content

# XSS vulnerability
@app.route('/search')
def search():
    query = request.args.get('q', '')
    
    # Vulnerable to XSS
    template = f'<h1>Search results for: {query}</h1>'
    return render_template_string(template)

# Insecure deserialization
@app.route('/deserialize', methods=['POST'])
def deserialize_data():
    data = request.data
    
    # Dangerous: unpickling untrusted data
    obj = pickle.loads(data)
    return str(obj)

# Weak cryptography
def hash_password(password):
    # Using weak MD5 hash
    return hashlib.md5(password.encode()).hexdigest()

# Hardcoded credentials
DATABASE_CONFIG = {
    'host': 'localhost',
    'user': 'admin',
    'password': 'SuperSecret123',  # Hardcoded password
    'database': 'myapp'
}

# YAML deserialization vulnerability
@app.route('/parse-yaml', methods=['POST'])
def parse_yaml():
    yaml_data = request.data
    
    # Vulnerable to YAML deserialization attacks
    data = yaml.load(yaml_data, Loader=yaml.Loader)
    return str(data)

# Code injection via eval
@app.route('/calculate', methods=['POST'])
def calculate():
    expression = request.form.get('expr')
    
    # Extremely dangerous: eval on user input
    result = eval(expression)
    return f'Result: {result}'

# SSRF vulnerability
@app.route('/fetch-url', methods=['POST'])
def fetch_url():
    import requests
    url = request.form.get('url')
    
    # No URL validation - vulnerable to SSRF
    response = requests.get(url)
    return response.text

# Missing authentication
@app.route('/admin/delete-user/<user_id>', methods=['DELETE'])
def delete_user(user_id):
    # Critical operation without authentication
    conn = sqlite3.connect('app.db')
    cursor = conn.cursor()
    cursor.execute(f"DELETE FROM users WHERE id = {user_id}")
    conn.commit()
    conn.close()
    return 'User deleted'

# Insecure random for security purposes
import random

def generate_session_token():
    # Using insecure random for security token
    return str(random.randint(1000000, 9999999))

# XML External Entity (XXE) vulnerability
@app.route('/parse-xml', methods=['POST'])
def parse_xml():
    import xml.etree.ElementTree as ET
    xml_data = request.data
    
    # Vulnerable to XXE attacks
    root = ET.fromstring(xml_data)
    return ET.tostring(root).decode()

# Open redirect vulnerability
@app.route('/redirect')
def redirect_user():
    target = request.args.get('url')
    
    # Vulnerable to open redirect
    return redirect(target)

# Subprocess injection
@app.route('/convert', methods=['POST'])
def convert_file():
    filename = request.form.get('filename')
    
    # Vulnerable to command injection
    subprocess.call(['convert', filename, 'output.pdf'], shell=True)
    return 'File converted'

# Insecure file upload
@app.route('/upload', methods=['POST'])
def upload_file():
    file = request.files['file']
    
    # No validation on file type or content
    file.save(f'/var/www/uploads/{file.filename}')
    return 'File uploaded'

# Debug mode enabled (information disclosure)
if __name__ == '__main__':
    # Running with debug=True in production is dangerous
    app.run(debug=True, host='0.0.0.0')

# Sensitive data in comments
# Production database: postgresql://admin:MyP@ssw0rd123@prod-db:5432/maindb
# API Key: sk_live_1234567890abcdefghijklmnopqrstuvwxyz

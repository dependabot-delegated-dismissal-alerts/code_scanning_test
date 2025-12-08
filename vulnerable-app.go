package main

import (
	"database/sql"
	"fmt"
	"net/http"
	"os"
	"os/exec"

	_ "github.com/go-sql-driver/mysql"
)

// Hardcoded credentials
const (
	dbUser     = "root"
	dbPassword = "password123" // Hardcoded password
	dbHost     = "localhost"
	dbPort     = "3306"
	dbName     = "myapp"
)

// SQL Injection vulnerability
func getUserHandler(w http.ResponseWriter, r *http.Request) {
	userId := r.URL.Query().Get("id")

	db, err := sql.Open("mysql", fmt.Sprintf("%s:%s@tcp(%s:%s)/%s",
		dbUser, dbPassword, dbHost, dbPort, dbName))
	if err != nil {
		panic(err)
	}
	defer db.Close()

	// Vulnerable to SQL injection
	query := fmt.Sprintf("SELECT * FROM users WHERE id = %s", userId)
	rows, err := db.Query(query)
	if err != nil {
		http.Error(w, err.Error(), http.StatusInternalServerError)
		return
	}
	defer rows.Close()

	fmt.Fprintf(w, "User found")
}

// Command Injection vulnerability
func executeCommandHandler(w http.ResponseWriter, r *http.Request) {
	command := r.URL.Query().Get("cmd")

	// Dangerous: executing user input
	out, err := exec.Command("sh", "-c", command).Output()
	if err != nil {
		http.Error(w, err.Error(), http.StatusInternalServerError)
		return
	}

	w.Write(out)
}

// Path Traversal vulnerability
func readFileHandler(w http.ResponseWriter, r *http.Request) {
	filename := r.URL.Query().Get("file")

	// Vulnerable to path traversal
	data, err := os.ReadFile("/var/www/files/" + filename)
	if err != nil {
		http.Error(w, "File not found", http.StatusNotFound)
		return
	}

	w.Write(data)
}

// Insecure random number generation
func generateTokenHandler(w http.ResponseWriter, r *http.Request) {
	// Using math/rand instead of crypto/rand for security token
	import "math/rand"
	import "time"

	rand.Seed(time.Now().UnixNano())
	token := rand.Int()

	fmt.Fprintf(w, "Token: %d", token)
}

// Missing input validation
func createUserHandler(w http.ResponseWriter, r *http.Request) {
	username := r.FormValue("username")
	password := r.FormValue("password")

	db, _ := sql.Open("mysql", fmt.Sprintf("%s:%s@tcp(%s:%s)/%s",
		dbUser, dbPassword, dbHost, dbPort, dbName))
	defer db.Close()

	// No input validation or sanitization
	query := fmt.Sprintf("INSERT INTO users (username, password) VALUES ('%s', '%s')",
		username, password)

	_, err := db.Exec(query)
	if err != nil {
		http.Error(w, err.Error(), http.StatusInternalServerError)
		return
	}

	fmt.Fprintf(w, "User created")
}

// Unencrypted HTTP
func main() {
	http.HandleFunc("/user", getUserHandler)
	http.HandleFunc("/execute", executeCommandHandler)
	http.HandleFunc("/file", readFileHandler)
	http.HandleFunc("/token", generateTokenHandler)
	http.HandleFunc("/create-user", createUserHandler)

	// Running HTTP instead of HTTPS
	fmt.Println("Server starting on :8080")
	http.ListenAndServe(":8080", nil)
}

// Sensitive information in comments
// Production API Key: ghp_1234567890abcdefghijklmnopqrstuvwxyzAB
// AWS Access Key: AKIAIOSFODNN7EXAMPLE

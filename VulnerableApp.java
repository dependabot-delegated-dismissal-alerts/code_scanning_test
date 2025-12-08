import java.sql.*;
import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.security.MessageDigest;

/**
 * Vulnerable Java application for code scanning alerts
 * Contains multiple security vulnerabilities for testing
 */
public class VulnerableApp extends HttpServlet {

    // Hardcoded credentials
    private static final String DB_URL = "jdbc:mysql://localhost:3306/myapp";
    private static final String DB_USER = "admin";
    private static final String DB_PASSWORD = "Admin123!"; // Hardcoded password
    
    // SQL Injection vulnerability
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String userId = request.getParameter("id");
        
        try {
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            Statement stmt = conn.createStatement();
            
            // Vulnerable to SQL injection
            String query = "SELECT * FROM users WHERE id = " + userId;
            ResultSet rs = stmt.executeQuery(query);
            
            response.getWriter().println("User data retrieved");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    // Command Injection vulnerability
    public void executeCommand(String command) throws IOException {
        // Dangerous: executing user input
        Runtime.getRuntime().exec(command);
    }
    
    // Path Traversal vulnerability
    public String readFile(String filename) throws IOException {
        // Vulnerable to directory traversal
        File file = new File("/var/www/files/" + filename);
        BufferedReader reader = new BufferedReader(new FileReader(file));
        
        StringBuilder content = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            content.append(line);
        }
        reader.close();
        
        return content.toString();
    }
    
    // Weak cryptography
    public String hashPassword(String password) throws Exception {
        // Using weak MD5 algorithm
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] hash = md.digest(password.getBytes());
        
        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            hexString.append(Integer.toHexString(0xFF & b));
        }
        return hexString.toString();
    }
    
    // XSS vulnerability
    public void searchHandler(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        String searchTerm = request.getParameter("q");
        
        // Vulnerable to XSS
        response.setContentType("text/html");
        response.getWriter().println("<h1>Search results for: " + searchTerm + "</h1>");
    }
    
    // Insecure random number generation
    public String generateSessionToken() {
        // Using Math.random() for security tokens is insecure
        return String.valueOf(Math.random() * 1000000);
    }
    
    // XXE vulnerability
    public void parseXML(String xmlContent) throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = 
            javax.xml.parsers.DocumentBuilderFactory.newInstance();
        
        // Not disabling external entities - vulnerable to XXE
        javax.xml.parsers.DocumentBuilder db = dbf.newDocumentBuilder();
        org.w3c.dom.Document doc = db.parse(new ByteArrayInputStream(xmlContent.getBytes()));
    }
    
    // Insecure deserialization
    public Object deserialize(byte[] data) throws Exception {
        ByteArrayInputStream bis = new ByteArrayInputStream(data);
        ObjectInputStream ois = new ObjectInputStream(bis);
        
        // Dangerous: deserializing untrusted data
        return ois.readObject();
    }
    
    // LDAP Injection
    public void searchLDAP(String username) throws Exception {
        String filter = "(uid=" + username + ")"; // Vulnerable to LDAP injection
        
        javax.naming.directory.DirContext ctx = null;
        ctx.search("ou=users,dc=example,dc=com", filter, null);
    }
    
    // Missing authentication
    public void deleteUser(String userId) throws SQLException {
        // Critical operation without authentication check
        Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        Statement stmt = conn.createStatement();
        
        stmt.executeUpdate("DELETE FROM users WHERE id = " + userId);
    }
    
    // Information disclosure
    public void handleError(Exception e, HttpServletResponse response) throws IOException {
        // Exposing stack trace to users
        response.setContentType("text/plain");
        e.printStackTrace(response.getWriter());
    }
    
    // Insecure SSL/TLS configuration
    public void setupSSL() throws Exception {
        javax.net.ssl.SSLContext sslContext = javax.net.ssl.SSLContext.getInstance("SSL");
        // Using deprecated SSL protocol
        sslContext.init(null, null, new java.security.SecureRandom());
    }
    
    // Cookie without secure flag
    public void setCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie("sessionId", generateSessionToken());
        // Not setting secure and httpOnly flags
        response.addCookie(cookie);
    }
}

// Sensitive data in comments
// Production DB: jdbc:postgresql://prod-db:5432/maindb?user=admin&password=ProdP@ss123
// API Key: sk_live_abcdefghijklmnopqrstuvwxyz1234567890

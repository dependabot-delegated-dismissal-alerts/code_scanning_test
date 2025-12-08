# Code Scanning Test Repository

⚠️ **WARNING: This repository contains intentionally vulnerable code for testing GitHub Code Scanning and dismissal alerts.**

## Purpose

This repository is designed to test GitHub's Code Scanning (CodeQL) feature and the dismissal alert workflow. The code contains **intentional security vulnerabilities** for testing purposes only.

## Contents

### Vulnerable Code Files

1. **vulnerable-app.js** (JavaScript/Node.js)
   - SQL Injection
   - Command Injection
   - Path Traversal
   - XSS (Cross-Site Scripting)
   - IDOR (Insecure Direct Object Reference)
   - Weak Cryptography
   - SSRF (Server-Side Request Forgery)
   - Prototype Pollution
   - NoSQL Injection
   - ReDoS (Regular Expression Denial of Service)

2. **vulnerable-app.py** (Python/Flask)
   - SQL Injection
   - Command Injection
   - Path Traversal
   - XSS vulnerabilities
   - Insecure Deserialization (pickle)
   - YAML Deserialization
   - Code Injection (eval)
   - XXE (XML External Entity)
   - Open Redirect
   - Insecure File Upload

3. **vulnerable-app.go** (Go)
   - SQL Injection
   - Command Injection
   - Path Traversal
   - Insecure Random Number Generation
   - Hardcoded Credentials
   - Missing Input Validation

4. **VulnerableApp.java** (Java)
   - SQL Injection
   - Command Injection
   - Path Traversal
   - Weak Cryptography (MD5)
   - XSS vulnerabilities
   - XXE vulnerabilities
   - Insecure Deserialization
   - LDAP Injection
   - Insecure SSL/TLS Configuration

## Expected Code Scanning Alerts

When CodeQL analyzes this repository, you should see alerts for:

### High Severity
- ✅ SQL Injection vulnerabilities
- ✅ Command Injection vulnerabilities
- ✅ Code Injection (eval, exec)
- ✅ Insecure Deserialization
- ✅ XXE (XML External Entity) attacks
- ✅ Path Traversal vulnerabilities

### Medium Severity
- ✅ XSS (Cross-Site Scripting)
- ✅ SSRF (Server-Side Request Forgery)
- ✅ Weak Cryptographic Algorithms
- ✅ Hardcoded Credentials
- ✅ Insecure Random Number Generation
- ✅ Missing Authentication
- ✅ Information Disclosure

### Low Severity
- ✅ Missing Input Validation
- ✅ Insecure Cookie Settings
- ✅ Debug Mode Enabled
- ✅ Exception Information Disclosure

## Setting Up Code Scanning

### Enable CodeQL

1. Go to Repository Settings > Security & analysis
2. Click "Set up" for Code scanning
3. Choose "CodeQL Analysis"
4. The workflow file is already included at `.github/workflows/codeql-analysis.yml`

### Run Analysis

The CodeQL workflow will run automatically:
- On every push to `main` or `develop`
- On pull requests to `main`
- Daily at 2 AM UTC (scheduled scan)

Or trigger manually:
```bash
# Using GitHub CLI
gh workflow run codeql-analysis.yml
```

## Testing Dismissal Workflow

### Steps to Test

1. **View Alerts**
   ```
   Go to: Repository > Security > Code scanning alerts
   ```

2. **Dismiss an Alert**
   - Click on any alert
   - Click "Dismiss alert"
   - Select a dismissal reason:
     - False positive
     - Won't fix
     - Used in tests
   - Add a comment explaining why
   - Click "Dismiss alert"

3. **Review Dismissed Alerts**
   - Filter by "Closed" to see dismissed alerts
   - Verify dismissal reasons and comments
   - Test reopening alerts

4. **Dismiss by Severity**
   - Test dismissing all "Low" severity alerts
   - Or dismiss specific vulnerability types

### Dismissal Reasons

**False Positive**: The alert is incorrect
- Example: CodeQL flagged code that's actually safe

**Won't Fix**: Known issue that won't be addressed
- Example: Vulnerability in deprecated code path

**Used in Tests**: Code is only used for testing
- Example: Test fixtures or example code

### API Testing

Test using GitHub REST API:

```bash
# List all code scanning alerts
gh api repos/OWNER/REPO/code-scanning/alerts

# Get a specific alert
gh api repos/OWNER/REPO/code-scanning/alerts/ALERT_NUMBER

# Dismiss an alert
gh api repos/OWNER/REPO/code-scanning/alerts/ALERT_NUMBER \
  -X PATCH \
  -F state=dismissed \
  -F dismissed_reason=false_positive \
  -F dismissed_comment="This is test code for security training"

# Reopen a dismissed alert
gh api repos/OWNER/REPO/code-scanning/alerts/ALERT_NUMBER \
  -X PATCH \
  -F state=open
```

## Vulnerability Categories Reference

### Injection Flaws
- **SQL Injection**: Untrusted data sent to SQL interpreter
- **Command Injection**: OS commands executed with user input
- **LDAP Injection**: LDAP queries constructed with user input

### Data Exposure
- **Path Traversal**: Accessing files outside intended directory
- **Information Disclosure**: Exposing stack traces, errors
- **Missing Authentication**: Critical operations without auth checks

### Cryptographic Issues
- **Weak Algorithms**: Using MD5, DES, or weak SSL
- **Insecure Random**: Using Math.random() for security tokens

### Deserialization
- **Insecure Deserialization**: Loading untrusted serialized objects
- **XXE**: Processing XML with external entities enabled

### Client-Side Attacks
- **XSS**: Injecting malicious scripts into web pages
- **Open Redirect**: Redirecting to untrusted URLs

## Full Testing Flow

1. **Initial Setup**
   - Push code to repository
   - Enable CodeQL in Security settings
   - Wait for initial scan to complete

2. **Review Alerts**
   - Check Security tab for generated alerts
   - Verify expected vulnerability types appear
   - Review severity levels

3. **Test Dismissals**
   - Dismiss individual alerts with different reasons
   - Test bulk dismissals
   - Add detailed comments

4. **Verify Dismissal Tracking**
   - Check alert timeline
   - Verify dismissal appears in audit log
   - Test filtering by dismissal reason

5. **Test Reopening**
   - Reopen a dismissed alert
   - Verify it returns to "Open" state
   - Check timeline for reopen event

## Important Notes

⚠️ **NEVER deploy this code to production**
⚠️ **All vulnerabilities are intentional for testing**
⚠️ **Use in isolated test environments only**

## Related Documentation

- [GitHub Code Scanning Documentation](https://docs.github.com/en/code-security/code-scanning)
- [CodeQL Documentation](https://codeql.github.com/docs/)
- [Managing Code Scanning Alerts](https://docs.github.com/en/code-security/code-scanning/managing-code-scanning-alerts)
- [Code Scanning API](https://docs.github.com/en/rest/code-scanning)

## License

This is a test repository. Use at your own risk.

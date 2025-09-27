# LDAP API

A Spring Boot REST API that connects to LDAP and retrieves user groups by employee ID.

## Features

- Spring Boot 3.5.6
- LDAP integration using Spring LDAP
- REST endpoint to get user groups by employee ID
- Configurable LDAP connection settings

## API Endpoint

### GET /api/users/{employeeId}/groups

Retrieves all groups that a user belongs to based on their employee ID.

**Parameters:**
- `employeeId` (path parameter): The employee ID to search for

**Response:**
```json
{
  "employeeId": "john.doe",
  "groups": ["developers", "admins", "users"],
  "count": 3
}
```

**Error Response:**
```json
{
  "error": "Failed to retrieve groups for employee ID: john.doe",
  "message": "Error details..."
}
```

## Configuration

Update the `application.yml` file with your LDAP server details:

```yaml
spring:
  ldap:
    urls: ldap://your-ldap-server:389
    base: dc=yourcompany,dc=com
    username: cn=admin,dc=yourcompany,dc=com
    password: your-admin-password
    base-environment:
      java.naming.security.authentication: simple
      java.naming.security.principal: cn=admin,dc=yourcompany,dc=com
      java.naming.security.credentials: your-admin-password
```

## Running the Application

1. **Prerequisites:**
   - Java 17 or higher
   - Maven 3.6 or higher
   - Access to an LDAP server

2. **Build and run:**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

3. **Access the API:**
   - The application will start on port 8080
   - Test endpoint: `GET http://localhost:8080/api/users/{employeeId}/groups`

## Example Usage

```bash
# Get groups for employee with ID "john.doe"
curl http://localhost:8080/api/users/john.doe/groups
```

## LDAP Schema Requirements

The API expects the following LDAP structure:
- Users have a `uid` attribute containing the employee ID
- Users have a `memberOf` attribute containing group DNs
- Groups are identified by `cn` attribute in their DN

Example LDAP entries:
```
# User entry
dn: uid=john.doe,ou=users,dc=example,dc=com
uid: john.doe
memberOf: cn=developers,ou=groups,dc=example,dc=com
memberOf: cn=admins,ou=groups,dc=example,dc=com

# Group entry
dn: cn=developers,ou=groups,dc=example,dc=com
cn: developers
objectClass: groupOfNames
```

## Troubleshooting

1. **Connection Issues:**
   - Verify LDAP server URL and port
   - Check credentials and base DN
   - Ensure network connectivity

2. **No Groups Found:**
   - Verify the user exists in LDAP
   - Check if the user has `memberOf` attributes
   - Verify the group DN format matches the expected pattern

3. **Authentication Errors:**
   - Verify admin credentials
   - Check LDAP server authentication settings

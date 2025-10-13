package com.example.ldapapi.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.core.ContextMapper;
import org.springframework.ldap.core.DirContextOperations;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.filter.EqualsFilter;
import org.springframework.ldap.filter.Filter;
import org.springframework.stereotype.Service;

import javax.naming.directory.SearchControls;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LdapService {

    @Autowired
    private LdapTemplate ldapTemplate;

    /**
     * Test LDAP connection and return connection status with details
     * @return Map containing connection status and details
     */
    public Map<String, Object> testConnection() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // Perform a simple search to test the connection
            SearchControls searchControls = new SearchControls();
            searchControls.setSearchScope(SearchControls.OBJECT_SCOPE);
            searchControls.setCountLimit(1);
            
            ldapTemplate.search("", "(objectClass=*)", searchControls,
                (ContextMapper<String>) ctx -> {
                    DirContextOperations context = (DirContextOperations) ctx;
                    return context.getNameInNamespace();
                });
            
            result.put("status", "SUCCESS");
            result.put("message", "LDAP connection successful");
            result.put("connected", true);
            
        } catch (org.springframework.ldap.CommunicationException e) {
            result.put("status", "ERROR");
            result.put("message", "Cannot communicate with LDAP server");
            result.put("error", e.getMessage());
            result.put("errorType", "COMMUNICATION_ERROR");
            result.put("connected", false);
        } catch (org.springframework.ldap.AuthenticationException e) {
            result.put("status", "ERROR");
            result.put("message", "Authentication failed - invalid credentials");
            result.put("error", e.getMessage());
            result.put("errorType", "AUTHENTICATION_ERROR");
            result.put("connected", false);
        } catch (org.springframework.ldap.InvalidNameException e) {
            result.put("status", "ERROR");
            result.put("message", "Invalid LDAP configuration - check base DN");
            result.put("error", e.getMessage());
            result.put("errorType", "INVALID_NAME_ERROR");
            result.put("connected", false);
        } catch (Exception e) {
            result.put("status", "ERROR");
            result.put("message", "Unexpected error while connecting to LDAP");
            result.put("error", e.getMessage());
            result.put("errorType", "UNKNOWN_ERROR");
            result.put("connected", false);
        }
        
        return result;
    }

    public List<String> getUserGroups(String employeeId) {
        List<String> groups = new ArrayList<>();
        
        try {
            // Search for the user by employee ID
            Filter userFilter = new EqualsFilter("uid", employeeId);
            SearchControls searchControls = new SearchControls();
            searchControls.setSearchScope(SearchControls.SUBTREE_SCOPE);
            searchControls.setReturningAttributes(new String[]{"memberOf"});
            
            // Use the search method with proper callback
            ldapTemplate.search("", userFilter.toString(), searchControls, (ctx) -> {
                try {
                    javax.naming.directory.Attributes attrs = ((javax.naming.directory.DirContext) ctx).getAttributes("");
                    if (attrs != null) {
                        javax.naming.directory.Attribute memberOfAttr = attrs.get("memberOf");
                        if (memberOfAttr != null) {
                            for (int i = 0; i < memberOfAttr.size(); i++) {
                                String memberOf = (String) memberOfAttr.get(i);
                                if (memberOf != null) {
                                    // Parse the DN to extract group name
                                    String groupName = extractGroupName(memberOf);
                                    if (groupName != null) {
                                        groups.add(groupName);
                                    }
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    // Handle exception
                }
            });
            
        } catch (Exception e) {
            throw new RuntimeException("Error retrieving groups for employee ID: " + employeeId, e);
        }
        
        return groups;
    }
    
    private String extractGroupName(String memberOf) {
        // Extract group name from DN like "cn=groupname,ou=groups,dc=example,dc=com"
        if (memberOf != null && memberOf.startsWith("cn=")) {
            int commaIndex = memberOf.indexOf(',');
            if (commaIndex > 0) {
                return memberOf.substring(3, commaIndex);
            }
        }
        return null;
    }
}

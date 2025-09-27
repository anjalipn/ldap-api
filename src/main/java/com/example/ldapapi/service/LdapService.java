package com.example.ldapapi.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.filter.EqualsFilter;
import org.springframework.ldap.filter.Filter;
import org.springframework.stereotype.Service;

import javax.naming.directory.SearchControls;
import java.util.ArrayList;
import java.util.List;

@Service
public class LdapService {

    @Autowired
    private LdapTemplate ldapTemplate;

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

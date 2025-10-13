package com.example.ldapapi.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ldap.core.ContextMapper;
import org.springframework.ldap.core.DirContextOperations;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.LdapContextSource;

import jakarta.annotation.PostConstruct;
import javax.naming.directory.SearchControls;

@Configuration
public class LdapConfig {

    private static final Logger logger = LoggerFactory.getLogger(LdapConfig.class);

    @Value("${spring.ldap.urls}")
    private String ldapUrl;

    @Value("${spring.ldap.base}")
    private String ldapBase;

    @Value("${spring.ldap.username}")
    private String ldapUsername;

    @Value("${spring.ldap.password}")
    private String ldapPassword;

    @Autowired
    private LdapTemplate ldapTemplate;

    @Bean
    public LdapContextSource contextSource() {
        LdapContextSource contextSource = new LdapContextSource();
        contextSource.setUrl(ldapUrl);
        contextSource.setBase(ldapBase);
        contextSource.setUserDn(ldapUsername);
        contextSource.setPassword(ldapPassword);
        contextSource.setPooled(false);
        return contextSource;
    }

    @Bean
    public LdapTemplate ldapTemplate() {
        return new LdapTemplate(contextSource());
    }

    @PostConstruct
    public void testLdapConnection() {
        logger.info("Testing LDAP connection...");
        logger.info("LDAP URL: {}", ldapUrl);
        logger.info("LDAP Base: {}", ldapBase);
        logger.info("LDAP Username: {}", ldapUsername);
        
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
            
            logger.info("✓ LDAP connection successful!");
            
        } catch (org.springframework.ldap.CommunicationException e) {
            logger.error("✗ LDAP Connection Failed - Cannot communicate with LDAP server");
            logger.error("Error: {}", e.getMessage());
            logger.error("Please check if the LDAP server is running and accessible at: {}", ldapUrl);
        } catch (org.springframework.ldap.AuthenticationException e) {
            logger.error("✗ LDAP Connection Failed - Authentication error");
            logger.error("Error: {}", e.getMessage());
            logger.error("Please verify the username and password in application.yml");
        } catch (org.springframework.ldap.InvalidNameException e) {
            logger.error("✗ LDAP Connection Failed - Invalid LDAP configuration");
            logger.error("Error: {}", e.getMessage());
            logger.error("Please check the base DN configuration: {}", ldapBase);
        } catch (Exception e) {
            logger.error("✗ LDAP Connection Failed - Unexpected error");
            logger.error("Error type: {}", e.getClass().getName());
            logger.error("Error message: {}", e.getMessage());
            logger.error("Stack trace:", e);
        }
    }
}

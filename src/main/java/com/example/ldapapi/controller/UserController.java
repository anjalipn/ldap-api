package com.example.ldapapi.controller;

import com.example.ldapapi.service.LdapService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private LdapService ldapService;

    @GetMapping("/{employeeId}/groups")
    public ResponseEntity<Map<String, Object>> getUserGroups(@PathVariable String employeeId) {
        try {
            List<String> groups = ldapService.getUserGroups(employeeId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("employeeId", employeeId);
            response.put("groups", groups);
            response.put("count", groups.size());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to retrieve groups for employee ID: " + employeeId);
            errorResponse.put("message", e.getMessage());
            
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
}

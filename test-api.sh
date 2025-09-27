#!/bin/bash

# Test script for LDAP API
# Make sure the application is running on port 8080

echo "Testing LDAP API..."
echo "==================="

# Test with a sample employee ID
EMPLOYEE_ID="john.doe"

echo "Getting groups for employee ID: $EMPLOYEE_ID"
echo ""

# Make the API call
curl -X GET "http://localhost:8080/api/users/$EMPLOYEE_ID/groups" \
  -H "Accept: application/json" \
  -H "Content-Type: application/json" \
  -w "\n\nHTTP Status: %{http_code}\n" \
  -s

echo ""
echo "Test completed!"

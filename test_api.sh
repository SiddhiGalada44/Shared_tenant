#!/usr/bin/env bash

set -e

echo "Starting Shared Contacts Service API Test..."

# Wait a second if this is called immediately after starting up
sleep 2

# 1. Login to Tenant A
echo -e "\n--- Logging in as admin_a (Tenant A) ---"
LOGIN_RES_A=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin_a", "password": "pass123"}')
TOKEN_A=$(echo $LOGIN_RES_A | grep -o '{"token":"[^"]*' | cut -d'"' -f4)

echo "Token A: ${TOKEN_A:0:20}..."

# 2. Login to Tenant B
echo -e "\n--- Logging in as admin_b (Tenant B) ---"
LOGIN_RES_B=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin_b", "password": "pass123"}')
TOKEN_B=$(echo $LOGIN_RES_B | grep -o '{"token":"[^"]*' | cut -d'"' -f4)

echo "Token B: ${TOKEN_B:0:20}..."

# 3. Create Contact in Tenant A
echo -e "\n--- Creating Contact in Tenant A ---"
CONTACT_REC=$(curl -s -X POST http://localhost:8080/api/contacts \
  -H "Authorization: Bearer $TOKEN_A" \
  -H "X-Tenant-ID: tenant-A" \
  -H "Content-Type: application/json" \
  -d '{"name": "Bob Smith", "email": "bob@example.com", "company": "Acme Corp"}')

echo "$CONTACT_REC"
CONTACT_ID=$(echo $CONTACT_REC | grep -o '"id":[0-9]*' | grep -o '[0-9]*')
VERSION=$(echo $CONTACT_REC | grep -o '"version":[0-9]*' | grep -o '[0-9]*')

echo "Created Contact ID: $CONTACT_ID, Version: $VERSION"

# 4. Read Contact from Tenant B (Should fail)
echo -e "\n--- Attempting to read Tenant A's contact from Tenant B (Should fail) ---"
HTTP_STATUS=$(curl -s -o /dev/null -w "%{http_code}" -X GET "http://localhost:8080/api/contacts/$CONTACT_ID" \
  -H "Authorization: Bearer $TOKEN_B" \
  -H "X-Tenant-ID: tenant-B")

echo "Response Status: $HTTP_STATUS (Expected 500 or 404/not found error based on impl)"

# 5. Add Note to Contact
echo -e "\n--- Appending a Note ---"
curl -s -X POST "http://localhost:8080/api/contacts/$CONTACT_ID/notes" \
  -H "Authorization: Bearer $TOKEN_A" \
  -H "X-Tenant-ID: tenant-A" \
  -H "Content-Type: application/json" \
  -d '{"text": "Called Bob, he is interested."}'
echo ""

# 6. Fetch Notes
echo -e "\n--- Fetching Contact Notes ---"
curl -s -X GET "http://localhost:8080/api/contacts/$CONTACT_ID/notes" \
  -H "Authorization: Bearer $TOKEN_A" \
  -H "X-Tenant-ID: tenant-A"
echo ""

# 7. Optimistic Locking Test (passing an invalid/old version directly)
echo -e "\n--- Testing Optimistic Locking (Passing old version 0 to trigger conflict) ---"
STATUS_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X PUT "http://localhost:8080/api/contacts/$CONTACT_ID" \
  -H "Authorization: Bearer $TOKEN_A" \
  -H "X-Tenant-ID: tenant-A" \
  -H "Content-Type: application/json" \
  -d '{"name": "Bob Smith Updated", "version": 0}')

echo "Update returned HTTP Status: $STATUS_CODE (Expected 500/Concurrency Failure)"

echo -e "\n--- API Test Completed Successfully! ---"

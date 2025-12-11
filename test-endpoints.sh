#!/bin/bash

# Test script for User Management Service endpoints
BASE_URL="http://localhost:8080"

echo "=========================================="
echo "Testing User Management Service Endpoints"
echo "=========================================="
echo ""

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Test 1: Register a new user
echo -e "${YELLOW}1. Testing POST /api/users/register${NC}"
REGISTER_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/api/users/register" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "testuser@example.com",
    "password": "TestPassword123!"
  }')

HTTP_CODE=$(echo "$REGISTER_RESPONSE" | tail -n1)
BODY=$(echo "$REGISTER_RESPONSE" | sed '$d')

if [ "$HTTP_CODE" -eq 201 ]; then
  echo -e "${GREEN}✓ Registration successful${NC}"
  echo "$BODY" | jq '.'
else
  echo -e "${RED}✗ Registration failed (HTTP $HTTP_CODE)${NC}"
  echo "$BODY"
fi
echo ""

# Test 2: Register admin user (if not exists)
echo -e "${YELLOW}2. Registering admin user${NC}"
ADMIN_REGISTER=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/api/users/register" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "email": "admin@visitly.com",
    "password": "ChangeMe123!"
  }')

ADMIN_HTTP_CODE=$(echo "$ADMIN_REGISTER" | tail -n1)
if [ "$ADMIN_HTTP_CODE" -eq 201 ] || [ "$ADMIN_HTTP_CODE" -eq 400 ]; then
  echo -e "${GREEN}✓ Admin user ready${NC}"
else
  echo -e "${YELLOW}Admin registration: HTTP $ADMIN_HTTP_CODE${NC}"
fi
echo ""

# Test 3: Login with test user
echo -e "${YELLOW}3. Testing POST /api/users/login${NC}"
LOGIN_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/api/users/login" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "testuser@example.com",
    "password": "TestPassword123!"
  }')

LOGIN_HTTP_CODE=$(echo "$LOGIN_RESPONSE" | tail -n1)
LOGIN_BODY=$(echo "$LOGIN_RESPONSE" | sed '$d')

if [ "$LOGIN_HTTP_CODE" -eq 200 ]; then
  echo -e "${GREEN}✓ Login successful${NC}"
  TOKEN=$(echo "$LOGIN_BODY" | jq -r '.token')
  echo "Token: ${TOKEN:0:50}..."
else
  echo -e "${RED}✗ Login failed (HTTP $LOGIN_HTTP_CODE)${NC}"
  echo "$LOGIN_BODY"
  exit 1
fi
echo ""

# Test 4: Get current user profile
echo -e "${YELLOW}4. Testing GET /api/users/me${NC}"
ME_RESPONSE=$(curl -s -w "\n%{http_code}" -X GET "$BASE_URL/api/users/me" \
  -H "Authorization: Bearer $TOKEN")

ME_HTTP_CODE=$(echo "$ME_RESPONSE" | tail -n1)
ME_BODY=$(echo "$ME_RESPONSE" | sed '$d')

if [ "$ME_HTTP_CODE" -eq 200 ]; then
  echo -e "${GREEN}✓ Get profile successful${NC}"
  USER_ID=$(echo "$ME_BODY" | jq -r '.id')
  echo "$ME_BODY" | jq '.'
else
  echo -e "${RED}✗ Get profile failed (HTTP $ME_HTTP_CODE)${NC}"
  echo "$ME_BODY"
fi
echo ""

# Test 5: Login as admin
echo -e "${YELLOW}5. Logging in as admin${NC}"
ADMIN_LOGIN=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/api/users/login" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@visitly.com",
    "password": "ChangeMe123!"
  }')

ADMIN_LOGIN_HTTP_CODE=$(echo "$ADMIN_LOGIN" | tail -n1)
ADMIN_LOGIN_BODY=$(echo "$ADMIN_LOGIN" | sed '$d')

if [ "$ADMIN_LOGIN_HTTP_CODE" -eq 200 ]; then
  echo -e "${GREEN}✓ Admin login successful${NC}"
  ADMIN_TOKEN=$(echo "$ADMIN_LOGIN_BODY" | jq -r '.token')
  echo "Admin Token: ${ADMIN_TOKEN:0:50}..."
else
  echo -e "${RED}✗ Admin login failed (HTTP $ADMIN_LOGIN_HTTP_CODE)${NC}"
  echo "$ADMIN_LOGIN_BODY"
  ADMIN_TOKEN=""
fi
echo ""

# Test 6: Create a role (Admin only)
if [ -n "$ADMIN_TOKEN" ]; then
  echo -e "${YELLOW}6. Testing POST /api/roles (Admin only)${NC}"
  ROLE_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/api/roles" \
    -H "Authorization: Bearer $ADMIN_TOKEN" \
    -H "Content-Type: application/json" \
    -d '{
      "name": "MANAGER"
    }')

  ROLE_HTTP_CODE=$(echo "$ROLE_RESPONSE" | tail -n1)
  ROLE_BODY=$(echo "$ROLE_RESPONSE" | sed '$d')

  if [ "$ROLE_HTTP_CODE" -eq 201 ]; then
    echo -e "${GREEN}✓ Role creation successful${NC}"
    echo "$ROLE_BODY" | jq '.'
  else
    echo -e "${YELLOW}Role creation: HTTP $ROLE_HTTP_CODE${NC}"
    echo "$ROLE_BODY"
  fi
  echo ""
fi

# Test 7: Assign roles to user (Admin only)
if [ -n "$ADMIN_TOKEN" ] && [ -n "$USER_ID" ]; then
  echo -e "${YELLOW}7. Testing POST /api/users/$USER_ID/roles (Admin only)${NC}"
  ASSIGN_ROLES_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/api/users/$USER_ID/roles" \
    -H "Authorization: Bearer $ADMIN_TOKEN" \
    -H "Content-Type: application/json" \
    -d '{
      "roles": ["USER", "MANAGER"]
    }')

  ASSIGN_HTTP_CODE=$(echo "$ASSIGN_ROLES_RESPONSE" | tail -n1)
  ASSIGN_BODY=$(echo "$ASSIGN_ROLES_RESPONSE" | sed '$d')

  if [ "$ASSIGN_HTTP_CODE" -eq 200 ]; then
    echo -e "${GREEN}✓ Role assignment successful${NC}"
    echo "$ASSIGN_BODY" | jq '.'
  else
    echo -e "${YELLOW}Role assignment: HTTP $ASSIGN_HTTP_CODE${NC}"
    echo "$ASSIGN_BODY"
  fi
  echo ""
fi

# Test 8: Get admin stats (Admin only)
if [ -n "$ADMIN_TOKEN" ]; then
  echo -e "${YELLOW}8. Testing GET /api/admin/stats (Admin only)${NC}"
  STATS_RESPONSE=$(curl -s -w "\n%{http_code}" -X GET "$BASE_URL/api/admin/stats" \
    -H "Authorization: Bearer $ADMIN_TOKEN")

  STATS_HTTP_CODE=$(echo "$STATS_RESPONSE" | tail -n1)
  STATS_BODY=$(echo "$STATS_RESPONSE" | sed '$d')

  if [ "$STATS_HTTP_CODE" -eq 200 ]; then
    echo -e "${GREEN}✓ Get admin stats successful${NC}"
    echo "$STATS_BODY" | jq '.'
  else
    echo -e "${RED}✗ Get admin stats failed (HTTP $STATS_HTTP_CODE)${NC}"
    echo "$STATS_BODY"
  fi
  echo ""
fi

# Test 9: Test unauthorized access
echo -e "${YELLOW}9. Testing unauthorized access to admin endpoint${NC}"
UNAUTH_RESPONSE=$(curl -s -w "\n%{http_code}" -X GET "$BASE_URL/api/admin/stats" \
  -H "Authorization: Bearer $TOKEN")

UNAUTH_HTTP_CODE=$(echo "$UNAUTH_RESPONSE" | tail -n1)
if [ "$UNAUTH_HTTP_CODE" -eq 403 ]; then
  echo -e "${GREEN}✓ Unauthorized access correctly rejected (HTTP 403)${NC}"
else
  echo -e "${YELLOW}Unauthorized test: HTTP $UNAUTH_HTTP_CODE${NC}"
fi
echo ""

echo "=========================================="
echo -e "${GREEN}All endpoint tests completed!${NC}"
echo "=========================================="


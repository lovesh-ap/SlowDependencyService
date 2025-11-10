#!/bin/bash

echo "======================================================================"
echo "SlowDependencyService - Endpoint Testing Script"
echo "======================================================================"
echo ""
echo "NOTE: Make sure the application is running on port 8091"
echo "Start with: mvn spring-boot:run"
echo ""
echo "======================================================================"
echo ""

# Test 1: Check if service is running
echo "Test 1: Health Check"
echo "Command: curl http://localhost:8091/actuator/health"
curl -s http://localhost:8091/actuator/health | jq .
echo ""
echo "----------------------------------------------------------------------"
echo ""

# Test 2: Get current state
echo "Test 2: Get Current State (should be FAST)"
echo "Command: curl http://localhost:8091/_config/state"
curl -s http://localhost:8091/_config/state | jq .
echo ""
echo "----------------------------------------------------------------------"
echo ""

# Test 3: Call data endpoint in FAST mode
echo "Test 3: Call /api/data in FAST mode (should return immediately)"
echo "Command: curl http://localhost:8091/api/data"
time curl -s http://localhost:8091/api/data | jq .
echo ""
echo "----------------------------------------------------------------------"
echo ""

# Test 4: Get statistics
echo "Test 4: Get Statistics"
echo "Command: curl http://localhost:8091/api/stats"
curl -s http://localhost:8091/api/stats
echo ""
echo "----------------------------------------------------------------------"
echo ""

# Test 5: Change to SLOW mode
echo "Test 5: Change State to SLOW"
echo "Command: curl -X POST http://localhost:8091/_config/state -H 'Content-Type: application/json' -d '{\"state\": \"SLOW\"}'"
curl -s -X POST http://localhost:8091/_config/state \
  -H "Content-Type: application/json" \
  -d '{"state": "SLOW"}' | jq .
echo ""
echo "----------------------------------------------------------------------"
echo ""

# Test 6: Verify state is SLOW
echo "Test 6: Verify State Changed to SLOW"
echo "Command: curl http://localhost:8091/_config/state"
curl -s http://localhost:8091/_config/state | jq .
echo ""
echo "----------------------------------------------------------------------"
echo ""

# Test 7: Call data endpoint in SLOW mode (with timeout)
echo "Test 7: Call /api/data in SLOW mode (will timeout after 10 seconds)"
echo "Command: curl --max-time 10 http://localhost:8091/api/data"
echo "Expected: Should timeout since service sleeps for 30 seconds"
time curl -s --max-time 10 http://localhost:8091/api/data | jq . 2>&1 || echo "✓ Request timed out as expected"
echo ""
echo "----------------------------------------------------------------------"
echo ""

# Test 8: Change back to FAST mode using quick endpoint
echo "Test 8: Change State to FAST (using quick endpoint)"
echo "Command: curl -X POST http://localhost:8091/_config/state/fast"
curl -s -X POST http://localhost:8091/_config/state/fast | jq .
echo ""
echo "----------------------------------------------------------------------"
echo ""

# Test 9: Verify service is fast again
echo "Test 9: Call /api/data in FAST mode again (should return immediately)"
echo "Command: curl http://localhost:8091/api/data"
time curl -s http://localhost:8091/api/data | jq .
echo ""
echo "----------------------------------------------------------------------"
echo ""

echo "======================================================================"
echo "All Tests Completed!"
echo "======================================================================"

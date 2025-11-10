#!/bin/bash

################################################################################
# SlowDependencyService - Automatic State Toggle Script
#
# This script automatically toggles the service state between SLOW and FAST
# at configurable intervals.
#
# Usage:
#   ./toggle-state.sh [interval_minutes]
#
# Examples:
#   ./toggle-state.sh 30    # Toggle every 30 minutes
#   ./toggle-state.sh 60    # Toggle every 60 minutes (1 hour)
#   ./toggle-state.sh       # Default: 30 minutes
#
################################################################################

# Configuration
SERVICE_URL="http://localhost:8091"
DEFAULT_INTERVAL=30  # minutes

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored messages
log_info() {
    echo -e "${BLUE}[INFO]${NC} $(date '+%Y-%m-%d %H:%M:%S') - $1"
}

log_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $(date '+%Y-%m-%d %H:%M:%S') - $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $(date '+%Y-%m-%d %H:%M:%S') - $1"
}

log_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $(date '+%Y-%m-%d %H:%M:%S') - $1"
}

# Function to check if service is running
check_service() {
    if curl -s -f "${SERVICE_URL}/actuator/health" > /dev/null 2>&1; then
        return 0
    else
        return 1
    fi
}

# Function to get current state
get_current_state() {
    local state=$(curl -s "${SERVICE_URL}/_config/state" 2>/dev/null | grep -o '"currentState":"[^"]*"' | cut -d'"' -f4)
    echo "$state"
}

# Function to set state
set_state() {
    local new_state=$1
    local response=$(curl -s -X POST "${SERVICE_URL}/_config/state" \
        -H "Content-Type: application/json" \
        -d "{\"state\": \"${new_state}\"}" 2>/dev/null)
    
    if [ $? -eq 0 ]; then
        echo "$response"
        return 0
    else
        return 1
    fi
}

# Function to toggle state
toggle_state() {
    local current_state=$(get_current_state)
    
    if [ -z "$current_state" ]; then
        log_error "Failed to get current state. Is the service running?"
        return 1
    fi
    
    log_info "Current state: ${current_state}"
    
    local new_state
    if [ "$current_state" = "FAST" ]; then
        new_state="SLOW"
    else
        new_state="FAST"
    fi
    
    log_info "Switching state from ${current_state} to ${new_state}..."
    
    local response=$(set_state "$new_state")
    
    if [ $? -eq 0 ]; then
        log_success "State changed to ${new_state}"
        log_info "Response: ${response}"
        return 0
    else
        log_error "Failed to change state"
        return 1
    fi
}

# Function to display banner
show_banner() {
    echo "======================================================================"
    echo "  SlowDependencyService - Automatic State Toggle"
    echo "======================================================================"
    echo "  Service URL: ${SERVICE_URL}"
    echo "  Toggle Interval: ${INTERVAL_MINUTES} minutes (${INTERVAL_SECONDS} seconds)"
    echo "  Start Time: $(date '+%Y-%m-%d %H:%M:%S')"
    echo "======================================================================"
    echo ""
}

# Function to cleanup on exit
cleanup() {
    echo ""
    log_info "Received interrupt signal. Stopping state toggle..."
    log_info "Current state will remain unchanged"
    log_info "Total toggles performed: ${toggle_count}"
    echo "======================================================================"
    exit 0
}

# Trap SIGINT (Ctrl+C) and SIGTERM
trap cleanup SIGINT SIGTERM

################################################################################
# Main Script
################################################################################

# Parse arguments
if [ $# -eq 0 ]; then
    INTERVAL_MINUTES=$DEFAULT_INTERVAL
    log_warning "No interval specified. Using default: ${INTERVAL_MINUTES} minutes"
elif [ $# -eq 1 ]; then
    # Validate that argument is a number
    if ! [[ "$1" =~ ^[0-9]+$ ]]; then
        log_error "Invalid argument. Please provide a number (interval in minutes)"
        echo ""
        echo "Usage: $0 [interval_minutes]"
        echo "Example: $0 30    # Toggle every 30 minutes"
        echo "Example: $0 60    # Toggle every 60 minutes"
        exit 1
    fi
    INTERVAL_MINUTES=$1
else
    log_error "Too many arguments"
    echo ""
    echo "Usage: $0 [interval_minutes]"
    echo "Example: $0 30    # Toggle every 30 minutes"
    exit 1
fi

# Calculate interval in seconds
INTERVAL_SECONDS=$((INTERVAL_MINUTES * 60))

# Validate interval (minimum 1 minute, maximum 24 hours)
if [ $INTERVAL_MINUTES -lt 1 ]; then
    log_error "Interval must be at least 1 minute"
    exit 1
fi

if [ $INTERVAL_MINUTES -gt 1440 ]; then
    log_error "Interval must be less than 24 hours (1440 minutes)"
    exit 1
fi

# Display banner
show_banner

# Check if service is running
log_info "Checking if SlowDependencyService is running..."
if ! check_service; then
    log_error "Service is not running at ${SERVICE_URL}"
    log_error "Please start the service first:"
    log_error "  cd /Users/lbaya/Documents/rca-workspace/test_apps/SlowDependencyService"
    log_error "  ./start.sh"
    exit 1
fi
log_success "Service is running"

# Display current state
initial_state=$(get_current_state)
log_info "Initial state: ${initial_state}"
echo ""

# Counter for toggles
toggle_count=0

# Calculate next toggle time
calculate_next_toggle_time() {
    local next_time=$(($(date +%s) + INTERVAL_SECONDS))
    date -r $next_time '+%Y-%m-%d %H:%M:%S'
}

# Main loop
log_info "Starting automatic state toggle..."
log_info "Press Ctrl+C to stop"
echo "======================================================================"
echo ""

while true; do
    # Calculate and display next toggle time
    next_toggle=$(calculate_next_toggle_time)
    log_info "Next toggle scheduled at: ${next_toggle}"
    
    # Sleep for the interval
    sleep $INTERVAL_SECONDS
    
    # Toggle the state
    echo ""
    echo "----------------------------------------------------------------------"
    if toggle_state; then
        toggle_count=$((toggle_count + 1))
        log_info "Total toggles performed: ${toggle_count}"
    else
        log_warning "Toggle failed. Will retry at next interval."
    fi
    echo "----------------------------------------------------------------------"
    echo ""
done

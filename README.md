# SlowDependencyService

A Spring Boot application that simulates a slow/unreliable downstream dependency service for demonstrating thread pool exhaustion scenarios.

## Overview

This application serves as a controlled downstream dependency that can toggle between **FAST** (healthy) and **SLOW** (unhealthy/timing-out) modes. It's designed to help demonstrate how a slow, timing-out downstream service can exhaust the primary application's request thread pool, causing complete application-wide failure.

## Features

- ✅ **Configurable Behavior**: Toggle between FAST and SLOW modes via REST API
- ✅ **Automatic State Toggle**: Script to automatically switch states at configurable intervals
- ✅ **Realistic Simulation**: Simulates network timeouts without returning responses in SLOW mode
- ✅ **Comprehensive Logging**: Detailed logging of all requests and state changes
- ✅ **Thread-Safe**: Uses atomic operations for state management
- ✅ **Spring Boot Actuator**: Health checks and metrics endpoints
- ✅ **Java 8 Compatible**: Built with Spring Boot 2.7.x

## Configuration

**Port**: 8091  
**Default State**: FAST  
**Slow Mode Delay**: 30,000ms (30 seconds) - configurable in `application.yml`

### application.yml Configuration

```yaml
server:
  port: 8091

app:
  slow-mode-delay: 30000  # Delay in milliseconds for SLOW mode
  default-state: FAST      # Initial state: FAST or SLOW
```

## API Endpoints

### 1. Data Endpoint (Main Service Simulation)

**GET** `/api/data`

This is the endpoint that CoreService will call. Behavior depends on current state:

**FAST Mode**:
- Returns immediately with success response
- Response time: ~1-10ms

**SLOW Mode**:
- Sleeps for 30 seconds (configurable)
- Client will timeout before receiving response
- Simulates a completely unresponsive service

**Response Example (FAST mode)**:
```json
{
  "status": "OK",
  "message": "Data retrieved successfully",
  "timestamp": "2025-11-10T14:30:45.123",
  "serviceState": "FAST"
}
```

### 2. State Management Endpoints

#### Get Current State

**GET** `/_config/state`

Query the current service state.

**Response Example**:
```json
{
  "currentState": "FAST",
  "message": "Current service state",
  "timestamp": "2025-11-10T14:30:45.123",
  "slowModeDelayMs": 30000
}
```

#### Change State

**POST** `/_config/state`

Change the service behavior mode.

**Request Body**:
```json
{
  "state": "SLOW"
}
```

Valid states: `FAST`, `SLOW`

**Response Example**:
```json
{
  "currentState": "SLOW",
  "message": "Service state successfully changed to SLOW",
  "timestamp": "2025-11-10T14:30:45.123",
  "slowModeDelayMs": 30000
}
```

#### Quick State Change Endpoints

**POST** `/_config/state/fast` - Immediately switch to FAST mode  
**POST** `/_config/state/slow` - Immediately switch to SLOW mode

### 3. Statistics Endpoint

**GET** `/api/stats`

Returns request count and current state.

**Response Example**:
```
Total requests processed: 42 | Current state: SLOW
```

### 4. Health Check

**GET** `/actuator/health`

Spring Boot Actuator health endpoint.

## Building and Running

### Prerequisites

- Java 8 or higher
- Maven 3.6+

### Build the Application

```bash
mvn clean package
```

### Run the Application

```bash
mvn spring-boot:run
```

Or run the JAR directly:

```bash
java -jar target/slow-dependency-service-1.0.0.jar
```

### Custom Configuration

Override configuration via command line:

```bash
java -jar target/slow-dependency-service-1.0.0.jar \
  --server.port=8092 \
  --app.slow-mode-delay=45000 \
  --app.default-state=SLOW
```

## Testing Scenarios

### Scenario 1: Healthy Service (FAST Mode)

1. Ensure service is in FAST mode:
   ```bash
   curl http://localhost:8091/_config/state
   ```

2. Test the data endpoint:
   ```bash
   curl http://localhost:8091/api/data
   ```
   
   Expected: Immediate response with `status: "OK"`

### Scenario 2: Unhealthy Service (SLOW Mode)

1. Switch to SLOW mode:
   ```bash
   curl -X POST http://localhost:8091/_config/state \
     -H "Content-Type: application/json" \
     -d '{"state": "SLOW"}'
   ```

2. Test the data endpoint:
   ```bash
   curl http://localhost:8091/api/data
   ```
   
   Expected: Request hangs for 30 seconds (or until client timeout)

### Scenario 3: Demonstrating Thread Pool Exhaustion

1. Start SlowDependencyService (this app) on port 8091
2. Start CoreService on port 8090 (configured to call this service)
3. Put SlowDependencyService in SLOW mode
4. Send multiple concurrent requests to CoreService
5. Observe CoreService thread pool exhaustion

**With curl (multiple requests)**:
```bash
# Terminal 1-10: Simulate concurrent requests
for i in {1..10}; do
  (curl http://localhost:8090/api/some-endpoint &)
done
```

### Scenario 4: Recovery Test

1. While in SLOW mode causing issues, switch back to FAST:
   ```bash
   curl -X POST http://localhost:8091/_config/state/fast
   ```

2. Verify service recovers:
   ```bash
   curl http://localhost:8091/api/data
   ```

### Scenario 5: Automatic State Toggle

For long-running tests or demonstrations, use the automatic state toggle script:

```bash
# Toggle state every 30 minutes (default)
./toggle-state.sh 30

# Toggle state every 60 minutes (1 hour)
./toggle-state.sh 60

# Toggle state every 5 minutes (for testing)
./toggle-state.sh 5
```

The script will:
- Check if the service is running
- Display current state
- Automatically toggle between SLOW and FAST at the specified interval
- Log all state changes with timestamps
- Can be stopped with Ctrl+C

**Example output**:
```
======================================================================
  SlowDependencyService - Automatic State Toggle
======================================================================
  Service URL: http://localhost:8091
  Toggle Interval: 30 minutes (1800 seconds)
  Start Time: 2025-11-10 15:30:00
======================================================================

[INFO] 2025-11-10 15:30:00 - Checking if SlowDependencyService is running...
[SUCCESS] 2025-11-10 15:30:00 - Service is running
[INFO] 2025-11-10 15:30:00 - Initial state: FAST
[INFO] 2025-11-10 15:30:00 - Starting automatic state toggle...
[INFO] 2025-11-10 15:30:00 - Next toggle scheduled at: 2025-11-10 16:00:00
```

## Logging

### Log Files

- **Console**: Colored output with all application logs
- **logs/slow-dependency-service.log**: All application logs (rolling daily)
- **logs/requests.log**: Request-specific logs only (rolling daily)

### Log Levels

- `com.example.slowdependency`: DEBUG
- `org.springframework.web`: INFO
- Root: INFO

### Sample Log Output

**FAST Mode Request**:
```
2025-11-10 14:30:45.123 [http-nio-8091-exec-1] DEBUG c.e.s.controller.DataController - ==> [Request #1] Received on thread: http-nio-8091-exec-1 | Current State: FAST
2025-11-10 14:30:45.125 [http-nio-8091-exec-1] DEBUG c.e.s.service.ServiceStateManager - FAST mode active - No delay
2025-11-10 14:30:45.126 [http-nio-8091-exec-1] DEBUG c.e.s.controller.DataController - <== [Request #1] Responding on thread: http-nio-8091-exec-1 | State: FAST | Status: OK
```

**SLOW Mode Request**:
```
2025-11-10 14:32:10.234 [http-nio-8091-exec-2] DEBUG c.e.s.controller.DataController - ==> [Request #2] Received on thread: http-nio-8091-exec-2 | Current State: SLOW
2025-11-10 14:32:10.235 [http-nio-8091-exec-2] WARN  c.e.s.service.ServiceStateManager - SLOW mode active - Thread http-nio-8091-exec-2 will sleep for 30000ms
... (30 seconds later)
2025-11-10 14:32:40.236 [http-nio-8091-exec-2] WARN  c.e.s.service.ServiceStateManager - SLOW mode - Thread http-nio-8091-exec-2 woke up after 30000ms
2025-11-10 14:32:40.237 [http-nio-8091-exec-2] DEBUG c.e.s.controller.DataController - <== [Request #2] Responding on thread: http-nio-8091-exec-2 | State: SLOW | Status: OK
```

**State Change**:
```
2025-11-10 14:31:00.567 [http-nio-8091-exec-3] INFO  c.e.s.controller.ConfigController - State change request received: SLOW
2025-11-10 14:31:00.568 [http-nio-8091-exec-3] INFO  c.e.s.service.ServiceStateManager - Service state changed: FAST -> SLOW
2025-11-10 14:31:00.569 [http-nio-8091-exec-3] INFO  c.e.s.controller.ConfigController - State change successful: SLOW
```

## Architecture

### Components

1. **ServiceStateManager**: Thread-safe state management using `AtomicReference`
2. **DataController**: Main endpoint that simulates downstream service
3. **ConfigController**: Administrative endpoints for state control
4. **Model Classes**: DTOs for requests and responses

### State Flow

```
[FAST Mode] --> POST /_config/state {"state":"SLOW"} --> [SLOW Mode]
                                                              |
[FAST Mode] <-- POST /_config/state {"state":"FAST"} <--------+
```

### Thread Behavior

**FAST Mode**:
- Request thread handles request immediately
- Returns response in milliseconds
- Thread released back to pool

**SLOW Mode**:
- Request thread enters `Thread.sleep(30000)`
- Thread blocked for entire duration
- If multiple requests arrive, multiple threads get blocked
- Eventually exhausts thread pool

## Integration with CoreService

CoreService should be configured to call this service's `/api/data` endpoint:

```java
// In CoreService configuration
String slowDependencyUrl = "http://localhost:8091/api/data";
```

Ensure CoreService's read timeout is less than this service's slow-mode delay (e.g., 10-15 seconds timeout vs 30 seconds delay).

## Troubleshooting

### Service won't start - Port already in use
```bash
# Check what's using port 8091
lsof -i :8091

# Kill the process or change port in application.yml
```

### Logs directory not created
The application automatically creates the `logs/` directory. Ensure write permissions.

### State not changing
Check logs for errors. Verify request format:
```bash
curl -X POST http://localhost:8091/_config/state \
  -H "Content-Type: application/json" \
  -d '{"state": "SLOW"}'
```

## Development Notes

- Built with Spring Boot 2.7.18 (last version supporting Java 8)
- Uses Lombok for reducing boilerplate code
- Thread-safe state management with `AtomicReference`
- Graceful shutdown configured (20s timeout)

## License

This is a demonstration application for educational purposes.

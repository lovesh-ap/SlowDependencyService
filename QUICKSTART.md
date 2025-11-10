# Quick Start Guide - SlowDependencyService

## Prerequisites
- Java 8 installed
- Maven 3.6+ installed

## Starting the Application

### Option 1: Using the startup script
```bash
./start.sh
```

### Option 2: Using Maven directly
```bash
mvn spring-boot:run
```

### Option 3: Using the JAR file
```bash
# First, build the JAR
mvn clean package

# Then run it
java -jar target/slow-dependency-service-1.0.0.jar
```

## Testing the Application

Once the application is running, you can test it using the provided script:

```bash
# In a new terminal window
./test-endpoints.sh
```

## Manual Testing

### Check if the service is running
```bash
curl http://localhost:8091/actuator/health
```

### Get current state
```bash
curl http://localhost:8091/_config/state
```

### Call the data endpoint (FAST mode - returns immediately)
```bash
curl http://localhost:8091/api/data
```

### Switch to SLOW mode
```bash
curl -X POST http://localhost:8091/_config/state \
  -H "Content-Type: application/json" \
  -d '{"state": "SLOW"}'
```

### Call the data endpoint (SLOW mode - will timeout)
```bash
# This will hang for 30 seconds or timeout
curl --max-time 10 http://localhost:8091/api/data
```

### Switch back to FAST mode
```bash
curl -X POST http://localhost:8091/_config/state/fast
```

## Automatic State Toggle

For long-running tests or demonstrations, automatically toggle the state at regular intervals:

```bash
# Toggle every 30 minutes (default)
./toggle-state.sh 30

# Toggle every 60 minutes (1 hour)
./toggle-state.sh 60

# Toggle every 5 minutes (for quick testing)
./toggle-state.sh 5
```

The script will continuously toggle between SLOW and FAST modes until stopped with Ctrl+C.

## Integration with CoreService

Configure your CoreService to call:
```
http://localhost:8091/api/data
```

Ensure CoreService's timeout is less than 30 seconds (e.g., 10-15 seconds).

## Stopping the Application

Press `Ctrl+C` in the terminal where the application is running.

## Ports

- **SlowDependencyService**: 8091
- **CoreService**: 8090 (assumed)

## Configuration

Edit `src/main/resources/application.yml` to change:
- Port: `server.port`
- Slow mode delay: `app.slow-mode-delay`
- Default state: `app.default-state`

## Logs

- Console: Real-time colored output
- File: `logs/slow-dependency-service.log`
- Requests: `logs/requests.log`

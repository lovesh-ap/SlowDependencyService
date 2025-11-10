package com.example.slowdependency.controller;

import com.example.slowdependency.model.StateChangeRequest;
import com.example.slowdependency.model.StateResponse;
import com.example.slowdependency.service.ServiceStateManager;
import com.example.slowdependency.service.ServiceStateManager.ServiceState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Configuration controller for managing service state.
 * Provides endpoints to query and change the service behavior (FAST/SLOW).
 */
@RestController
@RequestMapping("/_config")
public class ConfigController {

    private static final Logger logger = LoggerFactory.getLogger(ConfigController.class);

    @Autowired
    private ServiceStateManager stateManager;

    /**
     * Get the current service state
     */
    @GetMapping("/state")
    public ResponseEntity<StateResponse> getState() {
        ServiceState currentState = stateManager.getCurrentState();
        logger.info("State query received - Current state: {}", currentState);
        
        StateResponse response = StateResponse.of(
            currentState.name(),
            "Current service state",
            stateManager.getSlowModeDelayMs()
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Change the service state
     * 
     * Request body example: {"state": "SLOW"} or {"state": "FAST"}
     */
    @PostMapping("/state")
    public ResponseEntity<StateResponse> setState(@RequestBody StateChangeRequest request) {
        logger.info("State change request received: {}", request.getState());
        
        try {
            ServiceState newState = request.toServiceState();
            stateManager.setState(newState);
            
            String message = String.format("Service state successfully changed to %s", newState);
            logger.info("State change successful: {}", newState);
            
            StateResponse response = StateResponse.of(
                newState.name(),
                message,
                stateManager.getSlowModeDelayMs()
            );
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            logger.error("Invalid state requested: {}", request.getState());
            StateResponse errorResponse = StateResponse.of(
                stateManager.getCurrentState().name(),
                "Invalid state. Must be 'FAST' or 'SLOW'",
                stateManager.getSlowModeDelayMs()
            );
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Quick endpoint to set state to FAST
     */
    @PostMapping("/state/fast")
    public ResponseEntity<StateResponse> setStateFast() {
        logger.info("Quick state change to FAST requested");
        stateManager.setState(ServiceState.FAST);
        
        StateResponse response = StateResponse.of(
            ServiceState.FAST.name(),
            "Service state set to FAST",
            stateManager.getSlowModeDelayMs()
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Quick endpoint to set state to SLOW
     */
    @PostMapping("/state/slow")
    public ResponseEntity<StateResponse> setStateSlow() {
        logger.info("Quick state change to SLOW requested");
        stateManager.setState(ServiceState.SLOW);
        
        StateResponse response = StateResponse.of(
            ServiceState.SLOW.name(),
            "Service state set to SLOW - Requests will now delay for " + stateManager.getSlowModeDelayMs() + "ms",
            stateManager.getSlowModeDelayMs()
        );
        
        return ResponseEntity.ok(response);
    }
}

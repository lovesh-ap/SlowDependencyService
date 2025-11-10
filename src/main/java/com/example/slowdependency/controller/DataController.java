package com.example.slowdependency.controller;

import com.example.slowdependency.model.DataResponse;
import com.example.slowdependency.service.ServiceStateManager;
import com.example.slowdependency.service.ServiceStateManager.ServiceState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Controller for the main data endpoint that simulates a downstream service.
 * Behavior changes based on the service state (FAST or SLOW).
 */
@RestController
@RequestMapping("/api")
public class DataController {

    private static final Logger logger = LoggerFactory.getLogger(DataController.class);
    private final AtomicLong requestCounter = new AtomicLong(0);

    @Autowired
    private ServiceStateManager stateManager;

    /**
     * Main data endpoint - simulates a downstream service call.
     * 
     * FAST mode: Returns immediately with success response
     * SLOW mode: Sleeps for configured duration (default 30s) before responding,
     *           causing the client to timeout
     */
    @GetMapping("/data")
    public ResponseEntity<DataResponse> getData() {
        long requestId = requestCounter.incrementAndGet();
        ServiceState currentState = stateManager.getCurrentState();
        String threadName = Thread.currentThread().getName();
        
        logger.info("==> [Request #{}] Received on thread: {} | Current State: {}", 
                   requestId, threadName, currentState);

        try {
            // Execute delay if in SLOW mode
            stateManager.executeStateBasedDelay();
            
            // Prepare response
            DataResponse response = DataResponse.success(currentState.name());
            
            logger.info("<== [Request #{}] Responding on thread: {} | State: {} | Status: OK", 
                       requestId, threadName, currentState);
            
            return ResponseEntity.ok(response);
            
        } catch (InterruptedException e) {
            logger.error("[Request #{}] Thread interrupted during delay: {}", requestId, e.getMessage());
            Thread.currentThread().interrupt();
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * Get current request count (useful for monitoring)
     */
    @GetMapping("/stats")
    public ResponseEntity<String> getStats() {
        return ResponseEntity.ok(String.format(
            "Total requests processed: %d | Current state: %s", 
            requestCounter.get(), 
            stateManager.getCurrentState()
        ));
    }
}

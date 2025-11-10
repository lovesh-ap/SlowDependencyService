package com.example.slowdependency.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Thread-safe service state manager.
 * Manages the service behavior state (FAST or SLOW) and provides
 * configurable delay functionality.
 */
@Service
public class ServiceStateManager {

    private static final Logger logger = LoggerFactory.getLogger(ServiceStateManager.class);

    public enum ServiceState {
        FAST,
        SLOW
    }

    private final AtomicReference<ServiceState> currentState;

    @Value("${app.slow-mode-delay:30000}")
    private long slowModeDelayMs;

    @Value("${app.default-state:FAST}")
    private String defaultState;

    public ServiceStateManager() {
        this.currentState = new AtomicReference<>(ServiceState.FAST);
    }

    @PostConstruct
    public void init() {
        try {
            ServiceState initialState = ServiceState.valueOf(defaultState.toUpperCase());
            currentState.set(initialState);
            logger.info("ServiceStateManager initialized with state: {} and slow mode delay: {}ms", 
                       initialState, slowModeDelayMs);
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid default state '{}', using FAST", defaultState);
            currentState.set(ServiceState.FAST);
        }
    }

    /**
     * Get the current service state
     */
    public ServiceState getCurrentState() {
        return currentState.get();
    }

    /**
     * Set a new service state
     */
    public ServiceState setState(ServiceState newState) {
        ServiceState oldState = currentState.getAndSet(newState);
        logger.info("Service state changed: {} -> {}", oldState, newState);
        return newState;
    }

    /**
     * Get the configured slow mode delay in milliseconds
     */
    public long getSlowModeDelayMs() {
        return slowModeDelayMs;
    }

    /**
     * Execute a delay based on current state
     * If in SLOW mode, sleeps for the configured duration
     */
    public void executeStateBasedDelay() throws InterruptedException {
        ServiceState state = getCurrentState();
        
        if (state == ServiceState.SLOW) {
            logger.warn("SLOW mode active - Thread {} will sleep for {}ms", 
                       Thread.currentThread().getName(), slowModeDelayMs);
            Thread.sleep(slowModeDelayMs);
            logger.warn("SLOW mode - Thread {} woke up after {}ms", 
                       Thread.currentThread().getName(), slowModeDelayMs);
        } else {
            logger.debug("FAST mode active - No delay");
        }
    }
}

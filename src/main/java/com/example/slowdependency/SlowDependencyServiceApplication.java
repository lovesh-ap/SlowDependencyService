package com.example.slowdependency;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

@SpringBootApplication
public class SlowDependencyServiceApplication {

    private static final Logger logger = LoggerFactory.getLogger(SlowDependencyServiceApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(SlowDependencyServiceApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        String separator = "================================================================================";
        logger.info(separator);
        logger.info("SlowDependencyService - Application Started Successfully");
        logger.info(separator);
        logger.info("Available Endpoints:");
        logger.info("  - GET  /api/data           : Data endpoint (simulates downstream service)");
        logger.info("  - GET  /_config/state      : Query current service state");
        logger.info("  - POST /_config/state      : Change service state (FAST/SLOW)");
        logger.info("  - GET  /actuator/health    : Health check endpoint");
        logger.info(separator);
        logger.info("Default State: FAST");
        logger.info("To toggle to SLOW mode, POST to /_config/state with {\"state\": \"SLOW\"}");
        logger.info(separator);
    }
}

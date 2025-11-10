package com.example.slowdependency.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for state configuration endpoints
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StateResponse {
    private String currentState;
    private String message;
    private LocalDateTime timestamp;
    private Long slowModeDelayMs;

    public static StateResponse of(String state, String message, Long delayMs) {
        return new StateResponse(state, message, LocalDateTime.now(), delayMs);
    }
}

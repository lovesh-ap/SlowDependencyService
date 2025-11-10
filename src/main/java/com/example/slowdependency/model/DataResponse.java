package com.example.slowdependency.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for the data endpoint
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataResponse {
    private String status;
    private String message;
    private LocalDateTime timestamp;
    private String serviceState;

    public static DataResponse success(String serviceState) {
        return new DataResponse(
            "OK",
            "Data retrieved successfully",
            LocalDateTime.now(),
            serviceState
        );
    }
}

package com.example.slowdependency.model;

import com.example.slowdependency.service.ServiceStateManager.ServiceState;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for changing service state
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StateChangeRequest {
    private String state;

    /**
     * Convert string to ServiceState enum
     */
    public ServiceState toServiceState() {
        return ServiceState.valueOf(state.toUpperCase());
    }
}

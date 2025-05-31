package com.technonext.driver_priority_engine.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Driver {
    private String driverId;
    private String driverName;
    private Location location;
    private BigDecimal rating;
    private BigDecimal acceptanceRate;
    private BigDecimal completionRate;
    private String status; // AVAILABLE, BUSY, OFFLINE
    private String vehicleType;
    private BigDecimal distanceKm;
    private Integer etaMinutes;

}
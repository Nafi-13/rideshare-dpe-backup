package com.technonext.driver_priority_engine.model.dto;

import com.technonext.driver_priority_engine.model.enums.ServiceOption;
import com.technonext.driver_priority_engine.model.enums.ServiceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PriorityEngineRequestDTO {
    private String participantId;
    private Location location;
    private String timestamp;
    private String event;
    private String eventType;
    private String source;
    private ServiceType serviceType;      // Now using enum
    private ServiceOption serviceOption;  // Now using enum
    private BigDecimal fare;
    private BigDecimal subTotalFare;
    private String driverToPickupEta;
    private String pickupToDropEta;

    @Data
    public static class Location {
        private double latitude;
        private double longitude;
        private String speed;
        private int direction;
        private double altitude;
        private String h3Index;
    }
}
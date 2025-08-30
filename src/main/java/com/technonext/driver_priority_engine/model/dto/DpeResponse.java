package com.technonext.driver_priority_engine.model.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DpeResponse {
    private String userId;
    private String clientTripRequestId;
    private String tripSearchId;
    private PickupDTO pickup;
    private List<PreferenceDTO> preferences;
    private List<DriverDTO> allowedDrivers;
    private List<DriverDTO> rejectedDrivers;
}

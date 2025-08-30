package com.technonext.driver_priority_engine.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DpeRequest {

    private String userId;

    private String clientTripRequestId;

    private String tripSearchId;

    private PickupDTO pickup;

    private List<PreferenceDTO> preferences;

    private List<DriverDTO> drivers;

}


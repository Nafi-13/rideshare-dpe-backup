package com.technonext.driver_priority_engine.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DpeRequest {

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("client_trip_request_id")
    private String clientTripRequestId;

    @JsonProperty("trip_search_id")
    private String tripSearchId;

    private PickupDTO pickup;

    private List<PreferenceDTO> preferences;

    private List<DriverDTO> drivers;

}


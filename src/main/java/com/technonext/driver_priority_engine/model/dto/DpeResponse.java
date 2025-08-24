package com.technonext.driver_priority_engine.model.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DpeResponse {
    private String user_id;
    private String client_trip_request_id;
    private String trip_search_id;
    private PickupDTO pickup;
    private List<PreferenceDTO> preferences;
    private List<DriverDTO> allowed_drivers;
    private List<DriverDTO> rejected_drivers;
}

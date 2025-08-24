package com.technonext.driver_priority_engine.model.dto;

import lombok.*;

import java.sql.Driver;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DpeRequest {

    private String user_id;
    private String client_trip_request_id;
    private String trip_search_id;
    private PickupDTO pickup;
    private List<PreferenceDTO> preferences;
    private List<DriverDTO> drivers;

}


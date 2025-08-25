package com.technonext.driver_priority_engine.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class DriverDTO {

    @JsonProperty("driver_id")
    private String driverId;

    @JsonProperty("driver_rating")
    private double driverRating;

    @JsonProperty("assigned_vehicle")
    private VehicleDTO assignedVehicle;

    @JsonProperty("preferred_destinations")
    private List<String> preferredDestinations;

    @JsonProperty("driver_distance_to_pick_up")
    private double driverDistanceToPickUp;

    @JsonProperty("driver_time_to_pick_up")
    private double driverTimeToPickUp;

    @JsonProperty("order")
    private int order;

    @JsonProperty("score")
    private double score;

    @JsonProperty("reason")
    private String reason;
}
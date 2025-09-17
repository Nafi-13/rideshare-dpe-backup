package com.technonext.driver_priority_engine.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class DriverDTO {

    private String driverId;

    private double driverRating;

    private VehicleDTO assignedVehicle;

    private Object preferredDestinations;

    private double driverDistanceToPickUp;

    private double driverTimeToPickUp;

    private int order;

    private double score;

    private String reason;
}
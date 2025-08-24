package com.technonext.driver_priority_engine.model.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class DriverDTO {
    private String driver_id;
    private double driver_rating;
    private VehicleDTO assigned_vehicle;
    private List<String> preferred_destinations;
    private double driver_distance_to_pick_up;
    private double driver_time_to_pick_up;
    private Integer order;
    private double score;
    private Object reason;
}
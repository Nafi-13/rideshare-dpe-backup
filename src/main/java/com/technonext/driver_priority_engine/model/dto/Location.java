package com.technonext.driver_priority_engine.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Location {
    private double latitude;
    private double longitude;
    private String speed;
    private int direction;
    private double altitude;
    private String h3Index;
}
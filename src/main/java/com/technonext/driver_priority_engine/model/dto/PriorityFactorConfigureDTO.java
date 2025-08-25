package com.technonext.driver_priority_engine.model.dto;

import lombok.Data;

@Data
public class PriorityFactorConfigureDTO {
    private Long id;
    private String name;
    private double weight;
    private Boolean isActive;
}

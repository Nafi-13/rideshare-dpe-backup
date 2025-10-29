package com.technonext.driver_priority_engine.model.dto;

import com.technonext.driver_priority_engine.model.enums.ServiceOption;
import com.technonext.driver_priority_engine.model.enums.ServiceType;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class VehicleDTO {
    private ServiceType service_type;
    private ServiceOption service_option;
    private String name;
    private String model;
    private String brand;
    private int year;
    private String color;
    private String number_plate;
}

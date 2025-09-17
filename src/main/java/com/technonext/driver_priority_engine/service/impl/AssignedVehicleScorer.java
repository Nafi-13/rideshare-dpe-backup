package com.technonext.driver_priority_engine.service.impl;

import com.technonext.driver_priority_engine.model.dto.DpeRequest;
import com.technonext.driver_priority_engine.model.dto.DriverDTO;
import com.technonext.driver_priority_engine.service.PriorityScorer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class AssignedVehicleScorer implements PriorityScorer {

    @Value("${app-config.minimum-year}")
    private int minimumYear;
    @Override
    public String name() {
        return "ASSIGNED_VEHICLE";
    }

    @Override
    public void prepare(DpeRequest request, Iterable<DriverDTO> drivers) {

    }

    @Override
    public double score(DpeRequest request, DriverDTO driver) {
        int vehicleYear = driver.getAssignedVehicle().getYear();
        int currentYear = LocalDate.now().getYear();

        int maxPossibleYearDifference = currentYear - minimumYear;

        double score = (currentYear - vehicleYear) / (maxPossibleYearDifference + 1);

        return 1.0-score;
    }
}

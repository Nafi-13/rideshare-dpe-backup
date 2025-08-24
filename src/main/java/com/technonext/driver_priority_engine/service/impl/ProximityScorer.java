package com.technonext.driver_priority_engine.service.impl;

import com.technonext.driver_priority_engine.model.dto.DpeRequest;
import com.technonext.driver_priority_engine.model.dto.DriverDTO;
import com.technonext.driver_priority_engine.service.PriorityScorer;
import org.springframework.stereotype.Component;

@Component
public class ProximityScorer implements PriorityScorer {

    @Override
    public String name() {
        return "PROXIMITY";
    }

    @Override
    public void prepare(DpeRequest request, Iterable<DriverDTO> drivers) {

    }

    @Override
    public double score(DpeRequest request, DriverDTO driver) {
        double distance = driver.getDriver_distance_to_pick_up();
        return 1.0 / (1.0 + distance);
    }

}

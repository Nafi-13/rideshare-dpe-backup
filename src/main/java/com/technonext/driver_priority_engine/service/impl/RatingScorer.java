package com.technonext.driver_priority_engine.service.impl;

import com.technonext.driver_priority_engine.model.dto.DpeRequest;
import com.technonext.driver_priority_engine.model.dto.DriverDTO;
import com.technonext.driver_priority_engine.service.PriorityScorer;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class RatingScorer implements PriorityScorer {

    private final double MAX_RATING = 5.0;

    @Override
    public String name() {
        return "RATING";
    }

    @Override
    public void prepare(DpeRequest request, Iterable<DriverDTO> drivers) {

    }

    @Override
    public double score(DpeRequest request, DriverDTO driver) {
        return Objects.nonNull(driver.getDriver_rating()) ? driver.getDriver_rating() / MAX_RATING : 0.0;
    }
}

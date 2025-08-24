package com.technonext.driver_priority_engine.service;

import com.technonext.driver_priority_engine.model.dto.DpeRequest;
import com.technonext.driver_priority_engine.model.dto.DriverDTO;

public interface PriorityScorer {
    String name();
    void prepare(DpeRequest request, Iterable<DriverDTO> drivers);
    double score(DpeRequest request, DriverDTO driver);
}

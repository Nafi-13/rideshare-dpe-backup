package com.technonext.driver_priority_engine.service;

import com.technonext.driver_priority_engine.model.dto.DpeRequest;
import com.technonext.driver_priority_engine.model.dto.DpeResponse;
import com.technonext.driver_priority_engine.model.dto.PriorityEngineRequestDTO;

import java.util.List;

public interface DriverPriorityService {
    DpeResponse rankDrivers(DpeRequest dpeRequest);
}
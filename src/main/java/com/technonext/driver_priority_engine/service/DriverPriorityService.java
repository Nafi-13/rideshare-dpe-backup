package com.technonext.driver_priority_engine.service;

import com.technonext.driver_priority_engine.model.dto.PriorityEngineRequestDTO;

import java.util.List;

public interface DriverPriorityService {
    List<PriorityEngineRequestDTO> rankDrivers(List<PriorityEngineRequestDTO> drivers);
}
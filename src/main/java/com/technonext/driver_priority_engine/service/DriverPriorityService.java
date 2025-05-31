package com.technonext.driver_priority_engine.service;

import com.technonext.driver_priority_engine.model.dto.Driver;

import java.util.List;

public interface DriverPriorityService {

    /**
     * Ranks the available drivers based on priority algorithm
     *
     * @param drivers List of available drivers
     * @return List of drivers in ranked order
     */
    List<Driver> rankDrivers(List<Driver> drivers);

}
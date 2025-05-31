package com.technonext.driver_priority_engine.service.impl;

import com.technonext.driver_priority_engine.common.constant.Constants;
import com.technonext.driver_priority_engine.model.dto.Driver;
import com.technonext.driver_priority_engine.service.DriverPriorityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class DriverPriorityServiceImpl implements DriverPriorityService {

    @Override
    public List<Driver> rankDrivers(List<Driver> drivers) {
        log.info(Constants.LOG_RANKING_START, drivers.size());
        
        if (drivers.isEmpty()) {
            log.warn(Constants.NO_DRIVERS_MESSAGE);
            throw new IllegalArgumentException(Constants.NO_DRIVERS_MESSAGE);
        }
        
        if (drivers.size() > Constants.MAX_DRIVERS_TO_RANK) {
            throw new IllegalArgumentException("Too many drivers provided. Maximum allowed: " + Constants.MAX_DRIVERS_TO_RANK);
        }
        
        // Create a copy to avoid modifying the original list
        List<Driver> rankedDrivers = new ArrayList<>(drivers);
        
        // For now, just shuffle randomly (dummy implementation)
        Collections.shuffle(rankedDrivers);
        
        log.info(Constants.LOG_RANKING_SUCCESS, rankedDrivers.size());
        
        return rankedDrivers;
    }
}

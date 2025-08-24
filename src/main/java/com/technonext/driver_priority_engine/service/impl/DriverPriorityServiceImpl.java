package com.technonext.driver_priority_engine.service.impl;

import com.technonext.driver_priority_engine.common.constant.Constants;
import com.technonext.driver_priority_engine.model.dto.DpeRequest;
import com.technonext.driver_priority_engine.model.dto.DpeResponse;
import com.technonext.driver_priority_engine.model.dto.PriorityEngineRequestDTO;
import com.technonext.driver_priority_engine.service.DriverPriorityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class DriverPriorityServiceImpl implements DriverPriorityService {

//    @Override
//    public List<PriorityEngineRequestDTO> rankDrivers(List<PriorityEngineRequestDTO> drivers) {
//        log.info(Constants.LOG_RANKING_START, drivers.size());
//
//        if (drivers.isEmpty()) {
//            log.warn(Constants.NO_DRIVERS_MESSAGE);
//            return new ArrayList<>();
//        }
//
//        List<PriorityEngineRequestDTO> rankedDrivers = new ArrayList<>(drivers);
//
//        // TODO: Implement actual ranking algorithm based on:
//        // - serviceType and serviceOption matching
//        // - location proximity
//        // - fare consideration
//        // - ETA calculations
//        // For now, just shuffle randomly
//        Collections.shuffle(rankedDrivers);
//
//        log.info(Constants.LOG_RANKING_SUCCESS, rankedDrivers.size());
//        return rankedDrivers;
//    }

    @Override
    public DpeResponse rankDrivers(DpeRequest dpeRequest) {
        return DpeResponse.builder()
                .user_id(dpeRequest.getUser_id())
                .client_trip_request_id(dpeRequest.getClient_trip_request_id())
                .trip_search_id(dpeRequest.getTrip_search_id())
                .pickup(dpeRequest.getPickup())
                .preferences(dpeRequest.getPreferences())
                .allowed_drivers(new ArrayList<>())
                .rejected_drivers(new ArrayList<>())
                .build();
    }
}


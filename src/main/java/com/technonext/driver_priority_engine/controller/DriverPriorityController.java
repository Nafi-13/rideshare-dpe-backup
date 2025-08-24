package com.technonext.driver_priority_engine.controller;

import com.technonext.driver_priority_engine.common.constant.AppRoutes;
import com.technonext.driver_priority_engine.common.constant.Constants;
import com.technonext.driver_priority_engine.model.common.ApiResponse;
import com.technonext.driver_priority_engine.model.dto.DpeRequest;
import com.technonext.driver_priority_engine.model.dto.DpeResponse;
import com.technonext.driver_priority_engine.model.dto.PriorityEngineRequestDTO;
import com.technonext.driver_priority_engine.service.DriverPriorityService;
import com.technonext.driver_priority_engine.util.ApiResponseUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping(AppRoutes.DriverPriorityController.ROOT_URL)
@RequiredArgsConstructor
@Slf4j
public class DriverPriorityController {

    private final DriverPriorityService driverPriorityService;

//    @PostMapping(AppRoutes.DriverPriorityController.RANK_DRIVERS)
//    public ResponseEntity<ApiResponse<List<PriorityEngineRequestDTO>>> rankDrivers(
//            @Valid @RequestBody List<PriorityEngineRequestDTO> drivers) {
//
//        log.info(Constants.LOG_REQUEST_RECEIVED, drivers.size());
//
//        List<PriorityEngineRequestDTO> rankedDrivers = driverPriorityService.rankDrivers(drivers);
//
//        log.info(Constants.LOG_RANKING_SUCCESS, rankedDrivers.size());
//
//        ApiResponse<List<PriorityEngineRequestDTO>> response = ApiResponseUtil.success(
//                Constants.SUCCESS_MESSAGE,
//                rankedDrivers
//        );
//
//        return ResponseEntity.ok(response);
//    }

    @PostMapping(AppRoutes.DriverPriorityController.RANK_DRIVERS)
    public ResponseEntity<ApiResponse<DpeResponse>> rankDrivers(
            @Valid @RequestBody DpeRequest dpeRequest) {

        log.info(Constants.LOG_REQUEST_RECEIVED, dpeRequest);

        DpeResponse rankedDrivers = driverPriorityService.rankDrivers(dpeRequest);

        log.info(Constants.LOG_RANKING_SUCCESS, rankedDrivers.getAllowed_drivers().size());

        ApiResponse<DpeResponse> response = ApiResponseUtil.success(
                Constants.SUCCESS_MESSAGE,
                rankedDrivers
        );

        return ResponseEntity.ok(response);
    }
}
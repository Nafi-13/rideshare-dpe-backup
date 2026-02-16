package com.technonext.driver_priority_engine.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping(AppRoutes.DriverPriorityController.ROOT_URL)
@RequiredArgsConstructor
@Slf4j
public class DriverPriorityController {

    private final DriverPriorityService driverPriorityService;
    private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @PostMapping(AppRoutes.DriverPriorityController.RANK_DRIVERS)
    public ResponseEntity<ApiResponse<DpeResponse>> rankDrivers(
            @Valid @RequestBody DpeRequest dpeRequest) throws JsonProcessingException {

        log.info("Incoming Request to rankDrivers: {}", objectMapper.writeValueAsString(dpeRequest));

        DpeResponse rankedDrivers = driverPriorityService.rankDrivers(dpeRequest);

        log.info("Successfully ranked drivers: {}", objectMapper.writeValueAsString(rankedDrivers));

        ApiResponse<DpeResponse> response = ApiResponseUtil.success(
                Constants.SUCCESS_MESSAGE,
                rankedDrivers
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping(AppRoutes.DriverPriorityController.HEALTH_CHECK)
    public ResponseEntity<String> test(
            @Valid @RequestBody DpeRequest dpeRequest) throws JsonProcessingException {

        try {

            CompletableFuture<SendResult<String, Object>> future =
                    kafkaTemplate.send("test-topic", dpeRequest.getClientTripRequestId(), dpeRequest);

            future.whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error("Failed to publish");
                } else {
                    log.debug("Successfully published");
                }
            });

        } catch (Exception e) {
            log.error("Error publishing", e);
            throw new RuntimeException("Failed to publish bid action", e);
        }

        return ResponseEntity.ok("Testing Done");
    }
}
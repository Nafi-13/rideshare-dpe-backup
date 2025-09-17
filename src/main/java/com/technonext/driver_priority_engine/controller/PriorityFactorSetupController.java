package com.technonext.driver_priority_engine.controller;

import com.technonext.driver_priority_engine.common.constant.AppRoutes;
import com.technonext.driver_priority_engine.common.constant.Constants;
import com.technonext.driver_priority_engine.model.common.ApiResponse;
import com.technonext.driver_priority_engine.model.dto.PriorityFactorConfigureDTO;
import com.technonext.driver_priority_engine.model.entity.PriorityFactor;
import com.technonext.driver_priority_engine.service.PriorityFactorConfigurationService;
import com.technonext.driver_priority_engine.util.ApiResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(AppRoutes.DriverPriorityAdminController.ROOT_URL)
@RequiredArgsConstructor
@Slf4j
public class PriorityFactorSetupController {

    private final PriorityFactorConfigurationService priorityFactorConfigurationService;

    @Operation(summary = "Get All Priority Factors", description = "Retrieve all Priority Factors")
    @GetMapping(AppRoutes.DriverPriorityAdminController.GET_PRIORITY_FACTORS)
    public ResponseEntity<ApiResponse<List<PriorityFactor>>> getPriorityFactors() {
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        Constants.FETCH_FACTORS,
                        priorityFactorConfigurationService.getAllPriorityFactors()
                )
        );
    }

    @Operation(summary = "Get a Single Priority Factor", description = "Retrieve a Priority Factor by its ID")
    @GetMapping(AppRoutes.DriverPriorityAdminController.GET_PRIORITY_FACTOR_BY_ID)
    public ResponseEntity<ApiResponse<PriorityFactor>> getPriorityFactor(@PathVariable String pId) {
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        Constants.FETCH_FACTORS,
                        priorityFactorConfigurationService.getPriorityFactor(pId)
                )
        );
    }

    @Operation(summary = "Create or Update a Priority Factor", description = "Create a new Priority Factor or update an existing one")
    @PostMapping(AppRoutes.DriverPriorityAdminController.CREATE_OR_UPDATE_PRIORITY_FACTOR)
    public ResponseEntity<ApiResponse<PriorityFactor>> createOrUpdatePriorityFactor(@RequestBody PriorityFactorConfigureDTO priorityFactorDTO) {
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        Constants.FETCH_FACTORS,
                        priorityFactorConfigurationService.createOrUpdatePriorityFactor(priorityFactorDTO)
                )
        );
    }

    @Operation(summary = "Delete a Priority Factor", description = "Delete a Priority Factor by its ID")
    @DeleteMapping(AppRoutes.DriverPriorityAdminController.DELETE_PRIORITY_FACTOR)
    public ResponseEntity<ApiResponse<Void>> deletePriorityFactor(@PathVariable String pId) {
        priorityFactorConfigurationService.deletePriorityFactor(pId);
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        "Priority Factor deleted successfully",
                        null
                )
        );
    }
}





package com.technonext.driver_priority_engine.service;

import com.technonext.driver_priority_engine.model.dto.PriorityFactorConfigureDTO;
import com.technonext.driver_priority_engine.model.entity.PriorityFactor;

import java.util.List;

public interface PriorityFactorConfigurationService {
    PriorityFactor createOrUpdatePriorityFactor(PriorityFactorConfigureDTO priorityFactorDTO);
    PriorityFactor getPriorityFactor(String id);
    List<PriorityFactor> getAllPriorityFactors();
    void deletePriorityFactor(String pId);
}

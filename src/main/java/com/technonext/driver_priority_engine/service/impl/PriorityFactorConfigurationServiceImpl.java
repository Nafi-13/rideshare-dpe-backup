package com.technonext.driver_priority_engine.service.impl;

import com.technonext.driver_priority_engine.model.dto.PriorityFactorConfigureDTO;
import com.technonext.driver_priority_engine.model.entity.PriorityFactor;
import com.technonext.driver_priority_engine.repository.PriorityFactorsRepository;
import com.technonext.driver_priority_engine.service.PriorityFactorConfigurationService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
@RequiredArgsConstructor
public class PriorityFactorConfigurationServiceImpl implements PriorityFactorConfigurationService {

    private final PriorityFactorsRepository priorityFactorRepository;
    private final DriverPriorityServiceImpl driverPriorityService;

    @Override
    public PriorityFactor createOrUpdatePriorityFactor(PriorityFactorConfigureDTO priorityFactorDTO) {

        PriorityFactor priorityFactor = new PriorityFactor();

        if(Objects.nonNull(priorityFactorDTO.getPid())) {
            priorityFactor = priorityFactorRepository.findByPid(priorityFactorDTO.getPid())
                    .orElseThrow(() -> new EntityNotFoundException("Priority Factor not found for pId: " + priorityFactorDTO.getPid()));
        }

        priorityFactor.setName(priorityFactorDTO.getName());
        priorityFactor.setWeight(BigDecimal.valueOf(priorityFactorDTO.getWeight()));
        priorityFactor.setIsActive(priorityFactorDTO.getIsActive());
        priorityFactorRepository.save(priorityFactor);

        driverPriorityService.evictAndUpdateWeightsCache();
        return priorityFactor;
    }

    @Override
    public PriorityFactor getPriorityFactor(String pId) {
        return priorityFactorRepository.findByPid(pId)
                .orElseThrow(() -> new EntityNotFoundException("Priority Factor not found for ID: " + pId));
    }

    @Override
    public List<PriorityFactor> getAllPriorityFactors() {
        return priorityFactorRepository.findAll();
    }

    @Override
    public void deletePriorityFactor(String pId) {
        PriorityFactor priorityFactor = priorityFactorRepository.findByPid(pId)
                .orElseThrow(() -> new EntityNotFoundException("Priority Factor not found for ID: " + pId));
        priorityFactor.setIsActive(false);
        priorityFactorRepository.save(priorityFactor);

        driverPriorityService.evictAndUpdateWeightsCache();
    }
}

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

        if(Objects.nonNull(priorityFactorDTO.getId())) {
            priorityFactor = priorityFactorRepository.findById(priorityFactorDTO.getId())
                    .orElseThrow(() -> new EntityNotFoundException("Priority Factor not found for ID: " + priorityFactorDTO.getId()));
        }

        priorityFactor.setName(priorityFactorDTO.getName());
        priorityFactor.setWeight(BigDecimal.valueOf(priorityFactorDTO.getWeight()));
        priorityFactor.setIsActive(priorityFactorDTO.getIsActive());
        priorityFactorRepository.save(priorityFactor);

        driverPriorityService.evictAndUpdateWeightsCache();
        return priorityFactor;
    }

    @Override
    public PriorityFactor getPriorityFactor(Long id) {
        return priorityFactorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Priority Factor not found for ID: " + id));
    }

    @Override
    public List<PriorityFactor> getAllPriorityFactors() {
        return priorityFactorRepository.findAll();
    }

    @Override
    public void deletePriorityFactor(Long id) {
        PriorityFactor priorityFactor = priorityFactorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Priority Factor not found for ID: " + id));
        priorityFactor.setIsActive(false);
        priorityFactorRepository.save(priorityFactor);

        driverPriorityService.evictAndUpdateWeightsCache();
    }
}

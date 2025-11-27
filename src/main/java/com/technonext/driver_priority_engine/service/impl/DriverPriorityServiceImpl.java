package com.technonext.driver_priority_engine.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.driver_priority_engine.common.constant.Constants;
import com.technonext.driver_priority_engine.common.exception.BadRequestAlertException;
import com.technonext.driver_priority_engine.config.redisConfig.service.RedisService;
import com.technonext.driver_priority_engine.model.dto.*;
import com.technonext.driver_priority_engine.model.entity.PriorityFactor;
import com.technonext.driver_priority_engine.repository.PriorityFactorsRepository;
import com.technonext.driver_priority_engine.service.DriverPriorityService;
import com.technonext.driver_priority_engine.service.PriorityScorer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;
import java.util.stream.IntStream;

@Service
@Slf4j
@RequiredArgsConstructor
public class DriverPriorityServiceImpl implements DriverPriorityService {

    @Value("${app-config.min-score-threshold}")
    private double minScoreThreshold;
    private final PriorityFactorsRepository priorityFactorsRepository;
    private final ObjectMapper objectMapper;
    private final List<PriorityScorer> scorers;
    private static final String PRIORITY_WEIGHTS_CACHE_KEY = "priorityWeights:all";
    private final RedisService redisService;

    @Override
    public DpeResponse rankDrivers(DpeRequest dpeRequest) {

        validateRequest(dpeRequest);

        List<DriverDTO> drivers = dpeRequest.getDrivers();

        List<DriverDTO> allowedDrivers = new ArrayList<>();
        List<DriverDTO> rejectedDrivers = new ArrayList<>();

        if (dpeRequest.getPreferences() != null && !dpeRequest.getPreferences().isEmpty())
        {
            drivers = applyPreferences(dpeRequest, drivers, rejectedDrivers);
        }

        Map<String, Double> weights = loadWeightsFromDB();

        for (DriverDTO driver : drivers) {
            double score = calculateDriverScore(dpeRequest, driver, weights);
            driver.setScore(score);
            if (score >= minScoreThreshold) {
                allowedDrivers.add(driver);
            } else {
                driver.setReason(Constants.SCORE_BELOW_THRESHOLD);
                rejectedDrivers.add(driver);
            }

        }

        sortAndRankAllowedDrivers(allowedDrivers);

        return DpeResponse.builder()
                .userId(dpeRequest.getUserId())
                .clientTripRequestId(dpeRequest.getClientTripRequestId())
                .tripSearchId(dpeRequest.getTripSearchId())
                .pickup(dpeRequest.getPickup())
                .preferences(dpeRequest.getPreferences())
                .allowedDrivers(allowedDrivers)
                .rejectedDrivers(rejectedDrivers)
                .build();
    }

    private void sortAndRankAllowedDrivers(List<DriverDTO> allowedDrivers) {
        allowedDrivers.sort(Comparator.comparingDouble(DriverDTO::getScore).reversed());
        IntStream.range(0, allowedDrivers.size())
                .forEach(i -> allowedDrivers.get(i).setOrder(i + 1));
    }

    private Map<String, Double> loadWeightsFromDB() {
        Map weights = redisService.get(PRIORITY_WEIGHTS_CACHE_KEY, Map.class);
        if (Objects.isNull(weights) || weights.isEmpty()) {
            List<PriorityFactor> factors = priorityFactorsRepository.findAllByIsActiveTrue();
            weights = new HashMap<>();
            for (PriorityFactor factor : factors) {
                weights.put(factor.getName().toUpperCase(), factor.getWeight().doubleValue());
            }
            redisService.set(PRIORITY_WEIGHTS_CACHE_KEY, weights);
        }
        return weights;
    }

    private double calculateDriverScore(DpeRequest request, DriverDTO driver, Map<String, Double> weights) {
        double totalScore = 0.0;

        for (PriorityScorer scorer : scorers) {
            if (weights.containsKey(scorer.name())) {
                double metricWeight = weights.get(scorer.name());
                double score = scorer.score(request, driver);
                totalScore += score * metricWeight;
            }
        }

        totalScore = Math.clamp(totalScore, 0.0, 1.0);

        return Math.floor(totalScore * 100) / 100.0;
    }

    private List<DriverDTO> applyPreferences(DpeRequest request, List<DriverDTO> drivers, List<DriverDTO> rejectedDrivers) {

        for (DriverDTO driver : new ArrayList<>(drivers)) {
            for (PreferenceDTO preference : request.getPreferences()) {
                boolean rejectDriver = false;

                switch (preference.getKey()) {
                    case "rating_greater_than":
                        double minRating = Double.parseDouble(preference.getValue().toString());
                        if (driver.getDriverRating() < minRating) {
                            rejectDriver = true;
                            driver.setReason(Constants.RATING_PREFERENCE_NOT_MATCHED);
                        }
                        break;
                    case "excluded_vehicle_type":
                        if (preference.getValue() instanceof List) {
                            List<VehicleDTO> excludedVehicles = ((List<?>) preference.getValue()).stream()
                                    .map(item -> objectMapper.convertValue(item, VehicleDTO.class))
                                    .toList();
                            if (isExcludedByVehicleType(driver, excludedVehicles)) {
                                rejectDriver = true;
                                driver.setReason(Constants.VEHICLE_PREFERENCE_NOT_MATCHED);
                            }
                        }
                        break;
                    default:
                        break;
                }
                if (rejectDriver) {
                    rejectedDrivers.add(driver);
                    drivers.remove(driver);
                    break;
                }
            }
        }

        return drivers;
    }

    private boolean isExcludedByVehicleType(DriverDTO driver, List<VehicleDTO> excludedVehicles) {
        return excludedVehicles.stream().anyMatch(excludedVehicle ->
                driver.getAssignedVehicle().getName().equals(excludedVehicle.getName()) &&
                        driver.getAssignedVehicle().getModel().equals(excludedVehicle.getModel()));
    }

    public void evictAndUpdateWeightsCache() {

        redisService.delete(PRIORITY_WEIGHTS_CACHE_KEY);

        List<PriorityFactor> factors = priorityFactorsRepository.findAllByIsActiveTrue();
        Map<String, Double> weights = new HashMap<>();
        for (PriorityFactor factor : factors) {
            weights.put(factor.getName().toUpperCase(), factor.getWeight().doubleValue());
        }

        redisService.set(PRIORITY_WEIGHTS_CACHE_KEY, weights);
    }


    private void validateRequest(DpeRequest dpeRequest) {
        for (DriverDTO d : dpeRequest.getDrivers())
            if (d.getAssignedVehicle() == null)
                throw new BadRequestAlertException("Assigned Vehicle is null for driverId: " + d.getDriverId() + "",
                        "DriverPriorityEngine", "assignedVehicleIsNull");
    }

}


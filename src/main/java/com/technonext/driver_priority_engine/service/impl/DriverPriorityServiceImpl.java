package com.technonext.driver_priority_engine.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.driver_priority_engine.model.dto.*;
import com.technonext.driver_priority_engine.model.entity.PriorityFactor;
import com.technonext.driver_priority_engine.repository.PriorityFactorsRepository;
import com.technonext.driver_priority_engine.service.DriverPriorityService;
import com.technonext.driver_priority_engine.service.PriorityScorer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@Slf4j
@RequiredArgsConstructor
public class DriverPriorityServiceImpl implements DriverPriorityService {
    private final PriorityFactorsRepository factorRepo;
    private static final double MIN_SCORE_THRESHOLD = 0.60;
    private final ObjectMapper objectMapper;
    private final List<PriorityScorer> scorers;

    @Override
    public DpeResponse rankDrivers(DpeRequest dpeRequest) {
        List<DriverDTO> drivers = dpeRequest.getDrivers();

        List<DriverDTO> allowedDrivers = new ArrayList<>();
        List<DriverDTO> rejectedDrivers = new ArrayList<>();

        List<DriverDTO> filteredDrivers = applyPreferences(dpeRequest, drivers, rejectedDrivers);

        Map<String, Double> weights = loadWeightsFromDB();

        for (DriverDTO driver : filteredDrivers) {

            double score = calculateDriverScore(dpeRequest, driver, weights);
            driver.setScore(score);
            if (score >= MIN_SCORE_THRESHOLD) {
                allowedDrivers.add(driver);
            } else {
                rejectedDrivers.add(driver);
            }

        }

        sortAndRankAllowedDrivers(allowedDrivers);

        return DpeResponse.builder()
                .user_id(dpeRequest.getUser_id())
                .client_trip_request_id(dpeRequest.getClient_trip_request_id())
                .trip_search_id(dpeRequest.getTrip_search_id())
                .pickup(dpeRequest.getPickup())
                .preferences(dpeRequest.getPreferences())
                .allowed_drivers(allowedDrivers)
                .rejected_drivers(rejectedDrivers)
                .build();
    }

    private void sortAndRankAllowedDrivers(List<DriverDTO> allowedDrivers) {
        allowedDrivers.sort(Comparator.comparingDouble(DriverDTO::getScore).reversed());
        IntStream.range(0, allowedDrivers.size())
                .forEach(i -> allowedDrivers.get(i).setOrder(i + 1));
    }

    private Map<String, Double> loadWeightsFromDB() {
        List<PriorityFactor> factors = factorRepo.findAll();
        Map<String, Double> weights = new HashMap<>();
        for (PriorityFactor factor : factors) {
            if (factor.getIsActive()) {
                weights.put(factor.getName().toUpperCase(), factor.getWeight());
            }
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
        List<DriverDTO> filteredDrivers = new ArrayList<>(drivers);

        for (PreferenceDTO preference : request.getPreferences()) {
            switch (preference.getKey()) {
                case "rating_greater_than":
                    double minRating = Double.parseDouble(preference.getValue().toString());
                    filteredDrivers.removeIf(driver -> driver.getDriver_rating() < minRating &&
                            rejectedDrivers.add(driver))
                    ;
                    break;

                case "excluded_vehicle_type":
                    if (preference.getValue() instanceof List) {
                        List<VehicleDTO> excludedVehicles = ((List<?>) preference.getValue()).stream()
                                .map(item -> objectMapper.convertValue(item, VehicleDTO.class))
                                .collect(Collectors.toList());

                        filteredDrivers.removeIf(driver -> isExcludedByVehicleType(driver, excludedVehicles) &&
                                rejectedDrivers.add(driver));
                    }
                    break;

                default:
                    break;
            }
        }

        return filteredDrivers;
    }

    private boolean isExcludedByVehicleType(DriverDTO driver, List<VehicleDTO> excludedVehicles) {
        return excludedVehicles.stream().anyMatch(excludedVehicle ->
                driver.getAssigned_vehicle().getName().equals(excludedVehicle.getName()) &&
                        driver.getAssigned_vehicle().getModel().equals(excludedVehicle.getModel()));
    }
}


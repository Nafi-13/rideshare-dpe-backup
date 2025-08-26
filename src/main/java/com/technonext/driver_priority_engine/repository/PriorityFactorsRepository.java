package com.technonext.driver_priority_engine.repository;

import com.technonext.driver_priority_engine.model.entity.PriorityFactor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PriorityFactorsRepository extends JpaRepository<PriorityFactor, Long> {
    List<PriorityFactor> findAllByIsActiveTrue();
}

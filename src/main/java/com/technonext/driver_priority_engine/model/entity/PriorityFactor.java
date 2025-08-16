package com.technonext.driver_priority_engine.model.entity;

import com.technonext.driver_priority_engine.model.entity.base.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Entity
@Table(name = "priority_factors", schema = "dpe")
@Data
@EqualsAndHashCode(callSuper = true)
public class PriorityFactor extends AuditableEntity {

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "weight", nullable = false, precision = 5, scale = 2)
    private BigDecimal weight;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}

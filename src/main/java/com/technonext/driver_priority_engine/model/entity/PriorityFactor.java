package com.technonext.driver_priority_engine.model.entity;

import com.technonext.driver_priority_engine.model.entity.base.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.Range;

import java.math.BigDecimal;

@Entity
@Table(name = "priority_factors", schema = "dpe")
@Data
@EqualsAndHashCode(callSuper = true)
public class PriorityFactor extends AuditableEntity {

    @Column(name = "name", unique = true, nullable = false, length = 100)
    private String name;

    @Column(name = "weight", nullable = false, precision = 3, scale = 2)
    @DecimalMin(value = "0.00")
    @DecimalMax(value = "1.00")
    private BigDecimal weight;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}

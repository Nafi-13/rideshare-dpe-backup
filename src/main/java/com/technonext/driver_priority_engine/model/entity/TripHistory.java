package com.technonext.driver_priority_engine.model.entity;

import com.technonext.driver_priority_engine.model.entity.base.AuditableEntity;
import com.technonext.driver_priority_engine.model.entity.base.PublicIdEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Entity
@Table(name = "trip_history", schema = "dpe")
@Data
@EqualsAndHashCode(callSuper = true)
public class TripHistory extends PublicIdEntity {

    @Column(name = "assigned_driver_id")
    private String assignedDriverId;

    @Column(name = "pickup_lat", nullable = false, precision = 9, scale = 6)
    private BigDecimal pickupLat;

    @Column(name = "pickup_lng", nullable = false, precision = 9, scale = 6)
    private BigDecimal pickupLng;

    @Column(name = "dropoff_lat", nullable = false, precision = 9, scale = 6)
    private BigDecimal dropoffLat;

    @Column(name = "dropoff_lng", nullable = false, precision = 9, scale = 6)
    private BigDecimal dropoffLng;

    @Column(name = "fare", precision = 10, scale = 2)
    private BigDecimal fare;

}

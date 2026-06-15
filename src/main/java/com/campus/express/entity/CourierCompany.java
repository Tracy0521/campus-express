package com.campus.express.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Entity
@Table(name = "courier_companies")
public class CourierCompany {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Column(name = "base_rate")
    private BigDecimal baseRate;

    @Column(name = "weight_rate")
    private BigDecimal weightRate;

    @Column(name = "max_weight")
    private Double maxWeight;
}

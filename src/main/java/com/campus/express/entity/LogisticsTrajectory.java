package com.campus.express.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "logistics_trajectory")
public class LogisticsTrajectory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "logistics_info_id", nullable = false)
    private Long logisticsInfoId;

    @Column(length = 30)
    private String status;

    @Column(length = 100)
    private String location;

    @Column(length = 200)
    private String description;

    @Column(name = "operator_time")
    private LocalDateTime operatorTime;
}

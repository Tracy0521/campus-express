package com.campus.express.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "outbound_records")
public class OutboundRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "package_id", nullable = false)
    private Long packageId;

    @Column(name = "tracking_number", length = 50)
    private String trackingNumber;

    @Column(name = "operator_id")
    private Long operatorId;

    @Column(name = "outbound_time")
    private LocalDateTime outboundTime;

    @PrePersist
    public void prePersist() {
        if (outboundTime == null) {
            outboundTime = LocalDateTime.now();
        }
    }
}

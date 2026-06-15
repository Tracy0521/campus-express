package com.campus.express.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "logistics_info")
public class LogisticsInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tracking_number", nullable = false, unique = true, length = 50)
    private String trackingNumber;

    @Column(name = "order_number", length = 30)
    private String orderNumber;

    @Column(name = "sender_id")
    private Long senderId;

    @Column(name = "receiver_phone", length = 11)
    private String receiverPhone;

    @Column(name = "current_status", length = 30)
    private String currentStatus;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    @PrePersist
    @PreUpdate
    public void touch() {
        lastUpdated = LocalDateTime.now();
    }
}

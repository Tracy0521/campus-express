package com.campus.express.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "mailing_templates")
public class MailingTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "template_name", length = 50)
    private String templateName;

    @Column(name = "recipient_name", length = 50)
    private String recipientName;

    @Column(name = "recipient_phone", length = 11)
    private String recipientPhone;

    @Column(name = "recipient_address", length = 200)
    private String recipientAddress;

    @Column(name = "item_name", length = 100)
    private String itemName;

    @Column(name = "courier_company", length = 50)
    private String courierCompany;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
}

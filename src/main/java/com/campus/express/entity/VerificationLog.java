package com.campus.express.entity;

import com.campus.express.enums.VerificationMethod;
import com.campus.express.enums.VerificationResult;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "verification_logs")
public class VerificationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "package_id")
    private Long packageId;

    @Column(name = "tracking_number", length = 50)
    private String trackingNumber;

    @Column(name = "recipient_name", length = 50)
    private String recipientName;

    @Column(name = "recipient_phone", length = 11)
    private String recipientPhone;

    @Column(name = "verifier_id")
    private Long verifierId;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private VerificationMethod method;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private VerificationResult result;

    @Column(name = "verify_time")
    private LocalDateTime verifyTime;

    @Column(length = 200)
    private String remark;

    @PrePersist
    public void prePersist() {
        if (verifyTime == null) {
            verifyTime = LocalDateTime.now();
        }
    }
}

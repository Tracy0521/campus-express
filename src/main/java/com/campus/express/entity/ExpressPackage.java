package com.campus.express.entity;

import com.campus.express.enums.PackageStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "express_packages")
public class ExpressPackage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tracking_number", nullable = false, unique = true, length = 50)
    private String trackingNumber;

    @Column(name = "courier_company", nullable = false, length = 50)
    private String courierCompany;

    @Column(name = "recipient_name", length = 50)
    private String recipientName;

    @Column(name = "recipient_phone", nullable = false, length = 11)
    private String recipientPhone;

    @Column(name = "storage_area", length = 20)
    private String storageArea;

    @Column(name = "storage_shelf", length = 20)
    private String storageShelf;

    @Column(name = "storage_level", length = 20)
    private String storageLevel;

    /** AES 加密存储的取件码 */
    @Column(name = "pickup_code_encrypted", nullable = false, length = 100)
    private String pickupCodeEncrypted;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PackageStatus status = PackageStatus.PENDING_PICKUP;

    @Column(name = "inbound_time")
    private LocalDateTime inboundTime;

    @Column(name = "picked_up_time")
    private LocalDateTime pickedUpTime;

    @Column(name = "notification_sent")
    private Boolean notificationSent = false;

    @PrePersist
    public void prePersist() {
        if (inboundTime == null) {
            inboundTime = LocalDateTime.now();
        }
    }

    public String getStorageLocation() {
        return String.format("%s-%s-%s",
                storageArea != null ? storageArea : "",
                storageShelf != null ? storageShelf : "",
                storageLevel != null ? storageLevel : "");
    }
}

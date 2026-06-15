package com.campus.express.dto;

import com.campus.express.enums.PackageStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class InboundRecordVO {

    private Long id;
    private String trackingNumber;
    private String courierCompany;
    private String recipientName;
    private String recipientPhone;
    private String maskedPhone;
    private String pickupCode;
    private String storageLocation;
    private PackageStatus status;
    private String statusLabel;
    private LocalDateTime inboundTime;
}

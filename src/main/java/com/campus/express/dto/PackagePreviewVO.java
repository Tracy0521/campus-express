package com.campus.express.dto;

import com.campus.express.enums.PackageStatus;
import com.campus.express.enums.VerificationMethod;
import com.campus.express.enums.VerificationResult;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class PackagePreviewVO {

    private Long id;
    private String trackingNumber;
    private String courierCompany;
    private String recipientName;
    private String maskedPhone;
    private String storageLocation;
    private PackageStatus status;
    private String statusLabel;
    private LocalDateTime inboundTime;
    private boolean canVerify;
    private String message;
}

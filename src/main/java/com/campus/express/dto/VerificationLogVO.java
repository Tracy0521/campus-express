package com.campus.express.dto;

import com.campus.express.enums.VerificationMethod;
import com.campus.express.enums.VerificationResult;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class VerificationLogVO {

    private Long id;
    private String trackingNumber;
    private String recipientName;
    private String maskedPhone;
    private VerificationMethod method;
    private String methodLabel;
    private LocalDateTime verifyTime;
    private VerificationResult result;
    private String resultLabel;
}

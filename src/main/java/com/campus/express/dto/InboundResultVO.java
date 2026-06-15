package com.campus.express.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InboundResultVO {

    private String trackingNumber;
    private String pickupCode;
    private String message;
}

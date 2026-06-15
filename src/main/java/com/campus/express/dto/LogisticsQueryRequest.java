package com.campus.express.dto;

import lombok.Data;

@Data
public class LogisticsQueryRequest {

    private String trackingNumber;

    private String orderNumber;

    private String phoneLastFour;
}

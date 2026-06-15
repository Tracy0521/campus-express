package com.campus.express.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CostEstimateVO {

    private String courierCompany;
    private Double itemWeight;
    private BigDecimal estimatedCost;
}

package com.campus.express.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class CostEstimateRequest {

    @NotBlank(message = "请选择快递公司")
    private String courierCompany;

    @NotNull(message = "物品重量不能为空")
    @Positive(message = "物品重量必须大于0")
    private Double itemWeight;

    private String recipientAddress;
}

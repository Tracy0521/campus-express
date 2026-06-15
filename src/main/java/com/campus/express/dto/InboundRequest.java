package com.campus.express.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class InboundRequest {

    @NotBlank(message = "快递单号不能为空")
    private String trackingNumber;

    @NotBlank(message = "快递公司不能为空")
    private String courierCompany;

    @Pattern(regexp = "^1\\d{10}$", message = "请输入11位手机号")
    private String recipientPhone;

    private String recipientName;

    @NotBlank(message = "请输入存放区域")
    private String storageArea;

    @NotBlank(message = "请输入货架号")
    private String storageShelf;

    @NotBlank(message = "请输入层级")
    private String storageLevel;
}

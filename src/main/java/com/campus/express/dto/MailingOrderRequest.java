package com.campus.express.dto;

import com.campus.express.enums.PaymentMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class MailingOrderRequest {

    @NotBlank(message = "收件人姓名不能为空")
    private String recipientName;

    @NotBlank(message = "收件人手机号不能为空")
    @Pattern(regexp = "^1\\d{10}$", message = "请输入11位手机号")
    private String recipientPhone;

    @NotBlank(message = "收件地址不能为空")
    private String recipientAddress;

    private String itemName;

    @NotNull(message = "物品重量不能为空")
    @Positive(message = "物品重量必须大于0")
    private Double itemWeight;

    private BigDecimal declaredValue;

    @NotBlank(message = "请选择快递公司")
    private String courierCompany;

    private String serviceType = "标准快递";

    private PaymentMethod paymentMethod = PaymentMethod.ONLINE;

    private Boolean saveAsTemplate = false;

    private String templateName;
}

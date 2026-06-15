package com.campus.express.dto;

import com.campus.express.enums.OrderStatus;
import com.campus.express.enums.PaymentMethod;
import com.campus.express.enums.PaymentStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class MailingOrderVO {

    private Long id;
    private String orderNumber;
    private String recipientName;
    private String recipientPhone;
    private String recipientAddress;
    private String itemName;
    private Double itemWeight;
    private BigDecimal declaredValue;
    private String courierCompany;
    private String serviceType;
    private BigDecimal estimatedCost;
    private PaymentStatus paymentStatus;
    private OrderStatus orderStatus;
    private PaymentMethod paymentMethod;
    private String trackingNumber;
    private LocalDateTime createdAt;
}

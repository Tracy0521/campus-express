package com.campus.express.dto;

import com.campus.express.enums.VerificationMethod;
import lombok.Data;

@Data
public class PickupVerifyRequest {

    private String pickupCode;

    private String phone;

    private VerificationMethod method;
}

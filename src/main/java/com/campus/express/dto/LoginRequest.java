package com.campus.express.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {

    @NotBlank(message = "账号不能为空")
    private String account;

    private String password;

    private String smsCode;

    /** password 或 sms */
    private String loginType = "password";

    private Boolean rememberMe = false;
}

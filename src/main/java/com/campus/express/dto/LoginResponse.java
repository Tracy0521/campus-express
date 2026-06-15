package com.campus.express.dto;

import com.campus.express.enums.UserIdentity;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class LoginResponse {

    private String token;
    private Long userId;
    private String name;
    private String phone;
    private String studentEmployeeId;
    private UserIdentity identity;
    private String identityLabel;
    private List<String> menus;
}

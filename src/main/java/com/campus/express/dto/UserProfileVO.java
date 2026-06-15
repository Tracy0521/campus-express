package com.campus.express.dto;

import com.campus.express.enums.UserIdentity;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserProfileVO {

    private Long id;
    private String name;
    private String phone;
    private String studentEmployeeId;
    private UserIdentity identity;
}

package com.campus.express.dto;

import com.campus.express.enums.UserIdentity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "姓名不能为空")
    private String name;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1\\d{10}$", message = "请输入11位手机号")
    private String phone;

    @NotBlank(message = "学号/工号不能为空")
    private String studentEmployeeId;

    private UserIdentity identity;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 16, message = "密码长度需在6-16位之间")
    private String password;
}

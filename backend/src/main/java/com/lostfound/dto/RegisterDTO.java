package com.lostfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterDTO {

    @NotBlank(message = "学号/工号不能为空")
    @Size(min = 5, max = 20, message = "学号/工号长度为5-20位")
    @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "学号/工号只能包含数字和字母")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, message = "密码至少6位")
    private String password;

    @NotBlank(message = "姓名不能为空")
    @Size(min = 2, max = 20, message = "姓名长度为2-20位")
    private String realName;

    @Pattern(regexp = "^1\\d{10}$", message = "请输入11位手机号")
    private String phone;
}

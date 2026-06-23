package com.lostfound.dto;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UpdateInfoDTO {
    @Pattern(regexp = "^1\\d{10}$", message = "请输入11位手机号")
    private String phone;
}

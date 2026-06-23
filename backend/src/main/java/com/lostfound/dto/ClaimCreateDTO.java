package com.lostfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ClaimCreateDTO {

    @NotNull(message = "物品ID不能为空")
    private Integer itemId;

    @NotBlank(message = "认领描述不能为空")
    @Size(min = 1, max = 500, message = "认领描述长度为1-500字符")
    private String applyDesc;
}

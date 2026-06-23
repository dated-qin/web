package com.lostfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategoryCreateDTO {

    @NotBlank(message = "类别名称不能为空")
    @Size(max = 20, message = "类别名称不超过20字")
    private String categoryName;

    private Integer sortOrder;
}

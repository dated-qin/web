package com.lostfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ItemUpdateDTO {
    @NotBlank(message = "物品名称不能为空")
    @Size(min = 1, max = 100, message = "标题1-100个字符")
    private String title;

    @NotBlank(message = "请选择分类")
    private String category;

    private String lostPlace;
    private String description;
    private String imageUrl;
}

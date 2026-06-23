package com.lostfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AnnouncementUpdateDTO {

    @NotBlank(message = "公告标题不能为空")
    @Size(min = 1, max = 100, message = "标题长度为1-100字符")
    private String title;

    private String content;

    @NotNull(message = "展示状态不能为空")
    private Integer status;  // 0-隐藏，1-展示
}

package com.lostfound.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Announcement {
    private Integer id;
    private String title;
    private String content;
    private Integer createAdminId;
    private LocalDateTime createTime;
    private Integer status;         // 0-隐藏，1-展示
    private LocalDateTime updateTime;
}

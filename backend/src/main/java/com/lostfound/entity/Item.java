package com.lostfound.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Item {
    private Integer id;
    private Integer userId;
    private Integer type;        // 0-失物，1-拾物
    private String title;
    private String category;
    private String lostPlace;
    private String description;
    private String imageUrl;
    private Integer status;      // 0-待认领，1-已认领，2-已过期
    private LocalDateTime createTime;
    private LocalDateTime expireTime;

    // 关联字段（列表查询时 LEFT JOIN user）
    private String publisherName;  // 发布者姓名
    private String publisherPhone; // 发布者手机号（仅管理员/本人可见）
}

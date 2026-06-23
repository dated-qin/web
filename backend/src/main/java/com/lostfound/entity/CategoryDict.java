package com.lostfound.entity;

import lombok.Data;

@Data
public class CategoryDict {
    private Integer id;
    private String categoryName;
    private Integer sortOrder;
}

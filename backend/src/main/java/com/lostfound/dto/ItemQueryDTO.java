package com.lostfound.dto;

import lombok.Data;

@Data
public class ItemQueryDTO {
    private Integer page = 1;
    private Integer size = 10;
    private Integer type;
    private String category;
    private String keyword;
    private Integer status;
}

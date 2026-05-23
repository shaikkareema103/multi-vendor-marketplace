package com.marketplace.marketplace.dto;

import lombok.Data;

@Data
public class CategoryResponse {
    private Long id;
    private String name;
    private String slug;
    private Long parentId;
    private Boolean isActive;
}
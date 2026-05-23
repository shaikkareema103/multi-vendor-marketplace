package com.marketplace.marketplace.dto;

import lombok.Data;

@Data
public class ProductResponse {
    private Long id;
    private String name;
    private String description;
    private Double price;
    private Integer stock;
    private String status;
    private Long vendorId;
    private String vendorName;
    private String shopName;
    private Long categoryId;
    private String categoryName;
    private String imageUrl;
}
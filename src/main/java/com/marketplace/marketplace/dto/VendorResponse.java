package com.marketplace.marketplace.dto;

import lombok.Data;

@Data
public class VendorResponse {
    private Long id;
    private Long userId;
    private String shopName;
    private String description;
    private String contactDetails;
    private String status;
    private Double rating;
    private String email;
    private String name;
}
package com.marketplace.marketplace.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VendorApplyRequest {

    @NotBlank
    private String shopName;

    @NotBlank
    private String description;

    @NotBlank
    private String contactDetails;
}
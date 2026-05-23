package com.marketplace.marketplace.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VendorDashboardSummary {
    private Long totalProducts;
    private Long totalOrders;
    private Double totalRevenue;
    private Double averageRating;
}
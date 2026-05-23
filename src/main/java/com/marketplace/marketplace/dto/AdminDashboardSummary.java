package com.marketplace.marketplace.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AdminDashboardSummary {
    private Long totalUsers;
    private Long totalVendors;
    private Long totalProducts;
    private Long totalOrders;
    private Double totalRevenue;
}
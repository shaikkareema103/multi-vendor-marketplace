package com.marketplace.marketplace.controller;

import com.marketplace.marketplace.dto.*;
import com.marketplace.marketplace.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    // ─── VENDOR DASHBOARD ───────────────────────────────────────

    @GetMapping("/api/vendor/dashboard/summary")
    public ResponseEntity<VendorDashboardSummary> getVendorSummary(
            Authentication authentication) {
        return ResponseEntity.ok(
                dashboardService.getVendorSummary(authentication.getName()));
    }

    @GetMapping("/api/vendor/dashboard/revenue")
    public ResponseEntity<List<RevenueData>> getVendorRevenue(
            Authentication authentication) {
        return ResponseEntity.ok(
                dashboardService.getVendorMonthlyRevenue(authentication.getName()));
    }

    @GetMapping("/api/vendor/dashboard/top-products")
    public ResponseEntity<List<Map<String, Object>>> getVendorTopProducts(
            Authentication authentication) {
        return ResponseEntity.ok(
                dashboardService.getVendorTopProducts(authentication.getName()));
    }

    @GetMapping("/api/vendor/dashboard/low-stock")
    public ResponseEntity<List<ProductResponse>> getLowStock(
            Authentication authentication) {
        return ResponseEntity.ok(
                dashboardService.getLowStockProducts(authentication.getName()));
    }

    @GetMapping("/api/vendor/dashboard/recent-orders")
    public ResponseEntity<List<OrderResponse>> getVendorRecentOrders(
            Authentication authentication) {
        return ResponseEntity.ok(
                dashboardService.getVendorRecentOrders(authentication.getName()));
    }

    // ─── ADMIN DASHBOARD ─────────────────────────────────────────

    @GetMapping("/api/admin/dashboard/summary")
    public ResponseEntity<AdminDashboardSummary> getAdminSummary() {
        return ResponseEntity.ok(dashboardService.getAdminSummary());
    }

    @GetMapping("/api/admin/dashboard/revenue")
    public ResponseEntity<List<RevenueData>> getAdminRevenue() {
        return ResponseEntity.ok(dashboardService.getAdminMonthlyRevenue());
    }

    @GetMapping("/api/admin/dashboard/top-products")
    public ResponseEntity<List<Map<String, Object>>> getTopProducts() {
        return ResponseEntity.ok(dashboardService.getTopProducts());
    }

    @GetMapping("/api/admin/dashboard/top-vendors")
    public ResponseEntity<List<Map<String, Object>>> getTopVendors() {
        return ResponseEntity.ok(dashboardService.getTopVendors());
    }

    @GetMapping("/api/admin/dashboard/recent-orders")
    public ResponseEntity<List<OrderResponse>> getRecentOrders() {
        return ResponseEntity.ok(dashboardService.getRecentOrders());
    }
}
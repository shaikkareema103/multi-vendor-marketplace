package com.marketplace.marketplace.service;

import com.marketplace.marketplace.dto.*;
import com.marketplace.marketplace.model.*;
import com.marketplace.marketplace.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class DashboardService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VendorProfileRepository vendorProfileRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    // ─── VENDOR DASHBOARD ───────────────────────────────────────

    public VendorDashboardSummary getVendorSummary(String email) {
        VendorProfile vendor = getVendor(email);
        Long totalProducts = (long) productRepository
                .findByVendorAndStatus(vendor, Product.ProductStatus.ACTIVE).size();
        Long totalOrders = orderRepository.getVendorOrderCount(vendor.getId());
        Double totalRevenue = orderRepository.getVendorRevenue(vendor.getId());
        Double avgRating = reviewRepository.getAverageRatingForVendor(vendor.getId());
        return new VendorDashboardSummary(
                totalProducts,
                totalOrders,
                totalRevenue == null ? 0.0 : totalRevenue,
                avgRating == null ? 0.0 : avgRating);
    }

    public List<RevenueData> getVendorMonthlyRevenue(String email) {
        VendorProfile vendor = getVendor(email);
        List<Object[]> results = orderRepository
                .getVendorMonthlyRevenue(vendor.getId());
        List<RevenueData> data = new ArrayList<>();
        for (Object[] row : results) {
            data.add(new RevenueData(
                    (String) row[0],
                    ((Number) row[1]).doubleValue()));
        }
        return data;
    }

    public List<Map<String, Object>> getVendorTopProducts(String email) {
        VendorProfile vendor = getVendor(email);
        List<Object[]> results = orderItemRepository
                .getVendorTopProducts(vendor.getId());
        List<Map<String, Object>> data = new ArrayList<>();
        int limit = Math.min(results.size(), 5);
        for (int i = 0; i < limit; i++) {
            Object[] row = results.get(i);
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("productId", row[0]);
            map.put("productName", row[1]);
            map.put("revenue", ((Number) row[2]).doubleValue());
            map.put("unitsSold", ((Number) row[3]).longValue());
            data.add(map);
        }
        return data;
    }

    public List<ProductResponse> getLowStockProducts(String email) {
        VendorProfile vendor = getVendor(email);
        return productRepository.findLowStockProducts(vendor.getId(), 5)
                .stream().map(p -> {
                    ProductResponse r = new ProductResponse();
                    r.setId(p.getId());
                    r.setName(p.getName());
                    r.setStock(p.getStock());
                    r.setPrice(p.getPrice());
                    return r;
                }).collect(java.util.stream.Collectors.toList());
    }

    public List<OrderResponse> getVendorRecentOrders(String email) {
        VendorProfile vendor = getVendor(email);
        List<OrderItem> items = orderItemRepository.findByVendor(vendor);
        Set<Long> orderIds = new LinkedHashSet<>();
        for (OrderItem item : items) {
            orderIds.add(item.getOrder().getId());
        }
        List<OrderResponse> responses = new ArrayList<>();
        int count = 0;
        for (Long orderId : orderIds) {
            if (count >= 10) break;
            Order order = orderRepository.findById(orderId).orElse(null);
            if (order != null) {
                responses.add(mapOrderToResponse(order));
                count++;
            }
        }
        return responses;
    }

    // ─── ADMIN DASHBOARD ─────────────────────────────────────────

    public AdminDashboardSummary getAdminSummary() {
        Long totalUsers = userRepository.count();
        Long totalVendors = vendorProfileRepository.count();
        Long totalProducts = productRepository.count();
        Long totalOrders = orderRepository.count();
        Double totalRevenue = orderRepository.getTotalRevenue();
        return new AdminDashboardSummary(
                totalUsers, totalVendors, totalProducts,
                totalOrders,
                totalRevenue == null ? 0.0 : totalRevenue);
    }

    public List<RevenueData> getAdminMonthlyRevenue() {
        List<Object[]> results = orderRepository.getMonthlyRevenue();
        List<RevenueData> data = new ArrayList<>();
        for (Object[] row : results) {
            data.add(new RevenueData(
                    (String) row[0],
                    ((Number) row[1]).doubleValue()));
        }
        return data;
    }

    public List<Map<String, Object>> getTopProducts() {
        List<Object[]> results = orderItemRepository.getTopProductsByRevenue();
        List<Map<String, Object>> data = new ArrayList<>();
        int limit = Math.min(results.size(), 10);
        for (int i = 0; i < limit; i++) {
            Object[] row = results.get(i);
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("productId", row[0]);
            map.put("productName", row[1]);
            map.put("revenue", ((Number) row[2]).doubleValue());
            map.put("unitsSold", ((Number) row[3]).longValue());
            data.add(map);
        }
        return data;
    }

    public List<Map<String, Object>> getTopVendors() {
        List<Object[]> results = orderItemRepository.getTopVendorsByRevenue();
        List<Map<String, Object>> data = new ArrayList<>();
        int limit = Math.min(results.size(), 10);
        for (int i = 0; i < limit; i++) {
            Object[] row = results.get(i);
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("vendorId", row[0]);
            map.put("shopName", row[1]);
            map.put("revenue", ((Number) row[2]).doubleValue());
            data.add(map);
        }
        return data;
    }

    public List<OrderResponse> getRecentOrders() {
        List<Order> orders = orderRepository.findAllByOrderByCreatedAtDesc();
        int limit = Math.min(orders.size(), 10);
        List<OrderResponse> responses = new ArrayList<>();
        for (int i = 0; i < limit; i++) {
            responses.add(mapOrderToResponse(orders.get(i)));
        }
        return responses;
    }

    // ─── HELPERS ─────────────────────────────────────────────────

    private VendorProfile getVendor(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return vendorProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Vendor not found"));
    }

    private OrderResponse mapOrderToResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setStatus(order.getStatus().name());
        response.setTotalAmount(order.getTotalAmount());
        response.setShippingAddress(order.getShippingAddress());
        response.setCreatedAt(order.getCreatedAt());
        response.setBuyerName(order.getBuyer().getName());
        response.setBuyerEmail(order.getBuyer().getEmail());
        response.setItems(new ArrayList<>());
        return response;
    }
}
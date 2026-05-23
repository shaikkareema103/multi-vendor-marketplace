package com.marketplace.marketplace.dto;

import lombok.Data;
import java.util.List;

@Data
public class CartResponse {
    private Long id;
    private List<CartItemResponse> items;
    private Double totalPrice;

    @Data
    public static class CartItemResponse {
        private Long id;
        private Long productId;
        private String productName;
        private Double price;
        private Integer quantity;
        private Double subtotal;
        private String shopName;
    }
}
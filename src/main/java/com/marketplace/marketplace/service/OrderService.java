package com.marketplace.marketplace.service;

import com.marketplace.marketplace.dto.OrderResponse;
import com.marketplace.marketplace.dto.PlaceOrderRequest;
import com.marketplace.marketplace.model.*;
import com.marketplace.marketplace.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public OrderResponse placeOrder(PlaceOrderRequest request, String email) {
        User user = getUser(email);

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        List<CartItem> cartItems = cartItemRepository.findByCartId(cart.getId());

        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        // Validate stock for all items first
        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();
            if (product.getStock() < cartItem.getQuantity()) {
                throw new RuntimeException(
                        "Insufficient stock for: " + product.getName());
            }
        }

        // Calculate total
        Double total = cartItems.stream()
                .mapToDouble(item ->
                        item.getProduct().getPrice() * item.getQuantity())
                .sum();

        // Create order
        Order order = new Order();
        order.setBuyer(user);
        order.setTotalAmount(total);
        order.setStatus(Order.OrderStatus.PENDING);
        order.setShippingAddress(request.getShippingAddress());
        orderRepository.save(order);

        // Create order items and reduce stock
        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setVendor(product.getVendor());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(product.getPrice());
            orderItemRepository.save(orderItem);

            // Reduce stock
            product.setStock(product.getStock() - cartItem.getQuantity());
            productRepository.save(product);
        }

        // Clear cart
        cartItemRepository.deleteAllByCartId(cart.getId());

        return mapToResponse(order);
    }

    public List<OrderResponse> getBuyerOrders(String email) {
        User user = getUser(email);
        return orderRepository.findByBuyerOrderByCreatedAtDesc(user)
                .stream().map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public OrderResponse getOrderById(Long id, String email) {
        User user = getUser(email);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        if (!order.getBuyer().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        return mapToResponse(order);
    }

    public OrderResponse updateOrderStatus(Long id, String status, String email) {
        User user = getUser(email);
        VendorProfile vendor = null;

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setStatus(Order.OrderStatus.valueOf(status.toUpperCase()));
        orderRepository.save(order);
        return mapToResponse(order);
    }

    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private OrderResponse mapToResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setStatus(order.getStatus().name());
        response.setTotalAmount(order.getTotalAmount());
        response.setShippingAddress(order.getShippingAddress());
        response.setCreatedAt(order.getCreatedAt());
        response.setBuyerName(order.getBuyer().getName());
        response.setBuyerEmail(order.getBuyer().getEmail());

        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        List<OrderResponse.OrderItemResponse> itemResponses = items.stream()
                .map(item -> {
                    OrderResponse.OrderItemResponse itemResponse =
                            new OrderResponse.OrderItemResponse();
                    itemResponse.setId(item.getId());
                    itemResponse.setProductId(item.getProduct().getId());
                    itemResponse.setProductName(item.getProduct().getName());
                    itemResponse.setQuantity(item.getQuantity());
                    itemResponse.setUnitPrice(item.getUnitPrice());
                    itemResponse.setSubtotal(
                            item.getUnitPrice() * item.getQuantity());
                    itemResponse.setShopName(
                            item.getVendor().getShopName());
                    itemResponse.setVendorId(item.getVendor().getId());
                    return itemResponse;
                }).collect(Collectors.toList());

        response.setItems(itemResponses);
        return response;
    }
}
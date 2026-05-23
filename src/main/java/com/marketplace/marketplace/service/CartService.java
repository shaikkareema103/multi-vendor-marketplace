package com.marketplace.marketplace.service;

import com.marketplace.marketplace.dto.CartItemRequest;
import com.marketplace.marketplace.dto.CartResponse;
import com.marketplace.marketplace.model.*;
import com.marketplace.marketplace.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    public CartResponse getCart(String email) {
        User user = getUser(email);
        Cart cart = cartRepository.findByUser(user)
                .orElseGet(() -> createCart(user));
        return mapToResponse(cart);
    }

    public CartResponse addItem(CartItemRequest request, String email) {
        User user = getUser(email);
        Cart cart = cartRepository.findByUser(user)
                .orElseGet(() -> createCart(user));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (product.getStock() < request.getQuantity()) {
            throw new RuntimeException("Insufficient stock");
        }

        List<CartItem> items = cartItemRepository.findByCartId(cart.getId());
        Optional<CartItem> existingItem = items.stream()
                .filter(i -> i.getProduct().getId().equals(request.getProductId()))
                .findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
            cartItemRepository.save(item);
        } else {
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(request.getQuantity());
            cartItemRepository.save(item);
        }

        return buildCartResponse(cart.getId(), user);
    }

    public CartResponse updateItem(Long itemId, Integer quantity, String email) {
        User user = getUser(email);
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        if (!item.getCart().getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        if (quantity <= 0) {
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(quantity);
            cartItemRepository.save(item);
        }

        return buildCartResponse(item.getCart().getId(), user);
    }

    public void removeItem(Long itemId, String email) {
        User user = getUser(email);
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        if (!item.getCart().getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        cartItemRepository.delete(item);
    }

    public void clearCart(String email) {
        User user = getUser(email);
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart not found"));
        cartItemRepository.deleteAllByCartId(cart.getId());
    }

    private Cart createCart(User user) {
        Cart cart = new Cart();
        cart.setUser(user);
        return cartRepository.save(cart);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private CartResponse buildCartResponse(Long cartId, User user) {
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart not found"));
        return mapToResponse(cart);
    }

    private CartResponse mapToResponse(Cart cart) {
        CartResponse response = new CartResponse();
        response.setId(cart.getId());

        List<CartItem> items = cartItemRepository.findByCartId(cart.getId());

        List<CartResponse.CartItemResponse> itemResponses = items.stream()
                .map(item -> {
                    CartResponse.CartItemResponse itemResponse =
                            new CartResponse.CartItemResponse();
                    itemResponse.setId(item.getId());
                    itemResponse.setProductId(item.getProduct().getId());
                    itemResponse.setProductName(item.getProduct().getName());
                    itemResponse.setPrice(item.getProduct().getPrice());
                    itemResponse.setQuantity(item.getQuantity());
                    itemResponse.setSubtotal(
                            item.getProduct().getPrice() * item.getQuantity());
                    itemResponse.setShopName(
                            item.getProduct().getVendor().getShopName());
                    return itemResponse;
                }).collect(Collectors.toList());

        response.setItems(itemResponses);
        response.setTotalPrice(itemResponses.stream()
                .mapToDouble(CartResponse.CartItemResponse::getSubtotal).sum());
        return response;
    }
}
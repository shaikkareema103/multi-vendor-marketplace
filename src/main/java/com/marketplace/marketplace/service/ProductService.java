package com.marketplace.marketplace.service;

import com.marketplace.marketplace.dto.ProductRequest;
import com.marketplace.marketplace.dto.ProductResponse;
import com.marketplace.marketplace.model.*;
import com.marketplace.marketplace.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private VendorProfileRepository vendorProfileRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    public ProductResponse createProduct(ProductRequest request, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        VendorProfile vendor = vendorProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Vendor profile not found"));
        if (vendor.getStatus() != VendorProfile.VendorStatus.APPROVED) {
            throw new RuntimeException("Vendor not approved yet");
        }
        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setVendor(vendor);
        product.setStatus(Product.ProductStatus.ACTIVE);
        if (request.getImageUrl() != null) {
            product.setImageUrl(request.getImageUrl());
        }
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            product.setCategory(category);
        }
        productRepository.save(product);
        return mapToResponse(product);
    }

    public ProductResponse updateProduct(Long id, ProductRequest request, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        VendorProfile vendor = vendorProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Vendor not found"));
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        if (!product.getVendor().getId().equals(vendor.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        if (request.getImageUrl() != null) {
            product.setImageUrl(request.getImageUrl());
        }
        productRepository.save(product);
        return mapToResponse(product);
    }

    public void deleteProduct(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        VendorProfile vendor = vendorProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Vendor not found"));
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        if (!product.getVendor().getId().equals(vendor.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        product.setStatus(Product.ProductStatus.INACTIVE);
        productRepository.save(product);
    }

    public Page<ProductResponse> getAllProducts(
            Long categoryId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size,
                Sort.by("createdAt").descending());
        Page<Product> products;
        if (categoryId != null) {
            products = productRepository.findByStatusAndCategoryId(
                    Product.ProductStatus.ACTIVE, categoryId, pageable);
        } else {
            products = productRepository.findByStatus(
                    Product.ProductStatus.ACTIVE, pageable);
        }
        return products.map(this::mapToResponse);
    }

    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return mapToResponse(product);
    }

    public Page<ProductResponse> searchProducts(String q, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return productRepository.searchProducts(q, pageable)
                .map(this::mapToResponse);
    }

    public List<ProductResponse> getVendorProducts(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        VendorProfile vendor = vendorProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Vendor not found"));
        return productRepository.findByVendorAndStatus(
                        vendor, Product.ProductStatus.ACTIVE)
                .stream().map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private ProductResponse mapToResponse(Product product) {
        ProductResponse response = new ProductResponse();
        response.setId(product.getId());
        response.setName(product.getName());
        response.setDescription(product.getDescription());
        response.setPrice(product.getPrice());
        response.setStock(product.getStock());
        response.setStatus(product.getStatus().name());
        response.setVendorId(product.getVendor().getId());
        response.setShopName(product.getVendor().getShopName());
        response.setVendorName(product.getVendor().getUser().getName());
        response.setImageUrl(product.getImageUrl());
        if (product.getCategory() != null) {
            response.setCategoryId(product.getCategory().getId());
            response.setCategoryName(product.getCategory().getName());
        }
        return response;
    }
}
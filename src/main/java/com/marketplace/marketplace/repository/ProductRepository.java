package com.marketplace.marketplace.repository;

import com.marketplace.marketplace.model.Product;
import com.marketplace.marketplace.model.VendorProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Page<Product> findByStatusAndCategoryId(
            Product.ProductStatus status, Long categoryId, Pageable pageable);

    Page<Product> findByStatus(Product.ProductStatus status, Pageable pageable);

    List<Product> findByVendorAndStatus(
            VendorProfile vendor, Product.ProductStatus status);

    @Query("SELECT p FROM Product p WHERE p.status = 'ACTIVE' AND " +
            "(LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
            "LOWER(p.description) LIKE LOWER(CONCAT('%', :q, '%')))")
    Page<Product> searchProducts(@Param("q") String q, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.status = 'ACTIVE' AND " +
            "p.price BETWEEN :minPrice AND :maxPrice")
    Page<Product> findByPriceRange(
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice,
            Pageable pageable);
    @Query("SELECT p FROM Product p WHERE p.vendor.id = :vendorId " +
            "AND p.status = 'ACTIVE' AND p.stock <= :threshold")
    List<Product> findLowStockProducts(
            @Param("vendorId") Long vendorId,
            @Param("threshold") int threshold);
}
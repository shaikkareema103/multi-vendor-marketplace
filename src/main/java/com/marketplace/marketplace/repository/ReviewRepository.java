package com.marketplace.marketplace.repository;

import com.marketplace.marketplace.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByProductId(Long productId);

    boolean existsByProductIdAndBuyerId(Long productId, Long buyerId);

    @Query("SELECT COALESCE(AVG(r.rating), 0) FROM Review r " +
            "WHERE r.product.vendor.id = :vendorId")
    Double getAverageRatingForVendor(@Param("vendorId") Long vendorId);
}
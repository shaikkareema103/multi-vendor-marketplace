package com.marketplace.marketplace.repository;

import com.marketplace.marketplace.model.OrderItem;
import com.marketplace.marketplace.model.VendorProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByVendor(VendorProfile vendor);

    List<OrderItem> findByOrderId(Long orderId);

    @Query("SELECT oi.product.id, oi.product.name, " +
            "SUM(oi.unitPrice * oi.quantity) as revenue, " +
            "SUM(oi.quantity) as units " +
            "FROM OrderItem oi GROUP BY oi.product.id, oi.product.name " +
            "ORDER BY revenue DESC")
    List<Object[]> getTopProductsByRevenue();

    @Query("SELECT oi.product.id, oi.product.name, " +
            "SUM(oi.unitPrice * oi.quantity) as revenue, " +
            "SUM(oi.quantity) as units " +
            "FROM OrderItem oi WHERE oi.vendor.id = :vendorId " +
            "GROUP BY oi.product.id, oi.product.name " +
            "ORDER BY revenue DESC")
    List<Object[]> getVendorTopProducts(@Param("vendorId") Long vendorId);

    @Query("SELECT oi.vendor.id, oi.vendor.shopName, " +
            "SUM(oi.unitPrice * oi.quantity) as revenue " +
            "FROM OrderItem oi GROUP BY oi.vendor.id, oi.vendor.shopName " +
            "ORDER BY revenue DESC")
    List<Object[]> getTopVendorsByRevenue();
}
package com.marketplace.marketplace.repository;

import com.marketplace.marketplace.model.Order;
import com.marketplace.marketplace.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByBuyerOrderByCreatedAtDesc(User buyer);

    List<Order> findAllByOrderByCreatedAtDesc();

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o")
    Double getTotalRevenue();

    @Query("SELECT COALESCE(SUM(oi.unitPrice * oi.quantity), 0) " +
            "FROM OrderItem oi WHERE oi.vendor.id = :vendorId")
    Double getVendorRevenue(@Param("vendorId") Long vendorId);

    @Query("SELECT COUNT(DISTINCT o.id) FROM Order o " +
            "JOIN o.items oi WHERE oi.vendor.id = :vendorId")
    Long getVendorOrderCount(@Param("vendorId") Long vendorId);

    @Query("SELECT FUNCTION('DATE_FORMAT', o.createdAt, '%Y-%m') as month, " +
            "SUM(o.totalAmount) as revenue FROM Order o " +
            "GROUP BY FUNCTION('DATE_FORMAT', o.createdAt, '%Y-%m') " +
            "ORDER BY month DESC")
    List<Object[]> getMonthlyRevenue();

    @Query("SELECT FUNCTION('DATE_FORMAT', o.createdAt, '%Y-%m') as month, " +
            "SUM(oi.unitPrice * oi.quantity) as revenue " +
            "FROM Order o JOIN o.items oi " +
            "WHERE oi.vendor.id = :vendorId " +
            "GROUP BY FUNCTION('DATE_FORMAT', o.createdAt, '%Y-%m') " +
            "ORDER BY month DESC")
    List<Object[]> getVendorMonthlyRevenue(@Param("vendorId") Long vendorId);
}
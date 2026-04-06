package com.example.demo.repository;

import com.example.demo.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {

    // 1. Tính tổng doanh thu từ tất cả các đơn hàng thành công
    @Query("SELECT SUM(o.totalAmount) FROM Order o")
    Double getTotalRevenue();

    // 2. Đếm tổng số lượng đơn hàng trong hệ thống
    @Query("SELECT COUNT(o) FROM Order o")
    Long countTotalOrders();

    // 3. (Tùy chọn) Đếm số đơn hàng theo trạng thái "Chờ xử lý"
    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = 'Chờ xử lý'")
    Long countPendingOrders();
}
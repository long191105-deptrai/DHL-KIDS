package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "products")
@Data
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    // Giá bán dạng Double để tính toán dễ dàng
    private Double price;

    private String image;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "stock_quantity")
    private Integer stockQuantity = 0;

    // Đánh dấu hàng bán chạy nhất (Hiện ở Slider trang chủ)
    @Column(name = "is_best_seller")
    private Boolean isBestSeller = false;

    // Đánh dấu hàng mới về (Hiện ở mục New Arrivals trang chủ)
    @Column(name = "is_new_arrival")
    private Boolean isNewArrival = false;

    @Column(name = "category_id")
    private Integer categoryId;
}
package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.util.Date;

@Entity
@Table(name = "orders")
@Data
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String fullName;
    private String email;
    private String phone;
    private String address;
    private String paymentMethod; // "Chuyển khoản" hoặc "COD"
    private Double totalAmount;
    private Date orderDate = new Date();
    private String status = "Chờ xử lý"; // Trạng thái đơn hàng
}
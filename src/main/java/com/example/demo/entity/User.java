package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "users") // Dùng tên bảng "users" số nhiều rất chuẩn, tránh lỗi trùng từ khóa hệ thống của SQL
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "full_name")
    private String fullName;

    @Column(unique = true)
    private String email;

    @Column(unique = true)
    private String phone;

    private String password;

    // Thêm @Column cho đồng bộ và rõ ràng
    @Column(name = "role", nullable = false)
    private String role = "USER";
}
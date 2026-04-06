package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "coupons")
@Data
public class Coupon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(unique = true, nullable = false)
    private String code; // Ví dụ: DHLKIDS10, GIAM50K

    private Double discountValue; // Số tiền giảm (ví dụ: 50000)

    private Double minOrderValue; // Đơn hàng tối thiểu để được áp dụng (ví dụ: 200000)

    private LocalDate expiryDate; // Ngày hết hạn

    private Integer usageLimit; // Số lần mã này được phép sử dụng (ví dụ: 100 lần)
}
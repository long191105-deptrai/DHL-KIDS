package com.example.demo.repository;

import com.example.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    // Tìm kiếm người dùng theo Email
    User findByEmail(String email);

    // Tìm kiếm người dùng theo Số điện thoại
    User findByPhone(String phone);
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = 'USER'")
    Long countTotalCustomers(); // Đếm tổng số khách hàng (loại bỏ Admin)
    // Thêm dòng này vào trong interface UserRepository
    long countByRole(String role);
}
package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    // --- 1. HIỂN THỊ TRANG GỘP (ĐĂNG NHẬP & ĐĂNG KÝ) ---
    @GetMapping("/auth")
    public String showAuthPage() {
        return "auth"; // Trả về file auth.html
    }

    // --- 2. XỬ LÝ ĐĂNG KÝ ---
    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user, Model model) {
        // Kiểm tra trùng lặp Email hoặc Số điện thoại
        if (userRepository.findByEmail(user.getEmail()) != null ||
                userRepository.findByPhone(user.getPhone()) != null) {

            // Gửi thông báo lỗi riêng cho cột Đăng ký
            model.addAttribute("registerError", "Email hoặc Số điện thoại này đã được đăng ký!");
            return "auth";
        }

        // Lưu người dùng mới vào Database
        user.setRole("USER"); // Mặc định luôn là khách hàng
        userRepository.save(user);

        // Đăng ký xong, chuyển hướng kèm thông báo thành công
        return "redirect:/auth?success";
    }

    // --- 3. XỬ LÝ ĐĂNG NHẬP ---
    @PostMapping("/login")
    public String loginUser(@RequestParam String account, @RequestParam String password, HttpSession session, Model model) {
        // Tìm user theo Email hoặc SĐT (khớp với ô input name="account" trong auth.html)
        User user = userRepository.findByEmail(account);
        if (user == null) {
            user = userRepository.findByPhone(account);
        }

        // Kiểm tra mật khẩu (So khớp trực tiếp)
        if (user != null && user.getPassword().equals(password)) {
            // Lưu thông tin user vào Session
            session.setAttribute("user", user);

            // Phân quyền điều hướng
            if ("ADMIN".equals(user.getRole())) {
                // Nếu là Admin, cho bay thẳng vào trang quản trị
                return "redirect:/admin/dashboard"; // Hoặc "/admin" tùy cách bà cấu hình đường dẫn bên AdminController
            }
            return "redirect:/"; // Khách hàng về trang chủ
        }

        // Nếu sai, gửi thông báo lỗi riêng cho cột Đăng nhập
        model.addAttribute("loginError", "Tài khoản hoặc mật khẩu không chính xác!");
        return "auth";
    }

    // --- 4. ĐĂNG XUẤT ---
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate(); // Xóa sạch dữ liệu đăng nhập
        return "redirect:/";
    }
}
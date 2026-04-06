package com.example.demo.controller;

import com.example.demo.entity.Order;
import com.example.demo.entity.Product;
import com.example.demo.entity.User;
import com.example.demo.entity.Coupon;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.CouponRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CouponRepository couponRepository;

    // --- 0. TRANG CHỦ ADMIN (DASHBOARD) ---
    @GetMapping({"", "/"})
    public String adminDashboard(Model model) {
        Double totalRevenue = orderRepository.getTotalRevenue();
        model.addAttribute("totalRevenue", totalRevenue != null ? totalRevenue : 0.0);
        model.addAttribute("totalOrders", orderRepository.countTotalOrders());
        model.addAttribute("totalProducts", productRepository.count());
        model.addAttribute("totalUsers", userRepository.countByRole("USER"));

        try {
            model.addAttribute("pendingOrders", orderRepository.countPendingOrders());
        } catch (Exception e) {
            model.addAttribute("pendingOrders", 0);
        }
        return "admin-dashboard";
    }

    // --- 1. QUẢN LÝ SẢN PHẨM ---
    @GetMapping("/products")
    public String listProducts(Model model) {
        model.addAttribute("products", productRepository.findAll());
        return "admin-products";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("product", new Product());
        return "admin-add";
    }

    @GetMapping("/products/edit/{id}")
    public String showEditForm(@PathVariable("id") Integer id, Model model) {
        Product product = productRepository.findById(id).orElse(new Product());
        model.addAttribute("product", product);
        return "admin-add";
    }

    @PostMapping("/add")
    public String saveProduct(@ModelAttribute Product product, @RequestParam("imageFile") MultipartFile imageFile) {
        try {
            if (imageFile != null && !imageFile.isEmpty()) {
                // Đường dẫn lưu file - Sử dụng đường dẫn tương đối an toàn
                String uploadDir = "src/main/resources/static/uploads/";
                Path uploadPath = Paths.get(uploadDir);

                // Tạo thư mục nếu chưa có
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                // Lấy tên file gốc và tạo tên duy nhất để tránh trùng lặp (chấp nhận mọi đuôi file)
                String originalFileName = imageFile.getOriginalFilename();
                String fileName = UUID.randomUUID().toString() + "_" + originalFileName;

                Path filePath = uploadPath.resolve(fileName);
                Files.copy(imageFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                // Lưu đường dẫn vào database để hiển thị lên Web
                product.setImage("/uploads/" + fileName);
            } else if (product.getId() != null) {
                // Nếu là SỬA và không chọn ảnh mới, giữ lại ảnh cũ từ Database
                productRepository.findById(product.getId()).ifPresent(old -> product.setImage(old.getImage()));
            }

            productRepository.save(product);
        } catch (IOException e) {
            System.err.println("Lỗi lưu file ảnh: " + e.getMessage());
        }
        return "redirect:/admin/products?success";
    }

    @GetMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable("id") Integer id) {
        productRepository.deleteById(id);
        return "redirect:/admin/products?deleted";
    }

    // --- 2. QUẢN LÝ TÀI KHOẢN (ADMIN & KHÁCH HÀNG) ---
    @GetMapping("/users")
    public String users(Model model) {
        // Trả về danh sách tất cả tài khoản
        model.addAttribute("users", userRepository.findAll());
        return "admin-users";
    }

    // Thêm chức năng: Cấp quyền / Tước quyền Admin
    @GetMapping("/users/toggle-role/{id}")
    public String toggleUserRole(@PathVariable("id") Integer id, jakarta.servlet.http.HttpSession session) {
        User targetUser = userRepository.findById(id).orElse(null);
        User currentUser = (User) session.getAttribute("user");

        if (targetUser != null) {
            // BẢO MẬT: Ngăn không cho Admin tự tước quyền của chính mình (để tránh bị khóa ngoài hệ thống)
            if (currentUser != null && currentUser.getId().equals(targetUser.getId())) {
                return "redirect:/admin/users?error=self_demote";
            }

            // Đổi quyền qua lại giữa ADMIN và USER
            if ("ADMIN".equals(targetUser.getRole())) {
                targetUser.setRole("USER");
            } else {
                targetUser.setRole("ADMIN");
            }
            userRepository.save(targetUser);
        }
        return "redirect:/admin/users?success";
    }

    // Thêm chức năng: Xóa tài khoản
    @GetMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable("id") Integer id, jakarta.servlet.http.HttpSession session) {
        User currentUser = (User) session.getAttribute("user");

        // BẢO MẬT: Ngăn không cho tự xóa tài khoản của chính mình đang đăng nhập
        if (currentUser != null && currentUser.getId().equals(id)) {
            return "redirect:/admin/users?error=self_delete";
        }

        userRepository.deleteById(id);
        return "redirect:/admin/users?deleted";
    }

    // --- 3. QUẢN LÝ ĐƠN HÀNG ---
    @GetMapping("/orders")
    public String listOrders(Model model) {
        model.addAttribute("orders", orderRepository.findAll());
        return "admin-orders";
    }

    // --- 4. QUẢN LÝ MÃ GIẢM GIÁ ---
    @GetMapping("/coupons")
    public String listCoupons(Model model) {
        model.addAttribute("coupons", couponRepository.findAll());
        return "admin-coupons";
    }

    @PostMapping("/coupons/add")
    public String addCoupon(@ModelAttribute Coupon coupon) {
        couponRepository.save(coupon);
        return "redirect:/admin/coupons?success";
    }

    @GetMapping("/coupons/delete/{id}")
    public String deleteCoupon(@PathVariable Integer id) {
        couponRepository.deleteById(id);
        return "redirect:/admin/coupons?deleted";
    }
    // --- 5. ĐĂNG NHẬP DÀNH RIÊNG CHO ADMIN ---
    @GetMapping("/login")
    public String showAdminLogin() {
        return "admin-login"; // Đảm bảo bạn đã tạo file admin-login.html trong thư mục templates nhé
    }

    @PostMapping("/login")
    public String processAdminLogin(@RequestParam String email, @RequestParam String password, jakarta.servlet.http.HttpSession session, Model model) {
        User user = userRepository.findByEmail(email);

        // Kiểm tra đúng mail, đúng pass và PHẢI LÀ ADMIN
        if (user != null && user.getPassword().equals(password) && "ADMIN".equals(user.getRole())) {
            session.setAttribute("user", user); // Lưu phiên làm việc
            return "redirect:/admin"; // Đăng nhập đúng thì vào thẳng Dashboard
        }

        model.addAttribute("error", "Sai thông tin hoặc bạn không phải Quản trị viên!");
        return "admin-login";
    }
    // --- 6. ĐĂNG XUẤT DÀNH RIÊNG CHO ADMIN ---
    @GetMapping("/logout")
    public String adminLogout(jakarta.servlet.http.HttpSession session) {
        session.invalidate(); // Xóa sạch dữ liệu phiên đăng nhập hiện tại
        return "redirect:/admin/login?logout"; // Điều hướng về trang đăng nhập của Admin
    }
}
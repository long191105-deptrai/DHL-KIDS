package com.example.demo.controller;

import com.example.demo.entity.Product;
import com.example.demo.repository.ProductRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private ProductRepository productRepository;

    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        // 1. Lấy hàng mới về (Dùng hàm này bà đã thêm vào Repository)
        List<Product> newArrivals = productRepository.findByIsNewArrivalTrue();
        model.addAttribute("products", newArrivals);

        // 2. Lấy hàng bán chạy nhất (Để hiện ở cái Slider phía dưới)
        List<Product> bestSellers = productRepository.findByIsBestSellerTrue();
        model.addAttribute("bestSellers", bestSellers);

        // 3. Đảm bảo giỏ hàng không bị NULL
        if (session.getAttribute("cartSize") == null) {
            session.setAttribute("cartSize", 0);
        }

        return "index";
    }

    // TUYỆT ĐỐI KHÔNG ĐỂ HÀM @GetMapping("/category/{id}") Ở ĐÂY NỮA NHÉ BÀ!
}
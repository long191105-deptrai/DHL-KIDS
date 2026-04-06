package com.example.demo.controller;

import com.example.demo.entity.*;
import com.example.demo.repository.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired private ProductRepository productRepository;
    @Autowired private OrderRepository orderRepository;
    @Autowired private OrderDetailRepository orderDetailRepository;
    @Autowired private CouponRepository couponRepository;

    // 1. THÊM VÀO GIỎ HÀNG
    @GetMapping("/add/{id}")
    public String addToCart(@PathVariable Integer id, HttpSession session) {
        if (session.getAttribute("user") == null) return "redirect:/auth";

        Object sessionCart = session.getAttribute("cart");
        Map<Integer, Product> cart = (sessionCart instanceof Map) ? (Map<Integer, Product>) sessionCart : new HashMap<>();

        productRepository.findById(id).ifPresent(p -> cart.put(p.getId(), p));

        session.setAttribute("cart", cart);
        session.setAttribute("cartSize", cart.size());
        return "redirect:/";
    }

    // 2. XEM GIỎ HÀNG (QUAN TRỌNG: ĐÃ THÊM DỮ LIỆU COUPONS)
    @GetMapping("")
    public String viewCart(HttpSession session, Model model) {
        if (session.getAttribute("user") == null) return "redirect:/auth";

        Object sessionCart = session.getAttribute("cart");
        Map<Integer, Product> cart = (sessionCart instanceof Map) ? (Map<Integer, Product>) sessionCart : new HashMap<>();

        double total = cart.values().stream().mapToDouble(Product::getPrice).sum();

        model.addAttribute("cartItems", cart.values());
        model.addAttribute("total", total);

        // --- DÒNG QUYẾT ĐỊNH: Gửi danh sách mã giảm giá thực tế sang HTML ---
        model.addAttribute("coupons", couponRepository.findAll());

        return "cart";
    }

    // 3. XỬ LÝ THANH TOÁN (LƯU VÀO DATABASE)
    @PostMapping("/checkout")
    public String checkout(@ModelAttribute Order order,
                           @RequestParam(value = "couponCode", required = false) String couponCode,
                           HttpSession session) {

        Object sessionCart = session.getAttribute("cart");
        Map<Integer, Product> cart = (sessionCart instanceof Map) ? (Map<Integer, Product>) sessionCart : new HashMap<>();

        if (cart.isEmpty()) return "redirect:/";

        double rawTotal = cart.values().stream().mapToDouble(Product::getPrice).sum();
        double discount = 0;

        // Kiểm tra mã giảm giá một lần nữa ở Server để đảm bảo an toàn
        if (couponCode != null && !couponCode.trim().isEmpty()) {
            Optional<Coupon> couponOpt = couponRepository.findByCode(couponCode.toUpperCase().trim());
            if (couponOpt.isPresent()) {
                discount = couponOpt.get().getDiscountValue();
            }
        }

        // Gán tổng tiền sau giảm giá
        order.setTotalAmount(rawTotal - discount);
        orderRepository.save(order);

        // Lưu OrderDetail
        for (Product p : cart.values()) {
            OrderDetail detail = new OrderDetail();
            detail.setOrderId(order.getId());
            detail.setProductId(p.getId());
            detail.setProductName(p.getName());
            detail.setPrice(p.getPrice());
            detail.setQuantity(1);
            orderDetailRepository.save(detail);
        }

        session.removeAttribute("cart");
        session.setAttribute("cartSize", 0);

        return "redirect:/?orderSuccess";
    }

    // 4. XÓA KHỎI GIỎ
    @GetMapping("/remove/{id}")
    public String removeFromCart(@PathVariable Integer id, HttpSession session) {
        Object sessionCart = session.getAttribute("cart");
        if (sessionCart instanceof Map) {
            Map<Integer, Product> cart = (Map<Integer, Product>) sessionCart;
            cart.remove(id);
            session.setAttribute("cartSize", cart.size());
        }
        return "redirect:/cart";
    }
}
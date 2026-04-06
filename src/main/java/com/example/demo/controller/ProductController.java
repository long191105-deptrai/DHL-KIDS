package com.example.demo.controller;

import com.example.demo.entity.Product;
import com.example.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.ArrayList;

@Controller
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    // 1. XEM CHI TIẾT SẢN PHẨM (Giữ nguyên)
    @GetMapping("/product/{id}")
    public String viewDetail(@PathVariable("id") Integer id, Model model) {
        try {
            Product p = productRepository.findById(id).orElse(null);
            if (p == null) {
                return "redirect:/?error=notfound";
            }
            model.addAttribute("p", p);
            return "product-detail";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/";
        }
    }

    // 2. XEM SẢN PHẨM THEO DANH MỤC & LỌC GIÁ (CHỈ GIỮ LẠI HÀM NÀY)
    @GetMapping("/category/{id}")
    public String viewByCategory(@PathVariable("id") Integer id,
                                 @RequestParam(value = "price", required = false) String price,
                                 Model model) {
        try {
            List<Product> products;

            // Kiểm tra logic lọc giá
            if (price != null && !price.isEmpty()) {
                if (price.equals("under100")) {
                    products = productRepository.findByCategoryIdAndPriceLessThan(id, 100000.0);
                } else if (price.equals("100to300")) {
                    products = productRepository.findByCategoryIdAndPriceBetween(id, 100000.0, 300000.0);
                } else if (price.equals("over300")) {
                    products = productRepository.findByCategoryIdAndPriceGreaterThan(id, 300000.0);
                } else {
                    products = productRepository.findByCategoryId(id);
                }
            } else {
                // Nếu không lọc, lấy tất cả sản phẩm của danh mục đó
                products = productRepository.findByCategoryId(id);
            }

            // Nếu list null thì khởi tạo list rỗng để tránh lỗi giao diện
            if (products == null) products = new ArrayList<>();

            // Thiết lập tiêu đề dựa trên ID danh mục
            String title = "DANH MỤC SẢN PHẨM";
            if (id == 1) title = "THỜI TRANG BÉ TRAI";
            else if (id == 2) title = "THỜI TRANG BÉ GÁI";
            else if (id == 3) title = "PHỤ KIỆN & ĐỒ CHƠI";

            // Gửi dữ liệu sang file HTML
            model.addAttribute("products", products);
            model.addAttribute("categoryTitle", title);
            model.addAttribute("id", id);

            // Trình duyệt sẽ tìm file product.html trong templates
            return "products";

        } catch (Exception e) {
            System.err.println("LỖI TẠI CATEGORY: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/?error=server";
        }
    }
    @GetMapping("/search")
    public String searchProducts(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        List<Product> products;

        if (keyword != null && !keyword.isEmpty()) {
            // Gọi hàm tìm kiếm từ Repository
            products = productRepository.findByNameContainingIgnoreCase(keyword);
        } else {
            // Nếu để trống ô search mà nhấn tìm thì lấy tất cả hoặc danh sách rỗng
            products = new java.util.ArrayList<>();
        }

        // Gửi dữ liệu sang HTML
        model.addAttribute("products", products);
        model.addAttribute("categoryTitle", "KẾT QUẢ TÌM KIẾM: " + (keyword != null ? keyword : ""));
        model.addAttribute("keyword", keyword); // Giữ lại chữ trong ô tìm kiếm

        // Bà kiểm tra tên file của bà là "product" hay "products" (có s) rồi sửa dòng dưới cho khớp nhé
        return "products";
    }
}
package com.example.demo.config;

import com.example.demo.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        // Trong file AdminInterceptor.java, tìm 2 dòng response.sendRedirect và sửa lại:
        if (user == null) {
            response.sendRedirect("/admin/login?error=Vui lòng đăng nhập Admin");
            return false;
        }
        if (!"ADMIN".equals(user.getRole())) {
            response.sendRedirect("/admin/login?error=Bạn không có quyền truy cập");
            return false;
        }

        // Đạt đủ điều kiện -> Cho phép đi qua
        return true;
    }
}
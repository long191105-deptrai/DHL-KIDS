package com.example.demo.repository;

import com.example.demo.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param; // NHỚ THÊM DÒNG NÀY
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {

    // 1. Tìm kiếm theo tên
    List<Product> findByNameContainingIgnoreCase(String name);
    // Dưới 100k
    List<Product> findByCategoryIdAndPriceLessThan(Integer categoryId, Double price);

    // Từ 100k đến 300k
    List<Product> findByCategoryIdAndPriceBetween(Integer categoryId, Double minPrice, Double maxPrice);

    // Trên 300k
    List<Product> findByCategoryIdAndPriceGreaterThan(Integer categoryId, Double price);



    // 2. LỌC THEO DANH MỤC - DÙNG QUERY ĐỂ TRÁNH LỖI 500
    // Tôi dùng JPQL để ép nó tìm đúng thuộc tính categoryId trong Entity Product của bà
    @Query("SELECT p FROM Product p WHERE p.categoryId = :id")
    List<Product> findByCategoryId(@Param("id") Integer id);

    // 3. Lấy hàng bán chạy
    List<Product> findByIsBestSellerTrue();

    // 4. Lấy hàng mới về
    List<Product> findByIsNewArrivalTrue();
    // 5. Thống kê tổng số lượng
    @Query("SELECT COUNT(p) FROM Product p")
    Long countTotalProducts();
}
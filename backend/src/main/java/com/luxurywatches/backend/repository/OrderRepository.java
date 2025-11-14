package com.luxurywatches.backend.repository;

// Import các DTO (Data Transfer Object) mà câu query sẽ trả về.
import com.luxurywatches.backend.dto.RevenueByDateDTO;
import com.luxurywatches.backend.dto.TopSellingProductDTO;
import com.luxurywatches.backend.entity.Order;
import org.springframework.data.domain.Pageable; // Dùng để phân trang kết quả.
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query; // Annotation để viết câu query tùy chỉnh.
import org.springframework.data.repository.query.Param; // Annotation để truyền tham số vào query.

import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

       // Derived Query Method đơn giản để tìm tất cả đơn hàng của một người dùng.
       List<Order> findByUserId(Long userId);

       // === CÁC CÂU TRUY VẤN THỐNG KÊ PHỨC TẠP ===
       // Đây là những câu truy vấn mà không thể tạo tự động bằng tên phương thức được,
       // vì vậy ta phải dùng annotation @Query để viết chúng bằng tay (sử dụng JPQL -
       // Java Persistence Query Language).

       /**
        * Câu truy vấn này tính toán tổng doanh thu theo từng ngày.
        * Chỉ tính cho các đơn hàng đã được giao thành công (DELIVERED).
        * Kết quả trả về là một danh sách các đối tượng RevenueByDateDTO.
        */
       // "SELECT new com.luxurywatches.backend.dto.RevenueByDateDTO(...)":
       // Đây là một cú pháp đặc biệt của JPQL, cho phép tạo (new) một đối tượng DTO
       // ngay trong câu query
       // và truyền các kết quả tính toán (ngày, tổng tiền) vào constructor của DTO đó.
       // Rất hiệu quả.
       @Query("SELECT new com.luxurywatches.backend.dto.RevenueByDateDTO(CAST(o.orderDate AS date), SUM(o.finalTotalAmount)) "
                     +
                     "FROM Order o " +
                     // Chỉ lấy các đơn hàng đã giao thành công và từ một ngày bắt đầu nào đó.
                     "WHERE o.status = com.luxurywatches.backend.entity.OrderStatus.DELIVERED AND o.orderDate >= :startDate "
                     +
                     // Gom nhóm kết quả theo ngày.
                     "GROUP BY CAST(o.orderDate AS date) " +
                     // Sắp xếp kết quả theo ngày tăng dần.
                     "ORDER BY CAST(o.orderDate AS date) ASC")
       // @Param("startDate"): Ánh xạ tham số "startDate" của phương thức Java với tham
       // số ":startDate" trong câu query.
       List<RevenueByDateDTO> findRevenueByDate(@Param("startDate") LocalDateTime startDate);

       /**
        * Câu truy vấn này tìm ra các sản phẩm bán chạy nhất.
        * Chỉ tính cho các đơn hàng đã được giao thành công.
        * Kết quả được phân trang (chỉ lấy top N sản phẩm).
        */
       // Tương tự, tạo một DTO là TopSellingProductDTO từ kết quả.
       @Query("SELECT new com.luxurywatches.backend.dto.TopSellingProductDTO(oi.product.name, SUM(oi.quantity)) " +
       // Truy vấn từ OrderItem (oi) vì nó chứa thông tin về sản phẩm và số lượng.
                     "FROM OrderItem oi " +
                     // Điều kiện: chỉ lấy các item từ những đơn hàng đã giao.
                     "WHERE oi.order.status = com.luxurywatches.backend.entity.OrderStatus.DELIVERED " +
                     // Gom nhóm theo tên sản phẩm để tính tổng số lượng bán được của mỗi sản phẩm.
                     "GROUP BY oi.product.name " +
                     // Sắp xếp theo tổng số lượng giảm dần (sản phẩm bán nhiều nhất lên đầu).
                     "ORDER BY SUM(oi.quantity) DESC")
       // Pageable pageable: Đây là một tham số đặc biệt của Spring Data JPA.
       // Khi bạn truyền một đối tượng Pageable vào đây (ví dụ: PageRequest.of(0, 5)),
       // Spring sẽ tự động thêm mệnh đề LIMIT/OFFSET vào câu SQL để chỉ lấy 5 sản phẩm
       // đầu tiên.
       List<TopSellingProductDTO> findTopSellingProducts(Pageable pageable);
}
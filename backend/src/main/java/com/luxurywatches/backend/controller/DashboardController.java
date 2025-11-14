package com.luxurywatches.backend.controller;

import com.luxurywatches.backend.dto.DashboardStatsDTO;
import com.luxurywatches.backend.dto.RevenueByDateDTO;
import com.luxurywatches.backend.dto.TopSellingProductDTO;
import com.luxurywatches.backend.repository.OrderRepository;
import com.luxurywatches.backend.repository.ProductRepository;
import com.luxurywatches.backend.repository.UserRepository;
import com.luxurywatches.backend.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin/dashboard")
// Bảo vệ toàn bộ controller, chỉ cho phép ADMIN truy cập.
@PreAuthorize("hasRole('ADMIN')")
public class DashboardController {

    // Controller này inject nhiều repository và service để tổng hợp dữ liệu từ
    // nhiều nguồn.
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private OrderService orderService;
    @Autowired
    private OrderRepository orderRepository;

    /**
     * Endpoint để lấy các số liệu thống kê chính cho trang dashboard.
     * Ví dụ: Tổng số người dùng, sản phẩm, đơn hàng, và tổng doanh thu.
     */
    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsDTO> getDashboardStats() {
        // Tạo một DTO để chứa tất cả các số liệu thống kê.
        DashboardStatsDTO stats = new DashboardStatsDTO();

        // 1. Lấy các số liệu đơn giản bằng phương thức count() có sẵn của
        // JpaRepository.
        stats.setTotalUsers(userRepository.count());
        stats.setTotalProducts(productRepository.count());

        // 2. Lấy tất cả đơn hàng để tính toán.
        // Lưu ý: Cách này có thể không hiệu quả nếu có hàng triệu đơn hàng.
        // Trong thực tế, có thể cần các câu query chuyên dụng hơn.
        var allOrders = orderService.getAllOrders(PageRequest.of(0, Integer.MAX_VALUE)).getContent();
        stats.setTotalOrders(allOrders.size());

        // 3. Tính tổng doanh thu từ các đơn hàng đã giao thành công.
        // Dùng Java Stream API để lọc và tính tổng.
        double totalRevenue = allOrders.stream()
                .filter(order -> order.getStatus().toString().equals("DELIVERED"))
                .mapToDouble(order -> order.getFinalTotalAmount())
                .sum();
        stats.setTotalRevenue(totalRevenue);

        // 4. Lấy 5 đơn hàng gần đây nhất.
        var recentOrders = orderService.getAllOrders(PageRequest.of(0, 5, Sort.by("orderDate").descending()))
                .getContent();
        stats.setRecentOrders(recentOrders);

        return ResponseEntity.ok(stats);
    }

    /**
     * Endpoint để lấy dữ liệu doanh thu theo ngày, phục vụ cho việc vẽ biểu đồ.
     */
    @GetMapping("/revenue-by-date")
    public ResponseEntity<List<RevenueByDateDTO>> getRevenueByDate() {
        // Tính toán thời điểm 7 ngày trước.
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        // Gọi phương thức query tùy chỉnh trong OrderRepository đã được tối ưu cho việc
        // này.
        return ResponseEntity.ok(orderRepository.findRevenueByDate(sevenDaysAgo));
    }

    /**
     * Endpoint để lấy danh sách top 5 sản phẩm bán chạy nhất.
     */
    @GetMapping("/top-selling-products")
    public ResponseEntity<List<TopSellingProductDTO>> getTopSellingProducts() {
        // Gọi phương thức query tùy chỉnh trong OrderRepository.
        // PageRequest.of(0, 5) được dùng để chỉ lấy 5 sản phẩm đầu tiên (top 5).
        return ResponseEntity.ok(orderRepository.findTopSellingProducts(PageRequest.of(0, 5)));
    }
}
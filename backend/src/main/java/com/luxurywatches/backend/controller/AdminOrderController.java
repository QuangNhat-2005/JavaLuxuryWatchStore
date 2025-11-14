package com.luxurywatches.backend.controller;

import com.luxurywatches.backend.dto.OrderDTO;
import com.luxurywatches.backend.dto.PageResponseDTO;
import com.luxurywatches.backend.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/orders")
// Tương tự, bảo vệ toàn bộ controller này, chỉ cho phép ADMIN truy cập.
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {

    @Autowired
    private OrderService orderService;

    /**
     * Endpoint để admin lấy danh sách tất cả các đơn hàng trong hệ thống, có phân
     * trang.
     */
    @GetMapping
    public ResponseEntity<PageResponseDTO<OrderDTO>> getAllOrders(
            @RequestParam(value = "page", defaultValue = "0", required = false) int page,
            @RequestParam(value = "size", defaultValue = "10", required = false) int size,
            // Mặc định sắp xếp theo ngày đặt hàng, mới nhất lên đầu.
            @RequestParam(value = "sortBy", defaultValue = "orderDate", required = false) String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "desc", required = false) String sortDir) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(sortDir), sortBy));
        return ResponseEntity.ok(orderService.getAllOrders(pageable));
    }

    /**
     * Endpoint để admin xem chi tiết một đơn hàng bất kỳ.
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderDTO> getOrderById(@PathVariable Long id) {
        OrderDTO order = orderService.getOrderByIdForAdmin(id);
        return ResponseEntity.ok(order);
    }

    /**
     * Endpoint để admin cập nhật trạng thái của một đơn hàng.
     * Ví dụ: chuyển từ PENDING sang SHIPPED.
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<OrderDTO> updateOrderStatus(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        // Lấy trạng thái mới từ body của request.
        String newStatus = payload.get("status");
        // Kiểm tra đầu vào đơn giản.
        if (newStatus == null || newStatus.trim().isEmpty()) {
            // Trả về lỗi 400 Bad Request nếu không có status.
            return ResponseEntity.badRequest().build();
        }
        // Gọi service để thực hiện việc cập nhật.
        OrderDTO updatedOrder = orderService.updateOrderStatus(id, newStatus);
        return ResponseEntity.ok(updatedOrder);
    }
}
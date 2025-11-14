package com.luxurywatches.backend.controller;

import com.luxurywatches.backend.dto.OrderDTO;
import com.luxurywatches.backend.entity.User; // Import User entity
import com.luxurywatches.backend.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map; // Dùng để nhận một JSON object linh hoạt.

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * Endpoint để người dùng tạo một đơn hàng mới từ giỏ hàng của họ.
     * Lắng nghe request POST đến "/api/orders".
     */
    @PostMapping
    // Yêu cầu người dùng phải đăng nhập để có thể đặt hàng.
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<OrderDTO> createOrder(
            // Tự động lấy thông tin người dùng đã được xác thực.
            @AuthenticationPrincipal User user,
            // @RequestBody Map<String, String> payload:
            // Đây là một cách linh hoạt để nhận một JSON object đơn giản mà không cần tạo
            // DTO riêng.
            // Ví dụ, frontend chỉ cần gửi: { "shippingAddress": "123 Đường ABC..." }
            @RequestBody Map<String, String> payload) {

        // Lấy địa chỉ giao hàng từ payload.
        String shippingAddress = payload.get("shippingAddress");
        // Gọi service để thực hiện logic nghiệp vụ phức tạp của việc tạo đơn hàng.
        // ID của người dùng được lấy từ đối tượng User an toàn, không phải từ client.
        OrderDTO createdOrder = orderService.createOrder(user.getId(), shippingAddress);
        // Trả về status 201 CREATED, là một practice tốt cho việc tạo mới tài nguyên.
        return new ResponseEntity<>(createdOrder, HttpStatus.CREATED);
    }

    /**
     * Endpoint để người dùng xem lịch sử đơn hàng của chính họ.
     * Lắng nghe request GET đến "/api/orders".
     */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<OrderDTO>> getMyOrders(@AuthenticationPrincipal User user) {
        // Gọi service để lấy danh sách các đơn hàng chỉ thuộc về người dùng này.
        List<OrderDTO> orders = orderService.getOrdersByUser(user.getId());
        return ResponseEntity.ok(orders);
    }
}
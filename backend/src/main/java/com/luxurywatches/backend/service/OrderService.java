package com.luxurywatches.backend.service;

import com.luxurywatches.backend.dto.OrderDTO;
import com.luxurywatches.backend.dto.OrderItemDTO;
import com.luxurywatches.backend.dto.PageResponseDTO;
import com.luxurywatches.backend.entity.*;
import com.luxurywatches.backend.exception.ResourceNotFoundException;
import com.luxurywatches.backend.repository.CartRepository;
import com.luxurywatches.backend.repository.OrderRepository;
import com.luxurywatches.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // <-- CỰC KỲ QUAN TRỌNG

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CartRepository cartRepository;

    @Value("${app.vat-rate}")
    private double vatRate;

    /**
     * Xử lý logic tạo một đơn hàng mới từ giỏ hàng của người dùng.
     * Đây là một phương thức nghiệp vụ phức tạp.
     */
    @Transactional // Đảm bảo tất cả các thao tác CSDL (tạo Order, tạo OrderItem, xóa Cart)
                   // phải cùng thành công hoặc cùng thất bại (rollback). Rất quan trọng để bảo
                   // toàn dữ liệu.
    public OrderDTO createOrder(Long userId, String shippingAddress) {
        // 1. Lấy thông tin User và Cart.
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user: " + userId));

        // 2. KIỂM TRA ĐIỀU KIỆN NGHIỆP VỤ: Không cho phép đặt hàng với giỏ hàng rỗng.
        if (cart.getItems().isEmpty()) {
            throw new IllegalStateException("Cannot create order from an empty cart.");
        }

        // 3. TẠO ĐỐI TƯỢNG ORDER MỚI và điền thông tin cơ bản.
        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING); // Trạng thái ban đầu là "Chờ xử lý".
        order.setShippingAddress(shippingAddress);

        // 4. CHUYỂN ĐỔI TỪ CARTITEMS SANG ORDERITEMS.
        double subtotal = 0.0;
        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            // QUYẾT ĐỊNH THIẾT KẾ QUAN TRỌNG: "Đóng băng" giá sản phẩm tại thời điểm mua.
            // Lấy giá từ Product và lưu trực tiếp vào OrderItem.
            orderItem.setPrice(cartItem.getProduct().getPrice());
            // Dùng helper method để thêm item vào order và thiết lập quan hệ hai chiều.
            order.addOrderItem(orderItem);
            // Tính tổng tiền hàng.
            subtotal += cartItem.getQuantity() * cartItem.getProduct().getPrice();
        }

        // 5. TÍNH TOÁN TỔNG TIỀN CUỐI CÙNG và lưu vào Order.
        double vatAmount = subtotal * vatRate;
        double finalTotalAmount = subtotal + vatAmount;
        order.setSubtotal(subtotal);
        order.setVatAmount(vatAmount);
        order.setFinalTotalAmount(finalTotalAmount);

        // 6. LƯU ĐƠN HÀNG VÀO CSDL.
        // Do có CascadeType.ALL, tất cả các OrderItem cũng sẽ được tự động lưu theo.
        Order savedOrder = orderRepository.save(order);

        // 7. DỌN DẸP GIỎ HÀNG SAU KHI ĐẶT HÀNG THÀNH CÔNG.
        cart.getItems().clear();
        cartRepository.save(cart);

        // 8. Trả về DTO của đơn hàng vừa tạo.
        return convertToDTO(savedOrder);
    }

    public List<OrderDTO> getOrdersByUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
        return orderRepository.findByUserId(userId).stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    /**
     * Lấy tất cả đơn hàng trong hệ thống (dành cho Admin) có hỗ trợ phân trang.
     */
    public PageResponseDTO<OrderDTO> getAllOrders(Pageable pageable) {
        // Gọi repository để lấy dữ liệu phân trang.
        Page<Order> orderPage = orderRepository.findAll(pageable);
        // Chuyển đổi nội dung của trang hiện tại sang DTO.
        List<OrderDTO> orderDTOs = orderPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        // Đóng gói kết quả vào PageResponseDTO.
        PageResponseDTO<OrderDTO> response = new PageResponseDTO<>();
        response.setContent(orderDTOs);
        response.setPageNo(orderPage.getNumber());
        response.setPageSize(orderPage.getSize());
        response.setTotalElements(orderPage.getTotalElements());
        response.setTotalPages(orderPage.getTotalPages());
        response.setLast(orderPage.isLast());

        return response;
    }

    public OrderDTO getOrderByIdForAdmin(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        return convertToDTO(order);
    }

    /**
     * Cập nhật trạng thái của một đơn hàng (dành cho Admin).
     */
    @Transactional
    public OrderDTO updateOrderStatus(Long orderId, String statusString) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        try {
            // Chuyển đổi chuỗi trạng thái (ví dụ: "SHIPPED") thành giá trị Enum tương ứng.
            OrderStatus newStatus = OrderStatus.valueOf(statusString.toUpperCase());
            order.setStatus(newStatus);
            Order updatedOrder = orderRepository.save(order);
            return convertToDTO(updatedOrder);
        } catch (IllegalArgumentException e) {
            // Xử lý lỗi nếu client gửi một giá trị trạng thái không hợp lệ.
            throw new IllegalArgumentException("Invalid status value: " + statusString
                    + ". Valid values are: PENDING, PROCESSING, SHIPPED, DELIVERED, CANCELLED");
        }
    }

    // === CÁC PHƯƠNG THỨC HELPER ===

    private OrderDTO convertToDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setUserId(order.getUser().getId());
        dto.setOrderDate(order.getOrderDate());
        dto.setStatus(order.getStatus());
        dto.setShippingAddress(order.getShippingAddress());
        // Chuyển đổi danh sách OrderItem entity sang danh sách OrderItemDTO.
        dto.setOrderItems(order.getOrderItems().stream().map(this::convertItemToDTO).collect(Collectors.toList()));
        dto.setSubtotal(order.getSubtotal());
        dto.setVatAmount(order.getVatAmount());
        dto.setFinalTotalAmount(order.getFinalTotalAmount());
        return dto;
    }

    private OrderItemDTO convertItemToDTO(OrderItem item) {
        OrderItemDTO dto = new OrderItemDTO();
        dto.setProductId(item.getProduct().getId());
        dto.setProductName(item.getProduct().getName());
        dto.setQuantity(item.getQuantity());
        dto.setPrice(item.getPrice()); // Lấy giá đã được "đóng băng" từ OrderItem.
        return dto;
    }
}
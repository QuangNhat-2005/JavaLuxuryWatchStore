package com.luxurywatches.backend.service;

import com.luxurywatches.backend.dto.PageResponseDTO;
import com.luxurywatches.backend.dto.UserDTO;
import com.luxurywatches.backend.entity.Cart;
import com.luxurywatches.backend.entity.Order;
import com.luxurywatches.backend.entity.User;
import com.luxurywatches.backend.exception.ResourceNotFoundException;
import com.luxurywatches.backend.repository.CartRepository;
import com.luxurywatches.backend.repository.OrderRepository;
import com.luxurywatches.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @Service: Đánh dấu class này là một Service Bean trong Spring.
 *           Đây là nơi chứa các logic nghiệp vụ (business logic) liên quan đến
 *           User.
 */
@Service
public class UserServiceImpl implements UserService {

    // @Autowired: Spring sẽ tự động "tiêm" (inject) một instance của các Repository
    // vào đây.
    // Giúp chúng ta có thể tương tác với cơ sở dữ liệu.
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private OrderRepository orderRepository;

    /**
     * Lấy danh sách tất cả người dùng có phân trang.
     * 
     * @param pageable Chứa thông tin về số trang, kích thước trang, sắp xếp.
     * @return Một đối tượng PageResponseDTO chứa danh sách UserDTO và thông tin
     *         phân trang.
     */
    @Override
    public PageResponseDTO<UserDTO> getAllUsers(Pageable pageable) {
        // 1. Gọi repository để lấy một "trang" User từ database.
        Page<User> userPage = userRepository.findAll(pageable);

        // 2. Chuyển đổi danh sách User (Entity) sang danh sách UserDTO (Data Transfer
        // Object).
        List<UserDTO> userDTOs = userPage.getContent().stream()
                .map(this::convertToDto) // Sử dụng method convertToDto ở dưới
                .collect(Collectors.toList());

        // 3. Tạo đối tượng response để trả về cho client, bao gồm cả dữ liệu và thông
        // tin phân trang.
        PageResponseDTO<UserDTO> response = new PageResponseDTO<>();
        response.setContent(userDTOs);
        response.setPageNo(userPage.getNumber()); // Số trang hiện tại
        response.setPageSize(userPage.getSize()); // Kích thước trang
        response.setTotalElements(userPage.getTotalElements()); // Tổng số phần tử
        response.setTotalPages(userPage.getTotalPages()); // Tổng số trang
        response.setLast(userPage.isLast()); // Có phải trang cuối không?

        return response;
    }

    /**
     * Lấy thông tin một người dùng theo ID.
     * 
     * @param userId ID của người dùng cần tìm.
     * @return UserDTO của người dùng đó.
     * @throws ResourceNotFoundException nếu không tìm thấy user.
     */
    @Override
    public UserDTO getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        return convertToDto(user);
    }

    /**
     * === PHƯƠNG THỨC XÓA NGƯỜI DÙNG NÂNG CẤP ===
     * Xóa một người dùng và tất cả các dữ liệu liên quan (giỏ hàng, đơn hàng).
     * 
     * @param userId ID của người dùng cần xóa.
     * @Transactional: Rất quan trọng! Đảm bảo TOÀN BỘ phương thức này thành công,
     *                 hoặc thất bại hoàn toàn.
     *                 Nếu xóa Order bị lỗi, thì việc xóa Cart (đã thực hiện trước
     *                 đó) sẽ được "quay lại" (rollback).
     *                 Điều này giúp bảo toàn toàn vẹn dữ liệu.
     */
    @Override
    @Transactional
    public void deleteUser(Long userId) {
        // Kiểm tra xem user có tồn tại không trước khi xóa.
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }

        // BƯỚC 1: Xóa các dữ liệu phụ thuộc (giỏ hàng) trước.
        // Tìm giỏ hàng liên kết với user ID này.
        Optional<Cart> cart = cartRepository.findByUserId(userId);
        if (cart.isPresent()) {
            // Nếu có giỏ hàng, xóa nó đi.
            cartRepository.delete(cart.get());
        }

        // BƯỚC 2: Xóa các dữ liệu phụ thuộc khác (đơn hàng).
        // Tìm tất cả các đơn hàng liên kết với user ID này.
        List<Order> orders = orderRepository.findByUserId(userId);
        if (!orders.isEmpty()) {
            // Nếu có đơn hàng, xóa tất cả chúng.
            orderRepository.deleteAll(orders);
        }

        // BƯỚC 3: Sau khi đã xóa hết các ràng buộc, giờ ta có thể xóa người dùng một
        // cách an toàn.
        // Nếu không làm các bước trên, bước này sẽ gây ra lỗi "Foreign Key Constraint"
        // trong database.
        userRepository.deleteById(userId);
    }

    /**
     * Phương thức nội bộ (private) để chuyển đổi từ User (Entity) sang UserDTO.
     * DTO (Data Transfer Object) được dùng để chỉ gửi những dữ liệu cần thiết cho
     * client.
     * Ví dụ: chúng ta không gửi password của user ra ngoài.
     * 
     * @param user Đối tượng User từ database.
     * @return Một đối tượng UserDTO đã được rút gọn thông tin.
     */
    private UserDTO convertToDto(User user) {
        UserDTO userDTO = new UserDTO();
        userDTO.setId(user.getId());
        userDTO.setUsername(user.getUsername());
        userDTO.setEmail(user.getEmail());
        userDTO.setFullName(user.getFullName());
        userDTO.setRole(user.getRole());
        return userDTO;
    }
}
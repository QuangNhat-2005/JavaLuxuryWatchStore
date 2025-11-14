// Package service chứa các interface và class thực thi business logic.
package com.luxurywatches.backend.service;

import com.luxurywatches.backend.dto.PageResponseDTO; // DTO tùy chỉnh để trả về dữ liệu phân trang.
import com.luxurywatches.backend.dto.UserDTO; // DTO để truyền dữ liệu người dùng một cách an toàn.
import org.springframework.data.domain.Pageable; // Đối tượng của Spring để xử lý yêu cầu phân trang.

/**
 * Đây là Interface (bản thiết kế) cho các dịch vụ liên quan đến User.
 * Nó định nghĩa các chức năng bắt buộc phải có của một UserService.
 * Việc sử dụng interface giúp tách biệt logic nghiệp vụ khỏi phần thực thi chi
 * tiết,
 * làm cho code dễ bảo trì, dễ kiểm thử (testing) và linh hoạt hơn.
 */
public interface UserService {

    /**
     * Lấy danh sách tất cả người dùng có phân trang.
     *
     * @param pageable Đối tượng chứa thông tin phân trang được gửi từ client
     *                 (ví dụ: trang số mấy, mỗi trang bao nhiêu mục).
     * @return Một đối tượng PageResponseDTO chứa danh sách UserDTO của trang hiện
     *         tại
     *         và các thông tin phân trang khác (tổng số trang, tổng số mục...).
     */
    PageResponseDTO<UserDTO> getAllUsers(Pageable pageable);

    /**
     * Lấy thông tin chi tiết của một người dùng theo ID.
     *
     * @param userId ID của người dùng cần tìm.
     * @return UserDTO chứa thông tin người dùng (không bao gồm mật khẩu).
     */
    UserDTO getUserById(Long userId);

    /**
     * Xóa một người dùng theo ID.
     *
     * @param userId ID của người dùng cần xóa.
     */
    void deleteUser(Long userId);
}
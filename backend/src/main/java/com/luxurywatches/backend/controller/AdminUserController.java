package com.luxurywatches.backend.controller;

import com.luxurywatches.backend.dto.PageResponseDTO;
import com.luxurywatches.backend.dto.UserDTO;
import com.luxurywatches.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
// === ĐIỂM NHẤN BẢO MẬT ===
// @PreAuthorize("hasRole('ADMIN')"): Đặt annotation này ở cấp độ class.
// Điều này có nghĩa là TẤT CẢ các endpoint bên trong controller này
// đều tự động yêu cầu người dùng phải có vai trò 'ADMIN'.
// Đây là một cách rất hiệu quả để bảo vệ toàn bộ một khu vực chức năng.
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    @Autowired
    private UserService userService;

    /**
     * Endpoint để admin lấy danh sách tất cả người dùng trong hệ thống, có phân
     * trang.
     */
    @GetMapping
    public ResponseEntity<PageResponseDTO<UserDTO>> getAllUsers(
            @RequestParam(value = "page", defaultValue = "0", required = false) int page,
            @RequestParam(value = "size", defaultValue = "10", required = false) int size,
            @RequestParam(value = "sortBy", defaultValue = "id", required = false) String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "asc", required = false) String sortDir) {
        // Tạo đối tượng Pageable để gửi yêu cầu phân trang xuống service.
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(sortDir), sortBy));
        return ResponseEntity.ok(userService.getAllUsers(pageable));
    }

    /**
     * Endpoint để admin lấy thông tin chi tiết của một người dùng bất kỳ theo ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    /**
     * Endpoint để admin xóa một người dùng.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        // Trả về status 204 NO CONTENT.
        return ResponseEntity.noContent().build();
    }
}
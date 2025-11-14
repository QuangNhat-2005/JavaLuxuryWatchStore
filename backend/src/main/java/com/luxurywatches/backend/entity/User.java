// File này nằm trong package entity.
package com.luxurywatches.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
// Import các class cần thiết từ Spring Security.
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

// @Entity, @Table: Ánh xạ class này với bảng "users" trong CSDL.
@Entity
@Table(name = "users")
@Getter
@Setter
// === ĐIỂM QUAN TRỌNG NHẤT ===
// "implements UserDetails": Bằng cách này, bạn báo cho Spring Security rằng
// class "User" của bạn
// chính là đối tượng mà Spring Security có thể sử dụng để thực hiện các tác vụ
// xác thực và phân quyền.
// Đây là cách tích hợp rất chặt chẽ và hiệu quả.
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // unique = true: Đảm bảo mỗi username là duy nhất trong CSDL.
    @Column(nullable = false, unique = true)
    private String username;

    // Mật khẩu này phải luôn được mã hóa (hashed) bằng một thuật toán như BCrypt
    // trước khi lưu vào CSDL để đảm bảo an toàn.
    @Column(nullable = false)
    private String password;

    // unique = true: Đảm bảo mỗi email là duy nhất.
    @Column(nullable = false, unique = true)
    private String email;

    private String fullName;

    // @Enumerated(EnumType.STRING): Chỉ định rằng giá trị của enum "Role"
    // sẽ được lưu dưới dạng chuỗi ("USER", "ADMIN") trong CSDL.
    // Đây là cách làm tốt nhất, dễ đọc và an toàn khi thay đổi enum sau này.
    @Enumerated(EnumType.STRING)
    private Role role;

    // === CÁC PHƯƠNG THỨC CỦA INTERFACE UserDetails ===
    // Spring Security sẽ tự động gọi các phương thức này khi cần.

    // Phương thức này trả về danh sách các quyền (vai trò) của người dùng.
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Đoạn code này kiểm tra để tránh lỗi nếu một user nào đó không có role.
        if (role == null) {
            return Collections.emptyList(); // Trả về danh sách quyền rỗng.
        }
        // Spring Security yêu cầu các vai trò phải có tiền tố "ROLE_".
        // Dòng này tạo ra một quyền hạn hợp lệ từ enum Role, ví dụ: "ROLE_ADMIN".
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    // Các phương thức dưới đây dùng để kiểm tra trạng thái của tài khoản.
    // Trong dự án này, chúng ta đơn giản hóa bằng cách mặc định tất cả đều là
    // "true",
    // nghĩa là mọi tài khoản đều hợp lệ và hoạt động.
    // Trong một hệ thống phức tạp hơn, các giá trị này có thể được lấy từ các cột
    // trong CSDL
    // (ví dụ: is_locked, is_enabled).

    @Override
    public boolean isAccountNonExpired() {
        // Tài khoản có hết hạn không? -> Không.
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        // Tài khoản có bị khóa không? -> Không.
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        // Mật khẩu có hết hạn không? -> Không.
        return true;
    }

    @Override
    public boolean isEnabled() {
        // Tài khoản có được kích hoạt không? -> Có.
        return true;
    }
}
// Package repository chứa các interface truy cập dữ liệu.
package com.luxurywatches.backend.repository;

import com.luxurywatches.backend.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

// @Repository: Đánh dấu đây là một Spring Bean cho việc truy cập CSDL.
@Repository
// Kế thừa JpaRepository<Cart, Long>: Cung cấp các phương thức CRUD cơ bản cho
// entity Cart.
public interface CartRepository extends JpaRepository<Cart, Long> {

    // === PHƯƠNG THỨC TRUY VẤN TỰ ĐỘNG (DERIVED QUERY METHOD) ===
    // Spring Data JPA sẽ tự động tạo câu truy vấn dựa trên tên phương thức.
    // - findBy...: Bắt đầu truy vấn.
    // - UserId: Tìm kiếm dựa trên thuộc tính 'id' của đối tượng 'user' bên trong
    // entity Cart.
    // (Trong Cart.java, bạn có thuộc tính "private User user;")
    // -> Spring sẽ tự tạo câu lệnh tương đương: "SELECT c FROM Cart c WHERE
    // c.user.id = ?1"
    //
    // Mục đích: Đây là phương thức cực kỳ quan trọng để lấy giỏ hàng của một người
    // dùng cụ thể.
    // Khi một người dùng đăng nhập và vào trang giỏ hàng, bạn sẽ dùng ID của họ để
    // gọi phương thức này.
    //
    // Optional<Cart>: Trả về Optional để xử lý an toàn trường hợp người dùng đó
    // chưa có giỏ hàng.
    Optional<Cart> findByUserId(Long userId);
}
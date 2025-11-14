package com.luxurywatches.backend.repository;

import com.luxurywatches.backend.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional; // <-- IMPORT QUAN TRỌNG

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    // === PHƯƠNG THỨC XÓA TÙY CHỈNH ===
    /**
     * Đây là một "Derived Delete Query". Spring Data JPA sẽ tự động tạo và thực thi
     * câu lệnh "DELETE FROM cart_items WHERE product_id = ?".
     *
     * Mục đích nghiệp vụ: Khi một admin xóa một sản phẩm khỏi hệ thống,
     * sản phẩm đó cũng cần phải được xóa khỏi giỏ hàng của tất cả người dùng
     * để tránh lỗi dữ liệu (người dùng mua một sản phẩm không còn tồn tại).
     * Phương thức này sẽ dọn dẹp tất cả các CartItem liên quan đến sản phẩm bị xóa
     * đó.
     *
     * @Transactional: Đây là một annotation CỰC KỲ QUAN TRỌNG.
     *                 Bất kỳ phương thức nào thay đổi dữ liệu (như DELETE hoặc
     *                 UPDATE) trong Repository
     *                 đều BẮT BUỘC phải được đánh dấu là @Transactional.
     *                 Nó đảm bảo rằng thao tác xóa được thực hiện trong một giao
     *                 dịch CSDL an toàn.
     *                 Nếu có lỗi xảy ra, toàn bộ thao tác sẽ được "rollback" (phục
     *                 hồi lại),
     *                 giúp đảm bảo tính toàn vẹn của dữ liệu.
     */
    @Transactional
    void deleteByProductId(Long productId);
}
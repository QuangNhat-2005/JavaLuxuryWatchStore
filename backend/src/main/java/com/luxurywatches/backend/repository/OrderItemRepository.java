package com.luxurywatches.backend.repository;

import com.luxurywatches.backend.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    // === PHƯƠ- THỨC KIỂM TRA TỒN TẠI ===
    /**
     * Đây là một "Derived Exists Query". Spring Data JPA sẽ tự động tạo ra một câu
     * truy vấn
     * rất hiệu quả (thường là "SELECT COUNT(*) ... > 0") để kiểm tra xem có bất kỳ
     * bản ghi nào khớp với điều kiện hay không, mà không cần phải tải toàn bộ dữ
     * liệu về.
     *
     * Mục đích nghiệp vụ: Đây là một quy tắc an toàn. Trước khi cho phép admin xóa
     * một sản phẩm,
     * hệ thống nên kiểm tra xem sản phẩm đó đã từng được bán trong bất kỳ đơn hàng
     * nào chưa.
     * Nếu sản phẩm đã nằm trong lịch sử bán hàng (tức là tồn tại trong bảng
     * order_items),
     * thì không nên xóa nó để bảo toàn dữ liệu lịch sử.
     * Phương thức này trả về true nếu sản phẩm đã từng được bán, và false nếu chưa.
     *
     * @param productId ID của sản phẩm cần kiểm tra.
     * @return true nếu sản phẩm có tồn tại trong bất kỳ OrderItem nào, ngược lại
     *         false.
     */
    boolean existsByProductId(Long productId);
}
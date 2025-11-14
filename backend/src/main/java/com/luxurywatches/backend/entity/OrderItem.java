// File này nằm trong package entity, định nghĩa đối tượng OrderItem (Mục trong đơn hàng).
package com.luxurywatches.backend.entity;

// Import các thư viện cần thiết.
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

// @Entity: Đánh dấu đây là một Entity.
@Entity
// @Table: Ánh xạ class này với bảng "order_items" trong CSDL.
// Bảng này chứa thông tin chi tiết về từng sản phẩm trong mỗi đơn hàng đã được
// xác nhận.
@Table(name = "order_items")
@Getter
@Setter
public class OrderItem {

    // @Id, @GeneratedValue: Định nghĩa khóa chính "id" cho mỗi mục trong đơn hàng.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @ManyToOne: Thiết lập quan hệ nhiều-một.
    // Ý nghĩa: Nhiều OrderItem thuộc về một Order (một đơn hàng).
    // fetch = FetchType.LAZY: Tối ưu hiệu năng, chỉ tải thông tin của Order khi
    // cần.
    @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn: Tạo cột khóa ngoại "order_id" để liên kết tới đơn hàng chứa nó.
    // nullable = false: Bắt buộc mỗi OrderItem phải thuộc về một Order.
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // @ManyToOne: Thiết lập quan hệ nhiều-một.
    // Ý nghĩa: Nhiều OrderItem (từ các đơn hàng khác nhau) có thể cùng tham chiếu
    // đến một Product.
    // fetch = FetchType.LAZY: Tối ưu hiệu năng.
    @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn: Tạo cột khóa ngoại "product_id" để liên kết tới sản phẩm đã được
    // mua.
    // nullable = false: Bắt buộc phải có thông tin sản phẩm.
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    // @Column: Lưu số lượng sản phẩm đã được mua trong mục này.
    @Column(nullable = false)
    private int quantity;

    // === THUỘC TÍNH QUAN TRỌNG NHẤT ===
    // @Column: Lưu lại giá của một đơn vị sản phẩm TẠI THỜI ĐIỂM MUA HÀNG.
    // Đây là một quyết định thiết kế cực kỳ quan trọng. Giá sản phẩm trong bảng
    // "products" có thể thay đổi
    // (ví dụ: khuyến mãi, tăng giá), nhưng giá trong một đơn hàng đã hoàn tất thì
    // phải được giữ nguyên.
    // Việc lưu lại giá ở đây đảm bảo tính toàn vẹn và chính xác của lịch sử giao
    // dịch.
    @Column(nullable = false)
    private double price; // Lưu lại giá tại thời điểm mua
}
// File này nằm trong package entity, định nghĩa đối tượng Order (Đơn hàng).
package com.luxurywatches.backend.entity;

// Import các thư viện cần thiết.
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime; // Dùng để lưu trữ ngày giờ một cách chính xác.
import java.util.ArrayList;
import java.util.List;

// @Entity: Đánh dấu đây là một Entity.
@Entity
// @Table: Ánh xạ class này với bảng "orders" trong CSDL.
@Table(name = "orders")
// @Getter, @Setter: Annotation của Lombok để tự động tạo getter/setter.
@Getter
@Setter
public class Order {

    // @Id, @GeneratedValue: Định nghĩa khóa chính "id" cho mỗi đơn hàng.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @ManyToOne: Thiết lập quan hệ nhiều-một.
    // Ý nghĩa: Nhiều đơn hàng (Order) có thể thuộc về một người dùng (User).
    // fetch = FetchType.LAZY: Tối ưu hiệu năng, chỉ tải thông tin User khi thực sự
    // cần.
    @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn: Tạo cột khóa ngoại "user_id" trong bảng "orders" để liên kết với
    // người dùng đã đặt hàng.
    // nullable = false: Một đơn hàng bắt buộc phải có người đặt.
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // @Column: Ánh xạ thuộc tính này với cột trong CSDL.
    // nullable = false: Ngày đặt hàng là thông tin bắt buộc.
    @Column(nullable = false)
    private LocalDateTime orderDate; // Lưu lại chính xác thời điểm đơn hàng được tạo.

    // @Enumerated: Dùng để chỉ cho JPA cách lưu trữ một kiểu dữ liệu Enum (liệt kê)
    // xuống CSDL.
    // EnumType.STRING: Lưu giá trị của Enum dưới dạng chuỗi (ví dụ: "PENDING",
    // "SHIPPED", "DELIVERED").
    // Đây là cách làm tốt nhất, vì nó dễ đọc trong CSDL và an toàn hơn
    // EnumType.ORDINAL (lưu dưới dạng số 0, 1, 2).
    @Enumerated(EnumType.STRING)
    // length = 20: Giới hạn độ dài của cột trong CSDL.
    @Column(length = 20, nullable = false)
    private OrderStatus status; // Lưu trạng thái hiện tại của đơn hàng.

    // === PHẦN QUAN TRỌNG: LƯU TRỮ GIÁ TẠI THỜI ĐIỂM MUA HÀNG ===
    // Các trường này "chụp lại" giá trị từ giỏ hàng tại thời điểm thanh toán.
    // Điều này cực kỳ quan trọng vì giá sản phẩm có thể thay đổi trong tương lai,
    // nhưng giá của một đơn hàng đã đặt thì phải được giữ nguyên.

    @Column(nullable = false)
    private Double subtotal; // Tổng tiền hàng (chưa thuế)

    @Column(nullable = false)
    private Double vatAmount; // Tiền thuế

    @Column(nullable = false)
    private Double finalTotalAmount; // Tổng cộng cuối cùng khách hàng đã trả
    // =============================

    // Một cột đơn giản để lưu địa chỉ giao hàng của đơn hàng này.
    private String shippingAddress;

    // @OneToMany: Thiết lập quan hệ một-nhiều.
    // Ý nghĩa: Một đơn hàng (Order) có nhiều mục hàng (OrderItem).
    // mappedBy = "order": Mối quan hệ này được quản lý bởi thuộc tính "order" trong
    // class OrderItem.
    // cascade = CascadeType.ALL: Khi bạn lưu hoặc xóa một Order, tất cả các
    // OrderItem liên quan cũng sẽ được lưu/xóa theo.
    // orphanRemoval = true: Nếu một OrderItem bị xóa khỏi danh sách này, nó cũng sẽ
    // bị xóa khỏi CSDL.
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();

    // Đây là một phương thức trợ giúp (helper method) rất hữu ích.
    // Nó không chỉ thêm một item vào danh sách, mà còn đảm bảo mối quan hệ hai
    // chiều được thiết lập đúng.
    public void addOrderItem(OrderItem item) {
        // Thêm item vào danh sách các item của đơn hàng này.
        orderItems.add(item);
        // Đồng thời, đặt tham chiếu ngược từ item về chính đơn hàng này (this).
        // Điều này giúp JPA quản lý mối quan hệ hai chiều một cách nhất quán.
        item.setOrder(this);
    }
}
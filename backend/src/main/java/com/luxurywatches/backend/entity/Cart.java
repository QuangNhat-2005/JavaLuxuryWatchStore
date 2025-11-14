// Package này định nghĩa nơi chứa các lớp Entity, là các lớp đại diện cho các bảng trong cơ sở dữ liệu.
package com.luxurywatches.backend.entity;

// Import các thư viện cần thiết từ Jakarta Persistence API (JPA) để làm việc với cơ sở dữ liệu.
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

// Annotation @Entity báo cho Spring Boot biết rằng class này là một Entity.
// Mỗi đối tượng của class Cart sẽ tương ứng với một hàng trong bảng cơ sở dữ liệu.
@Entity
// Annotation @Table chỉ định tên của bảng trong cơ sở dữ liệu mà Entity này sẽ ánh xạ tới.
// Trong trường hợp này, tên bảng là "carts".
@Table(name = "carts")
public class Cart {

    // @Id đánh dấu trường này là khóa chính (primary key) của bảng.
    @Id
    // @GeneratedValue chỉ định cách khóa chính được sinh ra.
    // strategy = GenerationType.IDENTITY nghĩa là giá trị ID sẽ được tự động tạo và tăng bởi cơ sở dữ liệu.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @OneToOne thiết lập mối quan hệ một-một: một giỏ hàng (Cart) chỉ thuộc về một người dùng (User).
    @OneToOne
    // @JoinColumn chỉ định cột trong bảng "carts" dùng để liên kết với bảng "users".
    // Cột này sẽ có tên là "user_id".
    // nullable = false nghĩa là mỗi giỏ hàng bắt buộc phải liên kết với một người dùng, không được để trống.
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // @OneToMany thiết lập mối quan hệ một-nhiều: một giỏ hàng (Cart) có thể chứa nhiều sản phẩm trong giỏ hàng (CartItem).
    // mappedBy = "cart" chỉ ra rằng mối quan hệ này được quản lý bởi thuộc tính "cart" trong class CartItem.
    // Điều này giúp JPA biết rằng khóa ngoại (foreign key) nằm ở bảng của CartItem.
    // cascade = CascadeType.ALL: Khi một hành động (như lưu, xóa) được thực hiện trên Cart,
    // hành động tương tự cũng sẽ được áp dụng cho tất cả các CartItem liên quan trong danh sách này.
    // orphanRemoval = true: Nếu một CartItem bị xóa khỏi danh sách "items" này (ví dụ: user xóa sản phẩm khỏi giỏ),
    // thì nó cũng sẽ tự động bị xóa khỏi cơ sở dữ liệu.
    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> items = new ArrayList<>();

    // === CÁC TRƯỜNG LƯU TRỮ THÔNG TIN VỀ GIÁ ===

    // @Column ánh xạ thuộc tính này với một cột trong bảng.
    // Cột này dùng để lưu tổng tiền của các sản phẩm, chưa tính thuế và các chi phí khác.
    @Column(name = "subtotal")
    private double subtotal; // Tổng tiền hàng (chưa thuế)

    // Cột này dùng để lưu số tiền thuế VAT được tính toán.
    @Column(name = "vat_amount")
    private double vatAmount; // Tiền thuế

    // Cột này dùng để lưu tổng số tiền cuối cùng mà người dùng phải trả (tổng tiền hàng + thuế).
    @Column(name = "final_total_price")
    private double finalTotalPrice; // Tổng cộng cuối cùng
    // =============================

    // Dưới đây là các phương thức Getters và Setters.
    // Đây là các phương thức công khai để các lớp khác có thể truy cập hoặc thay đổi giá trị của các thuộc tính riêng tư (private) một cách an toàn.
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public void setItems(List<CartItem> items) {
        this.items = items;
    }

    // === GETTER VÀ SETTER CHO CÁC TRƯỜNG GIÁ MỚI ===
    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getVatAmount() {
        return vatAmount;
    }

    public void setVatAmount(double vatAmount) {
        this.vatAmount = vatAmount;
    }

    public double getFinalTotalPrice() {
        return finalTotalPrice;
    }

    public void setFinalTotalPrice(double finalTotalPrice) {
        this.finalTotalPrice = finalTotalPrice;
    }
    // =============================
}
// File này cũng nằm trong package entity, cho thấy nó là một đối tượng được ánh xạ tới cơ sở dữ liệu.
package com.luxurywatches.backend.entity;

// Import các annotation cần thiết của JPA.
import jakarta.persistence.*;

// @Entity đánh dấu class này là một Entity.
@Entity
// @Table chỉ định class này sẽ được ánh xạ vào bảng có tên là "cart_items".
// Bảng này chứa thông tin chi tiết về từng sản phẩm có trong mỗi giỏ hàng.
@Table(name = "cart_items")
public class CartItem {

    // @Id và @GeneratedValue định nghĩa khóa chính "id" cho bảng "cart_items".
    // Mỗi mục trong giỏ hàng (ví dụ: 5 chiếc đồng hồ A, 2 chiếc đồng hồ B) sẽ có
    // một ID duy nhất.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- MỐI QUAN HỆ QUAN TRỌNG ---

    // @ManyToOne: Thiết lập mối quan hệ nhiều-một.
    // Ý nghĩa: Nhiều "CartItem" (nhiều sản phẩm trong giỏ) thuộc về một "Cart" (một
    // giỏ hàng).
    @ManyToOne
    // @JoinColumn: Chỉ định cột khóa ngoại trong bảng "cart_items".
    // Cột "cart_id" sẽ được tạo ra để lưu ID của giỏ hàng mà mục này thuộc về.
    // nullable = false: Bắt buộc mỗi CartItem phải thuộc về một Cart, không được để
    // trống.
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    // @ManyToOne: Tương tự, thiết lập mối quan hệ nhiều-một.
    // Ý nghĩa: Nhiều "CartItem" (có thể ở trong các giỏ hàng khác nhau) có thể cùng
    // trỏ đến một "Product" (một sản phẩm).
    // Ví dụ: Cả bạn và tôi đều thêm cùng một chiếc đồng hồ vào giỏ hàng của riêng
    // mình.
    @ManyToOne
    // @JoinColumn: Tạo ra cột khóa ngoại "product_id".
    // Cột này lưu ID của sản phẩm được thêm vào giỏ.
    // nullable = false: Bắt buộc mỗi CartItem phải liên kết với một Product.
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    // @Column: Ánh xạ thuộc tính "quantity" với cột "quantity" trong bảng.
    // nullable = false: Số lượng sản phẩm không được để trống.
    // Thuộc tính này lưu số lượng của sản phẩm cụ thể trong giỏ hàng.
    // Ví dụ: người dùng muốn mua 2 chiếc của cùng một sản phẩm.
    @Column(nullable = false)
    private int quantity;

    // --- GETTERS AND SETTERS ---
    // Các phương thức công khai để lấy và đặt giá trị cho các thuộc tính private ở
    // trên.
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Cart getCart() {
        return cart;
    }

    public void setCart(Cart cart) {
        this.cart = cart;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
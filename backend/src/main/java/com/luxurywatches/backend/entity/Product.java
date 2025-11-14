// File này nằm trong package entity, định nghĩa đối tượng Product (Sản phẩm).
package com.luxurywatches.backend.entity;

// Import các thư viện cần thiết.
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

// @Entity: Đánh dấu đây là một Entity.
@Entity
// @Table: Ánh xạ class này với bảng "products" trong CSDL.
@Table(name = "products")
// @Getter, @Setter: Annotation của Lombok để tự động tạo getter/setter, giúp
// code gọn gàng.
@Getter
@Setter
public class Product {

    // @Id, @GeneratedValue: Định nghĩa khóa chính "id" cho mỗi sản phẩm, tự động
    // tăng.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @Column: Ánh xạ thuộc tính với cột trong bảng.
    // nullable = false: Tên sản phẩm là bắt buộc.
    @Column(nullable = false)
    private String name;

    // length = 2000: Chỉ định độ dài tối đa của cột trong CSDL.
    // Phù hợp để lưu một đoạn mô tả dài cho sản phẩm.
    @Column(length = 2000)
    private String description;

    // nullable = false: Giá sản phẩm là bắt buộc.
    @Column(nullable = false)
    private double price;

    // Thuộc tính này lưu số lượng sản phẩm còn lại trong kho.
    // Rất quan trọng cho việc kiểm tra trước khi cho phép người dùng thêm vào giỏ
    // hàng hoặc đặt hàng.
    private int stockQuantity;

    // Thuộc tính này lưu đường dẫn (path) hoặc URL của hình ảnh sản phẩm.
    private String imageUrl;

    // @ManyToOne: Thiết lập quan hệ nhiều-một.
    // Ý nghĩa: Nhiều sản phẩm (Product) có thể thuộc về một danh mục (Category).
    // fetch = FetchType.LAZY: Một kỹ thuật tối ưu hiệu năng quan trọng.
    // Thông tin của Category sẽ chỉ được tải từ CSDL khi được truy cập đến,
    // giúp giảm tải cho ứng dụng khi chỉ cần lấy thông tin cơ bản của sản phẩm.
    @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn: Tạo cột khóa ngoại "category_id" trong bảng "products".
    // nullable = false: Bắt buộc mỗi sản phẩm phải thuộc về một danh mục.
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    // === PHẦN CONSTRUCTORS ===
    // Constructor (hàm khởi tạo) không có tham số.
    // Đây là yêu cầu bắt buộc của JPA/Hibernate để có thể tạo đối tượng Entity khi
    // lấy dữ liệu từ CSDL.
    public Product() {
    }

    // Constructor đầy đủ tham số.
    // Đây là một constructor tiện ích, rất hữu dụng khi bạn cần tạo một đối tượng
    // Product mới với đầy đủ thông tin.
    // Ví dụ: khi bạn dùng DataSeeder để tạo dữ liệu mẫu cho ứng dụng, constructor
    // này sẽ giúp code của bạn ngắn gọn hơn.
    public Product(String name, String description, double price, int stockQuantity, String imageUrl,
            Category category) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.imageUrl = imageUrl;
        this.category = category;
    }
    // =================================
}
// File này nằm trong package entity, định nghĩa đối tượng Category tương ứng với bảng trong CSDL.
package com.luxurywatches.backend.entity;

// Import các thư viện cần thiết.
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// @Entity: Đánh dấu đây là một class Entity.
@Entity
// @Table: Ánh xạ class này với bảng "categories" trong CSDL.
@Table(name = "categories")
// @Getter và @Setter: Đây là các annotation của thư viện Lombok.
// Chúng tự động tạo ra các phương thức getter (ví dụ: getId(), getName()) và
// setter (ví dụ: setId(), setName())
// cho tất cả các thuộc tính trong class. Giúp code của bạn ngắn gọn và sạch sẽ
// hơn rất nhiều.
@Getter
@Setter
public class Category {

    // @Id, @GeneratedValue: Định nghĩa khóa chính "id", tự động tăng.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @Column: Ánh xạ thuộc tính "name" với cột "name" trong bảng.
    // nullable = false: Tên danh mục không được để trống.
    // unique = true: Tên của mỗi danh mục phải là duy nhất, không thể có 2 danh mục
    // trùng tên.
    @Column(nullable = false, unique = true)
    private String name;

    // === PHẦN QUAN TRỌNG: CẤU TRÚC DANH MỤC CHA-CON ===
    // Phần này cho phép bạn tạo ra các danh mục đa cấp, ví dụ: "Đồng hồ" -> "Đồng
    // hồ nam" -> "Rolex".

    // @ManyToOne: Thiết lập quan hệ nhiều-một với chính nó.
    // Ý nghĩa: Nhiều danh mục con (children) có thể thuộc về một danh mục cha
    // (parent).
    // fetch = FetchType.LAZY: Đây là một kỹ thuật tối ưu hiệu năng rất quan trọng.
    // Nó có nghĩa là thông tin của danh mục "parent" sẽ chỉ được tải từ CSDL khi
    // bạn thực sự cần đến nó
    // (ví dụ: gọi hàm getParent()). Nếu không, nó sẽ không tải, giúp giảm số lượng
    // truy vấn đến CSDL.
    @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn: Tạo ra một cột "parent_id" trong chính bảng "categories".
    // Cột này sẽ lưu ID của danh mục cha. Nếu một danh mục không có cha (là danh
    // mục gốc), giá trị này sẽ là NULL.
    @JoinColumn(name = "parent_id")
    private Category parent;

    // @OneToMany: Thiết lập quan hệ một-nhiều với chính nó.
    // Ý nghĩa: Một danh mục cha (parent) có thể có nhiều danh mục con (children).
    // mappedBy = "parent": Chỉ cho JPA biết rằng mối quan hệ này đã được quản lý
    // bởi thuộc tính "parent" ở trên.
    // Điều này ngăn JPA tạo ra một bảng trung gian không cần thiết.
    // cascade = CascadeType.ALL: Nếu bạn xóa một danh mục cha, tất cả các danh mục
    // con của nó cũng sẽ bị xóa theo.
    // fetch = FetchType.LAZY: Tương tự như trên, danh sách các danh mục con sẽ chỉ
    // được tải khi cần.
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Category> children = new HashSet<>();
    // ============================================

    // @OneToMany: Thiết lập quan hệ một-nhiều với Product.
    // Ý nghĩa: Một danh mục (Category) có thể chứa nhiều sản phẩm (Product).
    // mappedBy = "category": Chỉ ra rằng mối quan hệ này được quản lý bởi thuộc
    // tính "category" trong class Product.
    // cascade = CascadeType.ALL: Các hành động trên Category (như xóa) sẽ ảnh hưởng
    // đến các Product liên quan.
    // orphanRemoval = true: Nếu một sản phẩm bị xóa khỏi danh sách "products" này,
    // nó cũng sẽ bị xóa khỏi CSDL.
    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Product> products;

    // Constructor không tham số là bắt buộc đối với các Entity của JPA.
    public Category() {
    }

    // Constructor tiện ích để tạo nhanh một đối tượng Category chỉ với tên.
    public Category(String name) {
        this.name = name;
    }
}
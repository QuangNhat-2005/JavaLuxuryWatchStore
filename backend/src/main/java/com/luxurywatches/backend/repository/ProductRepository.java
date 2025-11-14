// Package repository chứa các interface truy cập dữ liệu.
package com.luxurywatches.backend.repository;

import com.luxurywatches.backend.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor; // <-- IMPORT QUAN TRỌNG

import java.util.List;

// === ĐIỂM QUAN TRỌNG NHẤT ===
// Interface này kế thừa TỪ CẢ HAI interface khác:
// 1. JpaRepository<Product, Long>: Cung cấp các phương thức CRUD cơ bản (save, findById, findAll, delete...).
// 2. JpaSpecificationExecutor<Product>: Đây là phần "nâng cao". Nó cung cấp các phương thức để thực thi các truy vấn ĐỘNG.
//    Nó cho phép bạn xây dựng các điều kiện truy vấn (WHERE clause) một cách linh hoạt trong code Java,
//    thay vì phải viết cứng các câu query. Đây là nền tảng cho chức năng "Tìm kiếm/lọc nâng cao".
//    Nó sẽ làm việc trực tiếp với file "ProductSpecification.java" mà bạn sắp gửi.
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    // === PHƯƠNG THỨC TRUY VẤN TỰ ĐỘNG (DERIVED QUERY METHOD) ===
    // Spring Data JPA sẽ tự động tạo câu lệnh SQL dựa trên tên của phương thức này.
    // Cách nó phân tích tên:
    // - findBy...: Bắt đầu một truy vấn.
    // - CategoryId: Tìm kiếm dựa trên thuộc tính "id" của đối tượng "category" bên
    // trong Product.
    // - In: Chỉ định rằng câu lệnh sẽ là "WHERE category_id IN (...)".
    //
    // Mục đích thực tế:
    // Phương thức này rất hữu ích khi bạn muốn tìm tất cả sản phẩm thuộc về một
    // danh sách các danh mục.
    // Ví dụ: Khi người dùng click vào danh mục cha "Đồng hồ nam", bạn có thể lấy ID
    // của "Đồng hồ nam"
    // và tất cả các danh mục con của nó (Rolex, Omega...), sau đó truyền danh sách
    // ID đó vào đây
    // để lấy ra tất cả sản phẩm liên quan trong một lần truy vấn duy nhất.
    List<Product> findByCategoryIdIn(List<Long> categoryIds);
}
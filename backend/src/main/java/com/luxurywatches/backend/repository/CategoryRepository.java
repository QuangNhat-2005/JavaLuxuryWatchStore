// Package repository chứa các interface truy cập dữ liệu.
package com.luxurywatches.backend.repository;

import com.luxurywatches.backend.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// @Repository: Đánh dấu đây là một Spring Bean, chịu trách nhiệm truy cập CSDL cho Category.
@Repository
// Kế thừa JpaRepository<Category, Long>:
// Cung cấp ngay lập tức tất cả các phương thức CRUD cơ bản cho entity Category
// (có khóa chính kiểu Long)
// mà không cần viết thêm bất kỳ code nào.
// Ví dụ: save(), findById(), findAll(), delete()...
public interface CategoryRepository extends JpaRepository<Category, Long> {
    // Interface này hiện tại không cần định nghĩa thêm bất kỳ phương thức tùy chỉnh
    // nào.
    // Tất cả các thao tác cần thiết cho việc quản lý danh mục (thêm, sửa, xóa, tìm
    // theo ID)
    // đều đã được JpaRepository cung cấp sẵn.
    // Điều này cho thấy sự hiệu quả của việc sử dụng Spring Data JPA.
}
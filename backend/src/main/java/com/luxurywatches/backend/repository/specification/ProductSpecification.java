// Package này thường được tạo ra để chứa các lớp Specification, giúp tổ chức code tốt hơn.
package com.luxurywatches.backend.repository.specification;

import com.luxurywatches.backend.entity.Product;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

// @Component: Đánh dấu lớp này là một Spring Bean.
// Điều này cho phép Spring quản lý nó và bạn có thể tiêm (inject) nó vào các lớp khác,
// ví dụ như ProductService, để sử dụng.
@Component
public class ProductSpecification {

    /**
     * Đây là phương thức chính, nó xây dựng một đối tượng Specification<Product>
     * dựa trên các tiêu chí tìm kiếm/lọc được cung cấp.
     *
     * @param keyword    Từ khóa tìm kiếm trong tên hoặc mô tả.
     * @param categoryId ID của danh mục để lọc.
     * @param minPrice   Giá tối thiểu.
     * @param maxPrice   Giá tối đa.
     * @return Một đối tượng Specification chứa tất cả các logic truy vấn.
     */
    public Specification<Product> findByCriteria(
            String keyword, Long categoryId, Double minPrice, Double maxPrice) {

        // Specification là một interface. Ở đây, ta dùng cú pháp lambda của Java 8
        // để cung cấp một implementation cho phương thức duy nhất của nó.
        // Phương thức này nhận 3 tham số từ JPA:
        // - root: Đại diện cho đối tượng gốc của truy vấn (trong trường hợp này là
        // Product). Dùng để truy cập các thuộc tính như 'name', 'price'.
        // - query: Đại diện cho toàn bộ câu truy vấn, ít được dùng trong các
        // specification đơn giản.
        // - criteriaBuilder: Là "nhà máy" (factory) để xây dựng các thành phần của câu
        // truy vấn (điều kiện WHERE, hàm, ...).
        return (root, query, criteriaBuilder) -> {

            // Tạo một danh sách để chứa tất cả các điều kiện (Predicate).
            // Một Predicate tương đương với một điều kiện trong mệnh đề WHERE của SQL.
            List<Predicate> predicates = new ArrayList<>();

            // 1. Xây dựng điều kiện tìm kiếm theo keyword (nếu người dùng có nhập)
            if (keyword != null && !keyword.trim().isEmpty()) {
                // Tạo điều kiện "name LIKE '%keyword%'"
                // criteriaBuilder.lower: Chuyển cả cột 'name' và keyword về chữ thường để tìm
                // kiếm không phân biệt hoa/thường.
                Predicate namePredicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("name")),
                        "%" + keyword.toLowerCase() + "%");
                // Tạo điều kiện "description LIKE '%keyword%'"
                Predicate descriptionPredicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("description")),
                        "%" + keyword.toLowerCase() + "%");

                // Kết hợp 2 điều kiện trên bằng logic OR.
                // Tức là: WHERE (... name LIKE ... OR ... description LIKE ...)
                predicates.add(criteriaBuilder.or(namePredicate, descriptionPredicate));
            }

            // 2. Xây dựng điều kiện lọc theo categoryId (nếu người dùng có chọn)
            if (categoryId != null) {
                // Tạo điều kiện "category_id = ?"
                // root.get("category").get("id"): Đi từ Product -> lấy object Category -> lấy
                // thuộc tính 'id' của Category.
                // JPA sẽ tự động hiểu và tạo ra câu lệnh JOIN cần thiết.
                predicates.add(criteriaBuilder.equal(root.get("category").get("id"), categoryId));
            }

            // 3. Xây dựng điều kiện lọc theo giá tối thiểu (nếu người dùng có nhập)
            if (minPrice != null) {
                // Tạo điều kiện "price >= minPrice"
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("price"), minPrice));
            }

            // 4. Xây dựng điều kiện lọc theo giá tối đa (nếu người dùng có nhập)
            if (maxPrice != null) {
                // Tạo điều kiện "price <= maxPrice"
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("price"), maxPrice));
            }

            // === BƯỚC CUỐI CÙNG: KẾT HỢP TẤT CẢ CÁC ĐIỀU KIỆN ===
            // Dùng criteriaBuilder.and() để nối tất cả các Predicate trong danh sách với
            // nhau bằng logic AND.
            // Ví dụ: WHERE (điều kiện keyword) AND (điều kiện category) AND (điều kiện giá)
            // toArray(new Predicate[0]) là cú pháp chuẩn để chuyển một List thành một Array
            // trong Java.
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
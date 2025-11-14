// Package này chứa các interface Repository, là lớp chịu trách nhiệm truy cập dữ liệu.
package com.luxurywatches.backend.repository;

// Import các class cần thiết.
import com.luxurywatches.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional; // Import Optional để xử lý khả năng không tìm thấy kết quả.

// @Repository: Đây là một annotation của Spring, đánh dấu interface này là một Spring Bean.
// Nó nói cho Spring biết rằng đây là một thành phần chịu trách nhiệm cho việc truy cập CSDL.
// Spring cũng sẽ tự động dịch các ngoại lệ của CSDL (ví dụ: SQLException) thành các ngoại lệ của Spring (DataAccessException), giúp việc xử lý lỗi nhất quán hơn.
@Repository
// === ĐIỂM QUAN TRỌNG NHẤT ===
// "interface UserRepository extends JpaRepository<User, Long>"
// 1. "interface": Bạn chỉ cần định nghĩa một interface, không cần viết một
// class implement nó. Spring Data JPA sẽ tự động tạo ra một class implement
// interface này lúc runtime. Đây chính là "phép màu".
// 2. "extends JpaRepository": Bằng cách kế thừa JpaRepository, interface
// UserRepository của bạn ngay lập tức có được rất nhiều phương thức CRUD
// (Create, Read, Update, Delete) dựng sẵn mà không cần viết một dòng code nào.
// Ví dụ: save(), findById(), findAll(), deleteById(), count(), ...
// 3. "<User, Long>":
// - User: Chỉ định rằng repository này làm việc với entity "User".
// - Long: Chỉ định rằng kiểu dữ liệu của khóa chính (@Id) trong entity "User"
// là "Long".
public interface UserRepository extends JpaRepository<User, Long> {

    // === PHƯƠNG THỨC TRUY VẤN TỰ ĐỘNG (DERIVED QUERY METHOD) ===
    // Đây là một tính năng cực kỳ mạnh mẽ khác của Spring Data JPA.
    // Bạn chỉ cần đặt tên phương thức theo một quy ước nhất định, Spring sẽ tự động
    // hiểu và sinh ra câu lệnh SQL/JPQL tương ứng.
    // Quy ước ở đây là: "findBy" + "TênThuộcTính" (viết hoa chữ cái đầu).
    // -> Spring sẽ tự tạo ra câu truy vấn tương đương: "SELECT u FROM User u WHERE
    // u.username = ?1"
    //
    // "Optional<User>": Việc trả về một "Optional" là một good practice trong Java
    // hiện đại.
    // Thay vì trả về "null" nếu không tìm thấy user (dễ gây ra lỗi
    // NullPointerException),
    // nó trả về một đối tượng Optional. Đối tượng này có thể chứa hoặc không chứa
    // một User.
    // Điều này buộc lập trình viên phải xử lý trường hợp không tìm thấy kết quả một
    // cách tường minh và an toàn hơn.
    Optional<User> findByUsername(String username);
}
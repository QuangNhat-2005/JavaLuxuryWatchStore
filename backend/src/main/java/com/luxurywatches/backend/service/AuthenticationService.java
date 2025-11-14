package com.luxurywatches.backend.service;

import com.luxurywatches.backend.dto.JwtAuthenticationResponse;
import com.luxurywatches.backend.dto.SignInRequest;
import com.luxurywatches.backend.dto.SignUpRequest;
import com.luxurywatches.backend.entity.Role;
import com.luxurywatches.backend.entity.User;
import com.luxurywatches.backend.repository.UserRepository;
import com.luxurywatches.backend.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {
    // === CÁC THÀNH PHẦN PHỤ THUỘC (DEPENDENCIES) ===
    // Service này cần sự phối hợp của nhiều thành phần khác để hoạt động.

    private final UserRepository userRepository; // Để tương tác với CSDL của User.
    private final PasswordEncoder passwordEncoder; // Để mã hóa mật khẩu.
    private final JwtService jwtService; // Để tạo và quản lý JWT token.
    private final AuthenticationManager authenticationManager; // "Bộ não" xác thực của Spring Security.

    // === CONSTRUCTOR INJECTION (BEST PRACTICE) ===
    // Thay vì dùng @Autowired trên từng trường, việc inject qua constructor là một
    // best practice vì:
    // 1. Nó làm cho các dependency trở nên rõ ràng.
    // 2. Nó đảm bảo đối tượng AuthenticationService không thể được tạo ra nếu thiếu
    // bất kỳ dependency nào.
    // 3. Dễ dàng hơn cho việc viết Unit Test.
    public AuthenticationService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService,
            AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    /**
     * Xử lý logic đăng ký người dùng mới.
     * 
     * @param request DTO chứa thông tin đăng ký từ client.
     * @return Entity User đã được lưu vào CSDL.
     */
    public User signup(SignUpRequest request) {
        // 1. Tạo một đối tượng User mới.
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());

        // 2. MÃ HÓA MẬT KHẨU - BƯỚC BẢO MẬT QUAN TRỌNG NHẤT.
        // Tuyệt đối không bao giờ lưu mật khẩu dạng plain text vào CSDL.
        // passwordEncoder.encode() sẽ dùng thuật toán (ví dụ: BCrypt) để băm mật khẩu
        // thành một chuỗi không thể dịch ngược.
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // 3. Gán vai trò mặc định cho người dùng mới là USER.
        user.setRole(Role.USER);

        // 4. Lưu người dùng mới vào CSDL.
        return userRepository.save(user);
    }

    /**
     * Xử lý logic đăng nhập và trả về JWT token.
     * 
     * @param request DTO chứa username và password từ client.
     * @return Một DTO chứa JWT token.
     */
    public JwtAuthenticationResponse signin(SignInRequest request) {
        // 1. XÁC THỰC NGƯỜI DÙNG - Bước cốt lõi.
        // Ta ủy quyền cho AuthenticationManager của Spring Security để làm việc này.
        // Nó sẽ tự động:
        // a. Tìm user dựa trên username (sử dụng UserDetailsService mà bạn đã cấu
        // hình).
        // b. Lấy mật khẩu đã mã hóa từ CSDL.
        // c. Dùng PasswordEncoder để so sánh mật khẩu người dùng nhập vào với mật khẩu
        // đã mã hóa.
        // d. Nếu không khớp, nó sẽ ném ra một AuthenticationException và luồng xử lý sẽ
        // dừng lại.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        // 2. NẾU XÁC THỰC THÀNH CÔNG (tức là không có exception nào được ném ra):
        // Lấy lại thông tin đầy đủ của user từ CSDL.
        var user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password."));

        // 3. TẠO JWT TOKEN.
        // Dùng JwtService để tạo ra một token chứa thông tin của user vừa đăng nhập
        // thành công.
        var jwt = jwtService.generateToken(user);

        // 4. ĐÓNG GÓI VÀ TRẢ VỀ TOKEN.
        // Token này sẽ được gửi về cho client (frontend).
        JwtAuthenticationResponse response = new JwtAuthenticationResponse();
        response.setToken(jwt);
        return response;
    }
}
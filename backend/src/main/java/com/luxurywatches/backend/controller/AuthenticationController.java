package com.luxurywatches.backend.controller;

import com.luxurywatches.backend.dto.JwtAuthenticationResponse;
import com.luxurywatches.backend.dto.SignInRequest;
import com.luxurywatches.backend.dto.SignUpRequest;
import com.luxurywatches.backend.service.AuthenticationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// @RestController: Đây là một annotation kết hợp của @Controller và @ResponseBody.
// Nó báo cho Spring biết rằng class này là một RESTful Controller.
// Mọi phương thức trong class này sẽ tự động trả về dữ liệu (thường là JSON), chứ không phải một view (trang HTML).
@RestController
// @RequestMapping("/api/auth"): Định nghĩa một URL cơ sở cho tất cả các
// endpoint trong controller này.
// Mọi request đến controller này đều phải bắt đầu bằng "/api/auth".
// Ví dụ: /api/auth/signup, /api/auth/signin.
@RequestMapping("/api/auth")
public class AuthenticationController {

    // Controller phụ thuộc vào Service để thực hiện logic nghiệp vụ.
    private final AuthenticationService authenticationService;

    // Sử dụng Constructor Injection (một best practice) để tiêm
    // AuthenticationService.
    // Spring sẽ tự động cung cấp một instance của AuthenticationService cho
    // controller này.
    public AuthenticationController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    /**
     * Endpoint xử lý yêu cầu đăng ký người dùng mới.
     * Nó lắng nghe các request HTTP POST đến "/api/auth/signup".
     */
    @PostMapping("/signup")
    // @RequestBody SignUpRequest request: Annotation này rất quan trọng.
    // Nó tự động chuyển đổi body của request (dạng JSON) thành một đối tượng Java
    // (SignUpRequest).
    // ResponseEntity<?>: Trả về một đối tượng ResponseEntity cho phép kiểm soát
    // toàn bộ HTTP response
    // (bao gồm status code, headers, và body). Dấu <?> nghĩa là body có thể là bất
    // kỳ kiểu gì.
    public ResponseEntity<?> signup(@RequestBody SignUpRequest request) {
        // Controller không tự xử lý logic. Nó gọi đến service tương ứng.
        // ResponseEntity.ok(...): Tạo ra một response với status code 200 OK
        // và body là kết quả trả về từ service.
        return ResponseEntity.ok(authenticationService.signup(request));
    }

    /**
     * Endpoint xử lý yêu cầu đăng nhập.
     * Nó lắng nghe các request HTTP POST đến "/api/auth/signin".
     */
    @PostMapping("/signin")
    public ResponseEntity<JwtAuthenticationResponse> signin(@RequestBody SignInRequest request) {
        // Tương tự, gọi đến service để xử lý logic đăng nhập và tạo token.
        // Kết quả (chứa JWT token) sẽ được gói trong một ResponseEntity với status 200
        // OK.
        return ResponseEntity.ok(authenticationService.signin(request));
    }
}
package com.luxurywatches.backend.controller;

import com.luxurywatches.backend.dto.AddItemToCartRequest;
import com.luxurywatches.backend.dto.CartDTO;
import com.luxurywatches.backend.entity.User; // Import User entity để Spring Security có thể inject.
import com.luxurywatches.backend.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    /**
     * Endpoint để thêm một sản phẩm vào giỏ hàng của người dùng đang đăng nhập.
     * Lắng nghe request POST đến "/api/cart/items".
     */
    @PostMapping("/items")
    // @PreAuthorize("isAuthenticated()"): Một quy tắc phân quyền của Spring
    // Security.
    // Nó đảm bảo rằng chỉ những người dùng đã đăng nhập (đã được xác thực)
    // mới có thể truy cập vào endpoint này. Nếu chưa đăng nhập, request sẽ bị từ
    // chối.
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CartDTO> addItemToCart(
            // === ĐIỂM QUAN TRỌNG NHẤT ===
            // @AuthenticationPrincipal User user: Đây là một tính năng cực kỳ mạnh mẽ của
            // Spring Security.
            // Sau khi JWT token được xác thực, Spring Security sẽ biết người dùng đang thực
            // hiện request là ai.
            // Annotation này sẽ tự động lấy đối tượng User (chính là đối tượng UserDetails
            // của bạn)
            // từ trong "Security Context" và tiêm nó vào làm tham số cho phương thức này.
            // Bạn không cần phải tự giải mã token hay lấy userId từ request body, rất an
            // toàn và tiện lợi.
            @AuthenticationPrincipal User user,
            @RequestBody AddItemToCartRequest request) {

        // Lấy ID từ đối tượng User đã được inject và gọi service.
        CartDTO cartDTO = cartService.addItemToCart(user.getId(), request);
        return ResponseEntity.ok(cartDTO);
    }

    /**
     * Endpoint để lấy thông tin giỏ hàng của người dùng đang đăng nhập.
     * Lắng nghe request GET đến "/api/cart".
     */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CartDTO> getCart(@AuthenticationPrincipal User user) {
        // Tương tự, chỉ cần lấy ID từ đối tượng User đã được inject.
        CartDTO cartDTO = cartService.getCartByUserId(user.getId());
        return ResponseEntity.ok(cartDTO);
    }

    /**
     * Endpoint để xóa một mục khỏi giỏ hàng của người dùng đang đăng nhập.
     * Lắng nghe request DELETE đến "/api/cart/items/{cartItemId}".
     */
    @DeleteMapping("/items/{cartItemId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CartDTO> removeItemFromCart(
            @AuthenticationPrincipal User user,
            @PathVariable Long cartItemId) {

        // Truyền cả userId và cartItemId xuống service.
        // Service sẽ dùng userId để kiểm tra xem người dùng có quyền xóa item này
        // không.
        CartDTO updatedCart = cartService.removeItemFromCart(user.getId(), cartItemId);
        return ResponseEntity.ok(updatedCart);
    }
}
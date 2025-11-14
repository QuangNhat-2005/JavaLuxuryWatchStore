package com.luxurywatches.backend.service;

import com.luxurywatches.backend.dto.AddItemToCartRequest;
import com.luxurywatches.backend.dto.CartDTO;

/**
 * Interface định nghĩa các chức năng cốt lõi của dịch vụ giỏ hàng.
 */
public interface CartService {

    /**
     * Thêm một sản phẩm vào giỏ hàng của người dùng.
     * Nếu sản phẩm đã có, tăng số lượng. Nếu chưa có, tạo mới.
     *
     * @param userId  ID của người dùng.
     * @param request DTO chứa ID sản phẩm và số lượng cần thêm.
     * @return Thông tin giỏ hàng sau khi đã cập nhật.
     */
    CartDTO addItemToCart(Long userId, AddItemToCartRequest request);

    /**
     * Lấy thông tin giỏ hàng của một người dùng.
     * Nếu người dùng chưa có giỏ hàng, một giỏ hàng mới sẽ được tự động tạo.
     *
     * @param userId ID của người dùng.
     * @return Thông tin giỏ hàng.
     */
    CartDTO getCartByUserId(Long userId);

    /**
     * Xóa một mục (CartItem) khỏi giỏ hàng của người dùng.
     *
     * @param userId     ID của người dùng (để kiểm tra quyền).
     * @param cartItemId ID của mục trong giỏ hàng cần xóa.
     * @return Thông tin giỏ hàng sau khi đã cập nhật.
     */
    CartDTO removeItemFromCart(Long userId, Long cartItemId);
}
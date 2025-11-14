package com.luxurywatches.backend.service;

import com.luxurywatches.backend.dto.AddItemToCartRequest;
import com.luxurywatches.backend.dto.CartDTO;
import com.luxurywatches.backend.dto.CartItemDTO;
import com.luxurywatches.backend.entity.Cart;
import com.luxurywatches.backend.entity.CartItem;
import com.luxurywatches.backend.entity.Product;
import com.luxurywatches.backend.entity.User;
import com.luxurywatches.backend.exception.ResourceNotFoundException;
import com.luxurywatches.backend.repository.CartItemRepository;
import com.luxurywatches.backend.repository.CartRepository;
import com.luxurywatches.backend.repository.ProductRepository;
import com.luxurywatches.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private CartItemRepository cartItemRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private UserRepository userRepository;

    // Tiêm giá trị thuế VAT từ file application.properties.
    // Giúp dễ dàng thay đổi mức thuế mà không cần sửa code.
    @Value("${app.vat-rate}")
    private double vatRate;

    @Override
    // @Transactional: Đảm bảo tất cả các thao tác CSDL trong phương thức này
    // (tìm, tạo, cập nhật) hoặc thành công hết, hoặc thất bại hết (rollback).
    @Transactional
    public CartDTO addItemToCart(Long userId, AddItemToCartRequest request) {
        // 1. Lấy thông tin sản phẩm cần thêm từ CSDL.
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Product not found with id: " + request.getProductId()));
        // 2. Lấy giỏ hàng của người dùng, hoặc tạo mới nếu chưa có.
        Cart cart = getOrCreateCartForUser(userId);

        // 3. KIỂM TRA XEM SẢN PHẨM ĐÃ CÓ TRONG GIỎ HÀNG CHƯA.
        Optional<CartItem> existingCartItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(request.getProductId()))
                .findFirst();

        if (existingCartItem.isPresent()) {
            // Nếu đã có -> Chỉ cần tăng số lượng của CartItem đã tồn tại.
            CartItem item = existingCartItem.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
            cartItemRepository.save(item); // Lưu lại sự thay đổi của CartItem.
        } else {
            // Nếu chưa có -> Tạo một CartItem mới và thêm vào giỏ hàng.
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setQuantity(request.getQuantity());
            cart.getItems().add(newItem); // Thêm vào danh sách trong đối tượng Cart.
        }

        // 4. Cập nhật lại tổng tiền của giỏ hàng sau khi có thay đổi.
        updateCartTotalPrice(cart);
        // 5. Lưu lại đối tượng Cart. Do có CascadeType.ALL, việc này cũng sẽ lưu
        // CartItem mới nếu có.
        Cart savedCart = cartRepository.save(cart);
        // 6. Chuyển đổi sang DTO để trả về cho client.
        return mapCartToCartDTO(savedCart);
    }

    @Override
    public CartDTO getCartByUserId(Long userId) {
        Cart cart = getOrCreateCartForUser(userId);
        return mapCartToCartDTO(cart);
    }

    @Override
    @Transactional
    public CartDTO removeItemFromCart(Long userId, Long cartItemId) {
        // 1. Lấy giỏ hàng của người dùng.
        Cart cart = getOrCreateCartForUser(userId);
        // 2. Tìm CartItem cần xóa trong CSDL.
        CartItem itemToRemove = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("CartItem not found with id: " + cartItemId));

        // 3. KIỂM TRA BẢO MẬT: Đảm bảo CartItem này thuộc về giỏ hàng của người dùng
        // đang yêu cầu.
        // Ngăn chặn user A xóa item trong giỏ hàng của user B.
        if (!itemToRemove.getCart().getId().equals(cart.getId())) {
            throw new SecurityException("User does not have permission to remove this item.");
        }

        // 4. Xóa item khỏi danh sách.
        cart.getItems().remove(itemToRemove);
        // 5. Cập nhật lại tổng tiền.
        updateCartTotalPrice(cart);
        // 6. Lưu lại giỏ hàng. Do có "orphanRemoval=true" trong Cart Entity,
        // JPA sẽ tự động xóa CartItem đã bị gỡ khỏi danh sách ra khỏi CSDL.
        Cart savedCart = cartRepository.save(cart);
        return mapCartToCartDTO(savedCart);
    }

    /**
     * Phương thức helper: Lấy giỏ hàng của user, nếu không có thì tạo mới.
     */
    private Cart getOrCreateCartForUser(Long userId) {
        // .orElseGet() rất hiệu quả:
        // - Nếu findByUserId tìm thấy giỏ hàng, nó sẽ trả về.
        // - Nếu không, nó sẽ thực thi đoạn code trong lambda để tạo giỏ hàng mới.
        return cartRepository.findByUserId(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
            Cart newCart = new Cart();
            newCart.setUser(user);
            return cartRepository.save(newCart);
        });
    }

    /**
     * Phương thức helper: Tính toán và cập nhật các giá trị tiền trong giỏ hàng.
     */
    private void updateCartTotalPrice(Cart cart) {
        // Dùng stream để tính tổng tiền hàng (chưa thuế) một cách hiệu quả.
        double subtotal = cart.getItems().stream()
                .mapToDouble(item -> item.getProduct().getPrice() * item.getQuantity())
                .sum();

        // Tính tiền thuế và tổng cuối cùng.
        double vatAmount = subtotal * vatRate;
        double finalTotalPrice = subtotal + vatAmount;

        // Cập nhật các giá trị này vào đối tượng Cart Entity.
        cart.setSubtotal(subtotal);
        cart.setVatAmount(vatAmount);
        cart.setFinalTotalPrice(finalTotalPrice);
    }

    /**
     * Phương thức helper: Chuyển đổi từ Cart (Entity) sang CartDTO để trả về cho
     * client.
     */
    private CartDTO mapCartToCartDTO(Cart cart) {
        CartDTO cartDTO = new CartDTO();

        // Chuyển đổi danh sách CartItem (Entity) thành danh sách CartItemDTO.
        List<CartItemDTO> itemDTOs = cart.getItems().stream().map(cartItem -> {
            CartItemDTO itemDTO = new CartItemDTO();
            Product product = cartItem.getProduct(); // Lấy thông tin sản phẩm liên quan.

            // Lấy dữ liệu cần thiết để hiển thị ra giao diện.
            itemDTO.setId(cartItem.getId());
            itemDTO.setProductId(product.getId());
            itemDTO.setProductName(product.getName());
            itemDTO.setPrice(product.getPrice());
            itemDTO.setImageUrl(product.getImageUrl());
            itemDTO.setQuantity(cartItem.getQuantity());
            return itemDTO;
        }).collect(Collectors.toList());

        // Gán danh sách DTO và các thông tin tổng tiền vào DTO chính.
        cartDTO.setItems(itemDTOs);
        cartDTO.setSubtotal(cart.getSubtotal());
        cartDTO.setVatAmount(cart.getVatAmount());
        cartDTO.setFinalTotalPrice(cart.getFinalTotalPrice());

        return cartDTO;
    }
}
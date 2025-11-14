package com.luxurywatches.backend.controller;

import com.luxurywatches.backend.dto.PageResponseDTO;
import com.luxurywatches.backend.dto.ProductDTO;
import com.luxurywatches.backend.service.FileStorageService;
import com.luxurywatches.backend.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize; // <-- Annotation để phân quyền.
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder; // <-- Dùng để tạo URL.

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;
    @Autowired
    private FileStorageService fileStorageService;

    /**
     * Endpoint để tạo một sản phẩm mới.
     * Chỉ có người dùng với vai trò 'ADMIN' mới có thể truy cập.
     */
    @PostMapping
    // @PreAuthorize("hasRole('ADMIN')"): Đây là annotation của Spring Security.
    // Nó sẽ kiểm tra xem người dùng đã được xác thực và có vai trò 'ADMIN' hay
    // không.
    // Nếu không, request sẽ bị từ chối với lỗi 403 Forbidden.
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductDTO> createProduct(@RequestBody ProductDTO productDTO) {
        ProductDTO createdProduct = productService.createProduct(productDTO);
        // Trả về status code 201 CREATED, là một practice tốt cho việc tạo mới tài
        // nguyên.
        return new ResponseEntity<>(createdProduct, HttpStatus.CREATED);
    }

    /**
     * Endpoint để lấy danh sách tất cả sản phẩm với phân trang và sắp xếp.
     * Endpoint này công khai, ai cũng có thể truy cập.
     */
    @GetMapping
    public ResponseEntity<PageResponseDTO<ProductDTO>> getAllProducts(
            // @RequestParam: Lấy các tham số từ URL query string (ví dụ: ?page=1&size=10).
            // defaultValue: Nếu người dùng không cung cấp tham số, giá trị mặc định sẽ được
            // sử dụng.
            @RequestParam(value = "page", defaultValue = "0", required = false) int page,
            @RequestParam(value = "size", defaultValue = "12", required = false) int size,
            @RequestParam(value = "sortBy", defaultValue = "id", required = false) String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "asc", required = false) String sortDir) {
        // Tạo một đối tượng Pageable từ các tham số nhận được để gửi xuống tầng
        // service.
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(sortDir), sortBy));
        return ResponseEntity.ok(productService.getAllProducts(pageable));
    }

    /**
     * Endpoint để tìm kiếm/lọc sản phẩm theo nhiều tiêu chí, có phân trang và sắp
     * xếp.
     * Endpoint này công khai.
     */
    @GetMapping("/search")
    public ResponseEntity<PageResponseDTO<ProductDTO>> searchProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(value = "page", defaultValue = "0", required = false) int page,
            @RequestParam(value = "size", defaultValue = "12", required = false) int size,
            @RequestParam(value = "sortBy", defaultValue = "id", required = false) String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "asc", required = false) String sortDir) {
        // Tạo đối tượng Pageable.
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(sortDir), sortBy));
        // Gọi service với tất cả các tiêu chí lọc.
        PageResponseDTO<ProductDTO> products = productService.searchProducts(keyword, categoryId, minPrice, maxPrice,
                pageable);
        return ResponseEntity.ok(products);
    }

    /**
     * Endpoint để upload hình ảnh cho một sản phẩm cụ thể.
     * Chỉ ADMIN mới có quyền.
     */
    @PostMapping("/{id}/upload-image")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductDTO> uploadProductImage(@PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        // 1. Ủy quyền cho FileStorageService để lưu file và nhận lại tên file duy nhất.
        String fileName = fileStorageService.storeFile(file);
        // 2. TẠO URL ĐẦY ĐỦ ĐỂ TRUY CẬP FILE.
        // ServletUriComponentsBuilder là một công cụ của Spring giúp xây dựng URL một
        // cách an toàn và linh hoạt.
        // Nó sẽ tạo ra một URL hoàn chỉnh, ví dụ:
        // "http://localhost:8081/uploads/ten-file-duy-nhat.jpg".
        String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/uploads/").path(fileName).toUriString();
        // 3. Cập nhật lại thông tin sản phẩm với URL của ảnh mới.
        ProductDTO updatedProduct = productService.updateProductImage(id, fileDownloadUri);
        return ResponseEntity.ok(updatedProduct);
    }

    /**
     * Endpoint để lấy thông tin chi tiết của một sản phẩm theo ID.
     * Endpoint này công khai.
     */
    @GetMapping("/{id}")
    // @PathVariable: Lấy giá trị từ đường dẫn URL (ví dụ: /api/products/123 -> id =
    // 123).
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    /**
     * Endpoint để cập nhật thông tin một sản phẩm.
     * Chỉ ADMIN mới có quyền.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductDTO> updateProduct(@PathVariable Long id, @RequestBody ProductDTO productDTO) {
        return ResponseEntity.ok(productService.updateProduct(id, productDTO));
    }

    /**
     * Endpoint để xóa một sản phẩm.
     * Chỉ ADMIN mới có quyền.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        // Trả về status code 204 NO CONTENT, là practice tốt cho các request DELETE
        // thành công.
        return ResponseEntity.noContent().build();
    }
}
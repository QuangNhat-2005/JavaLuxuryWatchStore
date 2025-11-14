package com.luxurywatches.backend.service;

import com.luxurywatches.backend.dto.PageResponseDTO;
import com.luxurywatches.backend.dto.ProductDTO;
import com.luxurywatches.backend.dto.SpecificationDTO;
import com.luxurywatches.backend.entity.Category;
import com.luxurywatches.backend.entity.Product;
import com.luxurywatches.backend.exception.ResourceNotFoundException;
import com.luxurywatches.backend.repository.CartItemRepository;
import com.luxurywatches.backend.repository.OrderItemRepository;
import com.luxurywatches.backend.repository.ProductRepository;
import com.luxurywatches.backend.repository.specification.ProductSpecification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    // === CÁC DEPENDENCIES ĐƯỢC TIÊM VÀO ===
    // Service này cần rất nhiều thành phần khác để hoạt động.
    @Autowired
    private ProductRepository productRepository; // Để thao tác CSDL với Product.
    @Autowired
    private CategoryService categoryService; // Để lấy thông tin về Category.
    @Autowired
    private ProductSpecification productSpecification; // Để xây dựng câu truy vấn động.
    @Autowired
    private CartItemRepository cartItemRepository; // Để dọn dẹp giỏ hàng khi xóa sản phẩm.
    @Autowired
    private OrderItemRepository orderItemRepository; // Để kiểm tra lịch sử đơn hàng khi xóa sản phẩm.

    // Tiêm giá trị VAT từ file application.properties.
    @Value("${app.vat-rate}")
    private double vatRate;

    // === CÁC PHƯƠNG THỨC CRUD CƠ BẢN ===

    public ProductDTO createProduct(ProductDTO productDTO) {
        // Lấy đối tượng Category entity thật sự từ CategoryService.
        Category category = categoryService.getCategoryEntityById(productDTO.getCategoryId());
        Product product = new Product();
        // Chuyển dữ liệu từ DTO sang Entity.
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setPrice(productDTO.getPrice());
        product.setStockQuantity(productDTO.getStockQuantity());
        product.setImageUrl(productDTO.getImageUrl());
        product.setCategory(category); // Thiết lập mối quan hệ.
        Product savedProduct = productRepository.save(product);
        return convertToDTO(savedProduct); // Chuyển lại sang DTO để trả về.
    }

    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return convertToDTO(product);
    }

    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        Category category = categoryService.getCategoryEntityById(productDTO.getCategoryId());
        // Cập nhật thông tin từ DTO vào Entity đã tồn tại.
        existingProduct.setName(productDTO.getName());
        existingProduct.setDescription(productDTO.getDescription());
        existingProduct.setPrice(productDTO.getPrice());
        existingProduct.setStockQuantity(productDTO.getStockQuantity());
        existingProduct.setImageUrl(productDTO.getImageUrl());
        existingProduct.setCategory(category);
        Product updatedProduct = productRepository.save(existingProduct);
        return convertToDTO(updatedProduct);
    }

    // === LOGIC NGHIỆP VỤ PHỨC TẠP: XÓA SẢN PHẨM ===
    @Transactional // Rất quan trọng: Đảm bảo tất cả các thao tác CSDL trong hàm này
                   // hoặc thành công hết, hoặc thất bại hết (rollback).
    public void deleteProduct(Long id) {
        // 1. Kiểm tra sản phẩm có tồn tại không.
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }
        // 2. QUY TẮC NGHIỆP VỤ QUAN TRỌNG: Kiểm tra xem sản phẩm có nằm trong lịch sử
        // đơn hàng không.
        if (orderItemRepository.existsByProductId(id)) {
            // Nếu có, không cho phép xóa để bảo toàn dữ liệu lịch sử.
            throw new IllegalStateException(
                    "Cannot delete product with id: " + id + " because it exists in past orders.");
        }
        // 3. DỌN DẸP: Xóa sản phẩm này khỏi giỏ hàng của tất cả người dùng.
        cartItemRepository.deleteByProductId(id);
        // 4. XÓA SẢN PHẨM: Sau khi đã qua các bước kiểm tra và dọn dẹp.
        productRepository.deleteById(id);
    }

    @Transactional
    public ProductDTO updateProductImage(Long productId, String imageUrl) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));
        product.setImageUrl(imageUrl);
        Product updatedProduct = productRepository.save(product);
        return convertToDTO(updatedProduct);
    }

    // === LOGIC TÌM KIẾM/LỌC NÂNG CAO ===

    public PageResponseDTO<ProductDTO> getAllProducts(Pageable pageable) {
        // Gọi hàm tìm kiếm chung với các tham số rỗng.
        return searchProducts(null, null, null, null, pageable);
    }

    public PageResponseDTO<ProductDTO> searchProducts(String keyword, Long categoryId, Double minPrice, Double maxPrice,
            Pageable pageable) {
        Page<Product> productPage;
        // 1. Xây dựng Specification cơ bản từ các tiêu chí: keyword, minPrice,
        // maxPrice.
        Specification<Product> spec = productSpecification.findByCriteria(keyword, null, minPrice, maxPrice);

        // 2. XỬ LÝ LOGIC DANH MỤC CHA-CON.
        if (categoryId != null) {
            // Lấy ID của chính danh mục được chọn VÀ TẤT CẢ các danh mục con của nó.
            List<Long> allCategoryIds = categoryService.findSelfAndAllChildrenIds(categoryId);
            // Tạo một Specification riêng cho điều kiện "category_id IN (...)".
            Specification<Product> categorySpec = (root, query, criteriaBuilder) -> root.get("category").get("id")
                    .in(allCategoryIds);
            // Kết hợp specification cơ bản VÀ specification của danh mục.
            productPage = productRepository.findAll(spec.and(categorySpec), pageable);
        } else {
            // Nếu không lọc theo danh mục, chỉ dùng specification cơ bản.
            productPage = productRepository.findAll(spec, pageable);
        }

        // 3. Chuyển đổi kết quả Page<Product> sang PageResponseDTO<ProductDTO>.
        List<ProductDTO> productDTOs = productPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        PageResponseDTO<ProductDTO> response = new PageResponseDTO<>();
        // ... (đóng gói thông tin phân trang)
        response.setContent(productDTOs);
        response.setPageNo(productPage.getNumber());
        response.setPageSize(productPage.getSize());
        response.setTotalElements(productPage.getTotalElements());
        response.setTotalPages(productPage.getTotalPages());
        response.setLast(productPage.isLast());

        return response;
    }

    // === PHƯƠNG THỨC HELPER: CONVERT VÀ LÀM GIÀU DỮ LIỆU ===
    private ProductDTO convertToDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        // Ánh xạ các trường cơ bản.
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setStockQuantity(product.getStockQuantity());
        dto.setImageUrl(product.getImageUrl());
        if (product.getCategory() != null) {
            dto.setCategoryId(product.getCategory().getId());
            dto.setCategoryName(product.getCategory().getName());
        }

        // TÍNH TOÁN VÀ LÀM GIÀU DỮ LIỆU.
        // Tính giá đã bao gồm VAT dựa trên cấu hình.
        double priceWithVat = product.getPrice() * (1 + vatRate);
        dto.setPriceWithVat(Math.round(priceWithVat * 100.0) / 100.0);

        // THÊM DỮ LIỆU MẪU (HARD-CODED) CHO GIAO DIỆN.
        // Ghi chú: Đây là dữ liệu mẫu để phục vụ demo.
        // Trong một ứng dụng thực tế, chúng nên được lưu trong CSDL.
        List<String> gallery = Arrays.asList(
                product.getImageUrl(),
                "gallery/sub-side.png",
                "gallery/sub-clasp.png",
                "gallery/sub-back.png");
        dto.setGalleryImages(gallery);

        List<SpecificationDTO> specs = Arrays.asList(
                new SpecificationDTO("Mã tham chiếu", "APEX-" + product.getId()),
                new SpecificationDTO("Bộ máy", "APEX Calibre A-32, tự lên dây"),
                new SpecificationDTO("Dự trữ năng lượng", "Khoảng 72 giờ"),
                new SpecificationDTO("Chất liệu vỏ", "Thép 904L / Vàng 18k"),
                new SpecificationDTO("Đường kính", "41 mm"),
                new SpecificationDTO("Mặt kính", "Sapphire chống trầy xước"),
                new SpecificationDTO("Kháng nước", "Lên đến 300 mét / 1,000 feet"));
        dto.setSpecifications(specs);

        return dto;
    }
}
package com.luxurywatches.backend.service;

// Import các thư viện cần thiết cho việc test và mock.
import com.luxurywatches.backend.dto.ProductDTO;
import com.luxurywatches.backend.entity.Category;
import com.luxurywatches.backend.entity.Product;
import com.luxurywatches.backend.exception.ResourceNotFoundException;
import com.luxurywatches.backend.repository.CategoryRepository; // Đổi import này
import com.luxurywatches.backend.repository.ProductRepository;
import com.luxurywatches.backend.repository.specification.ProductSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// @ExtendWith(MockitoExtension.class): Báo cho JUnit 5 biết rằng chúng ta sẽ sử dụng Mockito
// để tạo các đối tượng giả (mock) trong class test này.
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    // @Mock: Tạo một đối tượng "giả" (mock) của ProductRepository.
    // Đối tượng này trông giống hệt ProductRepository thật, nhưng chúng ta có thể
    // "dạy" cho nó
    // biết phải trả về cái gì khi một phương thức được gọi, mà không cần kết nối
    // đến CSDL thật.
    @Mock
    private ProductRepository productRepository;

    // @Mock: Tạo một mock cho CategoryService thay vì CategoryRepository để khớp
    // với code của bạn.
    @Mock
    private CategoryService categoryService;

    @Mock
    private ProductSpecification productSpecification;

    // @InjectMocks: Tạo một instance THẬT của ProductService.
    // Mockito sẽ tự động "tiêm" (inject) các đối tượng @Mock ở trên
    // (productRepository, categoryService)
    // vào các trường tương ứng bên trong ProductService.
    @InjectMocks
    private ProductService productService;

    // Khai báo các đối tượng mẫu để dùng lại trong các bài test, giúp code sạch sẽ
    // hơn.
    private Category category;
    private Product product;
    private ProductDTO productDTO;

    // @BeforeEach: Phương thức này sẽ được tự động chạy TRƯỚC MỖI bài test (@Test).
    // Mục đích là để thiết lập một môi trường sạch sẽ, độc lập cho mỗi test case.
    @BeforeEach
    void setUp() {
        // 1. Khởi tạo dữ liệu mẫu
        category = new Category("Rolex");
        category.setId(1L);

        product = new Product("Submariner", "A diver's watch", 10000.0, 10, "url", category);
        product.setId(1L);

        productDTO = new ProductDTO();
        productDTO.setId(1L);
        productDTO.setName("Submariner");
        productDTO.setDescription("A diver's watch");
        productDTO.setPrice(10000.0);
        productDTO.setCategoryId(1L);
        productDTO.setCategoryName("Rolex");
    }

    // === BÀI TEST THỨ NHẤT: Test kịch bản thành công (Happy Path) ===
    @Test
    void getProductById_whenProductExists_shouldReturnProductDTO() {
        // 1. Arrange (Sắp xếp): "Dạy" cho mock repository phải làm gì.
        // "Khi phương thức findById của productRepository được gọi với tham số là 1L,
        // thì hãy trả về một Optional chứa đối tượng product mẫu của chúng ta."
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        // 2. Act (Hành động): Gọi phương thức mà chúng ta muốn test trong
        // ProductService.
        ProductDTO result = productService.getProductById(1L);

        // 3. Assert (Khẳng định): Kiểm tra xem kết quả có đúng như mong đợi không.
        assertNotNull(result); // Khẳng định kết quả không được null.
        assertEquals(product.getId(), result.getId()); // Khẳng định ID phải khớp.
        assertEquals(product.getName(), result.getName()); // Khẳng định Tên phải khớp.
        assertEquals(category.getId(), result.getCategoryId()); // Khẳng định Category ID phải khớp.

        // 4. Verify (Xác minh): Đảm bảo rằng phương thức findById của repository đã
        // thực sự được gọi
        // đúng 1 lần với đúng tham số.
        verify(productRepository, times(1)).findById(1L);
    }

    // === BÀI TEST THỨ HAI: Test kịch bản thất bại (Unhappy Path) ===
    @Test
    void getProductById_whenProductDoesNotExist_shouldThrowResourceNotFoundException() {
        // 1. Arrange: "Dạy" cho mock repository.
        // "Khi findById được gọi với ID là 99L (một ID không tồn tại),
        // thì hãy trả về một Optional rỗng."
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        // 2. Act & Assert (Hành động & Khẳng định):
        // Chúng ta khẳng định rằng khi gọi productService.getProductById(99L),
        // một exception loại ResourceNotFoundException PHẢI được ném ra.
        // Đây là cách test chuẩn cho các trường hợp ném ra ngoại lệ.
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> {
                    productService.getProductById(99L);
                });

        // (Tùy chọn) Kiểm tra xem thông báo lỗi có đúng như mong đợi không.
        assertEquals("Product not found with id: 99", exception.getMessage());

        // 3. Verify: Đảm bảo rằng phương thức findById vẫn được gọi 1 lần.
        verify(productRepository, times(1)).findById(99L);
    }

    // === BÀI TEST THỨ BA: Test một logic phức tạp hơn (Tạo sản phẩm) ===
    @Test
    void createProduct_whenCategoryExists_shouldSaveAndReturnProductDTO() {
        // 1. Arrange (Sắp xếp)
        // "Dạy" cho categoryService: Khi getCategoryEntityById được gọi với ID 1L, hãy
        // trả về category entity mẫu.
        when(categoryService.getCategoryEntityById(1L)).thenReturn(category);

        // "Dạy" cho productRepository: Khi phương thức save được gọi với BẤT KỲ đối
        // tượng Product nào,
        // hãy trả về đối tượng product mẫu của chúng ta.
        when(productRepository.save(any(Product.class))).thenReturn(product);

        // 2. Act (Hành động): Gọi phương thức cần test.
        ProductDTO result = productService.createProduct(productDTO);

        // 3. Assert (Khẳng định): Kiểm tra kết quả trả về.
        assertNotNull(result);
        assertEquals(product.getId(), result.getId());

        // 4. Verify (Xác minh) với ArgumentCaptor - Kỹ thuật nâng cao.
        // ArgumentCaptor dùng để "bắt giữ" lại đối tượng đã được truyền vào một phương
        // thức của mock.
        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);

        // Dòng này không chỉ xác minh phương thức save được gọi,
        // mà còn "bắt" lại đối tượng Product đã được truyền vào nó.
        verify(productRepository).save(productCaptor.capture());

        // Lấy ra đối tượng đã bị "bắt giữ".
        Product capturedProduct = productCaptor.getValue();

        // Bây giờ, kiểm tra xem thông tin của sản phẩm được tạo ra bên trong service
        // có khớp với thông tin từ DTO đầu vào hay không.
        assertEquals(productDTO.getName(), capturedProduct.getName());
        assertEquals(productDTO.getDescription(), capturedProduct.getDescription());
        assertEquals(productDTO.getPrice(), capturedProduct.getPrice());
        assertEquals(category, capturedProduct.getCategory()); // Quan trọng: kiểm tra mối quan hệ đã được thiết lập
                                                               // đúng.
    }
}
package com.luxurywatches.backend.service;

import com.luxurywatches.backend.dto.CategoryDTO;
import com.luxurywatches.backend.entity.Category;
import com.luxurywatches.backend.exception.ResourceNotFoundException;
import com.luxurywatches.backend.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    // === CÁC PHƯƠNG THỨC CRUD CƠ BẢN ===

    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        Category category = new Category();
        category.setName(categoryDTO.getName());
        // Logic để set parent category sẽ cần được thêm ở đây nếu cần
        Category savedCategory = categoryRepository.save(category);
        return convertToDTO(savedCategory);
    }

    public List<CategoryDTO> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO) {
        Category existingCategory = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        existingCategory.setName(categoryDTO.getName());
        // Logic cập nhật parent category có thể được thêm ở đây
        Category updatedCategory = categoryRepository.save(existingCategory);
        return convertToDTO(updatedCategory);
    }

    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Category not found with id: " + id);
        }
        categoryRepository.deleteById(id);
    }

    // === CÁC PHƯƠNG THỨC LOGIC PHỨC TẠP HƠN ===

    /**
     * Xây dựng và trả về một cấu trúc cây danh mục hoàn chỉnh.
     * Đây là một thuật toán hiệu quả để xử lý dữ liệu cha-con.
     */
    public List<CategoryDTO> getCategoryTree() {
        // 1. Lấy tất cả danh mục từ CSDL.
        List<Category> allCategories = categoryRepository.findAll();
        // 2. Chuyển đổi tất cả sang DTO.
        List<CategoryDTO> allCategoryDTOs = allCategories.stream().map(this::convertToDTO).collect(Collectors.toList());

        // 3. TẠO MỘT BẢN ĐỒ (MAP) ĐỂ TRA CỨU NHANH.
        // Key là ID của category, Value là chính đối tượng CategoryDTO đó.
        // Việc này giúp tìm một category theo ID cực kỳ nhanh (độ phức tạp O(1)).
        Map<Long, CategoryDTO> categoryMap = allCategoryDTOs.stream()
                .collect(Collectors.toMap(CategoryDTO::getId, dto -> dto));

        // 4. XÂY DỰNG CÂY.
        List<CategoryDTO> categoryTree = new ArrayList<>();
        for (CategoryDTO dto : allCategoryDTOs) {
            if (dto.getParentId() != null) { // Nếu đây là một danh mục con
                // Lấy cha của nó từ bản đồ đã tạo.
                CategoryDTO parentDto = categoryMap.get(dto.getParentId());
                if (parentDto != null) {
                    // Thêm danh mục con này vào danh sách children của cha nó.
                    if (parentDto.getChildren() == null) {
                        parentDto.setChildren(new ArrayList<>());
                    }
                    parentDto.getChildren().add(dto);
                }
            } else { // Nếu đây là danh mục gốc (không có cha)
                categoryTree.add(dto);
            }
        }
        return categoryTree;
    }

    /**
     * Tìm ID của một danh mục và TẤT CẢ các danh mục con/cháu của nó.
     * Sử dụng kỹ thuật ĐỆ QUY (RECURSION) để duyệt cây.
     */
    public List<Long> findSelfAndAllChildrenIds(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
        List<Long> ids = new ArrayList<>();
        // Bắt đầu quá trình đệ quy từ category gốc.
        collectAllChildrenIds(category, ids);
        return ids;
    }

    /**
     * Phương thức đệ quy private helper.
     */
    private void collectAllChildrenIds(Category category, List<Long> ids) {
        // 1. Thêm ID của chính nó vào danh sách.
        ids.add(category.getId());
        // 2. Nếu nó có con...
        if (category.getChildren() != null && !category.getChildren().isEmpty()) {
            // 3. ...thì gọi lại chính hàm này cho từng đứa con.
            for (Category child : category.getChildren()) {
                collectAllChildrenIds(child, ids);
            }
        }
        // Đệ quy sẽ dừng lại khi một danh mục không có con.
    }

    // === CÁC PHƯƠNG THỨC HELPER ===

    /**
     * Lấy ra đối tượng Category Entity đầy đủ từ CSDL.
     * Rất quan trọng, vì các service khác (như ProductService) khi tạo/cập nhật
     * Product
     * sẽ cần đối tượng Category entity thực sự để thiết lập mối quan hệ, chứ không
     * phải DTO.
     */
    public Category getCategoryEntityById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }

    /**
     * Chuyển đổi từ Category (Entity) sang CategoryDTO.
     */
    private CategoryDTO convertToDTO(Category category) {
        CategoryDTO dto = new CategoryDTO();
        dto.setId(category.getId());
        dto.setName(category.getName());
        // Lấy ID của cha nếu có, để DTO biết về mối quan hệ này.
        if (category.getParent() != null) {
            dto.setParentId(category.getParent().getId());
        }
        return dto;
    }
}
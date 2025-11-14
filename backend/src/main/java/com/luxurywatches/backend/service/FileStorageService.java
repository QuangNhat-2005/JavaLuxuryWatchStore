package com.luxurywatches.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    // Biến này sẽ lưu trữ đường dẫn tuyệt đối đến thư mục upload file.
    // Ví dụ: /home/user/project/uploads
    private final Path fileStorageLocation;

    // === CONSTRUCTOR: KHỞI TẠO SERVICE ===
    // Constructor này sẽ được Spring gọi khi khởi tạo ứng dụng.
    // @Value("${file.upload-dir}"): Đây là một annotation rất hay của Spring.
    // Nó sẽ đọc giá trị của key "file.upload-dir" từ file cấu hình
    // (application.properties)
    // và tiêm giá trị đó vào biến "uploadDir".
    public FileStorageService(@Value("${file.upload-dir}") String uploadDir) {
        // 1. Lấy đường dẫn từ file cấu hình và chuẩn hóa nó.
        // Paths.get(uploadDir): Tạo đối tượng Path từ chuỗi.
        // .toAbsolutePath(): Chuyển thành đường dẫn tuyệt đối.
        // .normalize(): Loại bỏ các thành phần dư thừa như "." hay "..".
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();

        // 2. TẠO THƯ MỤC UPLOAD NẾU NÓ CHƯA TỒN TẠI.
        // Đây là một bước khởi tạo quan trọng để đảm bảo ứng dụng không bị lỗi
        // khi cố gắng lưu file vào một thư mục không tồn tại.
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            // Nếu không thể tạo thư mục, ném ra lỗi và dừng ứng dụng.
            throw new RuntimeException("Could not create the directory where the uploaded files will be stored.", ex);
        }
    }

    /**
     * Lưu một file được tải lên vào hệ thống file.
     * 
     * @param file Đối tượng MultipartFile nhận được từ request của client.
     * @return Tên file duy nhất đã được tạo ra và lưu trữ.
     */
    public String storeFile(MultipartFile file) {
        // 1. LÀM SẠCH TÊN FILE GỐC.
        // StringUtils.cleanPath() là một hàm tiện ích của Spring giúp loại bỏ các chuỗi
        // như "../" để ngăn chặn các cuộc tấn công "Path Traversal".
        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());

        try {
            // 2. KIỂM TRA BẢO MẬT BỔ SUNG.
            // Đảm bảo tên file không chứa ".." để tránh ghi file ra ngoài thư mục upload.
            if (originalFileName.contains("..")) {
                throw new RuntimeException("Sorry! Filename contains invalid path sequence " + originalFileName);
            }

            // 3. TẠO TÊN FILE DUY NHẤT - BƯỚC QUAN TRỌNG.
            // Lấy phần mở rộng của file (ví dụ: .jpg, .png).
            String fileExtension = "";
            try {
                fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
            } catch (Exception e) {
                // Xử lý trường hợp file không có phần mở rộng.
                fileExtension = "";
            }
            // UUID.randomUUID().toString(): Tạo ra một chuỗi ngẫu nhiên gần như là duy
            // nhất.
            // Ví dụ: "d8a8f3b5-2b1d-4e4d-8f3b-5d8a8f3b5d8a.jpg"
            // Việc này giúp tránh xung đột khi hai người dùng upload hai file có cùng tên.
            String uniqueFileName = UUID.randomUUID().toString() + fileExtension;

            // 4. LƯU FILE.
            // Tạo đường dẫn đầy đủ đến file đích.
            // .resolve() sẽ nối tên file duy nhất vào đường dẫn thư mục upload.
            Path targetLocation = this.fileStorageLocation.resolve(uniqueFileName);

            // Dùng Files.copy() để sao chép nội dung của file upload vào vị trí đích.
            // StandardCopyOption.REPLACE_EXISTING: Nếu file đã tồn tại (khả năng rất thấp),
            // ghi đè lên nó.
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            // 5. Trả về tên file duy nhất đã được tạo.
            // Tên này sau đó sẽ được lưu vào CSDL (ví dụ: trong cột imageUrl của Product).
            return uniqueFileName;
        } catch (IOException ex) {
            throw new RuntimeException("Could not store file " + originalFileName + ". Please try again!", ex);
        }
    }
}
package com.example.hotelmis.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Lớp tiện ích (Utility class) hỗ trợ quản lý cấu hình và kết nối cơ sở dữ liệu qua JPA.
 * Được khai báo là 'final' để ngăn chặn các lớp khác kế thừa.
 */
public final class JpaUtil {

    // Tạo Factory tĩnh. Quá trình này khá nặng nên chỉ khởi tạo ĐÚNG 1 LẦN duy nhất khi chạy app.
    // "salesPU" là tên Persistence Unit chứa cấu hình CSDL (được khai báo trong file persistence.xml).
    private static final EntityManagerFactory EMF =
            Persistence.createEntityManagerFactory("salesPU");

    /**
     * Hàm khởi tạo private (Private constructor):
     * Ngăn chặn việc tạo đối tượng bằng từ khóa 'new' (ví dụ: new JpaUtil()).
     * Vì mọi thứ ở đây đều là static, ta chỉ cần gọi trực tiếp tên lớp (JpaUtil.getEntityManager()).
     */
    private JpaUtil() {
    }

    /**
     * Tạo và trả về một EntityManager mới (đại diện cho một phiên làm việc với CSDL).
     * Dùng hàm này để lấy đối tượng thực hiện các lệnh thêm, sửa, xóa, truy vấn dữ liệu.
     * Lưu ý: Khi sử dụng xong EntityManager này ở nơi gọi, cần phải đóng nó lại (em.close()).
     */
    public static EntityManager getEntityManager() {
        return EMF.createEntityManager();
    }

    /**
     * Đóng toàn bộ Factory để giải phóng tài nguyên và ngắt kết nối tới CSDL.
     * Hàm này thường CHỈ ĐƯỢC GỌI MỘT LẦN khi ứng dụng chuẩn bị tắt (shutdown) hoặc dừng server.
     */
    public static void shutdown() {
        // Kiểm tra an toàn: Đảm bảo Factory đang mở thì mới thực hiện đóng, tránh lỗi.
        if (EMF.isOpen()) {
            EMF.close();
        }
    }
}
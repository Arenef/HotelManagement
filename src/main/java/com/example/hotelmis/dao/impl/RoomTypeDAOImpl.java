package com.example.hotelmis.dao.impl;

import com.example.hotelmis.config.JpaUtil;
import com.example.hotelmis.dao.RoomTypeDAO;
import com.example.hotelmis.model.entity.RoomType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;
import java.util.Optional;

/**
 * Lớp Triển khai (Implementation) của tầng DAO cho thực thể RoomType (Loại phòng).
 * Đảm nhiệm việc giao tiếp với cơ sở dữ liệu để thực hiện các thao tác CRUD
 * (Thêm, Đọc, Sửa, Xóa) trên bảng room_types.
 */
public class RoomTypeDAOImpl implements RoomTypeDAO {

    /**
     * Lấy toàn bộ danh sách các loại phòng hiện có.
     */
    @Override
    public List<RoomType> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Lấy danh sách và sắp xếp theo giá phòng tăng dần (ASC).
            // Việc sắp xếp này giúp người dùng dễ dàng theo dõi từ phòng rẻ nhất đến đắt nhất.
            return em.createQuery("SELECT rt FROM RoomType rt ORDER BY rt.dailyRate ASC", RoomType.class)
                    .getResultList();
        } finally {
            // Luôn đóng EntityManager để giải phóng tài nguyên hệ thống
            em.close();
        }
    }

    /**
     * Tìm kiếm một loại phòng cụ thể dựa vào ID (Khóa chính).
     */
    @Override
    public Optional<RoomType> findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Sử dụng hàm find() mặc định của JPA để truy xuất bản ghi theo Primary Key nhanh nhất.
            return Optional.ofNullable(em.find(RoomType.class, id));
        } finally {
            em.close();
        }
    }

    /**
     * Tìm kiếm loại phòng theo từ khóa (tìm kiếm tương đối theo tên).
     */
    @Override
    public List<RoomType> searchByKeyword(String keyword) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Kết hợp hàm LOWER() và toán tử LIKE để tìm kiếm chuỗi không phân biệt hoa/thường.
            return em.createQuery(
                            "SELECT rt FROM RoomType rt WHERE LOWER(rt.roomTypeName) LIKE LOWER(:kw) ORDER BY rt.dailyRate ASC", RoomType.class)
                    .setParameter("kw", "%" + keyword + "%")
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Lưu mới một loại phòng vào cơ sở dữ liệu (INSERT).
     */
    @Override
    public RoomType save(RoomType roomType) {
        EntityManager em = JpaUtil.getEntityManager();
        // Mở một Transaction (Giao dịch) vì thao tác này làm thay đổi dữ liệu trong CSDL.
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin(); // Bắt đầu giao dịch
            em.persist(roomType); // Lưu mới vào CSDL
            tx.commit(); // Xác nhận lưu thay đổi
            return roomType;
        } catch (Exception e) {
            // Nếu xảy ra lỗi (ví dụ: lỗi ràng buộc dữ liệu), hoàn tác toàn bộ thao tác.
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Cập nhật thông tin của một loại phòng đã có (UPDATE).
     */
    @Override
    public RoomType update(RoomType roomType) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // Hàm merge() sẽ cập nhật các giá trị mới của object vào bản ghi tương ứng trong DB.
            RoomType merged = em.merge(roomType);
            tx.commit();
            return merged;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Xóa một loại phòng khỏi hệ thống dựa vào ID (DELETE).
     */
    @Override
    public void deleteById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // Trong JPA, cần nạp (find) thực thể lên bộ nhớ cache trước khi gọi lệnh xóa (remove).
            RoomType rt = em.find(RoomType.class, id);
            if (rt != null) em.remove(rt); // Xóa khỏi CSDL
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Kiểm tra xem tên loại phòng (ví dụ: "Deluxe") đã tồn tại trong CSDL hay chưa.
     * Thường dùng ở tầng Service để Validation, tránh việc tạo trùng tên loại phòng.
     */
    @Override
    public boolean existsByName(String roomTypeName) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Sử dụng hàm COUNT() để đếm số lượng bản ghi thỏa mãn điều kiện, tối ưu hơn việc lấy cả Object.
            Long count = em.createQuery(
                            "SELECT COUNT(rt) FROM RoomType rt WHERE LOWER(rt.roomTypeName) = LOWER(:name)", Long.class)
                    .setParameter("name", roomTypeName)
                    .getSingleResult();
            return count != null && count > 0; // Trả về true nếu tên đã tồn tại
        } finally {
            em.close();
        }
    }
}
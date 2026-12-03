package com.example.hotelmis.dao.impl;

import com.example.hotelmis.config.JpaUtil;
import com.example.hotelmis.dao.HotelServiceDAO;
import com.example.hotelmis.model.entity.HotelService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;
import java.util.Optional;

/**
 * Lớp Triển khai (Implementation) của tầng DAO cho thực thể HotelService (Dịch vụ khách sạn).
 * Chịu trách nhiệm thực hiện các thao tác tương tác trực tiếp với cơ sở dữ liệu
 * (thêm, sửa, xóa, tìm kiếm) đối với danh mục các dịch vụ phát sinh như giặt ủi, ăn uống...
 */
public class HotelServiceDAOImpl implements HotelServiceDAO {

    /**
     * Lấy toàn bộ danh sách các dịch vụ hiện có trong danh mục.
     */
    @Override
    public List<HotelService> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Lấy danh sách dịch vụ, sắp xếp theo tên theo thứ tự bảng chữ cái (ASC)
            // Việc sắp xếp ở cấp độ DB giúp hiển thị lên ComboBox/Table được gọn gàng hơn
            return em.createQuery("SELECT s FROM HotelService s ORDER BY s.serviceName ASC", HotelService.class)
                    .getResultList();
        } finally {
            // Đảm bảo luôn đóng phiên làm việc với CSDL sau khi truy vấn xong để giải phóng bộ nhớ
            em.close();
        }
    }

    /**
     * Tìm kiếm thông tin chi tiết của một dịch vụ dựa vào ID (Khóa chính).
     */
    @Override
    public Optional<HotelService> findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Sử dụng hàm find() của EntityManager để tìm bản ghi một cách nhanh nhất dựa trên Primary Key.
            // Trả về Optional để báo hiệu cho tầng Service rằng kết quả có thể bị null nếu không tìm thấy.
            return Optional.ofNullable(em.find(HotelService.class, id));
        } finally {
            em.close();
        }
    }

    /**
     * Tìm kiếm dịch vụ dựa trên từ khóa (tìm kiếm tương đối).
     * Thường dùng khi nhân viên gõ tên dịch vụ vào thanh tìm kiếm trên giao diện.
     */
    @Override
    public List<HotelService> searchByKeyword(String keyword) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Dùng hàm LOWER() ở cả 2 vế kết hợp với LIKE để tìm kiếm không phân biệt hoa/thường.
            return em.createQuery(
                            "SELECT s FROM HotelService s WHERE LOWER(s.serviceName) LIKE LOWER(:kw) ORDER BY s.serviceName", HotelService.class)
                    .setParameter("kw", "%" + keyword + "%") // Kẹp % vào 2 đầu từ khóa để tìm chuỗi con
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Thêm mới một dịch vụ vào danh mục (INSERT).
     */
    @Override
    public HotelService save(HotelService hotelService) {
        EntityManager em = JpaUtil.getEntityManager();
        // Mở một Transaction vì đây là thao tác làm thay đổi dữ liệu
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(hotelService); // Lưu đối tượng vào CSDL
            tx.commit();
            return hotelService;
        } catch (Exception e) {
            // Nếu có lỗi (ví dụ: mất kết nối DB giữa chừng), rollback để hủy bỏ giao dịch dang dở
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Cập nhật thông tin của một dịch vụ đã tồn tại, ví dụ như thay đổi đơn giá (UPDATE).
     */
    @Override
    public HotelService update(HotelService hotelService) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // Hàm merge() sẽ so sánh ID, nếu có ID trong DB thì nó sẽ ghi đè các thông tin mới lên bản ghi cũ
            HotelService merged = em.merge(hotelService);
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
     * Xóa một dịch vụ khỏi danh mục dựa vào ID (DELETE).
     */
    @Override
    public void deleteById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // JPA yêu cầu entity phải ở trạng thái "managed" (được quản lý) thì mới xóa được.
            // Do đó, ta phải find() nó lên trước, kiểm tra khác null rồi mới gọi remove().
            HotelService s = em.find(HotelService.class, id);
            if (s != null) em.remove(s);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
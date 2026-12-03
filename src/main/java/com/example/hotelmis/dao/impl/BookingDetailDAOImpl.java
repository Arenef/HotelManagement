package com.example.hotelmis.dao.impl;

import com.example.hotelmis.config.JpaUtil;
import com.example.hotelmis.dao.BookingDetailDAO;
import com.example.hotelmis.model.entity.BookingDetail;
import com.example.hotelmis.model.entity.BookingDetailId;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;
import java.util.Optional;

/**
 * Lớp Triển khai (Implementation) của tầng DAO cho thực thể BookingDetail.
 * Quản lý các thao tác truy xuất và cập nhật dữ liệu cho bảng chi tiết đặt phòng
 * (bảng trung gian giải quyết mối quan hệ n-n giữa Booking và Room).
 */
public class BookingDetailDAOImpl implements BookingDetailDAO {

    /**
     * Lấy toàn bộ danh sách chi tiết đặt phòng trong hệ thống.
     */
    @Override
    public List<BookingDetail> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Dùng JOIN FETCH để nạp trước dữ liệu Đơn đặt và Phòng, tránh lỗi Lazy Loading [4].
            // Nếu không dùng FETCH, khi Controller/View gọi detail.getRoom().getRoomNumber(),
            // JPA sẽ phải bắn thêm 1 câu query phụ xuống DB (gây lỗi N+1 query hoặc LazyInitializationException).
            return em.createQuery(
                    "SELECT d FROM BookingDetail d JOIN FETCH d.booking JOIN FETCH d.room ORDER BY d.booking.id DESC",
                    BookingDetail.class).getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Lấy danh sách các phòng cụ thể thuộc về một phiếu đặt phòng (Booking) nhất định.
     * Thường dùng để hiển thị danh sách phòng khi người dùng click xem chi tiết 1 mã đặt phòng.
     */
    @Override
    public List<BookingDetail> findByBookingId(Long bookingId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT d FROM BookingDetail d JOIN FETCH d.booking JOIN FETCH d.room WHERE d.booking.id = :bookingId",
                            BookingDetail.class)
                    .setParameter("bookingId", bookingId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Tìm kiếm một bản ghi chi tiết duy nhất dựa vào Khóa chính phức hợp (Composite Key).
     * Bảng này không có ID tự tăng đơn lẻ, mà ID của nó được kết hợp từ bookingId và roomId.
     */
    @Override
    public Optional<BookingDetail> findByIds(Long bookingId, Long roomId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Khởi tạo đối tượng đại diện cho khóa chính phức hợp
            BookingDetailId id = new BookingDetailId(bookingId, roomId);
            // Dùng hàm find() mặc định của JPA truyền vào class và khóa chính
            return Optional.ofNullable(em.find(BookingDetail.class, id));
        } finally {
            em.close();
        }
    }

    /**
     * Lưu mới một chi tiết đặt phòng (gắn 1 phòng vào 1 đơn đặt).
     */
    @Override
    public BookingDetail save(BookingDetail detail) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(detail); // INSERT vào cơ sở dữ liệu
            tx.commit();
            return detail;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback(); // Hoàn tác nếu có lỗi (vd: trùng phòng trong cùng 1 booking)
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Cập nhật thông tin chi tiết đặt phòng (thường là cập nhật ngày Check-in/Check-out thực tế).
     */
    @Override
    public BookingDetail update(BookingDetail detail) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            BookingDetail merged = em.merge(detail); // UPDATE bản ghi hiện tại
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
     * Xóa một phòng khỏi phiếu đặt phòng.
     * Cần cung cấp cả 2 ID để xác định chính xác bản ghi cần xóa.
     */
    @Override
    public void deleteByIds(Long bookingId, Long roomId) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // 1. Tạo khóa chính phức hợp
            BookingDetailId id = new BookingDetailId(bookingId, roomId);
            // 2. Tìm bản ghi lên bộ nhớ
            BookingDetail detail = em.find(BookingDetail.class, id);
            // 3. Nếu tồn tại thì tiến hành xóa
            if (detail != null) em.remove(detail);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
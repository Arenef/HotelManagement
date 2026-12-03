package com.example.hotelmis.dao.impl;

import com.example.hotelmis.config.JpaUtil;
import com.example.hotelmis.dao.BookingDAO;
import com.example.hotelmis.model.entity.Booking;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;
import java.util.Optional;

/**
 * Lớp Triển khai (Implementation) của tầng DAO (Data Access Object) cho thực thể Booking.
 * Chịu trách nhiệm giao tiếp trực tiếp với cơ sở dữ liệu thông qua JPA (EntityManager)
 * để thực hiện các thao tác truy vấn (SELECT) và thao tác thay đổi dữ liệu (INSERT, UPDATE, DELETE).
 */
public class BookingDAOImpl implements BookingDAO {

    /**
     * Lấy danh sách toàn bộ phiếu đặt phòng, sắp xếp theo ngày đặt mới nhất.
     */
    @Override
    public List<Booking> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Sử dụng JOIN FETCH: Nạp sẵn dữ liệu của Customer và Employee ngay trong 1 câu query.
            // Điều này rất quan trọng để tránh lỗi LazyInitializationException khi ở tầng View (Giao diện)
            // bạn gọi hàm lấy tên khách hàng (booking.getCustomer().getFullName()) mà Session đã đóng.
            return em.createQuery(
                            "SELECT b FROM Booking b JOIN FETCH b.customer JOIN FETCH b.employee ORDER BY b.bookingDate DESC", Booking.class)
                    .getResultList();
        } finally {
            // Luôn đảm bảo đóng EntityManager trong khối finally để giải phóng kết nối
            em.close();
        }
    }

    /**
     * Tìm kiếm một phiếu đặt phòng dựa trên ID.
     */
    @Override
    public Optional<Booking> findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Tương tự findAll, dùng JOIN FETCH để nạp sẵn các thông tin liên quan
            List<Booking> list = em.createQuery(
                            "SELECT b FROM Booking b JOIN FETCH b.customer JOIN FETCH b.employee WHERE b.id = :id", Booking.class)
                    .setParameter("id", id)
                    .getResultList();
            // Trả về Optional giúp hạn chế lỗi NullPointerException ở tầng Service
            return list.stream().findFirst();
        } finally {
            em.close();
        }
    }

    /**
     * Tìm kiếm phiếu đặt phòng chính xác theo Mã đặt phòng (bookingCode).
     */
    @Override
    public Optional<Booking> findByBookingCode(String bookingCode) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Hàm LOWER() giúp việc tìm kiếm không phân biệt chữ hoa, chữ thường
            List<Booking> list = em.createQuery(
                            "SELECT b FROM Booking b WHERE LOWER(b.bookingCode) = LOWER(:code)", Booking.class)
                    .setParameter("code", bookingCode)
                    .getResultList();
            return list.stream().findFirst();
        } finally {
            em.close();
        }
    }

    /**
     * Tìm kiếm tương đối (LIKE) theo Mã đặt phòng hoặc Tên khách hàng.
     */
    @Override
    public List<Booking> searchByKeyword(String keyword) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Ký tự % ở hai đầu keyword giúp tìm kiếm chuỗi con chứa từ khóa
            return em.createQuery(
                            "SELECT b FROM Booking b JOIN FETCH b.customer c JOIN FETCH b.employee e " +
                                    "WHERE LOWER(b.bookingCode) LIKE LOWER(:kw) OR LOWER(c.fullName) LIKE LOWER(:kw) " +
                                    "ORDER BY b.bookingDate DESC", Booking.class)
                    .setParameter("kw", "%" + keyword + "%")
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Lưu mới một phiếu đặt phòng vào CSDL (Tương đương lệnh INSERT).
     */
    @Override
    public Booking save(Booking booking) {
        EntityManager em = JpaUtil.getEntityManager();
        // Mở một Transaction (Giao dịch) vì thao tác này làm thay đổi dữ liệu
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin(); // Bắt đầu giao dịch
            em.persist(booking); // Lệnh thêm mới entity
            tx.commit(); // Xác nhận lưu thay đổi vào CSDL
            return booking;
        } catch (Exception e) {
            // Nếu có bất kỳ lỗi gì xảy ra (ví dụ trùng mã UK), hoàn tác toàn bộ thao tác trước đó
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Cập nhật thông tin phiếu đặt phòng đã tồn tại (Tương đương lệnh UPDATE).
     */
    @Override
    public Booking update(Booking booking) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // Lệnh merge sẽ kiểm tra ID: nếu có thì update, nếu chưa có thì insert
            Booking merged = em.merge(booking);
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
     * Xóa một phiếu đặt phòng dựa vào ID (Tương đương lệnh DELETE).
     */
    @Override
    public void deleteById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // Phải tìm (find) entity đó lên bộ nhớ trước, sau đó mới gọi remove()
            Booking booking = em.find(Booking.class, id);
            if (booking != null) em.remove(booking);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Kiểm tra xem một mã đặt phòng đã tồn tại trong hệ thống hay chưa.
     * Hàm này rất hữu ích để báo lỗi Validate trùng mã ngay khi người dùng vừa nhập xong.
     */
    @Override
    public boolean existsByBookingCode(String bookingCode) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Sử dụng hàm COUNT() để đếm số lượng bản ghi có mã này
            Long count = em.createQuery(
                            "SELECT COUNT(b) FROM Booking b WHERE LOWER(b.bookingCode) = LOWER(:code)", Long.class)
                    .setParameter("code", bookingCode)
                    .getSingleResult();
            // Nếu đếm được lớn hơn 0 nghĩa là mã đã tồn tại
            return count != null && count > 0;
        } finally {
            em.close();
        }
    }
}
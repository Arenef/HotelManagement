package com.example.hotelmis.dao.impl;

import com.example.hotelmis.config.JpaUtil;
import com.example.hotelmis.dao.InvoiceDAO;
import com.example.hotelmis.model.entity.Invoice;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;
import java.util.Optional;

/**
 * Lớp Triển khai (Implementation) của tầng DAO cho thực thể Invoice (Hóa đơn).
 * Đảm nhiệm việc giao tiếp với cơ sở dữ liệu để thực hiện các thao tác truy xuất,
 * thêm, sửa, xóa trên bảng hóa đơn thanh toán của khách hàng.
 */
public class InvoiceDAOImpl implements InvoiceDAO {

    /**
     * Lấy toàn bộ danh sách hóa đơn trong hệ thống.
     */
    @Override
    public List<Invoice> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Sử dụng JOIN FETCH để nạp sẵn dữ liệu của Phiếu đặt phòng (Booking)
            // và Nhân viên lập hóa đơn (createdByEmployee) ngay trong 1 câu truy vấn.
            // Sắp xếp theo ngày lập hóa đơn giảm dần (DESC) để hóa đơn mới nhất hiển thị lên đầu.
            return em.createQuery(
                            "SELECT i FROM Invoice i JOIN FETCH i.booking JOIN FETCH i.createdByEmployee ORDER BY i.invoiceDate DESC", Invoice.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Tìm kiếm thông tin chi tiết của một hóa đơn theo ID (Khóa chính).
     */
    @Override
    public Optional<Invoice> findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Đã bổ sung 'JOIN FETCH b.customer' để nạp sẵn thông tin khách hàng cho hóa đơn PDF
            List<Invoice> list = em.createQuery(
                            "SELECT i FROM Invoice i JOIN FETCH i.booking b JOIN FETCH b.customer JOIN FETCH i.createdByEmployee WHERE i.id = :id", Invoice.class)
                    .setParameter("id", id)
                    .getResultList();

            return list.stream().findFirst();
        } finally {
            em.close();
        }
    }

    /**
     * Tìm kiếm hóa đơn chính xác theo Số/Mã hóa đơn (invoiceNo).
     */
    @Override
    public Optional<Invoice> findByInvoiceNo(String invoiceNo) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Dùng hàm LOWER() ở cả 2 vế để đảm bảo tìm kiếm mã hóa đơn không phân biệt chữ hoa/thường
            List<Invoice> list = em.createQuery(
                            "SELECT i FROM Invoice i WHERE LOWER(i.invoiceNo) = LOWER(:invNo)", Invoice.class)
                    .setParameter("invNo", invoiceNo)
                    .getResultList();
            return list.stream().findFirst();
        } finally {
            em.close();
        }
    }

    /**
     * Lưu mới một hóa đơn vào cơ sở dữ liệu (INSERT).
     */
    @Override
    public Invoice save(Invoice invoice) {
        EntityManager em = JpaUtil.getEntityManager();
        // Mở một Transaction vì đây là thao tác làm thay đổi dữ liệu (DML)
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(invoice); // Lưu đối tượng vào CSDL
            tx.commit();
            return invoice;
        } catch (Exception e) {
            // Hoàn tác (Rollback) mọi thay đổi nếu có lỗi xảy ra (vd: lỗi trùng mã hóa đơn)
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Cập nhật thông tin của một hóa đơn đã tồn tại (UPDATE).
     */
    @Override
    public Invoice update(Invoice invoice) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Invoice merged = em.merge(invoice); // Trộn dữ liệu mới vào bản ghi cũ có cùng ID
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
     * Xóa một hóa đơn khỏi hệ thống dựa vào ID (DELETE).
     */
    @Override
    public void deleteById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // Truy vấn (find) entity lên bộ nhớ cache của Hibernate trước khi xóa
            Invoice inv = em.find(Invoice.class, id);
            if (inv != null) em.remove(inv);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Kiểm tra xem mã hóa đơn đã tồn tại trong hệ thống chưa.
     * Thường dùng ở tầng Service để kiểm tra Validation trước khi xuất hóa đơn.
     */
    @Override
    public boolean existsByInvoiceNo(String invoiceNo) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Tối ưu hiệu suất bằng cách dùng COUNT() thay vì kéo toàn bộ đối tượng về
            Long count = em.createQuery(
                            "SELECT COUNT(i) FROM Invoice i WHERE LOWER(i.invoiceNo) = LOWER(:invNo)", Long.class)
                    .setParameter("invNo", invoiceNo)
                    .getSingleResult();
            return count != null && count > 0;
        } finally {
            em.close();
        }
    }

    /**
     * Kiểm tra xem một lượt đặt phòng (Booking) đã được xuất hóa đơn hay chưa.
     * Hàm này rất quan trọng để đảm bảo ràng buộc nghiệp vụ: 1 Lượt đặt phòng chỉ xuất duy nhất 1 Hóa đơn tổng.
     */
    @Override
    public boolean existsByBookingId(Long bookingId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Long count = em.createQuery(
                            "SELECT COUNT(i) FROM Invoice i WHERE i.booking.id = :bookingId", Long.class)
                    .setParameter("bookingId", bookingId)
                    .getSingleResult();
            return count != null && count > 0; // Trả về true nếu Booking này đã thanh toán và có hóa đơn
        } finally {
            em.close();
        }
    }
}
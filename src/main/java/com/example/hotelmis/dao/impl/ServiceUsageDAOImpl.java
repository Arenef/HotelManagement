package com.example.hotelmis.dao.impl;

import com.example.hotelmis.config.JpaUtil;
import com.example.hotelmis.dao.ServiceUsageDAO;
import com.example.hotelmis.model.entity.ServiceUsage;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;
import java.util.Optional;

/**
 * Lớp triển khai (Implementation) của ServiceUsageDAO.
 * Cung cấp các phương thức tương tác với cơ sở dữ liệu (CRUD) cho thực thể ServiceUsage sử dụng JPA.
 */
public class ServiceUsageDAOImpl implements ServiceUsageDAO {

    /**
     * Lấy danh sách tất cả các bản ghi sử dụng dịch vụ từ cơ sở dữ liệu.
     *
     * @return Danh sách các đối tượng ServiceUsage.
     */
    @Override
    public List<ServiceUsage> findAll() {
        // Mở một EntityManager mới để tương tác với DB
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Sử dụng LEFT JOIN FETCH để tránh mất bản ghi nếu dữ liệu liên kết bị null.
            // Việc này cũng giúp giải quyết vấn đề N+1 query bằng cách nạp sẵn (eager load)
            // các dữ liệu liên quan (booking, customer, service) trong một câu truy vấn duy nhất.
            return em.createQuery(
                            "SELECT su FROM ServiceUsage su " +
                                    "LEFT JOIN FETCH su.booking b " +
                                    "LEFT JOIN FETCH b.customer " +
                                    "LEFT JOIN FETCH su.service " +
                                    "ORDER BY su.usageDate DESC", ServiceUsage.class)
                    .getResultList();
        } finally {
            // Luôn đảm bảo đóng EntityManager trong khối finally để giải phóng tài nguyên
            em.close();
        }
    }

    /**
     * Tìm kiếm thông tin sử dụng dịch vụ dựa trên ID.
     *
     * @param id ID của bản ghi sử dụng dịch vụ cần tìm.
     * @return Một đối tượng Optional chứa ServiceUsage nếu tìm thấy, ngược lại là Optional.empty().
     */
    @Override
    public Optional<ServiceUsage> findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Tìm kiếm bản ghi theo ID và nạp sẵn dữ liệu của booking và service
            List<ServiceUsage> list = em.createQuery(
                            "SELECT su FROM ServiceUsage su " +
                                    "LEFT JOIN FETCH su.booking " +
                                    "LEFT JOIN FETCH su.service " +
                                    "WHERE su.id = :id", ServiceUsage.class)
                    .setParameter("id", id) // Truyền tham số id vào câu truy vấn
                    .getResultList();
            // Sử dụng Stream API để lấy phần tử đầu tiên, trả về Optional an toàn (tránh NullPointerException)
            return list.stream().findFirst();
        } finally {
            em.close();
        }
    }

    /**
     * Lấy danh sách các dịch vụ đã được sử dụng của một lượt đặt phòng (Booking) cụ thể.
     *
     * @param bookingId ID của lượt đặt phòng.
     * @return Danh sách ServiceUsage thuộc về bookingId tương ứng, sắp xếp theo ngày sử dụng giảm dần.
     */
    @Override
    public List<ServiceUsage> findByBookingId(Long bookingId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT su FROM ServiceUsage su " +
                                    "LEFT JOIN FETCH su.booking " +
                                    "LEFT JOIN FETCH su.service " +
                                    "WHERE su.booking.id = :bookingId " +
                                    "ORDER BY su.usageDate DESC", ServiceUsage.class)
                    .setParameter("bookingId", bookingId) // Truyền tham số bookingId vào câu truy vấn
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Lưu mới một bản ghi sử dụng dịch vụ vào cơ sở dữ liệu.
     *
     * @param serviceUsage Đối tượng ServiceUsage cần lưu.
     * @return Đối tượng ServiceUsage sau khi đã được lưu thành công.
     */
    @Override
    public ServiceUsage save(ServiceUsage serviceUsage) {
        EntityManager em = JpaUtil.getEntityManager();
        // Lấy đối tượng Transaction để quản lý giao dịch DB (cần thiết cho các thao tác thay đổi dữ liệu)
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin(); // Bắt đầu giao dịch
            em.persist(serviceUsage); // Lưu thực thể mới vào persistence context và chèn vào DB
            tx.commit(); // Xác nhận giao dịch để lưu thay đổi vĩnh viễn
            return serviceUsage;
        } catch (Exception e) {
            // Nếu có lỗi xảy ra và giao dịch đang hoạt động, thực hiện rollback để hoàn tác (tránh sai lệch dữ liệu)
            if (tx.isActive()) tx.rollback();
            throw e; // Ném ngoại lệ ra ngoài để tầng Service hoặc Controller xử lý
        } finally {
            em.close();
        }
    }

    /**
     * Cập nhật thông tin của một bản ghi sử dụng dịch vụ đã tồn tại.
     *
     * @param serviceUsage Đối tượng ServiceUsage chứa thông tin mới cần cập nhật.
     * @return Đối tượng ServiceUsage sau khi đã được cập nhật (merged).
     */
    @Override
    public ServiceUsage update(ServiceUsage serviceUsage) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin(); // Bắt đầu giao dịch
            // Sử dụng merge() để đồng bộ dữ liệu của thực thể (thường ở trạng thái detached) vào persistence context
            ServiceUsage merged = em.merge(serviceUsage);
            tx.commit(); // Xác nhận giao dịch
            return merged;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback(); // Hoàn tác nếu có lỗi
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Xóa một bản ghi sử dụng dịch vụ khỏi cơ sở dữ liệu dựa trên ID.
     *
     * @param id ID của bản ghi cần xóa.
     */
    @Override
    public void deleteById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin(); // Bắt đầu giao dịch
            // Trước tiên phải tìm thực thể đang tồn tại trong cơ sở dữ liệu
            ServiceUsage su = em.find(ServiceUsage.class, id);
            // Nếu thực thể tồn tại thì mới tiến hành xóa bằng em.remove()
            if (su != null) em.remove(su);
            tx.commit(); // Xác nhận giao dịch xóa
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback(); // Hoàn tác nếu có lỗi trong quá trình xóa
            throw e;
        } finally {
            em.close();
        }
    }
}
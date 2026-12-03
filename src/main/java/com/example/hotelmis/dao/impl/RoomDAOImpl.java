package com.example.hotelmis.dao.impl;

import com.example.hotelmis.config.JpaUtil;
import com.example.hotelmis.dao.RoomDAO;
import com.example.hotelmis.model.entity.Room;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;
import java.util.Optional;

/**
 * Lớp Triển khai (Implementation) của tầng DAO cho thực thể Room (Phòng).
 * Chịu trách nhiệm thực hiện các truy vấn và thao tác dữ liệu trực tiếp trên bảng rooms
 * trong cơ sở dữ liệu MySQL thông qua JPA.
 */
public class RoomDAOImpl implements RoomDAO {

    /**
     * Lấy danh sách toàn bộ các phòng trong khách sạn.
     */
    @Override
    public List<Room> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Dùng JOIN FETCH để nạp sẵn dữ liệu Loại phòng (roomType) trong cùng 1 câu lệnh SELECT.
            // Việc này giúp tránh lỗi LazyInitializationException (lỗi nạp chậm) khi bạn hiển thị
            // tên loại phòng trên giao diện sau khi EntityManager đã đóng.
            return em.createQuery(
                            "SELECT r FROM Room r JOIN FETCH r.roomType ORDER BY r.roomNumber ASC", Room.class)
                    .getResultList();
        } finally {
            // Luôn đảm bảo giải phóng kết nối CSDL trong khối finally
            em.close();
        }
    }

    /**
     * Tìm kiếm một phòng cụ thể dựa vào ID (Khóa chính).
     */
    @Override
    public Optional<Room> findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Sử dụng JOIN FETCH để đảm bảo lấy kèm thông tin chi tiết của Loại phòng
            List<Room> list = em.createQuery(
                            "SELECT r FROM Room r JOIN FETCH r.roomType WHERE r.id = :id", Room.class)
                    .setParameter("id", id)
                    .getResultList();
            // Trả về Optional để xử lý an toàn trường hợp không tìm thấy phòng
            return list.stream().findFirst();
        } finally {
            em.close();
        }
    }

    /**
     * Tìm kiếm phòng theo Số phòng (roomNumber - Unique).
     */
    @Override
    public Optional<Room> findByRoomNumber(String roomNumber) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // LOWER() giúp việc tìm kiếm số phòng (ví dụ: 101A và 101a) được chính xác nhất
            List<Room> list = em.createQuery(
                            "SELECT r FROM Room r JOIN FETCH r.roomType WHERE LOWER(r.roomNumber) = LOWER(:roomNumber)", Room.class)
                    .setParameter("roomNumber", roomNumber)
                    .getResultList();
            return list.stream().findFirst();
        } finally {
            em.close();
        }
    }

    /**
     * Tìm kiếm danh sách phòng dựa trên từ khóa (thường là tìm theo số phòng).
     */
    @Override
    public List<Room> searchByKeyword(String keyword) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM Room r JOIN FETCH r.roomType " +
                                    "WHERE LOWER(r.roomNumber) LIKE LOWER(:kw) " +
                                    "ORDER BY r.roomNumber ASC", Room.class)
                    .setParameter("kw", "%" + keyword + "%") // Tìm kiếm chứa từ khóa
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Thêm mới một phòng vào cơ sở dữ liệu (INSERT).
     */
    @Override
    public Room save(Room room) {
        EntityManager em = JpaUtil.getEntityManager();
        // Cần Transaction vì đây là thao tác làm thay đổi dữ liệu
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(room); // Lưu đối tượng phòng mới
            tx.commit();
            return room;
        } catch (Exception e) {
            // Nếu có lỗi (ví dụ trùng số phòng), hoàn tác toàn bộ giao dịch
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Cập nhật thông tin phòng hiện có (UPDATE).
     */
    @Override
    public Room update(Room room) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // Lệnh merge sẽ cập nhật dữ liệu của đối tượng vào bản ghi tương ứng trong DB
            Room merged = em.merge(room);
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
     * Xóa một phòng khỏi hệ thống dựa vào ID (DELETE).
     */
    @Override
    public void deleteById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // Cần truy vấn (find) thực thể lên bộ nhớ cache trước khi gọi xóa (remove)
            Room room = em.find(Room.class, id);
            if (room != null) em.remove(room);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Kiểm tra xem một số phòng đã tồn tại trong CSDL hay chưa.
     * Thường dùng để báo lỗi ngay trên giao diện nếu nhân viên nhập trùng số phòng.
     */
    @Override
    public boolean existsByRoomNumber(String roomNumber) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Tối ưu hiệu suất bằng cách sử dụng COUNT() thay vì lấy toàn bộ object
            Long count = em.createQuery(
                            "SELECT COUNT(r) FROM Room r WHERE LOWER(r.roomNumber) = LOWER(:roomNumber)", Long.class)
                    .setParameter("roomNumber", roomNumber)
                    .getSingleResult();
            return count != null && count > 0;
        } finally {
            em.close();
        }
    }
}
package com.example.hotelmis.dao.impl;

import com.example.hotelmis.config.JpaUtil;
import com.example.hotelmis.dao.RoleDAO;
import com.example.hotelmis.model.entity.Role;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;
import java.util.Optional;

/**
 * Lớp Triển khai (Implementation) của tầng DAO cho thực thể Role (Chức vụ).
 * Đảm nhiệm việc giao tiếp trực tiếp với cơ sở dữ liệu để thực hiện các thao tác
 * CRUD (Thêm, Đọc, Sửa, Xóa) trên bảng chức vụ của nhân viên.
 */
public class RoleDAOImpl implements RoleDAO {

    /**
     * Lấy danh sách toàn bộ chức vụ hiện có trong hệ thống.
     */
    @Override
    public List<Role> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Sử dụng JPQL để lấy toàn bộ chức vụ, sắp xếp tăng dần theo Mã chức vụ (roleCode).
            return em.createQuery("SELECT r FROM Role r ORDER BY r.roleCode", Role.class).getResultList();
        } finally {
            // Luôn đảm bảo đóng EntityManager trong khối finally để giải phóng kết nối CSDL
            em.close();
        }
    }

    /**
     * Tìm kiếm một chức vụ theo Khóa chính (ID).
     */
    @Override
    public Optional<Role> findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Sử dụng hàm em.find() của JPA để tìm nhanh bản ghi theo khóa chính.
            // Bọc kết quả bằng Optional để tầng Service dễ dàng xử lý trường hợp không tìm thấy (tránh NullPointerException).
            return Optional.ofNullable(em.find(Role.class, id));
        } finally {
            em.close();
        }
    }

    /**
     * Tìm kiếm chức vụ chính xác theo Mã chức vụ (roleCode - Unique).
     */
    @Override
    public Optional<Role> findByCode(String roleCode) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Dùng hàm LOWER() ở cả 2 vế để đảm bảo việc so sánh chuỗi không phân biệt chữ hoa, chữ thường.
            List<Role> list = em.createQuery(
                            "SELECT r FROM Role r WHERE LOWER(r.roleCode) = LOWER(:roleCode)", Role.class)
                    .setParameter("roleCode", roleCode)
                    .getResultList();
            return list.stream().findFirst();
        } finally {
            em.close();
        }
    }

    /**
     * Tìm kiếm tương đối (Full-text/LIKE search) chức vụ dựa trên từ khóa.
     * Hỗ trợ tìm kiếm theo cả Mã chức vụ hoặc Tên chức vụ.
     */
    @Override
    public List<Role> searchByKeyword(String keyword) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Dấu % được nối vào keyword để tìm kiếm các bản ghi chứa từ khóa ở bất kỳ vị trí nào.
            return em.createQuery(
                            "SELECT r FROM Role r WHERE LOWER(r.roleCode) LIKE LOWER(:kw) OR LOWER(r.roleName) LIKE LOWER(:kw) ORDER BY r.roleName", Role.class)
                    .setParameter("kw", "%" + keyword + "%")
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Thêm mới một chức vụ vào cơ sở dữ liệu (INSERT).
     */
    @Override
    public Role save(Role role) {
        EntityManager em = JpaUtil.getEntityManager();
        // Mở Transaction (giao dịch) vì đây là thao tác làm thay đổi dữ liệu (DML)
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(role); // Lệnh lưu đối tượng mới vào CSDL
            tx.commit();
            return role;
        } catch (Exception e) {
            // Hoàn tác (Rollback) mọi thao tác nếu có lỗi (ví dụ: trùng mã roleCode)
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Cập nhật thông tin của một chức vụ đã tồn tại (UPDATE).
     */
    @Override
    public Role update(Role role) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // Lệnh merge() sẽ kiểm tra ID: nếu bản ghi đã có trong CSDL, nó sẽ cập nhật các giá trị mới.
            Role merged = em.merge(role);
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
     * Xóa một chức vụ khỏi hệ thống dựa vào ID (DELETE).
     */
    @Override
    public void deleteById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // Trong JPA, cần nạp (find) thực thể lên bộ nhớ cache trước, sau đó mới gọi lệnh xóa (remove).
            Role role = em.find(Role.class, id);
            if (role != null) em.remove(role);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Kiểm tra xem Mã chức vụ đã tồn tại trong hệ thống hay chưa.
     * Thường dùng ở tầng Service để kiểm tra dữ liệu đầu vào (Validation) trước khi cho phép thêm mới.
     */
    @Override
    public boolean existsByCode(String roleCode) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Tối ưu hiệu suất bằng cách sử dụng COUNT() thay vì kéo toàn bộ đối tượng Role từ DB lên.
            Long count = em.createQuery(
                            "SELECT COUNT(r) FROM Role r WHERE LOWER(r.roleCode) = LOWER(:roleCode)", Long.class)
                    .setParameter("roleCode", roleCode)
                    .getSingleResult();
            return count != null && count > 0; // Trả về true nếu đếm được từ 1 bản ghi trở lên
        } finally {
            em.close();
        }
    }
}
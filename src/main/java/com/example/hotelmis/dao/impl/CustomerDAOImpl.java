package com.example.hotelmis.dao.impl;

import com.example.hotelmis.config.JpaUtil;
import com.example.hotelmis.dao.CustomerDAO;
import com.example.hotelmis.model.entity.Customer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;
import java.util.Optional;

/**
 * Lớp Triển khai (Implementation) của tầng DAO cho thực thể Customer (Khách hàng).
 * Cung cấp các phương thức giao tiếp với cơ sở dữ liệu để thực hiện thao tác CRUD
 * (Thêm, Đọc, Sửa, Xóa) trên bảng customers.
 */
public class CustomerDAOImpl implements CustomerDAO {

    /**
     * Lấy danh sách toàn bộ khách hàng hiện có trong hệ thống.
     */
    @Override
    public List<Customer> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Lấy danh sách khách hàng, sắp xếp theo tên [5]
            // JPQL: Truy vấn trực tiếp trên object (Customer) thay vì tên bảng trong SQL.
            return em.createQuery("SELECT c FROM Customer c ORDER BY c.fullName", Customer.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Tìm kiếm khách hàng theo khóa chính (ID).
     */
    @Override
    public Optional<Customer> findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Hàm em.find() là cách chuẩn và nhanh nhất để lấy bản ghi theo khóa chính (Primary Key).
            // Dùng Optional để bọc kết quả, tránh lỗi NullPointerException nếu không tìm thấy.
            return Optional.ofNullable(em.find(Customer.class, id));
        } finally {
            em.close();
        }
    }

    /**
     * Tìm kiếm khách hàng chính xác theo Số CMND/CCCD hoặc Hộ chiếu.
     */
    @Override
    public Optional<Customer> findByIdentityNumber(String identityNumber) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Dùng LOWER() ở cả 2 vế để tìm kiếm không phân biệt chữ hoa, chữ thường
            List<Customer> list = em.createQuery(
                            "SELECT c FROM Customer c WHERE LOWER(c.identityNumber) = LOWER(:idNum)", Customer.class)
                    .setParameter("idNum", identityNumber)
                    .getResultList();
            return list.stream().findFirst();
        } finally {
            em.close();
        }
    }

    /**
     * Tìm kiếm tương đối (Full-text/LIKE search) khách hàng dựa trên một từ khóa nhập vào.
     * Từ khóa này có thể là một phần của Tên, Số CCCD, Số điện thoại hoặc Email.
     */
    @Override
    public List<Customer> searchByKeyword(String keyword) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Tìm kiếm đa trường: Họ tên, CMND, SĐT hoặc Email [6]
            // Sử dụng COALESCE(truong_du_lieu, ''): Rất quan trọng! Nếu sđt hoặc email của khách bị Null,
            // hàm LIKE sẽ bị lỗi hoặc bỏ qua bản ghi đó. COALESCE biến Null thành chuỗi rỗng để query chạy an toàn.
            return em.createQuery(
                            "SELECT c FROM Customer c WHERE LOWER(c.fullName) LIKE LOWER(:kw) " +
                                    "OR LOWER(c.identityNumber) LIKE LOWER(:kw) " +
                                    "OR LOWER(COALESCE(c.phone, '')) LIKE LOWER(:kw) " +
                                    "OR LOWER(COALESCE(c.email, '')) LIKE LOWER(:kw) " +
                                    "ORDER BY c.fullName", Customer.class)
                    .setParameter("kw", "%" + keyword + "%")
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Lưu mới một hồ sơ khách hàng vào CSDL.
     */
    @Override
    public Customer save(Customer customer) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(customer); // Lệnh thêm mới (INSERT)
            tx.commit();
            return customer;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Cập nhật thông tin hồ sơ khách hàng đã tồn tại.
     */
    @Override
    public Customer update(Customer customer) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Customer merged = em.merge(customer); // Lệnh cập nhật (UPDATE)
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
     * Xóa một hồ sơ khách hàng dựa trên ID.
     */
    @Override
    public void deleteById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Customer customer = em.find(Customer.class, id); // Phải kéo dữ liệu lên trước
            if (customer != null) em.remove(customer);       // Sau đó mới thực hiện xóa
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Kiểm tra xem một số CCCD/CMND đã tồn tại trong CSDL hay chưa.
     * Thường dùng ở tầng Service để ném ra lỗi (Validation) không cho tạo trùng khách hàng.
     */
    @Override
    public boolean existsByIdentityNumber(String identityNumber) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Hàm COUNT() trả về kiểu Long, đếm số lượng bản ghi thỏa mãn điều kiện
            Long count = em.createQuery(
                            "SELECT COUNT(c) FROM Customer c WHERE LOWER(c.identityNumber) = LOWER(:idNum)", Long.class)
                    .setParameter("idNum", identityNumber)
                    .getSingleResult();
            return count != null && count > 0; // Trả về true nếu đã có người dùng số CCCD này
        } finally {
            em.close();
        }
    }
}
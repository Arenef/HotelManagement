package com.example.hotelmis.dao.impl;

import com.example.hotelmis.config.JpaUtil;
import com.example.hotelmis.dao.EmployeeDAO;
import com.example.hotelmis.model.entity.Employee;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;
import java.util.Optional;

/**
 * Lớp Triển khai (Implementation) của tầng DAO cho thực thể Employee (Nhân viên).
 * Đảm nhiệm việc giao tiếp với cơ sở dữ liệu để thực hiện các thao tác truy vấn,
 * thêm, sửa, xóa trên bảng employees.
 */
public class EmployeeDAOImpl implements EmployeeDAO {

    /**
     * Lấy toàn bộ danh sách nhân viên trong hệ thống.
     */
    @Override
    public List<Employee> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Dùng JOIN FETCH để nạp sẵn dữ liệu Role (Chức vụ) ngay trong 1 câu lệnh SQL.
            // Điều này giúp tránh lỗi LazyInitializationException khi hiển thị tên chức vụ trên giao diện
            // sau khi EntityManager đã bị đóng, đồng thời khắc phục triệt để vấn đề N+1 query.
            return em.createQuery("SELECT e FROM Employee e JOIN FETCH e.role ORDER BY e.employeeCode", Employee.class).getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Tìm kiếm thông tin chi tiết của một nhân viên theo ID (Khóa chính).
     */
    @Override
    public Optional<Employee> findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Tương tự findAll, bắt buộc phải dùng JOIN FETCH để lấy kèm thông tin Chức vụ
            List<Employee> list = em.createQuery("SELECT e FROM Employee e JOIN FETCH e.role WHERE e.id = :id", Employee.class)
                    .setParameter("id", id)
                    .getResultList();
            return list.stream().findFirst(); // Trả về Optional chứa nhân viên đầu tiên (nếu có)
        } finally {
            em.close();
        }
    }

    /**
     * Tìm kiếm nhân viên chính xác theo Mã nhân viên (employeeCode).
     */
    @Override
    public Optional<Employee> findByCode(String employeeCode) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Sử dụng hàm LOWER() để đảm bảo việc tìm kiếm mã nhân viên không phân biệt chữ hoa, chữ thường
            List<Employee> list = em.createQuery(
                            "SELECT e FROM Employee e JOIN FETCH e.role WHERE LOWER(e.employeeCode) = LOWER(:code)", Employee.class)
                    .setParameter("code", employeeCode)
                    .getResultList();
            return list.stream().findFirst();
        } finally {
            em.close();
        }
    }

    /**
     * Tìm kiếm tương đối (LIKE) nhân viên dựa trên từ khóa nhập vào.
     * Hỗ trợ tìm kiếm cùng lúc trên nhiều trường: Mã nhân viên, Họ tên, hoặc Số điện thoại.
     */
    @Override
    public List<Employee> searchByKeyword(String keyword) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT e FROM Employee e JOIN FETCH e.role WHERE LOWER(e.employeeCode) LIKE LOWER(:kw) OR LOWER(e.fullName) LIKE LOWER(:kw) OR LOWER(e.phone) LIKE LOWER(:kw) ORDER BY e.fullName", Employee.class)
                    .setParameter("kw", "%" + keyword + "%") // Dấu % ở hai đầu giúp tìm chuỗi con
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Lưu mới một hồ sơ nhân viên vào cơ sở dữ liệu (INSERT).
     */
    @Override
    public Employee save(Employee employee) {
        EntityManager em = JpaUtil.getEntityManager();
        // Bắt đầu một Transaction vì đây là thao tác làm thay đổi dữ liệu (DML)
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(employee); // Lưu object vào CSDL
            tx.commit();
            return employee;
        } catch (Exception e) {
            // Hoàn tác (Rollback) mọi thay đổi nếu có bất kỳ lỗi gì xảy ra (vd: lỗi ràng buộc toàn vẹn)
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Cập nhật thông tin của một nhân viên đã tồn tại (UPDATE).
     */
    @Override
    public Employee update(Employee employee) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Employee merged = em.merge(employee); // Trộn dữ liệu mới vào bản ghi cũ có cùng ID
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
     * Xóa một nhân viên khỏi hệ thống dựa vào ID (DELETE).
     */
    @Override
    public void deleteById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // Cần truy vấn (find) entity lên bộ nhớ cache của Hibernate trước khi xóa
            Employee employee = em.find(Employee.class, id);
            if (employee != null) em.remove(employee);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Kiểm tra xem mã nhân viên đã được sử dụng hay chưa.
     * Thường dùng ở tầng Service để kiểm tra tính hợp lệ (Validation) trước khi tạo mới.
     */
    @Override
    public boolean existsByCode(String employeeCode) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Tối ưu hiệu suất bằng cách dùng COUNT() thay vì kéo toàn bộ object về
            Long count = em.createQuery(
                            "SELECT COUNT(e) FROM Employee e WHERE LOWER(e.employeeCode) = LOWER(:code)", Long.class)
                    .setParameter("code", employeeCode)
                    .getSingleResult();
            return count != null && count > 0; // Trả về true nếu số lượng đếm được lớn hơn 0
        } finally {
            em.close();
        }
    }
}
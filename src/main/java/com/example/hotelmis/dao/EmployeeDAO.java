package com.example.hotelmis.dao;

import com.example.hotelmis.model.entity.Employee;
import java.util.List;
import java.util.Optional;

/**
 * Interface quản lý dữ liệu Nhân viên (Employee).
 */
public interface EmployeeDAO {
    // Lấy toàn bộ danh sách nhân viên
    List<Employee> findAll();

    // Tìm nhân viên theo ID
    Optional<Employee> findById(Long id);

    // Tìm nhân viên chính xác theo Mã nhân viên (employeeCode)
    Optional<Employee> findByCode(String employeeCode);

    // Tìm kiếm theo từ khóa (Mã, Tên hoặc SĐT)
    List<Employee> searchByKeyword(String keyword);

    // Thêm mới hồ sơ nhân viên
    Employee save(Employee employee);

    // Cập nhật thông tin nhân viên
    Employee update(Employee employee);

    // Xóa nhân viên theo ID
    void deleteById(Long id);

    // Kiểm tra Mã nhân viên đã tồn tại trong CSDL chưa
    boolean existsByCode(String employeeCode);
}
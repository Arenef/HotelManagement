package com.example.hotelmis.service;

import com.example.hotelmis.model.entity.Employee;
import java.time.LocalDate;
import java.util.List;

/**
 * Interface định nghĩa các nghiệp vụ quản lý Nhân viên.
 */
public interface EmployeeService {
    // Lấy toàn bộ danh sách nhân viên trong hệ thống
    List<Employee> getAllEmployees();

    // Tìm kiếm nhân viên theo mã, tên hoặc số điện thoại
    List<Employee> searchEmployees(String keyword);

    // Lấy thông tin chi tiết nhân viên theo ID
    Employee getEmployeeById(Long id);

    // Tạo mới nhân viên và gán chức vụ (Role) qua roleId
    Employee createEmployee(String employeeCode, String fullName, LocalDate dateOfBirth,
                            String phone, Long roleId, Boolean active);

    // Cập nhật thông tin cá nhân và trạng thái làm việc của nhân viên
    Employee updateEmployee(Long id, String employeeCode, String fullName, LocalDate dateOfBirth,
                            String phone, Long roleId, Boolean active);

    // Xóa nhân viên khỏi hệ thống theo ID
    void deleteEmployee(Long id);
}
package com.example.hotelmis.service;

import com.example.hotelmis.model.entity.Role;
import java.math.BigDecimal;
import java.util.List;

/**
 * Interface định nghĩa các nghiệp vụ quản lý Chức vụ.
 */
public interface RoleService {
    // Lấy toàn bộ danh sách chức vụ
    List<Role> getAllRoles();

    // Tìm kiếm chức vụ theo mã hoặc tên
    List<Role> searchRoles(String keyword);

    // Lấy thông tin chi tiết chức vụ theo ID
    Role getRoleById(Long id);

    // Tạo mới một chức vụ với mã, tên và lương cơ bản
    Role createRole(String roleCode, String roleName, BigDecimal baseSalary);

    // Cập nhật thông tin chức vụ đã tồn tại
    Role updateRole(Long id, String roleCode, String roleName, BigDecimal baseSalary);

    // Xóa chức vụ khỏi hệ thống theo ID
    void deleteRole(Long id);
}
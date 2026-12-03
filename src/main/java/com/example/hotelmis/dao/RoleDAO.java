package com.example.hotelmis.dao;

import com.example.hotelmis.model.entity.Role;
import java.util.List;
import java.util.Optional;

/**
 * Interface quản lý dữ liệu Chức vụ (Role).
 */
public interface RoleDAO {
    // Lấy toàn bộ danh sách chức vụ
    List<Role> findAll();

    // Tìm chức vụ theo ID
    Optional<Role> findById(Long id);

    // Tìm chức vụ chính xác theo Mã (roleCode)
    Optional<Role> findByCode(String roleCode);

    // Tìm kiếm theo từ khóa (Mã hoặc Tên chức vụ)
    List<Role> searchByKeyword(String keyword);

    // Thêm mới chức vụ
    Role save(Role role);

    // Cập nhật thông tin chức vụ
    Role update(Role role);

    // Xóa chức vụ theo ID
    void deleteById(Long id);

    // Kiểm tra Mã chức vụ đã tồn tại chưa
    boolean existsByCode(String roleCode);
}
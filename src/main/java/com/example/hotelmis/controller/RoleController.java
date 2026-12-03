package com.example.hotelmis.controller;

import com.example.hotelmis.model.entity.Role;
import com.example.hotelmis.service.RoleService;
import java.math.BigDecimal;
import java.util.List;

/**
 * Lớp Điều khiển (Controller) quản lý danh mục Chức vụ (Roles) của nhân viên.
 * Nơi này tiếp nhận các yêu cầu từ giao diện người dùng (View) liên quan đến việc
 * thêm, sửa, xóa, hiển thị chức vụ và mức lương cơ bản tương ứng.
 */
public class RoleController {

    // Khai báo service để thực hiện các thao tác với cơ sở dữ liệu bảng Role
    private final RoleService roleService;

    /**
     * Constructor sử dụng cơ chế Dependency Injection.
     * Tiêm RoleService vào Controller khi khởi tạo đối tượng.
     */
    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    /**
     * Lấy toàn bộ danh sách các chức vụ hiện có trong hệ thống.
     * Thường được dùng để hiển thị dữ liệu lên bảng quản lý hoặc đổ vào danh sách chọn (ComboBox)
     * khi tạo mới/cập nhật nhân viên.
     */
    public List<Role> getAllRoles() {
        return roleService.getAllRoles();
    }

    /**
     * Tìm kiếm chức vụ dựa trên một từ khóa.
     * Từ khóa (keyword) thường dùng để tìm theo Mã chức vụ (roleCode) hoặc Tên chức vụ (roleName).
     */
    public List<Role> searchRoles(String keyword) {
        return roleService.searchRoles(keyword);
    }

    /**
     * Lấy thông tin chi tiết của một chức vụ cụ thể dựa vào ID.
     */
    public Role getRoleById(Long id) {
        return roleService.getRoleById(id);
    }

    /**
     * Tạo mới một chức vụ.
     * Nhận dữ liệu nhập từ form giao diện (chuỗi văn bản) và tiến hành ép kiểu
     * lương cơ bản sang định dạng tiền tệ trước khi gọi Service để lưu trữ.
     */
    public Role createRole(String roleCode, String roleName, String baseSalaryText) {
        // Ép kiểu chuỗi mức lương thành đối tượng BigDecimal
        BigDecimal baseSalary = parseBigDecimal(baseSalaryText, "Lương cơ bản");
        return roleService.createRole(roleCode, roleName, baseSalary);
    }

    /**
     * Cập nhật thông tin của một chức vụ đã tồn tại dựa vào ID.
     * Tương tự hàm tạo mới, thực hiện ép kiểu mức lương trước khi đẩy xuống tầng Service.
     */
    public Role updateRole(Long id, String roleCode, String roleName, String baseSalaryText) {
        // Ép kiểu chuỗi mức lương thành đối tượng BigDecimal
        BigDecimal baseSalary = parseBigDecimal(baseSalaryText, "Lương cơ bản");
        return roleService.updateRole(id, roleCode, roleName, baseSalary);
    }

    /**
     * Xóa một chức vụ khỏi hệ thống dựa vào ID.
     */
    public void deleteRole(Long id) {
        roleService.deleteRole(id);
    }

    /**
     * Hàm phụ trợ giúp kiểm tra và ép kiểu chuỗi (String) thành Tiền tệ (BigDecimal).
     * - Nếu người dùng để trống, mặc định gán mức lương là 0 (BigDecimal.ZERO).
     * - Bắt lỗi (Exception) và ném ra thông báo nếu người dùng nhập sai định dạng
     * (ví dụ: nhập chữ cái vào ô nhập tiền tệ).
     */
    private BigDecimal parseBigDecimal(String value, String fieldName) {
        try {
            if (value == null || value.trim().isEmpty()) {
                return BigDecimal.ZERO;
            }
            return new BigDecimal(value.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException(fieldName + " phải là một số hợp lệ.");
        }
    }
}
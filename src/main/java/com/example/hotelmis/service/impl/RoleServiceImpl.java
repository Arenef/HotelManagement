package com.example.hotelmis.service.impl;

import com.example.hotelmis.dao.RoleDAO;
import com.example.hotelmis.model.entity.Role;
import com.example.hotelmis.service.RoleService;
import java.math.BigDecimal;
import java.util.List;

/**
 * Lớp triển khai các dịch vụ quản lý chức vụ (Role Service Implementation).
 * Cung cấp các phương thức xử lý logic nghiệp vụ liên quan đến chức vụ nhân viên,
 * bao gồm CRUD và kiểm tra các ràng buộc dữ liệu (Validation).
 */
public class RoleServiceImpl implements RoleService {
    private final RoleDAO roleDAO;

    /**
     * Khởi tạo RoleServiceImpl với Dependency Injection.
     * @param roleDAO Đối tượng thực hiện các thao tác truy vấn dữ liệu chức vụ.
     */
    public RoleServiceImpl(RoleDAO roleDAO) {
        this.roleDAO = roleDAO;
    }

    /**
     * Truy xuất toàn bộ danh sách chức vụ có trong hệ thống.
     * @return Danh sách các đối tượng Role.
     */
    @Override
    public List<Role> getAllRoles() {
        return roleDAO.findAll();
    }

    /**
     * Tìm kiếm chức vụ dựa trên từ khóa (mã hoặc tên).
     * Trả về toàn bộ danh sách nếu từ khóa rỗng hoặc null.
     * @param keyword Từ khóa cần tìm kiếm.
     * @return Danh sách các chức vụ phù hợp.
     */
    @Override
    public List<Role> searchRoles(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return roleDAO.findAll();
        }
        return roleDAO.searchByKeyword(keyword.trim());
    }

    /**
     * Tìm một chức vụ cụ thể theo mã định danh (ID).
     * @param id ID của chức vụ cần tìm.
     * @return Đối tượng Role tương ứng.
     * @throws IllegalArgumentException Nếu không tìm thấy chức vụ với ID cung cấp.
     */
    @Override
    public Role getRoleById(Long id) {
        return roleDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy chức vụ với id = " + id));
    }

    /**
     * Thêm mới một chức vụ vào hệ thống.
     * Kiểm tra tính hợp lệ của dữ liệu và đảm bảo mã chức vụ (Role Code) là duy nhất.
     * @param roleCode Mã chức vụ (Unique).
     * @param roleName Tên chức vụ.
     * @param baseSalary Mức lương cơ bản.
     * @return Đối tượng Role sau khi được lưu.
     * @throws IllegalArgumentException Nếu dữ liệu không hợp lệ hoặc mã chức vụ đã tồn tại.
     */
    @Override
    public Role createRole(String roleCode, String roleName, BigDecimal baseSalary) {
        validate(roleCode, roleName, baseSalary);

        // Kiểm tra mã chức vụ có bị trùng không (UK)
        if (roleDAO.existsByCode(roleCode.trim())) {
            throw new IllegalArgumentException("Mã chức vụ đã tồn tại: " + roleCode);
        }

        Role role = new Role();
        role.setRoleCode(roleCode.trim());
        role.setRoleName(roleName.trim());
        role.setBaseSalary(baseSalary != null ? baseSalary : BigDecimal.ZERO);

        return roleDAO.save(role);
    }

    /**
     * Cập nhật thông tin của một chức vụ hiện có.
     * Đảm bảo mã chức vụ mới không xung đột với các chức vụ khác trong DB.
     * @param id ID của chức vụ cần cập nhật.
     * @param roleCode Mã chức vụ mới.
     * @param roleName Tên chức vụ mới.
     * @param baseSalary Mức lương cơ bản mới.
     * @return Đối tượng Role sau khi cập nhật thành công.
     */
    @Override
    public Role updateRole(Long id, String roleCode, String roleName, BigDecimal baseSalary) {
        validate(roleCode, roleName, baseSalary);

        Role existing = getRoleById(id);

        // Đảm bảo mã chức vụ mới không trùng với chức vụ khác
        Role sameCode = roleDAO.findByCode(roleCode.trim()).orElse(null);
        if (sameCode != null && !sameCode.getId().equals(id)) {
            throw new IllegalArgumentException("Mã chức vụ đã được sử dụng bởi một chức vụ khác.");
        }

        existing.setRoleCode(roleCode.trim());
        existing.setRoleName(roleName.trim());
        existing.setBaseSalary(baseSalary != null ? baseSalary : BigDecimal.ZERO);

        return roleDAO.update(existing);
    }

    /**
     * Xóa bỏ một chức vụ khỏi hệ thống.
     * Phương thức thực hiện kiểm tra sự tồn tại trước khi xóa.
     * @param id ID của chức vụ cần xóa.
     */
    @Override
    public void deleteRole(Long id) {
        getRoleById(id);
        roleDAO.deleteById(id);
    }

    // Hàm validate dữ liệu theo cấu trúc DB
    private void validate(String roleCode, String roleName, BigDecimal baseSalary) {
        if (roleCode == null || roleCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã chức vụ không được để trống.");
        }
        if (roleName == null || roleName.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên chức vụ không được để trống.");
        }
        if (roleCode.trim().length() > 20) {
            throw new IllegalArgumentException("Mã chức vụ tối đa 20 ký tự.");
        }
        if (roleName.trim().length() > 100) {
            throw new IllegalArgumentException("Tên chức vụ tối đa 100 ký tự.");
        }
        if (baseSalary == null || baseSalary.signum() < 0) {
            throw new IllegalArgumentException("Lương cơ bản phải lớn hơn hoặc bằng 0.");
        }
    }
}

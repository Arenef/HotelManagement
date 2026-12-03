package com.example.hotelmis.model.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Entity đại diện cho bảng 'roles' trong cơ sở dữ liệu.
 * Quản lý thông tin về các chức vụ và mức lương cơ bản của nhân viên.
 */
@Entity
@Table(name = "roles")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Khóa chính tự động tăng (Auto Increment)

    @Column(name = "role_code", nullable = false, unique = true, length = 20)
    private String roleCode; // Mã chức vụ (duy nhất, ví dụ: ADMIN, RECEPTIONIST, HOUSEKEEPING)

    @Column(name = "role_name", nullable = false, length = 100)
    private String roleName; // Tên hiển thị của chức vụ (ví dụ: Quản trị viên, Lễ tân)

    /**
     * Mức lương cơ bản của chức vụ.
     * precision = 14: Cho phép lưu số tiền lớn (tổng 14 chữ số).
     * scale = 2: Hỗ trợ 2 chữ số sau dấu phẩy thập phân.
     */
    @Column(name = "base_salary", nullable = false, precision = 14, scale = 2)
    private BigDecimal baseSalary = BigDecimal.ZERO;

    // Constructor mặc định bắt buộc cho cơ chế Reflection của JPA
    public Role() {
    }

    // Constructor đầy đủ tham số để khởi tạo nhanh một chức vụ mới
    public Role(String roleCode, String roleName, BigDecimal baseSalary) {
        this.roleCode = roleCode;
        this.roleName = roleName;
        this.baseSalary = baseSalary;
    }

    // --- CÁC HÀM GETTER & SETTER ---
    // Cho phép truy xuất và thay đổi thông tin của chức vụ

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRoleCode() { return roleCode; }
    public void setRoleCode(String roleCode) { this.roleCode = roleCode; }

    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }

    public BigDecimal getBaseSalary() { return baseSalary; }
    public void setBaseSalary(BigDecimal baseSalary) { this.baseSalary = baseSalary; }

    /**
     * Định dạng chuỗi hiển thị của chức vụ.
     * Thường dùng để hiển thị "Mã - Tên" trên các thành phần giao diện (UI) như JComboBox.
     */
    @Override
    public String toString() {
        return roleCode + " - " + roleName;
    }

    /**
     * So sánh hai chức vụ dựa trên ID duy nhất.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Role that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    /**
     * Tạo mã băm cho đối tượng dựa trên ID, hỗ trợ quản lý thực thể trong bộ nhớ.
     */
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
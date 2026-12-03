package com.example.hotelmis.model.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Entity đại diện cho bảng 'employees' trong cơ sở dữ liệu.
 * Lưu trữ thông tin chi tiết về nhân viên làm việc tại khách sạn.
 */
@Entity
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Khóa chính tự động tăng

    @Column(name = "employee_code", nullable = false, unique = true, length = 20)
    private String employeeCode; // Mã nhân viên (duy nhất), dùng để định danh trong nội bộ

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName; // Họ và tên đầy đủ của nhân viên

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth; // Ngày sinh (dùng LocalDate để chỉ lưu ngày/tháng/năm)

    @Column(length = 20)
    private String phone; // Số điện thoại liên lạc

    /**
     * Thiết lập mối quan hệ N-1 với thực thể Role (Nhiều nhân viên thuộc về 1 chức vụ).
     * FetchType.LAZY: Tránh việc tải dữ liệu Role không cần thiết khi chỉ muốn xem thông tin nhân viên.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @Column(nullable = false)
    private Boolean active = true; // Trạng thái hoạt động (true: đang làm việc, false: đã nghỉ việc)

    // Constructor mặc định bắt buộc cho cơ chế Reflection của JPA
    public Employee() {
    }

    // --- CÁC HÀM GETTER & SETTER ---
    // Giúp đóng gói dữ liệu và cung cấp quyền truy cập/chỉnh sửa thuộc tính an toàn

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmployeeCode() { return employeeCode; }
    public void setEmployeeCode(String employeeCode) { this.employeeCode = employeeCode; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    /**
     * Định dạng cách hiển thị nhân viên dưới dạng chuỗi (Mã - Tên).
     * Rất hữu ích khi hiển thị trong danh sách chọn (ComboBox) trên giao diện.
     */
    @Override
    public String toString() {
        return employeeCode + " - " + fullName;
    }

    /**
     * So sánh hai đối tượng nhân viên dựa trên ID duy nhất.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Employee that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    /**
     * Tạo mã băm cho đối tượng, giúp tối ưu khi lưu trữ trong các Collection như Set.
     */
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
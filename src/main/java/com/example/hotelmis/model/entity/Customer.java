package com.example.hotelmis.model.entity;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entity đại diện cho bảng 'customers'.
 * Lưu trữ thông tin cá nhân của khách hàng lưu trú tại khách sạn.
 */
@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Khóa chính tự động tăng (Auto Increment)

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName; // Họ tên khách hàng (bắt buộc, tối đa 150 ký tự)

    @Column(name = "identity_number", nullable = false, unique = true, length = 50)
    private String identityNumber; // Số CMND/CCCD/Passport (duy nhất, không được trùng)

    @Column(length = 20)
    private String phone; // Số điện thoại liên lạc

    @Column(length = 150)
    private String email; // Địa chỉ email khách hàng

    // Constructor mặc định bắt buộc cho Hibernate/JPA
    public Customer() {
    }

    // --- CÁC HÀM GETTER VÀ SETTER ---
    // Cho phép truy xuất và thay đổi thông tin khách hàng từ các lớp khác (Service, Controller)

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getIdentityNumber() { return identityNumber; }
    public void setIdentityNumber(String identityNumber) { this.identityNumber = identityNumber; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    /**
     * Định dạng cách hiển thị đối tượng khách hàng dưới dạng chuỗi.
     * Thường dùng để hiển thị thông tin dễ đọc trên các thành phần UI như JComboBox hoặc List.
     */
    @Override
    public String toString() {
        return fullName + " (" + identityNumber + ")";
    }

    /**
     * So sánh hai khách hàng dựa trên ID.
     * Đảm bảo tính chính xác khi kiểm tra thực thể trong Persistence Context của JPA.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Customer that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    /**
     * Tạo mã băm cho đối tượng dựa trên ID.
     * Hỗ trợ lưu trữ khách hàng hiệu quả trong các cấu trúc dữ liệu như HashSet hoặc HashMap.
     */
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
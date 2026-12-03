package com.example.hotelmis.model.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Entity đại diện cho bảng 'services' trong cơ sở dữ liệu.
 * Lưu trữ danh mục các dịch vụ mà khách sạn cung cấp (ví dụ: Giặt ủi, Buffet, Massage...).
 */
@Entity
@Table(name = "services")
public class HotelService {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Khóa chính tự động tăng (Auto Increment)

    @Column(name = "service_name", nullable = false, length = 150)
    private String serviceName; // Tên dịch vụ (bắt buộc, tối đa 150 ký tự)

    /**
     * Đơn giá của dịch vụ.
     * Sử dụng BigDecimal để đảm bảo độ chính xác tuyệt đối khi tính toán tiền tệ.
     * precision = 12: Tổng cộng 12 chữ số.
     * scale = 2: Có 2 chữ số sau dấu phẩy thập phân.
     */
    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice = BigDecimal.ZERO;

    // Constructor mặc định bắt buộc cho cơ chế Reflection của JPA/Hibernate
    public HotelService() {
    }

    // --- CÁC HÀM GETTER & SETTER ---
    // Cho phép các lớp khác truy xuất và thay đổi thông tin dịch vụ một cách an toàn

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    /**
     * Trả về tên dịch vụ khi đối tượng được in ra chuỗi.
     * Đặc biệt hữu ích khi đổ dữ liệu vào JComboBox trong Java Swing,
     * giúp giao diện hiển thị tên dịch vụ thay vì mã định danh bộ nhớ.
     */
    @Override
    public String toString() {
        return serviceName;
    }

    /**
     * So sánh hai đối tượng dịch vụ dựa trên ID duy nhất.
     * Đảm bảo tính nhất quán của thực thể trong Persistence Context.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HotelService that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    /**
     * Tạo mã băm cho đối tượng, hỗ trợ tối ưu hiệu suất khi lưu trữ
     * dịch vụ trong các cấu trúc dữ liệu như HashSet hoặc HashMap.
     */
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
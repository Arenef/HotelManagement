package com.example.hotelmis.model.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity đại diện cho bảng 'service_usages' trong cơ sở dữ liệu.
 * Ghi lại chi tiết các lần khách hàng sử dụng dịch vụ trong suốt thời gian lưu trú.
 */
@Entity
@Table(name = "service_usages")
public class ServiceUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Khóa chính tự động tăng

    /**
     * Thiết lập mối quan hệ N-1 với Booking (Nhiều lần dùng dịch vụ thuộc về 1 đơn đặt phòng).
     * Dùng để biết dịch vụ này sẽ được tính vào hóa đơn của ai.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    /**
     * Thiết lập mối quan hệ N-1 với HotelService (Lần sử dụng này dùng dịch vụ nào).
     * FetchType.LAZY: Chỉ tải thông tin dịch vụ khi cần dùng đến (tên, giá...).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", nullable = false)
    private HotelService service;

    @Column(name = "usage_date", nullable = false)
    private LocalDateTime usageDate; // Thời điểm thực tế khách sử dụng dịch vụ

    /**
     * Số lượng dịch vụ đã sử dụng.
     * Mặc định là 1. Logic nghiệp vụ yêu cầu số lượng phải > 0.
     */
    @Column(nullable = false)
    private Integer quantity = 1;

    // Constructor mặc định bắt buộc cho cơ chế Reflection của JPA
    public ServiceUsage() {
    }

    // --- CÁC HÀM GETTER & SETTER ---
    // Cho phép truy xuất và cập nhật thông tin sử dụng dịch vụ

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }

    public HotelService getService() { return service; }
    public void setService(HotelService service) { this.service = service; }

    public LocalDateTime getUsageDate() { return usageDate; }
    public void setUsageDate(LocalDateTime usageDate) { this.usageDate = usageDate; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    /**
     * So sánh hai bản ghi sử dụng dịch vụ dựa trên ID duy nhất.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceUsage that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    /**
     * Tạo mã băm cho thực thể dựa trên lớp, hỗ trợ quản lý trạng thái trong Hibernate.
     */
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
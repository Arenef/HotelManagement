package com.example.hotelmis.model.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Entity đại diện cho bảng 'room_types' trong cơ sở dữ liệu.
 * Quản lý các hạng phòng (ví dụ: Deluxe, Standard, Suite) và chính sách giá.
 */
@Entity
@Table(name = "room_types")
public class RoomType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Khóa chính tự động tăng (Auto Increment)

    @Column(name = "room_type_name", nullable = false, length = 100)
    private String roomTypeName; // Tên loại phòng (bắt buộc, tối đa 100 ký tự)

    /**
     * Giá thuê phòng tính theo ngày.
     * Sử dụng BigDecimal để đảm bảo độ chính xác tuyệt đối khi tính toán hóa đơn.
     * precision = 12, scale = 2: Hỗ trợ số tiền lớn và 2 chữ số thập phân.
     */
    @Column(name = "daily_rate", nullable = false, precision = 12, scale = 2)
    private BigDecimal dailyRate = BigDecimal.ZERO;

    @Column(name = "max_occupancy", nullable = false)
    private Integer maxOccupancy = 2; // Số lượng người ở tối đa cho phép (mặc định là 2)

    // Constructor mặc định bắt buộc cho cơ chế Reflection của JPA/Hibernate
    public RoomType() {}

    // --- CÁC HÀM GETTER & SETTER ---
    // Cho phép truy xuất và cập nhật các thuộc tính của loại phòng

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRoomTypeName() { return roomTypeName; }
    public void setRoomTypeName(String roomTypeName) { this.roomTypeName = roomTypeName; }

    public BigDecimal getDailyRate() { return dailyRate; }
    public void setDailyRate(BigDecimal dailyRate) { this.dailyRate = dailyRate; }

    public Integer getMaxOccupancy() { return maxOccupancy; }
    public void setMaxOccupancy(Integer maxOccupancy) { this.maxOccupancy = maxOccupancy; }

    /**
     * Định dạng cách hiển thị loại phòng dưới dạng chuỗi.
     * Giúp các thành phần UI (như JComboBox) hiển thị thông tin trực quan: "Tên loại (X người)".
     */
    @Override
    public String toString() {
        return roomTypeName + " (" + maxOccupancy + " người)";
    }
}
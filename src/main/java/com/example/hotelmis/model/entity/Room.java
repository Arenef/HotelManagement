package com.example.hotelmis.model.entity;

import com.example.hotelmis.model.enumtype.RoomStatus;
import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entity đại diện cho bảng 'rooms' trong cơ sở dữ liệu.
 * Quản lý thông tin chi tiết từng phòng vật lý của khách sạn.
 */
@Entity
@Table(name = "rooms")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Khóa chính tự động tăng (Auto Increment)

    @Column(name = "room_number", nullable = false, unique = true, length = 10)
    private String roomNumber; // Số phòng (Ví dụ: 101, A202), bắt buộc duy nhất

    /**
     * Thiết lập mối quan hệ N-1 với thực thể RoomType (Nhiều phòng thuộc về 1 loại phòng).
     * FetchType.LAZY: Chỉ tải dữ liệu loại phòng khi thực sự cần truy cập (giúp ứng dụng chạy nhanh hơn).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_type_id", nullable = false)
    private RoomType roomType;

    /**
     * Trạng thái hiện tại của phòng (AVAILABLE, OCCUPIED, CLEANING...).
     * EnumType.STRING: Lưu tên trạng thái vào DB dưới dạng chuỗi thay vì số để dễ quản lý.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RoomStatus status = RoomStatus.AVAILABLE;

    // Constructor mặc định bắt buộc cho cơ chế Reflection của JPA
    public Room() {
    }

    // --- CÁC HÀM GETTER & SETTER ---
    // Cho phép truy xuất và cập nhật dữ liệu cho các thuộc tính của phòng

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public RoomType getRoomType() { return roomType; }
    public void setRoomType(RoomType roomType) { this.roomType = roomType; }

    public RoomStatus getStatus() { return status; }
    public void setStatus(RoomStatus status) { this.status = status; }

    /**
     * Định dạng chuỗi hiển thị của phòng (Ví dụ: "Phòng 101").
     * Rất hữu ích khi hiển thị dữ liệu trực tiếp lên giao diện người dùng (UI).
     */
    @Override
    public String toString() {
        return "Phòng " + roomNumber;
    }

    /**
     * So sánh hai đối tượng phòng dựa trên ID duy nhất.
     * Đảm bảo tính nhất quán khi phòng được quản lý trong Persistence Context.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Room that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    /**
     * Tạo mã băm cho thực thể dựa trên lớp của nó, hỗ trợ tối ưu khi lưu trữ trong Set/Map.
     */
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
package com.example.hotelmis.model.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * Class định nghĩa Khóa chính phức hợp (Composite Key) cho Entity BookingDetail.
 * Quy tắc bắt buộc khi dùng @IdClass trong JPA:
 * 1. Phải implements Serializable.
 * 2. Phải có Constructor không tham số.
 * 3. Tên thuộc tính phải trùng khớp với tên khai báo trong Entity chính.
 */
public class BookingDetailId implements Serializable {

    // Đại diện cho ID của đơn đặt phòng (booking_id)
    private Long booking;

    // Đại diện cho ID của phòng (room_id)
    private Long room;

    // Constructor mặc định (bắt buộc) để Hibernate có thể khởi tạo đối tượng qua Reflection
    public BookingDetailId() {}

    // Constructor đầy đủ tham số giúp khởi tạo nhanh khóa chính khi truy vấn
    public BookingDetailId(Long booking, Long room) {
        this.booking = booking;
        this.room = room;
    }

    // --- GETTERS & SETTERS ---
    // Cho phép Hibernate và Programmer truy cập/thay đổi giá trị của khóa

    public Long getBooking() { return booking; }
    public void setBooking(Long booking) { this.booking = booking; }

    public Long getRoom() { return room; }
    public void setRoom(Long room) { this.room = room; }

    /**
     * So sánh hai đối tượng khóa chính.
     * JPA dùng hàm này để kiểm tra xem hai thực thể trong Persistence Context có là một hay không.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BookingDetailId that)) return false;
        return Objects.equals(booking, that.booking) && Objects.equals(room, that.room);
    }

    /**
     * Tạo mã băm duy nhất cho cặp (booking, room).
     * Bắt buộc phải đi kèm với equals() để đảm bảo tính chính xác khi lưu trữ trong Hash-based Collections.
     */
    @Override
    public int hashCode() {
        return Objects.hash(booking, room);
    }
}
package com.example.hotelmis.model.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity đại diện cho bảng 'booking_details'.
 * Đây là bảng trung gian giải quyết mối quan hệ n-n giữa Booking và Room.
 * Sử dụng @IdClass để định nghĩa khóa chính gồm nhiều cột (Composite Primary Key).
 */
@Entity
@Table(name = "booking_details")
@IdClass(BookingDetailId.class)
public class BookingDetail {

    /**
     * Khóa ngoại liên kết tới Booking, đồng thời đóng vai trò là một phần của Khóa chính.
     * FetchType.LAZY: Tối ưu hiệu suất, chỉ tải thông tin đơn đặt khi cần thiết.
     */
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    /**
     * Khóa ngoại liên kết tới Room, đồng thời đóng vai trò là một phần của Khóa chính.
     * Đảm bảo một phòng không thể xuất hiện 2 lần trong cùng một đơn đặt (tại cùng thời điểm).
     */
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @Column(name = "actual_check_in_date")
    private LocalDateTime actualCheckInDate; // Thời điểm khách thực tế nhận phòng (Check-in)

    @Column(name = "actual_check_out_date")
    private LocalDateTime actualCheckOutDate; // Thời điểm khách thực tế trả phòng (Check-out)

    // Constructor mặc định bắt buộc cho JPA
    public BookingDetail() {
    }

    // --- CÁC HÀM GETTER & SETTER ---
    // Dùng để truy xuất và cập nhật dữ liệu cho các thuộc tính của chi tiết đặt phòng

    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }

    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }

    public LocalDateTime getActualCheckInDate() { return actualCheckInDate; }
    public void setActualCheckInDate(LocalDateTime actualCheckInDate) { this.actualCheckInDate = actualCheckInDate; }

    public LocalDateTime getActualCheckOutDate() { return actualCheckOutDate; }
    public void setActualCheckOutDate(LocalDateTime actualCheckOutDate) { this.actualCheckOutDate = actualCheckOutDate; }

    /**
     * So sánh hai đối tượng BookingDetail.
     * Vì sử dụng khóa chính phức hợp, việc so sánh phải dựa trên cả 'booking' và 'room'.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BookingDetail that)) return false;
        return Objects.equals(booking, that.booking) && Objects.equals(room, that.room);
    }

    /**
     * Tạo mã băm dựa trên cặp định danh (booking, room).
     * Quan trọng khi làm việc với các tập hợp (Set) hoặc quản lý trạng thái của JPA.
     */
    @Override
    public int hashCode() {
        return Objects.hash(booking, room);
    }
}
package com.example.hotelmis.service;

import com.example.hotelmis.model.entity.BookingDetail;
import java.time.LocalDateTime;
import java.util.List;

public interface BookingDetailService {
    List<BookingDetail> getAllDetails();

    /** Lấy danh sách chi tiết phòng theo ID đơn đặt */
    List<BookingDetail> getDetailsByBookingId(Long bookingId);

    /**
     * Thêm phòng vào đơn đặt phòng hiện có
     */
    BookingDetail createDetail(Long bookingId, Long roomId, LocalDateTime checkIn, LocalDateTime checkOut);

    /**
     * Cập nhật thời gian nhận/trả phòng thực tế
     */
    BookingDetail updateDetail(Long bookingId, Long roomId, LocalDateTime checkIn, LocalDateTime checkOut);

    /** Xóa phòng khỏi đơn đặt */
    void deleteDetail(Long bookingId, Long roomId);
}
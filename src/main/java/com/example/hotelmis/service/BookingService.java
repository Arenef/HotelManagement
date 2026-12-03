package com.example.hotelmis.service;

import com.example.hotelmis.model.entity.Booking;
import com.example.hotelmis.model.enumtype.BookingStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Interface định nghĩa các nghiệp vụ quản lý Đơn đặt phòng.
 */
public interface BookingService {
    // Lấy toàn bộ danh sách đơn đặt phòng
    List<Booking> getAllBookings();

    // Tìm kiếm đơn đặt phòng theo từ khóa
    List<Booking> searchBookings(String keyword);

    // Lấy thông tin đơn đặt phòng theo ID
    Booking getBookingById(Long id);

    // Nghiệp vụ tạo mới một đơn đặt phòng
    Booking createBooking(String bookingCode, Long customerId, Long employeeId, LocalDateTime bookingDate, BigDecimal depositAmount, BookingStatus status);

    // Cập nhật thông tin đơn đặt phòng đã tồn tại
    Booking updateBooking(Long id, String bookingCode, Long customerId, Long employeeId, LocalDateTime bookingDate, BigDecimal depositAmount, BookingStatus status);

    // Xóa đơn đặt phòng theo ID
    void deleteBooking(Long id);
}
package com.example.hotelmis.dao;

import com.example.hotelmis.model.entity.BookingDetail;
import java.util.List;
import java.util.Optional;

public interface BookingDetailDAO {
    /** Lấy danh sách tất cả các phòng đã được đặt */
    List<BookingDetail> findAll();

    /** Tìm danh sách các phòng thuộc về MỘT đơn đặt phòng cụ thể (dùng cho View) [3] */
    List<BookingDetail> findByBookingId(Long bookingId);

    /** Tìm chính xác 1 bản ghi dựa trên ID của Đơn đặt và ID của Phòng (Composite PK) */
    Optional<BookingDetail> findByIds(Long bookingId, Long roomId);

    /** Thêm chi tiết phòng mới vào đơn đặt */
    BookingDetail save(BookingDetail detail);

    /** Cập nhật thông tin nhận/trả phòng */
    BookingDetail update(BookingDetail detail);

    /** Xóa một phòng ra khỏi đơn đặt phòng */
    void deleteByIds(Long bookingId, Long roomId);
}
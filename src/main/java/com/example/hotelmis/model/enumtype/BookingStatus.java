package com.example.hotelmis.model.enumtype;

/**
 * Các trạng thái của một đơn đặt phòng.
 */
public enum BookingStatus {
    // Đã xác nhận đặt phòng, chờ khách đến
    CONFIRMED,

    // Khách đã thực hiện thủ tục nhận phòng
    CHECKED_IN,

    // Đã trả phòng và hoàn tất thanh toán
    COMPLETED,

    // Đơn đặt phòng đã bị hủy bỏ
    CANCELLED
}
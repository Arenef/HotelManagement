package com.example.hotelmis.model.dto;

import java.math.BigDecimal;

/**
 * DTO báo cáo doanh thu theo từng hạng phòng.
 */
public record RoomTypeRevenueDTO(
        String roomTypeName,      // Tên hạng phòng (Standard, Deluxe...)
        Long totalBookings,       // Tổng số lượt đặt phòng của hạng này
        BigDecimal generatedRevenue // Tổng doanh thu thu được từ hạng phòng này
) {
    // Record tự động tạo Constructor và các hàm lấy giá trị (roomTypeName(), totalBookings()...)
}
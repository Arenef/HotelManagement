package com.example.hotelmis.model.dto;

/**
 * DTO đếm số lượng giao dịch theo trạng thái.
 */
public record BookingStatusCountDTO(
        String status,
        Long totalBookings
) {}
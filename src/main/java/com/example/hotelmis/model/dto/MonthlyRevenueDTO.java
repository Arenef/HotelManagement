package com.example.hotelmis.model.dto;
import java.math.BigDecimal;

/**
 * DTO chứa dữ liệu báo cáo doanh thu theo từng tháng.
 */
public record MonthlyRevenueDTO(
        Integer year,           // Năm thống kê
        Integer month,          // Tháng thống kê
        BigDecimal totalRevenue   // Tổng doanh thu thu được trong tháng
) {
    // Record tự động tạo Constructor và các hàm lấy giá trị (year(), month(), totalRevenue())
}
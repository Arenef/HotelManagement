package com.example.hotelmis.model.dto;
import java.math.BigDecimal;

/**
 * DTO chứa thông tin tổng chi tiêu của từng khách hàng.
 * @param identityNumber Số CMND/CCCD của khách
 * @param customerName Họ và tên khách hàng
 * @param totalSpent Tổng số tiền khách đã thanh toán
 */
public record CustomerSpendingDTO(
        String identityNumber,
        String customerName,
        BigDecimal totalSpent
) {
    // Record tự động tạo Constructor và các hàm truy xuất dữ liệu
}
package com.example.hotelmis.dao;

import com.example.hotelmis.model.dto.*;
import java.util.List;

/**
 * Interface định nghĩa các truy vấn báo cáo, thống kê (Report).
 */
public interface ReportDAO {
    // Thống kê doanh thu tổng hợp theo từng tháng
    List<MonthlyRevenueDTO> getRevenueByMonth();

    // Thống kê danh sách khách hàng chi tiêu nhiều nhất (khách VIP)
    List<CustomerSpendingDTO> getTopSpendingCustomers();

    // Thống kê doanh thu phân loại theo từng hạng phòng (Loại phòng)
    List<RoomTypeRevenueDTO> getRoomTypeRevenue();

    // Thống kê số lượng đơn đặt phòng theo từng trạng thái (Đã đặt, Đã hủy...)
    List<BookingStatusCountDTO> countBookingsByStatus();
}
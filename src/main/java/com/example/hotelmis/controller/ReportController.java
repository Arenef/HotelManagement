package com.example.hotelmis.controller;

import com.example.hotelmis.dao.ReportDAO;
import com.example.hotelmis.model.dto.*;
import java.util.List;

/**
 * Lớp Điều khiển (Controller) chuyên xử lý các nghiệp vụ Báo cáo và Thống kê (Reports).
 * Lưu ý: Thường trong các tác vụ thống kê chỉ đọc (read-only) và truy vấn phức tạp,
 * Controller có thể gọi trực tiếp xuống tầng DAO (Data Access Object) thông qua DTO
 * (Data Transfer Object) để tối ưu hiệu suất, thay vì phải đi qua tầng Service.
 */
public class ReportController {

    // Khai báo đối tượng DAO thực hiện các câu truy vấn thống kê trong CSDL
    private final ReportDAO reportDAO;

    /**
     * Constructor sử dụng cơ chế Dependency Injection.
     * Tiêm ReportDAO vào Controller khi khởi tạo.
     */
    public ReportController(ReportDAO reportDAO) {
        this.reportDAO = reportDAO;
    }

    /**
     * Lấy dữ liệu thống kê doanh thu theo từng tháng.
     * Dữ liệu trả về (MonthlyRevenueDTO) thường dùng để vẽ biểu đồ đường (Line chart) hoặc biểu đồ cột (Bar chart) doanh thu.
     */
    public List<MonthlyRevenueDTO> getMonthlyRevenue() { return reportDAO.getRevenueByMonth(); }

    /**
     * Lấy danh sách các khách hàng chi tiêu nhiều nhất (Top khách hàng VIP).
     * Dữ liệu trả về (CustomerSpendingDTO) thường dùng để lập danh sách tri ân khách hàng hoặc thống kê tệp khách hàng tiềm năng.
     */
    public List<CustomerSpendingDTO> getTopSpendingCustomers() { return reportDAO.getTopSpendingCustomers(); }

    /**
     * Lấy dữ liệu thống kê doanh thu được phân loại theo từng hạng phòng (VD: Standard, Deluxe, Suite...).
     * Dữ liệu trả về (RoomTypeRevenueDTO) thường dùng để vẽ biểu đồ tròn (Pie chart) đánh giá loại phòng nào mang lại lợi nhuận cao nhất.
     */
    public List<RoomTypeRevenueDTO> getRoomTypeRevenue() { return reportDAO.getRoomTypeRevenue(); }

    /**
     * Lấy số lượng thống kê các phiếu đặt phòng được nhóm theo trạng thái (VD: Đã xác nhận, Đã nhận phòng, Đã hủy...).
     * Dữ liệu trả về (BookingStatusCountDTO) giúp ban quản lý nắm bắt tình hình vận hành hiện tại của khách sạn.
     */
    public List<BookingStatusCountDTO> countBookingsByStatus() { return reportDAO.countBookingsByStatus(); }
}
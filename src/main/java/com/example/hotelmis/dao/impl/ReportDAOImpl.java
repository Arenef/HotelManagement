package com.example.hotelmis.dao.impl;

import com.example.hotelmis.config.JpaUtil;
import com.example.hotelmis.dao.ReportDAO;
import com.example.hotelmis.model.dto.*;
import jakarta.persistence.EntityManager;
import java.util.List;

/**
 * Lớp Triển khai (Implementation) của tầng DAO chuyên xử lý các truy vấn Thống kê - Báo cáo.
 * Lớp này sử dụng kỹ thuật "JPQL Constructor Expression" (SELECT new ...) để map thẳng
 * kết quả truy vấn từ DB vào các class DTO (Data Transfer Object) thay vì kéo toàn bộ
 * Entity nặng nề lên bộ nhớ. Điều này giúp tối ưu hóa hiệu suất đọc dữ liệu rất nhiều.
 */
public class ReportDAOImpl implements ReportDAO {

    /**
     * Thống kê tổng doanh thu theo từng tháng trong năm.
     */
    @Override
    public List<MonthlyRevenueDTO> getRevenueByMonth() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Sử dụng các hàm YEAR() và MONTH() của JPQL để trích xuất thời gian từ bookingDate.
            // Chỉ tính tổng tiền (SUM) của những đơn đặt phòng đã hoàn tất (COMPLETED).
            return em.createQuery(
                            "SELECT new com.example.hotelmis.model.dto.MonthlyRevenueDTO(" +
                                    "YEAR(b.bookingDate), MONTH(b.bookingDate), SUM(b.depositAmount)) " +
                                    "FROM Booking b WHERE b.status = 'COMPLETED' " +
                                    "GROUP BY YEAR(b.bookingDate), MONTH(b.bookingDate) " +
                                    "ORDER BY YEAR(b.bookingDate) DESC, MONTH(b.bookingDate) DESC", MonthlyRevenueDTO.class)
                    .getResultList();
        } finally { em.close(); }
    }

    /**
     * Thống kê top những khách hàng chi tiêu nhiều nhất (khách VIP).
     */
    @Override
    public List<CustomerSpendingDTO> getTopSpendingCustomers() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // JOIN bảng Booking với Customer để lấy thông tin người đặt.
            // GROUP BY theo CCCD và Tên khách hàng để cộng dồn (SUM) tất cả các lần họ đặt phòng.
            // ORDER BY DESC để đưa những người chi nhiều tiền nhất lên đầu danh sách.
            return em.createQuery(
                            "SELECT new com.example.hotelmis.model.dto.CustomerSpendingDTO(" +
                                    "c.identityNumber, c.fullName, SUM(b.depositAmount)) " +
                                    "FROM Booking b JOIN b.customer c WHERE b.status = 'COMPLETED' " +
                                    "GROUP BY c.identityNumber, c.fullName " +
                                    "ORDER BY SUM(b.depositAmount) DESC", CustomerSpendingDTO.class)
                    .getResultList();
        } finally { em.close(); }
    }

    /**
     * Thống kê doanh thu mang lại từ từng hạng phòng cụ thể (VD: Standard, Deluxe...).
     */
    @Override
    public List<RoomTypeRevenueDTO> getRoomTypeRevenue() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Thống kê hạng phòng nào mang lại nhiều tiền nhất dựa trên số đơn đặt và giá ngày.
            // Câu truy vấn này thực hiện JOIN liên hoàn 4 bảng: BookingDetail -> Room -> RoomType -> Booking
            // để có thể gom nhóm (GROUP BY) theo tên hạng phòng và tính tổng giá tiền.
            return em.createQuery(
                            "SELECT new com.example.hotelmis.model.dto.RoomTypeRevenueDTO(" +
                                    "rt.roomTypeName, COUNT(bd.booking.id), SUM(rt.dailyRate)) " +
                                    "FROM BookingDetail bd JOIN bd.room r JOIN r.roomType rt JOIN bd.booking b " +
                                    "WHERE b.status = 'COMPLETED' " +
                                    "GROUP BY rt.roomTypeName " +
                                    "ORDER BY SUM(rt.dailyRate) DESC", RoomTypeRevenueDTO.class)
                    .getResultList();
        } finally { em.close(); }
    }

    /**
     * Thống kê số lượng phiếu đặt phòng theo từng trạng thái (Đã xác nhận, Đã hủy...).
     */
    @Override
    public List<BookingStatusCountDTO> countBookingsByStatus() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Đếm số lượng đơn theo từng trạng thái (CONFIRMED, CHECKED_IN...)
            // Sử dụng CAST(b.status AS string) để ép kiểu Enum thành chuỗi (String)
            // cho phù hợp với hàm khởi tạo của BookingStatusCountDTO.
            return em.createQuery(
                            "SELECT new com.example.hotelmis.model.dto.BookingStatusCountDTO(" +
                                    "CAST(b.status AS string), COUNT(b)) " +
                                    "FROM Booking b GROUP BY b.status", BookingStatusCountDTO.class)
                    .getResultList();
        } finally { em.close(); }
    }
}
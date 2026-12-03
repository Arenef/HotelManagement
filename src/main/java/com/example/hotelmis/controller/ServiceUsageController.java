package com.example.hotelmis.controller;

import com.example.hotelmis.model.entity.Booking;
import com.example.hotelmis.model.entity.HotelService;
import com.example.hotelmis.model.entity.ServiceUsage;
import com.example.hotelmis.service.BookingService; // Service lấy danh sách Booking
import com.example.hotelmis.service.HotelServiceService; // Service lấy danh sách Dịch vụ
import com.example.hotelmis.service.ServiceUsageService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Lớp Điều khiển (Controller) quản lý việc khách hàng sử dụng các dịch vụ phát sinh
 * (ví dụ: gọi đồ ăn, giặt ủi, massage...) trong quá trình lưu trú.
 * Đây là nơi xử lý bảng trung gian kết nối giữa Lượt đặt phòng (Booking) và Dịch vụ (HotelService).
 */
public class ServiceUsageController {

    // Khai báo các service cần thiết để tương tác với cơ sở dữ liệu
    private final ServiceUsageService serviceUsageService;
    private final BookingService bookingService;
    private final HotelServiceService hotelServiceService;

    /**
     * Constructor sử dụng cơ chế Dependency Injection.
     * Tiêm (inject) các service cần thiết vào Controller khi khởi tạo.
     */
    public ServiceUsageController(ServiceUsageService serviceUsageService,
                                  BookingService bookingService,
                                  HotelServiceService hotelServiceService) {
        this.serviceUsageService = serviceUsageService;
        this.bookingService = bookingService;
        this.hotelServiceService = hotelServiceService;
    }

    /**
     * Lấy toàn bộ lịch sử sử dụng dịch vụ của tất cả khách hàng.
     * Thường dùng để hiển thị lên bảng (Table) thống kê hoặc đối soát.
     */
    public List<ServiceUsage> getAllServiceUsages() {
        return serviceUsageService.getAllServiceUsages();
    }

    // --- CÁC HÀM CUNG CẤP DỮ LIỆU CHO COMBOBOX TRÊN VIEW ---

    /**
     * Lấy danh sách các Phiếu đặt phòng (Bookings).
     * Dùng để đổ dữ liệu vào danh sách chọn (ComboBox), giúp nhân viên xác định
     * việc sử dụng dịch vụ này thuộc về lượt đặt phòng nào.
     */
    public List<Booking> getAllBookings() {
        return bookingService.getAllBookings();
    }

    /**
     * Lấy danh mục tất cả các dịch vụ hiện có của khách sạn.
     * Dùng để đổ dữ liệu vào danh sách chọn (ComboBox) cho nhân viên chọn khi khách gọi dịch vụ.
     */
    public List<HotelService> getAllHotelServices() {
        return hotelServiceService.getAllHotelServices();
    }

    // --- CÁC HÀM XỬ LÝ CRUD TỪ GIAO DIỆN ---

    /**
     * Ghi nhận một lượt khách sử dụng dịch vụ mới.
     * Nhận dữ liệu dưới dạng chuỗi (String) từ form nhập liệu, sau đó ép kiểu an toàn
     * sang định dạng ngày tháng và số nguyên trước khi gọi Service để lưu.
     */
    public ServiceUsage createServiceUsage(Long bookingId, Long serviceId, String usageDateText, String quantityText) {
        // Ép kiểu an toàn từ String sang các định dạng tương ứng
        LocalDateTime usageDate = parseLocalDateTime(usageDateText, "Ngày giờ sử dụng");
        Integer quantity = parseInteger(quantityText, "Số lượng");

        return serviceUsageService.createServiceUsage(bookingId, serviceId, usageDate, quantity);
    }

    /**
     * Cập nhật thông tin của một bản ghi sử dụng dịch vụ đã tồn tại (dựa vào ID).
     * Thường dùng khi nhân viên nhập sai số lượng hoặc khách muốn đổi/gọi thêm dịch vụ.
     */
    public ServiceUsage updateServiceUsage(Long id, Long bookingId, Long serviceId, String usageDateText, String quantityText) {
        LocalDateTime usageDate = parseLocalDateTime(usageDateText, "Ngày giờ sử dụng");
        Integer quantity = parseInteger(quantityText, "Số lượng");

        return serviceUsageService.updateServiceUsage(id, bookingId, serviceId, usageDate, quantity);
    }

    /**
     * Xóa một bản ghi sử dụng dịch vụ khỏi hệ thống dựa vào ID.
     */
    public void deleteServiceUsage(Long id) {
        serviceUsageService.deleteServiceUsage(id);
    }

    // --- HÀM PHỤ TRỢ (HELPER METHODS) ĐỂ ÉP KIỂU VÀ BẮT LỖI ---

    /**
     * Hàm tiện ích kiểm tra và ép kiểu chuỗi (String) sang Số nguyên (Integer).
     * - Cảnh báo lỗi nếu người dùng để trống ô nhập số lượng.
     * - Bắt lỗi (Exception) và ném thông báo nếu người dùng nhập chữ cái hoặc số thập phân.
     */
    private Integer parseInteger(String value, String fieldName) {
        try {
            if (value == null || value.trim().isEmpty()) {
                throw new IllegalArgumentException(fieldName + " không được để trống.");
            }
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " phải là một số nguyên hợp lệ.");
        }
    }

    /**
     * Hàm tiện ích kiểm tra và ép kiểu chuỗi (String) sang Ngày giờ (LocalDateTime).
     * - Nếu để trống, hệ thống sẽ tự động lấy ngày giờ hiện tại (rất tiện khi khách vừa gọi dịch vụ xong).
     * - Bắt lỗi định dạng nếu nhập sai chuẩn yyyy-MM-dd HH:mm:ss.
     */
    private LocalDateTime parseLocalDateTime(String dateText, String fieldName) {
        try {
            if (dateText == null || dateText.trim().isEmpty()) {
                return LocalDateTime.now(); // Mặc định lấy giờ hiện tại nếu để trống
            }
            // Định dạng chuẩn yyyy-MM-dd HH:mm:ss tương ứng với kiểu DATETIME trong MySQL
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            return LocalDateTime.parse(dateText.trim(), formatter);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(fieldName + " sai định dạng. Vui lòng nhập theo chuẩn yyyy-MM-dd HH:mm:ss (VD: 2023-10-01 14:30:00).");
        }
    }
}
package com.example.hotelmis.controller;

import com.example.hotelmis.model.entity.Booking;
import com.example.hotelmis.model.entity.BookingDetail;
import com.example.hotelmis.model.entity.Room;
import com.example.hotelmis.service.BookingDetailService;
import com.example.hotelmis.service.BookingService;
import com.example.hotelmis.service.RoomService; // Giả định bạn đã tạo RoomService

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Lớp Controller quản lý các nghiệp vụ của "Chi tiết đặt phòng" (BookingDetail).
 * Đây là nơi xử lý bảng trung gian kết nối giữa Lượt đặt phòng (Booking) và Phòng cụ thể (Room).
 */
public class BookingDetailController {

    // Các service cần thiết để tương tác với cơ sở dữ liệu
    private final BookingDetailService detailService;
    private final BookingService bookingService;
    private final RoomService roomService;

    /**
     * Constructor sử dụng Dependency Injection.
     * Tiêm các service vào controller để có thể gọi các hàm lấy dữ liệu, thêm, sửa, xóa.
     */
    public BookingDetailController(BookingDetailService detailService, BookingService bookingService, RoomService roomService) {
        this.detailService = detailService;
        this.bookingService = bookingService;
        this.roomService = roomService;
    }

    /**
     * Lấy toàn bộ danh sách chi tiết đặt phòng để hiển thị lên bảng dữ liệu (JTable/DataGrid).
     */
    public List<BookingDetail> getAllDetails() {
        return detailService.getAllDetails();
    }

    // --- CÁC HÀM CUNG CẤP DỮ LIỆU CHO GIAO DIỆN (View) ---

    /**
     * Lấy danh sách các Phiếu đặt phòng (Bookings).
     * Dùng để đổ dữ liệu vào danh sách chọn (JComboBox) khi người dùng muốn thêm phòng vào một phiếu đặt.
     */
    public List<Booking> getAllBookings() {
        return bookingService.getAllBookings();
    }

    /**
     * Lấy danh sách toàn bộ Phòng (Rooms).
     * Dùng để đổ dữ liệu vào danh sách chọn (JComboBox) để người dùng chọn phòng thực tế sẽ giao cho khách.
     */
    public List<Room> getAllRooms() {
        return roomService.getAllRooms();
    }

    // --- CÁC HÀM XỬ LÝ THAO TÁC NGƯỜI DÙNG (CRUD) ---

    /**
     * Tạo mới một bản ghi chi tiết đặt phòng (Gắn 1 phòng vào 1 mã đặt phòng).
     * Dữ liệu ngày tháng nhập từ text sẽ được ép kiểu thành LocalDateTime trước khi gọi Service.
     */
    public BookingDetail createDetail(Long bookingId, Long roomId, String checkInText, String checkOutText) {
        LocalDateTime checkIn = parseDate(checkInText, "Ngày nhận phòng (Check-in)");
        LocalDateTime checkOut = parseDate(checkOutText, "Ngày trả phòng (Check-out)");

        return detailService.createDetail(bookingId, roomId, checkIn, checkOut);
    }

    /**
     * Cập nhật thông tin nhận/trả phòng thực tế của một phòng cụ thể trong một lượt đặt.
     * Cần cả bookingId và roomId vì đây là khóa chính phức hợp (Composite Key).
     */
    public BookingDetail updateDetail(Long bookingId, Long roomId, String checkInText, String checkOutText) {
        LocalDateTime checkIn = parseDate(checkInText, "Ngày nhận phòng (Check-in)");
        LocalDateTime checkOut = parseDate(checkOutText, "Ngày trả phòng (Check-out)");

        return detailService.updateDetail(bookingId, roomId, checkIn, checkOut);
    }

    /**
     * Xóa một phòng khỏi phiếu đặt phòng.
     * Cần truyền vào khóa chính phức hợp để xác định chính xác bản ghi cần xóa.
     */
    public void deleteDetail(Long bookingId, Long roomId) {
        detailService.deleteDetail(bookingId, roomId);
    }

    // --- CÁC HÀM TIỆN ÍCH (Helper Methods) ---

    /**
     * Hàm phụ trợ chuyển chuỗi String nhập từ giao diện sang kiểu LocalDateTime.
     * Đặc điểm: Cho phép để trống (return null) vì thực tế khi khách mới đặt phòng,
     * họ chưa thực sự nhận phòng (check-in) hoặc trả phòng (check-out) nên thời gian này chưa có.
     */
    private LocalDateTime parseDate(String dateText, String fieldName) {
        // Trả về null nếu người dùng không nhập gì, phù hợp với thiết kế CSDL (có thể null)
        if (dateText == null || dateText.trim().isEmpty()) {
            return null;
        }
        try {
            // Định dạng ngày giờ chuẩn để parse
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            return LocalDateTime.parse(dateText.trim(), formatter);
        } catch (DateTimeParseException e) {
            // Ném lỗi báo cho UI nếu người dùng nhập sai định dạng
            throw new IllegalArgumentException(fieldName + " sai định dạng. Chuẩn là: yyyy-MM-dd HH:mm:ss.");
        }
    }
}
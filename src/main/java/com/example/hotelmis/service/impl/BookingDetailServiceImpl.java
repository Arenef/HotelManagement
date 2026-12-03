package com.example.hotelmis.service.impl;

import com.example.hotelmis.dao.BookingDAO;
import com.example.hotelmis.dao.BookingDetailDAO;
import com.example.hotelmis.dao.RoomDAO; // Yêu cầu phải có RoomDAO để kiểm tra thông tin phòng
import com.example.hotelmis.model.entity.Booking;
import com.example.hotelmis.model.entity.BookingDetail;
import com.example.hotelmis.model.entity.Room;
import com.example.hotelmis.service.BookingDetailService;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Lớp triển khai (Implementation) của tầng Service xử lý các nghiệp vụ liên quan đến Chi tiết đơn đặt phòng (BookingDetail).
 * Nơi chứa các quy tắc nghiệp vụ (Business Logic) trước khi gọi xuống tầng DAO để thao tác với cơ sở dữ liệu.
 */
public class BookingDetailServiceImpl implements BookingDetailService {

    // Khai báo các Dependency (DAO) cần thiết để tương tác với cơ sở dữ liệu
    private final BookingDetailDAO detailDAO;
    private final BookingDAO bookingDAO;
    private final RoomDAO roomDAO;

    /** * Constructor: Tiêm (Inject) các DAO vào để lấy dữ liệu khóa ngoại và kiểm tra logic nghiệp vụ.
     * Cách làm này giúp dễ dàng viết Unit Test (thông qua Mock object) và quản lý phụ thuộc tốt hơn.
     */
    public BookingDetailServiceImpl(BookingDetailDAO detailDAO, BookingDAO bookingDAO, RoomDAO roomDAO) {
        this.detailDAO = detailDAO;
        this.bookingDAO = bookingDAO;
        this.roomDAO = roomDAO;
    }

    /**
     * Lấy toàn bộ danh sách chi tiết đặt phòng.
     */
    @Override
    public List<BookingDetail> getAllDetails() {
        return detailDAO.findAll();
    }

    /**
     * Lấy danh sách các phòng thuộc về một Đơn đặt phòng cụ thể.
     */
    @Override
    public List<BookingDetail> getDetailsByBookingId(Long bookingId) {
        return detailDAO.findByBookingId(bookingId);
    }

    /**
     * Thêm một phòng mới vào Đơn đặt phòng.
     * Xử lý khóa chính kép (Composite Key) gồm bookingId và roomId.
     */
    @Override
    public BookingDetail createDetail(Long bookingId, Long roomId, LocalDateTime checkIn, LocalDateTime checkOut) {
        // Kiểm tra ràng buộc thời gian hợp lệ (Check-out phải sau Check-in)
        validateDates(checkIn, checkOut); // [1]

        // Nghiệp vụ: Kiểm tra xem phòng này đã được thêm vào đơn đặt phòng này chưa (Tránh trùng lặp Khóa chính/Khóa kép)
        if (detailDAO.findByIds(bookingId, roomId).isPresent()) {
            throw new IllegalArgumentException("Phòng này đã tồn tại trong đơn đặt phòng hiện tại.");
        }

        // Lấy thông tin Đơn đặt phòng từ DB, ném lỗi nếu không tồn tại
        Booking booking = bookingDAO.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Đơn đặt phòng."));

        // Lấy thông tin Phòng từ DB, ném lỗi nếu không tồn tại
        Room room = roomDAO.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Phòng."));

        // Tạo đối tượng BookingDetail mới và gán dữ liệu
        BookingDetail detail = new BookingDetail();
        detail.setBooking(booking);
        detail.setRoom(room);
        detail.setActualCheckInDate(checkIn);
        detail.setActualCheckOutDate(checkOut);

        // Lưu vào DB
        return detailDAO.save(detail);
    }

    /**
     * Cập nhật thông tin thời gian nhận/trả của một phòng trong Đơn đặt phòng.
     */
    @Override
    public BookingDetail updateDetail(Long bookingId, Long roomId, LocalDateTime checkIn, LocalDateTime checkOut) {
        // Kiểm tra tính hợp lệ của ngày tháng trước khi thao tác
        validateDates(checkIn, checkOut);

        // Tìm bản ghi chi tiết hiện tại trong DB. Nếu không có nghĩa là người dùng đang sửa 1 bản ghi không tồn tại.
        BookingDetail existing = detailDAO.findByIds(bookingId, roomId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy bản ghi chi tiết này."));

        // Cập nhật lại thời gian
        existing.setActualCheckInDate(checkIn);
        existing.setActualCheckOutDate(checkOut);

        // Lưu thay đổi xuống DB
        return detailDAO.update(existing);
    }

    /**
     * Xóa một phòng khỏi Đơn đặt phòng.
     */
    @Override
    public void deleteDetail(Long bookingId, Long roomId) {
        // Nghiệp vụ: Kiểm tra chắc chắn bản ghi có tồn tại trước khi gọi lệnh xóa
        detailDAO.findByIds(bookingId, roomId)
                .orElseThrow(() -> new IllegalArgumentException("Bản ghi không tồn tại để xóa."));

        // Tiến hành xóa theo khóa chính kép
        detailDAO.deleteByIds(bookingId, roomId);
    }

    /**
     * Hàm phụ trợ (Helper method) kiểm tra ràng buộc (Constraint) ck_bd_dates:
     * Quy tắc: actual_check_out_date > actual_check_in_date [1]
     */
    private void validateDates(LocalDateTime checkIn, LocalDateTime checkOut) {
        // Chỉ kiểm tra nếu cả 2 mốc thời gian đều đã được điền
        if (checkIn != null && checkOut != null) {
            // isAfter() đảm bảo checkOut diễn ra sau checkIn
            if (!checkOut.isAfter(checkIn)) {
                throw new IllegalArgumentException("Ngày trả phòng thực tế (Check-out) phải diễn ra SAU ngày nhận phòng (Check-in).");
            }
        }
    }
}
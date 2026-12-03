package com.example.hotelmis.controller;

import com.example.hotelmis.model.entity.Booking;
import com.example.hotelmis.model.entity.Customer;
import com.example.hotelmis.model.entity.Employee;
import com.example.hotelmis.model.enumtype.BookingStatus;
import com.example.hotelmis.service.BookingService;
import com.example.hotelmis.service.CustomerService;
import com.example.hotelmis.service.EmployeeService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Lớp Điều khiển (Controller) quản lý các nghiệp vụ liên quan đến Đặt phòng (Booking).
 * Nơi này đóng vai trò là "cầu nối" tiếp nhận dữ liệu từ giao diện người dùng (View)
 * và đẩy xuống tầng xử lý logic (Service).
 */
public class BookingController {

    // Khai báo các class Service sẽ được sử dụng để thực thi nghiệp vụ lõi
    private final BookingService bookingService;
    private final CustomerService customerService;
    private final EmployeeService employeeService;

    /**
     * Constructor khởi tạo Controller.
     * Áp dụng cơ chế Tiêm phụ thuộc (Dependency Injection), các service được truyền
     * từ bên ngoài vào khi khởi tạo để giảm sự phụ thuộc cứng (tight coupling).
     */
    public BookingController(BookingService bookingService, CustomerService customerService, EmployeeService employeeService) {
        this.bookingService = bookingService;
        this.customerService = customerService;
        this.employeeService = employeeService;
    }

    /**
     * Lấy toàn bộ danh sách phiếu đặt phòng hiện có trong CSDL để hiển thị lên bảng.
     */
    public List<Booking> getAllBookings() {
        return bookingService.getAllBookings();
    }

    /**
     * Tìm kiếm phiếu đặt phòng thông qua một từ khóa (ví dụ: mã booking).
     */
    public List<Booking> searchBookings(String keyword) {
        return bookingService.searchBookings(keyword);
    }

    /**
     * Lấy danh sách toàn bộ khách hàng.
     * Thường được dùng để đổ dữ liệu vào danh sách chọn (ComboBox/Dropdown) trên Form đặt phòng.
     */
    public List<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    /**
     * Lấy danh sách toàn bộ nhân viên.
     * Dùng để chọn người phụ trách tạo phiếu đặt phòng.
     */
    public List<Employee> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

    /**
     * Nhận dữ liệu nhập từ Form giao diện (thường ở dạng String) để tạo mới phiếu đặt phòng.
     * Quá trình: Ép kiểu dữ liệu (ngày tháng, số tiền) -> Gọi hàm tạo của Service.
     */
    public Booking createBooking(String bookingCode, Long customerId, Long employeeId, String dateText, String depositText, String statusText) {
        LocalDateTime date = parseDate(dateText, "Ngày đặt phòng");
        BigDecimal deposit = parseBigDecimal(depositText, "Tiền cọc");

        // Chuyển statusText (chuỗi) thành kiểu Enum tương ứng trước khi lưu
        return bookingService.createBooking(bookingCode, customerId, employeeId, date, deposit, BookingStatus.valueOf(statusText));
    }

    /**
     * Cập nhật thông tin một phiếu đặt phòng dựa vào ID đã có.
     * Tương tự như hàm tạo, hàm này sẽ ép kiểu các dữ liệu văn bản trước khi đẩy xuống Service.
     */
    public Booking updateBooking(Long id, String bookingCode, Long customerId, Long employeeId, String dateText, String depositText, String statusText) {
        LocalDateTime date = parseDate(dateText, "Ngày đặt phòng");
        BigDecimal deposit = parseBigDecimal(depositText, "Tiền cọc");
        return bookingService.updateBooking(id, bookingCode, customerId, employeeId, date, deposit, BookingStatus.valueOf(statusText));
    }

    /**
     * Gọi Service để thực hiện thao tác xóa phiếu đặt phòng theo ID.
     */
    public void deleteBooking(Long id) {
        bookingService.deleteBooking(id);
    }

    /**
     * Hàm tiện ích (Helper method) để kiểm tra và ép kiểu chuỗi thành Ngày giờ (LocalDateTime).
     * - Nếu người dùng để trống: Mặc định lấy ngày giờ hệ thống hiện tại.
     * - Nếu người dùng nhập sai định dạng: Ném ra lỗi (Exception) để cảnh báo lên UI.
     */
    private LocalDateTime parseDate(String dateText, String fieldName) {
        if (dateText == null || dateText.trim().isEmpty()) return LocalDateTime.now();
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            return LocalDateTime.parse(dateText.trim(), formatter);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(fieldName + " sai định dạng (yyyy-MM-dd HH:mm:ss).");
        }
    }

    /**
     * Hàm tiện ích (Helper method) để kiểm tra và ép kiểu chuỗi thành Tiền tệ (BigDecimal).
     * - Nếu nhập trống: Mặc định gán bằng 0.
     * - Nếu nhập vào chữ cái thay vì số: Ném ra lỗi hợp lệ hóa (Validation Error).
     */
    private BigDecimal parseBigDecimal(String value, String fieldName) {
        try {
            if (value == null || value.trim().isEmpty()) return BigDecimal.ZERO;
            return new BigDecimal(value.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException(fieldName + " phải là một số hợp lệ.");
        }
    }
}
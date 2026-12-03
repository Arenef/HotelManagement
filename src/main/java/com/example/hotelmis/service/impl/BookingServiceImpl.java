package com.example.hotelmis.service.impl;

import com.example.hotelmis.dao.BookingDAO;
import com.example.hotelmis.dao.CustomerDAO;
import com.example.hotelmis.dao.EmployeeDAO;
import com.example.hotelmis.model.entity.Booking;
import com.example.hotelmis.model.entity.Customer;
import com.example.hotelmis.model.entity.Employee;
import com.example.hotelmis.model.enumtype.BookingStatus;
import com.example.hotelmis.service.BookingService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Lớp triển khai (Implementation) của tầng Service xử lý các nghiệp vụ liên quan đến Đơn đặt phòng (Booking).
 * Nơi chứa các quy tắc nghiệp vụ, kiểm tra ràng buộc trước khi gọi xuống tầng DAO để thao tác với cơ sở dữ liệu.
 */
public class BookingServiceImpl implements BookingService {

    // Tiêm (Inject) các DAO cần thiết để thao tác dữ liệu và kiểm tra khóa ngoại
    private final BookingDAO bookingDAO;
    private final CustomerDAO customerDAO;
    private final EmployeeDAO employeeDAO;

    /**
     * Constructor khởi tạo Service với các DAO phụ thuộc.
     * Cách tiếp cận này (Dependency Injection) giúp dễ dàng quản lý vòng đời đối tượng và hỗ trợ tốt cho việc viết Unit Test.
     */
    public BookingServiceImpl(BookingDAO bookingDAO, CustomerDAO customerDAO, EmployeeDAO employeeDAO) {
        this.bookingDAO = bookingDAO;
        this.customerDAO = customerDAO;
        this.employeeDAO = employeeDAO;
    }

    /**
     * Lấy toàn bộ danh sách Đơn đặt phòng.
     */
    @Override
    public List<Booking> getAllBookings() {
        return bookingDAO.findAll();
    }

    /**
     * Tìm kiếm Đơn đặt phòng dựa trên từ khóa (ví dụ: mã đơn, tên khách hàng...).
     */
    @Override
    public List<Booking> searchBookings(String keyword) {
        // Nếu từ khóa rỗng hoặc null, trả về toàn bộ danh sách thay vì báo lỗi
        if (keyword == null || keyword.trim().isEmpty()) {
            return bookingDAO.findAll();
        }
        return bookingDAO.searchByKeyword(keyword.trim());
    }

    /**
     * Tìm một Đơn đặt phòng theo ID.
     * Phương thức này được sử dụng lại nhiều lần trong lớp (tái sử dụng code) để ném lỗi nếu không tìm thấy.
     */
    @Override
    public Booking getBookingById(Long id) {
        return bookingDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Đơn đặt phòng với ID = " + id));
    }

    /**
     * Tạo mới một Đơn đặt phòng.
     */
    @Override
    public Booking createBooking(String bookingCode, Long customerId, Long employeeId, LocalDateTime bookingDate, BigDecimal depositAmount, BookingStatus status) {
        // 1. Kiểm tra các quy tắc dữ liệu cơ bản (not null, length, số dương...)
        validate(bookingCode, depositAmount);

        // 2. Nghiệp vụ: Kiểm tra mã đơn đặt phòng phải là duy nhất (Unique)
        if (bookingDAO.existsByBookingCode(bookingCode.trim())) {
            throw new IllegalArgumentException("Mã đơn đặt phòng đã tồn tại: " + bookingCode);
        }

        // 3. Xác thực Khách hàng và Nhân viên (Kiểm tra tồn tại để thỏa mãn Ràng buộc khóa ngoại trong DB)
        Customer customer = customerDAO.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Khách hàng."));
        Employee employee = employeeDAO.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Nhân viên."));

        // 4. Khởi tạo đối tượng Booking và thiết lập giá trị
        Booking booking = new Booking();
        booking.setBookingCode(bookingCode.trim());
        booking.setCustomer(customer);
        booking.setEmployee(employee);

        // Nếu ngày đặt phòng truyền vào bị null, tự động gán bằng thời gian hiện tại
        booking.setBookingDate(bookingDate != null ? bookingDate : LocalDateTime.now());
        booking.setDepositAmount(depositAmount);

        // Nếu trạng thái truyền vào bị null, mặc định là CONFIRMED (Đã xác nhận)
        booking.setStatus(status != null ? status : BookingStatus.CONFIRMED);

        // 5. Lưu xuống Database
        return bookingDAO.save(booking);
    }

    /**
     * Cập nhật thông tin của một Đơn đặt phòng đã tồn tại.
     */
    @Override
    public Booking updateBooking(Long id, String bookingCode, Long customerId, Long employeeId, LocalDateTime bookingDate, BigDecimal depositAmount, BookingStatus status) {
        // 1. Kiểm tra tính hợp lệ của dữ liệu đầu vào
        validate(bookingCode, depositAmount);

        // 2. Tìm bản ghi hiện tại đang có trong DB
        Booking existing = getBookingById(id);

        // 3. Nghiệp vụ: Kiểm tra xem mã bookingCode mới nhập có bị trùng với một Đơn đặt phòng KHÁC không
        Booking sameCode = bookingDAO.findByBookingCode(bookingCode.trim()).orElse(null);
        // Nếu tìm thấy một đơn có cùng mã này, nhưng ID lại khác với ID của đơn đang sửa -> Vi phạm tính Unique
        if (sameCode != null && !sameCode.getId().equals(id)) {
            throw new IllegalArgumentException("Mã đơn đã được sử dụng cho một đơn đặt phòng khác.");
        }

        // 4. Kiểm tra sự tồn tại của Khách hàng và Nhân viên (Khóa ngoại)
        Customer customer = customerDAO.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Khách hàng."));
        Employee employee = employeeDAO.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Nhân viên."));

        // 5. Cập nhật dữ liệu mới vào thực thể hiện tại
        existing.setBookingCode(bookingCode.trim());
        existing.setCustomer(customer);
        existing.setEmployee(employee);

        // Nếu không truyền ngày mới thì giữ nguyên ngày cũ
        existing.setBookingDate(bookingDate != null ? bookingDate : existing.getBookingDate());
        existing.setDepositAmount(depositAmount);

        // Nếu không truyền trạng thái mới thì giữ nguyên trạng thái cũ
        existing.setStatus(status != null ? status : existing.getStatus());

        // 6. Lưu thay đổi xuống Database
        return bookingDAO.update(existing);
    }

    /**
     * Xóa một Đơn đặt phòng dựa trên ID.
     */
    @Override
    public void deleteBooking(Long id) {
        // Kiểm tra chắc chắn Đơn đặt phòng có tồn tại trước khi tiến hành xóa
        getBookingById(id);
        bookingDAO.deleteById(id);
    }

    /**
     * Hàm phụ trợ (Helper method) để validate dữ liệu đầu vào theo sát các CONSTRAINT của Database.
     * Giúp giảm thiểu lỗi từ SQL ném lên và đưa ra thông báo thân thiện với người dùng.
     */
    private void validate(String bookingCode, BigDecimal depositAmount) {
        // Kiểm tra không được để trống
        if (bookingCode == null || bookingCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã đơn đặt phòng không được để trống.");
        }
        // Khớp với ràng buộc VARCHAR(20) trong Database
        if (bookingCode.trim().length() > 20) {
            throw new IllegalArgumentException("Mã đơn tối đa 20 ký tự.");
        }
        // Khớp với CONSTRAINT ck_bookings_deposit: deposit_amount >= 0 trong Database
        // signum() < 0 nghĩa là giá trị âm
        if (depositAmount == null || depositAmount.signum() < 0) {
            throw new IllegalArgumentException("Tiền cọc (Deposit Amount) phải lớn hơn hoặc bằng 0.");
        }
    }
}
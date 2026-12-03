package com.example.hotelmis.service.impl;

import com.example.hotelmis.dao.BookingDAO;
import com.example.hotelmis.dao.EmployeeDAO;
import com.example.hotelmis.dao.InvoiceDAO;
import com.example.hotelmis.model.entity.Booking;
import com.example.hotelmis.model.entity.Employee;
import com.example.hotelmis.model.entity.Invoice;
import com.example.hotelmis.model.enumtype.PaymentMethod;
import com.example.hotelmis.service.InvoiceService;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Lớp triển khai (Implementation) cho giao diện InvoiceService.
 * Xử lý các nghiệp vụ (Business Logic) liên quan đến Hóa đơn.
 */
public class InvoiceServiceImpl implements InvoiceService {

    // Khai báo các Data Access Object (DAO) để tương tác với cơ sở dữ liệu
    private final InvoiceDAO invoiceDAO;
    private final BookingDAO bookingDAO;
    private final EmployeeDAO employeeDAO;

    // Constructor Injection: Tiêm các dependency (DAO) vào service
    public InvoiceServiceImpl(InvoiceDAO invoiceDAO, BookingDAO bookingDAO, EmployeeDAO employeeDAO) {
        this.invoiceDAO = invoiceDAO;
        this.bookingDAO = bookingDAO;
        this.employeeDAO = employeeDAO;
    }

    /**
     * Lấy danh sách toàn bộ hóa đơn có trong hệ thống.
     */
    @Override
    public List<Invoice> getAllInvoices() {
        return invoiceDAO.findAll();
    }

    /**
     * Tìm kiếm hóa đơn theo ID.
     * Ném ra ngoại lệ nếu không tìm thấy để controller/UI xử lý.
     */
    @Override
    public Invoice getInvoiceById(Long id) {
        return invoiceDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Hóa đơn với ID = " + id));
    }

    /**
     * Tạo mới một hóa đơn vào hệ thống.
     * Áp dụng các quy tắc kiểm tra (validation) trước khi lưu.
     */
    @Override
    public Invoice createInvoice(String invoiceNo, Long bookingId, Long employeeId, LocalDateTime invoiceDate, PaymentMethod paymentMethod, String notes) {
        // 1. Kiểm tra tính hợp lệ của định dạng Số hóa đơn
        validate(invoiceNo);

        // 2. Kiểm tra trùng lặp: Số hóa đơn phải là duy nhất
        if (invoiceDAO.existsByInvoiceNo(invoiceNo.trim())) {
            throw new IllegalArgumentException("Số hóa đơn đã tồn tại: " + invoiceNo);
        }

        // 3. Đảm bảo mỗi đơn đặt phòng (Booking) chỉ được xuất 1 hóa đơn duy nhất
        if (invoiceDAO.existsByBookingId(bookingId)) {
            throw new IllegalArgumentException("Đơn đặt phòng này đã được xuất hóa đơn trước đó.");
        }

        // 4. Lấy thông tin đối tượng Booking và Employee từ DB, đảm bảo chúng thực sự tồn tại
        Booking booking = bookingDAO.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Đơn đặt phòng."));
        Employee employee = employeeDAO.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Nhân viên thu ngân."));

        // 5. Khởi tạo đối tượng Hóa đơn mới và gán các giá trị
        Invoice inv = new Invoice();
        inv.setInvoiceNo(invoiceNo.trim());
        inv.setBooking(booking);
        inv.setCreatedByEmployee(employee);

        // Nếu không truyền vào ngày xuất hóa đơn, hệ thống sẽ tự động lấy thời gian hiện tại
        inv.setInvoiceDate(invoiceDate != null ? invoiceDate : LocalDateTime.now());
        inv.setPaymentMethod(paymentMethod);
        inv.setNotes(notes);

        // 6. Lưu xuống DB và trả về kết quả
        return invoiceDAO.save(inv);
    }

    /**
     * Cập nhật thông tin của một hóa đơn đã tồn tại.
     */
    @Override
    public Invoice updateInvoice(Long id, String invoiceNo, Long bookingId, Long employeeId, LocalDateTime invoiceDate, PaymentMethod paymentMethod, String notes) {
        // 1. Kiểm tra tính hợp lệ của Số hóa đơn mới
        validate(invoiceNo);

        // 2. Lấy hóa đơn hiện tại cần update ra từ DB
        Invoice existing = getInvoiceById(id);

        // 3. Kiểm tra xem Số hóa đơn mới có bị trùng với một hóa đơn KHÁC trong hệ thống không
        Invoice sameInv = invoiceDAO.findByInvoiceNo(invoiceNo.trim()).orElse(null);
        if (sameInv != null && !sameInv.getId().equals(id)) {
            throw new IllegalArgumentException("Số hóa đơn đã được sử dụng bởi một hóa đơn khác.");
        }

        // 4. Kiểm tra xem Đơn đặt phòng (Booking) mới có đang được gắn với một hóa đơn KHÁC không
        // (Nếu vẫn là bookingId cũ thì bỏ qua, nếu là bookingId mới thì phải check DB)
        if (!existing.getBooking().getId().equals(bookingId) && invoiceDAO.existsByBookingId(bookingId)) {
            throw new IllegalArgumentException("Đơn đặt phòng này đã có hóa đơn khác.");
        }

        // 5. Lấy lại thông tin đối tượng Booking và Employee mới (hoặc cũ) từ DB để đảm bảo dữ liệu chuẩn
        Booking booking = bookingDAO.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Đơn đặt phòng."));
        Employee employee = employeeDAO.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Nhân viên thu ngân."));

        // 6. Cập nhật các trường dữ liệu của hóa đơn hiện tại
        existing.setInvoiceNo(invoiceNo.trim());
        existing.setBooking(booking);
        existing.setCreatedByEmployee(employee);

        // Nếu không có ngày mới truyền vào, giữ nguyên ngày xuất hóa đơn cũ
        existing.setInvoiceDate(invoiceDate != null ? invoiceDate : existing.getInvoiceDate());
        existing.setPaymentMethod(paymentMethod);
        existing.setNotes(notes);

        // 7. Cập nhật xuống DB
        return invoiceDAO.update(existing);
    }

    /**
     * Xóa một hóa đơn khỏi hệ thống theo ID.
     */
    @Override
    public void deleteInvoice(Long id) {
        // Kiểm tra xem hóa đơn có tồn tại không trước khi xóa (ném ngoại lệ nếu không có)
        getInvoiceById(id);

        // Thực hiện xóa
        invoiceDAO.deleteById(id);
    }

    /**
     * Hàm phụ trợ (Helper method) dùng chung để kiểm tra định dạng Số hóa đơn.
     * Đảm bảo dữ liệu không bị null, rỗng hoặc vượt quá độ dài cho phép của DB.
     */
    private void validate(String invoiceNo) {
        if (invoiceNo == null || invoiceNo.trim().isEmpty()) {
            throw new IllegalArgumentException("Số hóa đơn không được để trống.");
        }
        if (invoiceNo.trim().length() > 20) {
            throw new IllegalArgumentException("Số hóa đơn tối đa 20 ký tự.");
        }
    }
}
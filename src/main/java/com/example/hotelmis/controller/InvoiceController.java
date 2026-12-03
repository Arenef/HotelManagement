package com.example.hotelmis.controller;

import com.example.hotelmis.model.entity.Booking;
import com.example.hotelmis.model.entity.Employee;
import com.example.hotelmis.model.entity.Invoice;
import com.example.hotelmis.model.enumtype.PaymentMethod;
import com.example.hotelmis.service.BookingService;
import com.example.hotelmis.service.EmployeeService;
import com.example.hotelmis.service.InvoiceService;
import com.example.hotelmis.util.InvoicePdfExporter;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Lớp Điều khiển (Controller) quản lý các nghiệp vụ liên quan đến Hóa đơn (Invoice).
 * Đóng vai trò trung gian kết nối giữa Giao diện người dùng (View) và Tầng xử lý nghiệp vụ (Service).
 */
public class InvoiceController {

    // Khai báo các Service cần thiết để tương tác với dữ liệu
    private final InvoiceService invoiceService;
    private final BookingService bookingService;
    private final EmployeeService employeeService;

    /**
     * Constructor sử dụng cơ chế Dependency Injection để tiêm các Service vào Controller.
     */
    public InvoiceController(InvoiceService invoiceService, BookingService bookingService, EmployeeService employeeService) {
        this.invoiceService = invoiceService;
        this.bookingService = bookingService;
        this.employeeService = employeeService;
    }

    /**
     * Lấy toàn bộ danh sách hóa đơn hiện có trong hệ thống.
     * @return Danh sách các đối tượng Invoice.
     */
    public List<Invoice> getAllInvoices() {
        return invoiceService.getAllInvoices();
    }

    /**
     * Lấy danh sách các đơn đặt phòng (Booking).
     * Dùng để đổ dữ liệu vào ComboBox trên giao diện lập hóa đơn.
     */
    public List<Booking> getAllBookings() {
        return bookingService.getAllBookings();
    }

    /**
     * Lấy danh sách nhân viên (Employee).
     * Dùng để xác định nhân viên nào là người thực hiện lập hóa đơn này.
     */
    public List<Employee> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

    /**
     * Ghi nhận một hóa đơn mới vào hệ thống.
     * Xử lý ép kiểu dữ liệu từ chuỗi (String) sang các định dạng phù hợp (Date, Enum) trước khi lưu.
     */
    public Invoice createInvoice(String invoiceNo, Long bookingId, Long employeeId, String dateText, String paymentMethod, String notes) {
        LocalDateTime date = parseDate(dateText, "Ngày lập hóa đơn");
        // Chuyển đổi chuỗi phương thức thanh toán sang Enum PaymentMethod
        return invoiceService.createInvoice(invoiceNo, bookingId, employeeId, date, PaymentMethod.valueOf(paymentMethod), notes);
    }

    /**
     * Cập nhật thông tin của một hóa đơn đã tồn tại dựa trên ID.
     */
    public Invoice updateInvoice(Long id, String invoiceNo, Long bookingId, Long employeeId, String dateText, String paymentMethod, String notes) {
        LocalDateTime date = parseDate(dateText, "Ngày lập hóa đơn");
        return invoiceService.updateInvoice(id, invoiceNo, bookingId, employeeId, date, PaymentMethod.valueOf(paymentMethod), notes);
    }

    /**
     * Xóa một hóa đơn khỏi hệ thống theo ID.
     */
    public void deleteInvoice(Long id) {
        invoiceService.deleteInvoice(id);
    }

    // ==========================================
    // CHỨC NĂNG: XUẤT FILE PDF (THỦ CÔNG)
    // ==========================================

    /**
     * Xuất thông tin hóa đơn ra file PDF theo vị trí lưu trữ do người dùng chỉ định.
     * @param invoiceId ID của hóa đơn cần xuất.
     * @param fileToSave Đối tượng File chứa đường dẫn lưu trữ.
     * @throws Exception Các lỗi liên quan đến truy xuất dữ liệu hoặc ghi file.
     */
    public void exportInvoiceToPdf(Long invoiceId, File fileToSave) throws Exception {
        // 1. Truy vấn thông tin chi tiết hóa đơn từ Database
        Invoice invoice = invoiceService.getInvoiceById(invoiceId);

        // 2. Kiểm tra và đảm bảo tên file có phần mở rộng là .pdf
        String filePath = fileToSave.getAbsolutePath();
        if (!filePath.toLowerCase().endsWith(".pdf")) {
            filePath += ".pdf";
        }

        // 3. Gọi lớp Tiện ích (Util) để thực hiện vẽ nội dung hóa đơn vào file PDF
        InvoicePdfExporter.exportToPdf(invoice, filePath);
    }

    /**
     * Hàm tiện ích hỗ trợ chuyển đổi văn bản (String) sang Ngày giờ (LocalDateTime).
     * Nếu chuỗi trống, mặc định lấy thời gian hiện tại của hệ thống.
     */
    private LocalDateTime parseDate(String dateText, String fieldName) {
        if (dateText == null || dateText.trim().isEmpty()) {
            return LocalDateTime.now(); // Trả về giờ hiện tại nếu không nhập
        }
        try {
            // Định dạng chuẩn tương ứng với kiểu dữ liệu DATETIME trong MySQL
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            return LocalDateTime.parse(dateText.trim(), formatter);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(fieldName + " sai định dạng. Chuẩn là: yyyy-MM-dd HH:mm:ss");
        }
    }

    // ==========================================
    // CHỨC NĂNG: XUẤT FILE PDF TỰ ĐỘNG
    // ==========================================

    /**
     * Xuất hóa đơn ra PDF một cách tự động vào thư mục mặc định của hệ thống.
     * @param invoiceId ID của hóa đơn cần xuất.
     * @return Đường dẫn tuyệt đối (String) đến file đã được lưu.
     * @throws Exception Các lỗi phát sinh trong quá trình tạo PDF.
     */
    public String exportInvoiceToPdfAuto(Long invoiceId) throws Exception {
        // 1. Lấy thông tin hóa đơn từ Database
        Invoice invoice = invoiceService.getInvoiceById(invoiceId);

        // 2. Gọi lớp Tiện ích để tạo PDF tự động và lấy về đường dẫn lưu file
        String savedPath = InvoicePdfExporter.exportToPdfAuto(invoice);

        return savedPath;
    }
}
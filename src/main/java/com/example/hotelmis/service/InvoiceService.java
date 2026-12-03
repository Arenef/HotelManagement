package com.example.hotelmis.service;

import com.example.hotelmis.model.entity.Invoice;
import com.example.hotelmis.model.enumtype.PaymentMethod;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Interface định nghĩa các nghiệp vụ quản lý Hóa đơn.
 */
public interface InvoiceService {
    // Lấy toàn bộ danh sách hóa đơn
    List<Invoice> getAllInvoices();

    // Tìm hóa đơn cụ thể theo ID
    Invoice getInvoiceById(Long id);

    // Nghiệp vụ tạo mới hóa đơn thanh toán
    Invoice createInvoice(String invoiceNo, Long bookingId, Long employeeId, LocalDateTime invoiceDate, PaymentMethod paymentMethod, String notes);

    // Cập nhật thông tin hóa đơn đã tồn tại
    Invoice updateInvoice(Long id, String invoiceNo, Long bookingId, Long employeeId, LocalDateTime invoiceDate, PaymentMethod paymentMethod, String notes);

    // Xóa hóa đơn khỏi hệ thống theo ID
    void deleteInvoice(Long id);
}
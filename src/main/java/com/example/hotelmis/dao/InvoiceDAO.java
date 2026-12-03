package com.example.hotelmis.dao;

import com.example.hotelmis.model.entity.Invoice;
import java.util.List;
import java.util.Optional;

/**
 * Interface quản lý dữ liệu Hóa đơn (Invoice).
 */
public interface InvoiceDAO {
    // Lấy danh sách tất cả hóa đơn
    List<Invoice> findAll();

    // Tìm hóa đơn theo ID
    Optional<Invoice> findById(Long id);

    // Tìm hóa đơn theo Số hóa đơn (invoiceNo)
    Optional<Invoice> findByInvoiceNo(String invoiceNo);

    // Lưu mới hóa đơn
    Invoice save(Invoice invoice);

    // Cập nhật thông tin hóa đơn
    Invoice update(Invoice invoice);

    // Xóa hóa đơn theo ID
    void deleteById(Long id);

    // Kiểm tra Số hóa đơn đã tồn tại chưa
    boolean existsByInvoiceNo(String invoiceNo);

    // Kiểm tra Lượt đặt phòng (Booking) này đã xuất hóa đơn chưa
    boolean existsByBookingId(Long bookingId);
}
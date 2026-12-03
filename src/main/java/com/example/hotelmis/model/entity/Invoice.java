package com.example.hotelmis.model.entity;

import com.example.hotelmis.model.enumtype.PaymentMethod;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity đại diện cho bảng 'invoices' trong cơ sở dữ liệu.
 * Quản lý thông tin hóa đơn thanh toán cho các đơn đặt phòng.
 */
@Entity
@Table(name = "invoices")
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Khóa chính tự động tăng

    @Column(name = "invoice_no", nullable = false, unique = true, length = 20)
    private String invoiceNo; // Số hóa đơn (duy nhất), dùng để tra cứu và báo cáo thuế

    /**
     * Mối quan hệ 1-1 với Booking (Mỗi lần đặt phòng chỉ xuất tối đa 1 hóa đơn).
     * unique = true: Ràng buộc ở mức database để đảm bảo tính toàn vẹn 1-1.
     * FetchType.LAZY: Chỉ tải dữ liệu Booking khi cần dùng đến.
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;

    /**
     * Mối quan hệ N-1 với Employee (Nhân viên lập hóa đơn).
     * Giúp truy vết người chịu trách nhiệm thu tiền.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_employee_id", nullable = false)
    private Employee createdByEmployee;

    @Column(name = "invoice_date", nullable = false)
    private LocalDateTime invoiceDate; // Thời điểm xuất hóa đơn thực tế

    /**
     * Hình thức thanh toán (Tiền mặt, Chuyển khoản, Thẻ...).
     * EnumType.STRING: Lưu tên phương thức (ví dụ "CASH") vào DB thay vì số để dễ đọc.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", length = 30)
    private PaymentMethod paymentMethod;

    @Column(length = 255)
    private String notes; // Ghi chú thêm (ví dụ: thông tin giảm giá, lý do phụ phí)

    // Constructor mặc định bắt buộc cho cơ chế Reflection của JPA
    public Invoice() {
    }

    // --- CÁC HÀM GETTER & SETTER ---
    // Cung cấp quyền truy cập và thay đổi các thuộc tính của hóa đơn

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getInvoiceNo() { return invoiceNo; }
    public void setInvoiceNo(String invoiceNo) { this.invoiceNo = invoiceNo; }

    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }

    public Employee getCreatedByEmployee() { return createdByEmployee; }
    public void setCreatedByEmployee(Employee createdByEmployee) { this.createdByEmployee = createdByEmployee; }

    public LocalDateTime getInvoiceDate() { return invoiceDate; }
    public void setInvoiceDate(LocalDateTime invoiceDate) { this.invoiceDate = invoiceDate; }

    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    /**
     * So sánh hai hóa đơn dựa trên ID.
     * Đảm bảo tính duy nhất khi quản lý thực thể trong bộ nhớ.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Invoice that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    /**
     * Tạo mã băm cho thực thể dựa trên lớp của nó.
     */
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
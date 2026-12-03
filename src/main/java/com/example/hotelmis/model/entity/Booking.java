package com.example.hotelmis.model.entity;

import com.example.hotelmis.model.enumtype.BookingStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity đại diện cho bảng 'bookings' trong cơ sở dữ liệu.
 * Quản lý thông tin chung của một đơn đặt phòng.
 */
@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Khóa chính, giá trị tự động tăng (Auto Increment)

    @Column(name = "booking_code", nullable = false, unique = true, length = 20)
    private String bookingCode; // Mã đơn đặt (VD: BK001), bắt buộc duy nhất và không được để trống

    // Thiết lập mối quan hệ N-1 với Customer (Nhiều đơn đặt thuộc về 1 khách)
    // FetchType.LAZY: Chỉ tải dữ liệu khách hàng khi thực sự gọi hàm getCustomer() để tối ưu hiệu suất
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    // Thiết lập mối quan hệ N-1 với Employee (Nhân viên nào lập phiếu này)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "booking_date", nullable = false)
    private LocalDateTime bookingDate; // Thời điểm tạo phiếu đặt phòng trên hệ thống

    // precision=12, scale=2: Tổng tối đa 12 chữ số, trong đó có 2 chữ số sau dấu phẩy (phù hợp cho tiền tệ)
    @Column(name = "deposit_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal depositAmount = BigDecimal.ZERO;

    // Lưu trạng thái dưới dạng chuỗi (String) trong DB thay vì số (Ordinal) để dễ đọc và bảo trì
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status = BookingStatus.CONFIRMED;

    // Constructor mặc định bắt buộc phải có cho JPA
    public Booking() {}

    // --- Getters và Setters: Dùng để truy cập và thay đổi dữ liệu của các thuộc tính ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBookingCode() { return bookingCode; }
    public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public Employee getEmployee() { return employee; }
    public void setEmployee(Employee employee) { this.employee = employee; }

    public LocalDateTime getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDateTime bookingDate) { this.bookingDate = bookingDate; }

    public BigDecimal getDepositAmount() { return depositAmount; }
    public void setDepositAmount(BigDecimal depositAmount) { this.depositAmount = depositAmount; }

    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }

    /**
     * Trả về mã đặt phòng khi đối tượng được in ra (log, debug, UI).
     */
    @Override
    public String toString() {
        return bookingCode;
    }

    /**
     * So sánh hai đối tượng Booking.
     * Dùng ID làm tiêu chuẩn để xác định hai bản ghi có trùng nhau hay không.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Booking that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    /**
     * Tạo mã băm cho đối tượng dựa trên ID.
     * Cần thiết khi lưu trữ đối tượng trong các Collection như Set, Map.
     */
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
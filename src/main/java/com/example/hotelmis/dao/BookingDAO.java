package com.example.hotelmis.dao;

import com.example.hotelmis.model.entity.Booking;
import java.util.List;
import java.util.Optional;

/**
 * Interface định nghĩa các quy ước (contracts) cho tầng truy xuất dữ liệu của thực thể Booking.
 * Giúp tách biệt logic nghiệp vụ và logic truy vấn cơ sở dữ liệu (Data Access Object pattern).
 */
public interface BookingDAO {

    /**
     * Lấy danh sách toàn bộ các phiếu đặt phòng có trong cơ sở dữ liệu.
     * @return Danh sách các đối tượng Booking.
     */
    List<Booking> findAll();

    /**
     * Tìm kiếm một phiếu đặt phòng dựa trên ID (Khóa chính).
     * @param id Mã định danh duy nhất của đơn đặt phòng.
     * @return Một Optional chứa Booking nếu tìm thấy, hoặc rỗng nếu không thấy.
     */
    Optional<Booking> findById(Long id);

    /**
     * Tìm kiếm phiếu đặt phòng dựa trên Mã đặt phòng (Unique Code).
     * @param bookingCode Mã chuỗi định danh phiếu đặt (ví dụ: BK001).
     * @return Kết quả tìm kiếm dưới dạng Optional.
     */
    Optional<Booking> findByBookingCode(String bookingCode);

    /**
     * Tìm kiếm các phiếu đặt phòng theo từ khóa bất kỳ.
     * @param keyword Từ khóa tìm kiếm (thường tìm theo tên khách hàng hoặc mã đặt phòng).
     * @return Danh sách các phiếu đặt phòng thỏa mãn điều kiện.
     */
    List<Booking> searchByKeyword(String keyword);

    /**
     * Lưu một phiếu đặt phòng mới vào cơ sở dữ liệu.
     * @param booking Đối tượng chứa thông tin phiếu đặt phòng cần lưu.
     * @return Đối tượng Booking sau khi đã được lưu (thường có kèm ID tự tăng).
     */
    Booking save(Booking booking);

    /**
     * Cập nhật thông tin cho một phiếu đặt phòng đã tồn tại.
     * @param booking Đối tượng chứa thông tin mới cần cập nhật.
     * @return Đối tượng sau khi đã cập nhật thành công.
     */
    Booking update(Booking booking);

    /**
     * Xóa một phiếu đặt phòng khỏi hệ thống dựa theo ID.
     * @param id Mã định danh của phiếu đặt phòng cần xóa.
     */
    void deleteById(Long id);

    /**
     * Kiểm tra xem một Mã đặt phòng đã tồn tại trong hệ thống hay chưa.
     * @param bookingCode Mã cần kiểm tra.
     * @return true nếu đã tồn tại, false nếu chưa.
     */
    boolean existsByBookingCode(String bookingCode);
}
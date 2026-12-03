package com.example.hotelmis.service.impl;

import com.example.hotelmis.dao.BookingDAO; // Yêu cầu phải có BookingDAO
import com.example.hotelmis.dao.HotelServiceDAO; // Yêu cầu phải có HotelServiceDAO
import com.example.hotelmis.dao.ServiceUsageDAO;
import com.example.hotelmis.model.entity.Booking;
import com.example.hotelmis.model.entity.HotelService;
import com.example.hotelmis.model.entity.ServiceUsage;
import com.example.hotelmis.service.ServiceUsageService;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Lớp triển khai dịch vụ quản lý việc sử dụng dịch vụ của khách hàng (Service Usage Implementation).
 * Chịu trách nhiệm ghi nhận các dịch vụ phát sinh trong quá trình lưu trú,
 * đảm bảo tính toàn vẹn giữa Đơn đặt phòng (Booking) và Danh mục dịch vụ (HotelService).
 */
public class ServiceUsageServiceImpl implements ServiceUsageService {

    private final ServiceUsageDAO serviceUsageDAO;
    private final BookingDAO bookingDAO;
    private final HotelServiceDAO hotelServiceDAO;

    // Constructor tiêm 3 DAO để xử lý khóa ngoại
    public ServiceUsageServiceImpl(ServiceUsageDAO serviceUsageDAO, BookingDAO bookingDAO, HotelServiceDAO hotelServiceDAO) {
        this.serviceUsageDAO = serviceUsageDAO;
        this.bookingDAO = bookingDAO;
        this.hotelServiceDAO = hotelServiceDAO;
    }

    /**
     * Truy xuất toàn bộ lịch sử sử dụng dịch vụ trong hệ thống.
     * @return Danh sách các đối tượng ServiceUsage.
     */
    @Override
    public List<ServiceUsage> getAllServiceUsages() {
        return serviceUsageDAO.findAll();
    }

    /**
     * Lấy danh sách tất cả các dịch vụ đã sử dụng cho một đơn đặt phòng cụ thể.
     * Thường dùng để tính hóa đơn (Invoice) cho khách hàng khi trả phòng.
     * @param bookingId ID của đơn đặt phòng cần tra cứu.
     * @return Danh sách dịch vụ phát sinh của đơn đặt phòng đó.
     */
    @Override
    public List<ServiceUsage> getServiceUsagesByBookingId(Long bookingId) {
        return serviceUsageDAO.findByBookingId(bookingId);
    }

    /**
     * Tìm kiếm thông tin chi tiết một lần sử dụng dịch vụ qua ID.
     * @param id Mã định danh bản ghi sử dụng dịch vụ.
     * @return Đối tượng ServiceUsage.
     * @throws IllegalArgumentException Nếu không tìm thấy bản ghi.
     */
    @Override
    public ServiceUsage getServiceUsageById(Long id) {
        return serviceUsageDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy dữ liệu sử dụng dịch vụ với ID = " + id));
    }

    /**
     * Ghi nhận một lần sử dụng dịch vụ mới cho khách hàng.
     * @param bookingId ID đơn đặt phòng đang sử dụng dịch vụ.
     * @param serviceId ID loại dịch vụ khách hàng yêu cầu.
     * @param usageDate Thời điểm sử dụng (Mặc định là thời điểm hiện tại nếu null).
     * @param quantity Số lượng dịch vụ sử dụng (Phải > 0).
     * @return Đối tượng ServiceUsage đã được lưu xuống database.
     * @throws IllegalArgumentException Nếu Booking hoặc Service không tồn tại, hoặc số lượng không hợp lệ.
     */
    @Override
    public ServiceUsage createServiceUsage(Long bookingId, Long serviceId, LocalDateTime usageDate, Integer quantity) {
        // 1. Kiểm tra ràng buộc dữ liệu (Quantity > 0)
        validate(usageDate, quantity);

        // 2. Tra cứu khóa ngoại: Đơn đặt phòng có tồn tại không?
        Booking booking = bookingDAO.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Đơn đặt phòng hợp lệ."));

        // 3. Tra cứu khóa ngoại: Dịch vụ có tồn tại không?
        HotelService service = hotelServiceDAO.findById(serviceId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Dịch vụ."));

        // 4. Gán dữ liệu và lưu
        ServiceUsage su = new ServiceUsage();
        su.setBooking(booking);
        su.setService(service);
        su.setUsageDate(usageDate != null ? usageDate : LocalDateTime.now()); // Mặc định là giờ hiện tại nếu để trống
        su.setQuantity(quantity);

        return serviceUsageDAO.save(su);
    }
    //Chỉnh sửa thông tin bản ghi sử dụng dịch vụ (số lượng, thời gian hoặc thay đổi dịch vụ).
    @Override
    public ServiceUsage updateServiceUsage(Long id, Long bookingId, Long serviceId, LocalDateTime usageDate, Integer quantity) {
        validate(usageDate, quantity);

        ServiceUsage existing = getServiceUsageById(id);

        Booking booking = bookingDAO.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Đơn đặt phòng hợp lệ."));

        HotelService service = hotelServiceDAO.findById(serviceId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Dịch vụ."));

        existing.setBooking(booking);
        existing.setService(service);
        existing.setUsageDate(usageDate != null ? usageDate : existing.getUsageDate());
        existing.setQuantity(quantity);

        return serviceUsageDAO.update(existing);
    }

    //Hủy bỏ bản ghi sử dụng dịch vụ khỏi hệ thống.
    @Override
    public void deleteServiceUsage(Long id) {
        getServiceUsageById(id);
        serviceUsageDAO.deleteById(id);
    }

    // Hàm kiểm tra ràng buộc nghiệp vụ dựa trên DB schema
    private void validate(LocalDateTime usageDate, Integer quantity) {
        if (usageDate == null) {
            throw new IllegalArgumentException("Ngày giờ sử dụng không được để trống.");
        }
        // Ràng buộc ck_su_quantity: quantity phải > 0
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Số lượng dịch vụ phải lớn hơn 0.");
        }
    }
}
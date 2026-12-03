package com.example.hotelmis.dao;

import com.example.hotelmis.model.entity.ServiceUsage;
import java.util.List;
import java.util.Optional;

/**
 * Interface quản lý dữ liệu Sử dụng dịch vụ (ServiceUsage).
 */
public interface ServiceUsageDAO {
    // Lấy toàn bộ danh sách sử dụng dịch vụ
    List<ServiceUsage> findAll();

    // Tìm bản ghi sử dụng dịch vụ theo ID
    Optional<ServiceUsage> findById(Long id);

    // Lấy danh sách dịch vụ đã dùng của một Đơn đặt phòng (Booking) cụ thể
    List<ServiceUsage> findByBookingId(Long bookingId);

    // Lưu thông tin sử dụng dịch vụ mới
    ServiceUsage save(ServiceUsage serviceUsage);

    // Cập nhật thông tin sử dụng dịch vụ (số lượng, ngày dùng...)
    ServiceUsage update(ServiceUsage serviceUsage);

    // Xóa bản ghi sử dụng dịch vụ theo ID
    void deleteById(Long id);
}
package com.example.hotelmis.service;

import com.example.hotelmis.model.entity.ServiceUsage;
import java.time.LocalDateTime;
import java.util.List;

public interface ServiceUsageService {
    // Lấy toàn bộ lịch sử sử dụng dịch vụ
    List<ServiceUsage> getAllServiceUsages();

    // Lấy lịch sử dịch vụ theo ID của một đơn đặt phòng cụ thể
    List<ServiceUsage> getServiceUsagesByBookingId(Long bookingId);

    ServiceUsage getServiceUsageById(Long id);

    // Thêm mới: Nhận ID của Booking và ID của Service để map khóa ngoại
    ServiceUsage createServiceUsage(Long bookingId, Long serviceId, LocalDateTime usageDate, Integer quantity);

    // Cập nhật: Cho phép sửa lại dịch vụ, ngày giờ hoặc số lượng
    ServiceUsage updateServiceUsage(Long id, Long bookingId, Long serviceId, LocalDateTime usageDate, Integer quantity);

    // Xóa lịch sử sử dụng
    void deleteServiceUsage(Long id);
}
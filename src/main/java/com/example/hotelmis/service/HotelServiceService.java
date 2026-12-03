package com.example.hotelmis.service;

import com.example.hotelmis.model.entity.HotelService;
import java.math.BigDecimal;
import java.util.List;

/**
 * Interface định nghĩa các nghiệp vụ quản lý danh mục Dịch vụ.
 */
public interface HotelServiceService {
    // Lấy toàn bộ danh sách dịch vụ hiện có
    List<HotelService> getAllHotelServices();

    // Tìm kiếm dịch vụ theo tên hoặc từ khóa liên quan
    List<HotelService> searchHotelServices(String keyword);

    // Lấy thông tin chi tiết của một dịch vụ theo ID
    HotelService getHotelServiceById(Long id);

    // Tạo mới một dịch vụ với tên và đơn giá đi kèm
    HotelService createHotelService(String serviceName, BigDecimal unitPrice);

    // Cập nhật thông tin (tên, giá) của dịch vụ đã tồn tại
    HotelService updateHotelService(Long id, String serviceName, BigDecimal unitPrice);

    // Xóa dịch vụ khỏi hệ thống theo ID
    void deleteHotelService(Long id);
}
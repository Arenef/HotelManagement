package com.example.hotelmis.dao;

import com.example.hotelmis.model.entity.HotelService;
import java.util.List;
import java.util.Optional;

/**
 * Interface quản lý danh mục Dịch vụ (HotelService).
 */
public interface HotelServiceDAO {
    // Lấy toàn bộ danh sách dịch vụ
    List<HotelService> findAll();

    // Tìm dịch vụ theo ID
    Optional<HotelService> findById(Long id);

    // Tìm kiếm dịch vụ theo từ khóa (thường là tên dịch vụ)
    List<HotelService> searchByKeyword(String keyword);

    // Thêm mới dịch vụ
    HotelService save(HotelService hotelService);

    // Cập nhật thông tin dịch vụ
    HotelService update(HotelService hotelService);

    // Xóa dịch vụ khỏi hệ thống
    void deleteById(Long id);
}
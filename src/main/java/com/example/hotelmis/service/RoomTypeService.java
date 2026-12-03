package com.example.hotelmis.service;

import com.example.hotelmis.model.entity.RoomType;
import java.math.BigDecimal;
import java.util.List;

public interface RoomTypeService {
    // Lấy danh sách tất cả loại phòng
    List<RoomType> getAllRoomTypes();

    // Lấy danh sách tất cả loại phòng
    List<RoomType> searchRoomTypes(String keyword);

    // Lấy thông tin loại phòng theo ID
    RoomType getRoomTypeById(Long id);

    // Tạo mới loại phòng
    RoomType createRoomType(String roomTypeName, BigDecimal dailyRate, Integer maxOccupancy);

    // Cập nhật thông tin loại phòng
    RoomType updateRoomType(Long id, String roomTypeName, BigDecimal dailyRate, Integer maxOccupancy);

    // Xóa loại phòng theo ID
    void deleteRoomType(Long id);
}
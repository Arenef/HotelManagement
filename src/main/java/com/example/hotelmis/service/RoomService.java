package com.example.hotelmis.service;

import com.example.hotelmis.model.entity.Room;
import com.example.hotelmis.model.enumtype.RoomStatus;
import java.util.List;

/**
 * Interface định nghĩa các nghiệp vụ quản lý Phòng.
 */
public interface RoomService {
    // Lấy toàn bộ danh sách phòng trong khách sạn
    List<Room> getAllRooms();

    // Tìm kiếm phòng theo số phòng hoặc loại phòng
    List<Room> searchRooms(String keyword);

    // Lấy thông tin chi tiết của một phòng theo ID
    Room getRoomById(Long id);

    // Tạo mới một phòng và gán loại phòng (RoomType) qua roomTypeId
    Room createRoom(String roomNumber, Long roomTypeId, RoomStatus status);

    // Cập nhật thông tin và trạng thái (Trống/Đang ở/Sửa chữa) của phòng
    Room updateRoom(Long id, String roomNumber, Long roomTypeId, RoomStatus status);

    // Xóa phòng khỏi hệ thống theo ID
    void deleteRoom(Long id);
}
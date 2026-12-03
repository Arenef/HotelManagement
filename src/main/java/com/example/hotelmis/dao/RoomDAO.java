package com.example.hotelmis.dao;

import com.example.hotelmis.model.entity.Room;
import java.util.List;
import java.util.Optional;

/**
 * Interface quản lý dữ liệu Phòng (Room).
 */
public interface RoomDAO {
    // Lấy danh sách tất cả các phòng
    List<Room> findAll();

    // Tìm phòng theo ID
    Optional<Room> findById(Long id);

    // Tìm phòng chính xác theo Số phòng (roomNumber)
    Optional<Room> findByRoomNumber(String roomNumber);

    // Tìm kiếm phòng theo từ khóa (Số phòng)
    List<Room> searchByKeyword(String keyword);

    // Thêm mới phòng
    Room save(Room room);

    // Cập nhật thông tin phòng
    Room update(Room room);

    // Xóa phòng theo ID
    void deleteById(Long id);

    // Kiểm tra Số phòng đã tồn tại trong hệ thống chưa
    boolean existsByRoomNumber(String roomNumber);
}
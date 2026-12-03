package com.example.hotelmis.dao;

import com.example.hotelmis.model.entity.RoomType;
import java.util.List;
import java.util.Optional;

/**
 * Interface quản lý dữ liệu Loại phòng (RoomType).
 */
public interface RoomTypeDAO {
    // Lấy toàn bộ danh sách các loại phòng
    List<RoomType> findAll();

    // Tìm loại phòng theo ID
    Optional<RoomType> findById(Long id);

    // Tìm kiếm loại phòng theo tên (tìm kiếm tương đối)
    List<RoomType> searchByKeyword(String keyword);

    // Thêm mới loại phòng
    RoomType save(RoomType roomType);

    // Cập nhật thông tin loại phòng
    RoomType update(RoomType roomType);

    // Xóa loại phòng theo ID
    void deleteById(Long id);

    // Kiểm tra Tên loại phòng đã tồn tại trong CSDL chưa
    boolean existsByName(String roomTypeName);
}
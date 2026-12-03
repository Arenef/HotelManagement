package com.example.hotelmis.service.impl;

import com.example.hotelmis.dao.RoomTypeDAO;
import com.example.hotelmis.model.entity.RoomType;
import com.example.hotelmis.service.RoomTypeService;
import java.math.BigDecimal;
import java.util.List;

/**
 * Lớp triển khai các dịch vụ quản lý loại phòng (Room Type Service Implementation).
 * Chịu trách nhiệm định nghĩa các tiêu chuẩn về phòng như giá niêm yết,
 * sức chứa tối đa và các quy tắc kiểm tra ràng buộc dữ liệu liên quan.
 */
public class RoomTypeServiceImpl implements RoomTypeService {

    private final RoomTypeDAO roomTypeDAO;

    /**
     * Khởi tạo RoomTypeServiceImpl.
     * @param roomTypeDAO Đối tượng truy cập dữ liệu để thực hiện các thao tác lưu trữ loại phòng.
     */
    public RoomTypeServiceImpl(RoomTypeDAO roomTypeDAO) {
        this.roomTypeDAO = roomTypeDAO;
    }


    /**
     * Truy xuất danh sách tất cả các loại phòng hiện có trong hệ thống.
     * @return Danh sách các đối tượng RoomType.
     */
    @Override
    public List<RoomType> getAllRoomTypes() {
        return roomTypeDAO.findAll();
    }

    /**
     * Tìm kiếm loại phòng theo tên hoặc từ khóa liên quan.
     * @param keyword Từ khóa tìm kiếm (Tên loại phòng).
     * @return Danh sách các loại phòng khớp với từ khóa.
     */
    @Override
    public List<RoomType> searchRoomTypes(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return roomTypeDAO.findAll();
        return roomTypeDAO.searchByKeyword(keyword.trim());
    }

    /**
     * Tìm kiếm chi tiết một loại phòng dựa trên ID.
     * @param id Mã định danh của loại phòng.
     * @return Đối tượng RoomType.
     * @throws IllegalArgumentException Nếu ID không tồn tại trong hệ thống.
     */
    @Override
    public RoomType getRoomTypeById(Long id) {
        return roomTypeDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Loại phòng với ID = " + id));
    }

    /**
     * Thêm một loại phòng mới vào danh mục của khách sạn.
     * Thực hiện kiểm tra tính duy nhất của tên loại phòng trước khi lưu.
     * @param roomTypeName Tên loại phòng (Ví dụ: Deluxe, Suite, Standard).
     * @param dailyRate Giá thuê mỗi ngày (>= 0).
     * @param maxOccupancy Số người ở tối đa (> 0).
     * @return Đối tượng RoomType đã được lưu.
     */
    @Override
    public RoomType createRoomType(String roomTypeName, BigDecimal dailyRate, Integer maxOccupancy) {
        validate(roomTypeName, dailyRate, maxOccupancy);

        if (roomTypeDAO.existsByName(roomTypeName.trim())) {
            throw new IllegalArgumentException("Tên loại phòng đã tồn tại: " + roomTypeName);
        }

        RoomType rt = new RoomType();
        rt.setRoomTypeName(roomTypeName.trim());
        rt.setDailyRate(dailyRate);
        rt.setMaxOccupancy(maxOccupancy);

        return roomTypeDAO.save(rt);
    }

    /**
     * Cập nhật thông tin định nghĩa của một loại phòng hiện có.
     * @param id ID của loại phòng cần chỉnh sửa.
     * @param roomTypeName Tên loại phòng mới.
     * @param dailyRate Mức giá mới.
     * @param maxOccupancy Sức chứa mới.
     * @return Đối tượng RoomType sau khi cập nhật thành công.
     */
    @Override
    public RoomType updateRoomType(Long id, String roomTypeName, BigDecimal dailyRate, Integer maxOccupancy) {
        validate(roomTypeName, dailyRate, maxOccupancy);

        RoomType existing = getRoomTypeById(id);

        // Cập nhật giá trị
        existing.setRoomTypeName(roomTypeName.trim());
        existing.setDailyRate(dailyRate);
        existing.setMaxOccupancy(maxOccupancy);

        return roomTypeDAO.update(existing);
    }

    /**
     * Xóa một loại phòng khỏi hệ thống.
     * Lưu ý: Cần đảm bảo không còn phòng (Room) nào đang liên kết với loại phòng này
     * để tránh vi phạm ràng buộc khóa ngoại ở database.
     * @param id ID của loại phòng cần xóa.
     */
    @Override
    public void deleteRoomType(Long id) {
        getRoomTypeById(id);
        roomTypeDAO.deleteById(id);
    }

    /**
     * Hàm phụ trợ kiểm tra dữ liệu đầu vào theo sát các CONSTRAINT của Database [1]
     */
    private void validate(String roomTypeName, BigDecimal dailyRate, Integer maxOccupancy) {
        if (roomTypeName == null || roomTypeName.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên loại phòng không được để trống.");
        }
        if (roomTypeName.trim().length() > 100) {
            throw new IllegalArgumentException("Tên loại phòng tối đa 100 ký tự.");
        }
        // CONSTRAINT ck_room_types_rate: daily_rate >= 0 [1]
        if (dailyRate == null || dailyRate.signum() < 0) {
            throw new IllegalArgumentException("Giá phòng mỗi ngày (Daily Rate) phải >= 0.");
        }
        // CONSTRAINT ck_room_types_occupancy: max_occupancy > 0 [1]
        if (maxOccupancy == null || maxOccupancy <= 0) {
            throw new IllegalArgumentException("Sức chứa tối đa (Max Occupancy) phải > 0.");
        }
    }
}

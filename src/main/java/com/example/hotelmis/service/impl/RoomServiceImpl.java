package com.example.hotelmis.service.impl;

import com.example.hotelmis.dao.RoomDAO;
import com.example.hotelmis.dao.RoomTypeDAO;
import com.example.hotelmis.model.entity.Room;
import com.example.hotelmis.model.entity.RoomType;
import com.example.hotelmis.model.enumtype.RoomStatus;
import com.example.hotelmis.service.RoomService;

import java.util.List;

/**
 * Lớp triển khai các dịch vụ quản lý phòng (Room Service Implementation).
 * Xử lý các nghiệp vụ liên quan đến phòng, bao gồm việc liên kết với loại phòng (RoomType)
 * và quản lý trạng thái phòng (RoomStatus).
 */
public class RoomServiceImpl implements RoomService {

    private final RoomDAO roomDAO;
    private final RoomTypeDAO roomTypeDAO;

    /**
     * Khởi tạo RoomServiceImpl với các đối tượng truy cập dữ liệu cần thiết.
     * @param roomDAO DAO xử lý dữ liệu phòng.
     * @param roomTypeDAO DAO xử lý dữ liệu loại phòng (để kiểm tra sự tồn tại của loại phòng).
     */
    public RoomServiceImpl(RoomDAO roomDAO, RoomTypeDAO roomTypeDAO) {
        this.roomDAO = roomDAO;
        this.roomTypeDAO = roomTypeDAO;
    }

    /**
     * Truy xuất toàn bộ danh sách phòng trong khách sạn.
     * @return Danh sách các đối tượng Room.
     */
    @Override
    public List<Room> getAllRooms() {
        return roomDAO.findAll();
    }

    /**
     * Tìm kiếm phòng theo số phòng hoặc các thông tin liên quan.
     * @param keyword Từ khóa tìm kiếm (số phòng).
     * @return Danh sách phòng phù hợp.
     */
    @Override
    public List<Room> searchRooms(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return roomDAO.findAll();
        return roomDAO.searchByKeyword(keyword.trim());
    }

    /**
     * Tìm kiếm thông tin chi tiết của một phòng qua ID.
     * @param id Mã định danh của phòng.
     * @return Đối tượng Room.
     * @throws IllegalArgumentException Nếu không tìm thấy phòng.
     */
    @Override
    public Room getRoomById(Long id) {
        return roomDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Phòng với ID = " + id));
    }

    /**
     * Thêm mới một phòng vào hệ thống.
     * Thực hiện kiểm tra trùng lặp số phòng và xác thực loại phòng tồn tại.
     * @param roomNumber Số phòng (duy nhất).
     * @param roomTypeId ID của loại phòng liên kết.
     * @param status Trạng thái phòng (mặc định là AVAILABLE nếu để null).
     * @return Đối tượng Room sau khi lưu.
     */
    @Override
    public Room createRoom(String roomNumber, Long roomTypeId, RoomStatus status) {
        validate(roomNumber);

        if (roomDAO.existsByRoomNumber(roomNumber.trim())) {
            throw new IllegalArgumentException("Số phòng này đã tồn tại: " + roomNumber);
        }

        RoomType type = roomTypeDAO.findById(roomTypeId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Loại phòng."));

        Room room = new Room();
        room.setRoomNumber(roomNumber.trim());
        room.setRoomType(type);
        room.setStatus(status != null ? status : RoomStatus.AVAILABLE);

        return roomDAO.save(room);
    }

    /**
     * Cập nhật thông tin phòng hiện tại.
     * Đảm bảo số phòng mới không trùng với các phòng khác và loại phòng phải hợp lệ.
     * @param id ID của phòng cần sửa.
     * @param roomNumber Số phòng mới.
     * @param roomTypeId ID loại phòng mới.
     * @param status Trạng thái mới của phòng.
     * @return Đối tượng Room đã cập nhật.
     */
    @Override
    public Room updateRoom(Long id, String roomNumber, Long roomTypeId, RoomStatus status) {
        validate(roomNumber);

        Room existing = getRoomById(id);

        Room sameNumber = roomDAO.findByRoomNumber(roomNumber.trim()).orElse(null);
        if (sameNumber != null && !sameNumber.getId().equals(id)) {
            throw new IllegalArgumentException("Số phòng đã được sử dụng cho một phòng khác.");
        }

        RoomType type = roomTypeDAO.findById(roomTypeId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Loại phòng."));

        existing.setRoomNumber(roomNumber.trim());
        existing.setRoomType(type);
        existing.setStatus(status != null ? status : existing.getStatus());

        return roomDAO.update(existing);
    }

    /**
     * Xóa phòng dựa trên ID sau khi kiểm tra sự tồn tại của phòng đó.
     * @param id ID của phòng cần xóa.
     */
    @Override
    public void deleteRoom(Long id) {
        getRoomById(id);
        roomDAO.deleteById(id);
    }

    /**
     * Kiểm tra các ràng buộc dữ liệu của số phòng.
     * Đảm bảo số phòng không trống và không vượt quá độ dài quy định trong database.
     * @param roomNumber Số phòng cần kiểm tra.
     * @throws IllegalArgumentException Nếu dữ liệu không hợp lệ.
     */
    private void validate(String roomNumber) {
        if (roomNumber == null || roomNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Số phòng không được để trống.");
        }
        if (roomNumber.trim().length() > 10) {
            throw new IllegalArgumentException("Số phòng tối đa 10 ký tự.");
        }
    }
}
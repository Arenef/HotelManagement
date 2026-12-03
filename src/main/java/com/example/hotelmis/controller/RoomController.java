package com.example.hotelmis.controller;

import com.example.hotelmis.model.entity.Room;
import com.example.hotelmis.model.entity.RoomType;
import com.example.hotelmis.model.enumtype.RoomStatus;
import com.example.hotelmis.service.RoomService;
import com.example.hotelmis.service.RoomTypeService;

import java.util.List;

/**
 * Lớp Điều khiển (Controller) quản lý các thao tác liên quan đến Phòng (Room) thực tế.
 * Nhận yêu cầu từ giao diện người dùng (View), xử lý ép kiểu dữ liệu cơ bản
 * và chuyển tiếp xuống tầng nghiệp vụ (Service) để thao tác với cơ sở dữ liệu.
 */
public class RoomController {

    // Khai báo các service cần thiết để tương tác với cơ sở dữ liệu
    private final RoomService roomService;
    private final RoomTypeService roomTypeService; // Cần thêm RoomTypeService để lấy danh sách Loại phòng

    /**
     * Constructor sử dụng cơ chế Dependency Injection.
     * Tiêm cả RoomService và RoomTypeService vào Controller khi khởi tạo.
     */
    public RoomController(RoomService roomService, RoomTypeService roomTypeService) {
        this.roomService = roomService;
        this.roomTypeService = roomTypeService;
    }

    /**
     * Lấy toàn bộ danh sách phòng thực tế hiện có trong khách sạn.
     * Thường dùng để hiển thị lên bảng quản lý phòng hoặc sơ đồ phòng.
     */
    public List<Room> getAllRooms() {
        return roomService.getAllRooms();
    }

    /**
     * Tìm kiếm phòng dựa trên một từ khóa (ví dụ: tìm theo Số phòng - roomNumber).
     */
    public List<Room> searchRooms(String keyword) {
        return roomService.searchRooms(keyword);
    }

    /**
     * Nạp dữ liệu vào ComboBox Loại phòng.
     * Lấy danh sách toàn bộ các Loại phòng (Standard, Deluxe...) để người dùng chọn
     * khi tiến hành thêm mới hoặc cập nhật thông tin của một phòng cụ thể.
     */
    public List<RoomType> getAllRoomTypes() {
        return roomTypeService.getAllRoomTypes();
    }

    /**
     * Thêm mới một phòng vào hệ thống.
     * Nhận dữ liệu trạng thái phòng ở dạng chuỗi (statusText) từ giao diện,
     * sau đó chuyển đổi (ép kiểu) sang dạng Enum (RoomStatus) trước khi lưu.
     */
    public Room createRoom(String roomNumber, Long roomTypeId, String statusText) {
        // RoomStatus.valueOf() sẽ chuyển chuỗi (VD: "AVAILABLE") thành giá trị Enum tương ứng
        return roomService.createRoom(roomNumber, roomTypeId, RoomStatus.valueOf(statusText));
    }

    /**
     * Cập nhật thông tin của một phòng đã tồn tại dựa vào ID.
     * Có thể dùng để đổi số phòng, đổi loại phòng hoặc cập nhật trạng thái phòng (đang dọn, đang sửa...).
     */
    public Room updateRoom(Long id, String roomNumber, Long roomTypeId, String statusText) {
        // Tương tự hàm tạo, chuyển đổi chuỗi trạng thái thành Enum trước khi đẩy xuống Service
        return roomService.updateRoom(id, roomNumber, roomTypeId, RoomStatus.valueOf(statusText));
    }

    /**
     * Xóa một phòng khỏi hệ thống dựa vào ID cung cấp.
     */
    public void deleteRoom(Long id) {
        roomService.deleteRoom(id);
    }
}
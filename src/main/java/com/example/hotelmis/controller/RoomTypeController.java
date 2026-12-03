package com.example.hotelmis.controller;

import com.example.hotelmis.model.entity.RoomType;
import com.example.hotelmis.service.RoomTypeService;

import java.math.BigDecimal;
import java.util.List;

/**
 * Lớp Điều khiển (Controller) quản lý danh mục Loại phòng (Ví dụ: Standard, Deluxe, Suite...).
 * Đóng vai trò là trung gian xử lý các luồng dữ liệu giữa Giao diện người dùng (View)
 * và Tầng nghiệp vụ cơ sở dữ liệu (Service).
 */
public class RoomTypeController {

    // Khai báo service để thực hiện các thao tác với bảng loại phòng trong CSDL
    private final RoomTypeService roomTypeService;

    /**
     * Constructor sử dụng cơ chế Dependency Injection.
     * Tiêm RoomTypeService vào Controller khi khởi tạo để sử dụng các hàm nghiệp vụ.
     */
    public RoomTypeController(RoomTypeService roomTypeService) {
        this.roomTypeService = roomTypeService;
    }

    /**
     * Lấy toàn bộ danh mục các loại phòng hiện có.
     * Thường được dùng để hiển thị lên bảng quản lý hoặc nạp vào danh sách chọn (ComboBox)
     * khi người dùng muốn thêm/sửa một phòng thực tế.
     */
    public List<RoomType> getAllRoomTypes() {
        return roomTypeService.getAllRoomTypes();
    }

    /**
     * Tìm kiếm loại phòng dựa trên từ khóa.
     * Từ khóa (keyword) thường dùng để tìm theo tên loại phòng (roomTypeName).
     */
    public List<RoomType> searchRoomTypes(String keyword) {
        return roomTypeService.searchRoomTypes(keyword);
    }

    /**
     * Thêm mới một loại phòng.
     * Nhận dữ liệu dưới dạng chuỗi (String) từ các ô nhập liệu của form (View),
     * tiến hành ép kiểu dữ liệu sang số tiền và số nguyên trước khi gọi Service để lưu trữ.
     */
    public RoomType createRoomType(String roomTypeName, String dailyRateText, String maxOccupancyText) {
        // Ép kiểu chuỗi giá phòng thành đối tượng tiền tệ (BigDecimal)
        BigDecimal dailyRate = parseBigDecimal(dailyRateText, "Giá phòng/ngày");
        // Ép kiểu chuỗi sức chứa thành số nguyên (Integer)
        Integer maxOccupancy = parseInteger(maxOccupancyText, "Sức chứa tối đa");

        return roomTypeService.createRoomType(roomTypeName, dailyRate, maxOccupancy);
    }

    /**
     * Cập nhật thông tin của một loại phòng đã tồn tại (dựa vào ID).
     * Có thể dùng để thay đổi giá phòng theo mùa hoặc cập nhật lại sức chứa.
     */
    public RoomType updateRoomType(Long id, String roomTypeName, String dailyRateText, String maxOccupancyText) {
        BigDecimal dailyRate = parseBigDecimal(dailyRateText, "Giá phòng/ngày");
        Integer maxOccupancy = parseInteger(maxOccupancyText, "Sức chứa tối đa");

        return roomTypeService.updateRoomType(id, roomTypeName, dailyRate, maxOccupancy);
    }

    /**
     * Xóa một loại phòng khỏi hệ thống dựa vào ID.
     */
    public void deleteRoomType(Long id) {
        roomTypeService.deleteRoomType(id);
    }

    // --- CÁC HÀM PHỤ TRỢ (Helper methods) ĐỂ ÉP KIỂU TỪ TEXT SANG SỐ ---

    /**
     * Hàm tiện ích kiểm tra và ép kiểu chuỗi (String) sang Tiền tệ (BigDecimal).
     * - Nếu bỏ trống, mặc định gán giá trị bằng 0.
     * - Bắt lỗi (Exception) nếu nhập sai định dạng chữ cái thay vì số.
     */
    private BigDecimal parseBigDecimal(String value, String fieldName) {
        try {
            if (value == null || value.trim().isEmpty()) return BigDecimal.ZERO;
            return new BigDecimal(value.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException(fieldName + " phải là một số hợp lệ.");
        }
    }

    /**
     * Hàm tiện ích kiểm tra và ép kiểu chuỗi (String) sang Số nguyên (Integer).
     * - Nếu bỏ trống, hệ thống mặc định gán là 2 người (để đồng bộ với DEFAULT 2 trong DB).
     * - Bắt lỗi (Exception) và ném thông báo nếu người dùng nhập số thập phân hoặc chữ cái.
     */
    private Integer parseInteger(String value, String fieldName) {
        try {
            // Thiết lập giá trị mặc định theo đúng chuẩn thiết kế cơ sở dữ liệu
            if (value == null || value.trim().isEmpty()) return 2;
            return Integer.valueOf(value.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException(fieldName + " phải là một số nguyên hợp lệ.");
        }
    }
}
package com.example.hotelmis.controller;

import com.example.hotelmis.model.entity.HotelService;
import com.example.hotelmis.service.HotelServiceService;

import java.math.BigDecimal;
import java.util.List;

/**
 * Lớp Điều khiển (Controller) quản lý danh mục Dịch vụ của khách sạn (ví dụ: Giặt ủi, Nước suối, Massage...).
 * Đóng vai trò là trung gian tiếp nhận yêu cầu từ giao diện người dùng (View)
 * và chuyển tiếp xuống tầng xử lý nghiệp vụ (Service).
 */
public class HotelServiceController {

    // Khai báo service để thực hiện các thao tác thao tác với CSDL danh mục dịch vụ
    private final HotelServiceService hotelServiceService;

    /**
     * Constructor sử dụng cơ chế Dependency Injection.
     * Tiêm HotelServiceService vào Controller khi khởi tạo.
     */
    public HotelServiceController(HotelServiceService hotelServiceService) {
        this.hotelServiceService = hotelServiceService;
    }

    /**
     * Lấy danh sách toàn bộ các dịch vụ hiện có trong hệ thống.
     * Thường dùng để hiển thị dữ liệu lên bảng quản lý dịch vụ hoặc danh sách chọn khi khách gọi dịch vụ.
     */
    public List<HotelService> getAllHotelServices() {
        return hotelServiceService.getAllHotelServices();
    }

    /**
     * Tìm kiếm dịch vụ dựa trên một từ khóa.
     * Từ khóa (keyword) này thường được Service xử lý để tìm theo tên dịch vụ.
     */
    public List<HotelService> searchHotelServices(String keyword) {
        return hotelServiceService.searchHotelServices(keyword);
    }

    /**
     * Thêm mới một dịch vụ vào danh mục.
     * Dữ liệu nhận từ form giao diện (View) thường là chuỗi văn bản (String),
     * cần được ép kiểu (parse) sang đúng định dạng tiền tệ trước khi lưu.
     */
    public HotelService createHotelService(String serviceName, String unitPriceText) {
        // Ép kiểu chuỗi đơn giá thành đối tượng BigDecimal
        BigDecimal unitPrice = parseBigDecimal(unitPriceText, "Đơn giá");

        return hotelServiceService.createHotelService(serviceName, unitPrice);
    }

    /**
     * Cập nhật thông tin của một dịch vụ đã tồn tại (ví dụ: đổi tên, đổi giá tiền).
     * Dựa vào ID để xác định chính xác dịch vụ cần sửa.
     */
    public HotelService updateHotelService(Long id, String serviceName, String unitPriceText) {
        // Ép kiểu chuỗi đơn giá thành đối tượng BigDecimal
        BigDecimal unitPrice = parseBigDecimal(unitPriceText, "Đơn giá");

        return hotelServiceService.updateHotelService(id, serviceName, unitPrice);
    }

    /**
     * Xóa một dịch vụ khỏi danh mục hệ thống dựa vào ID.
     */
    public void deleteHotelService(Long id) {
        hotelServiceService.deleteHotelService(id);
    }

    // --- HÀM PHỤ TRỢ (Helper methods) ---

    /**
     * Hàm tiện ích giúp kiểm tra và ép kiểu chuỗi (String) thành Tiền tệ (BigDecimal).
     * - Nếu người dùng không nhập (chuỗi rỗng), mặc định gán giá trị bằng 0.
     * - Bắt lỗi (Exception) nếu người dùng nhập sai định dạng (ví dụ: gõ chữ cái thay vì số)
     * và ném ra thông báo lỗi dễ hiểu để giao diện hiển thị cho người dùng.
     */
    private BigDecimal parseBigDecimal(String value, String fieldName) {
        try {
            // Trả về số 0 nếu ô nhập liệu bị bỏ trống
            if (value == null || value.trim().isEmpty()) {
                return BigDecimal.ZERO;
            }
            // Thực hiện chuyển đổi chuỗi thành kiểu số
            return new BigDecimal(value.trim());
        } catch (Exception e) {
            // Ném lỗi hợp lệ hóa (Validation error) nếu parse thất bại
            throw new IllegalArgumentException(fieldName + " phải là một con số hợp lệ.");
        }
    }
}
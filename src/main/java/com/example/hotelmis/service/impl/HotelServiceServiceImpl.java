package com.example.hotelmis.service.impl;

import com.example.hotelmis.dao.HotelServiceDAO;
import com.example.hotelmis.model.entity.HotelService;
import com.example.hotelmis.service.HotelServiceService;
import java.math.BigDecimal;
import java.util.List;

/**
 * Lớp triển khai các dịch vụ nghiệp vụ (Service Layer) cho đối tượng HotelService.
 * Xử lý logic nghiệp vụ, kiểm tra ràng buộc dữ liệu trước khi tương tác với cơ sở dữ liệu.
 */
public class HotelServiceServiceImpl implements HotelServiceService {

    private final HotelServiceDAO hotelServiceDAO;

    /**
     * Khởi tạo service với đối tượng truy cập dữ liệu (DAO).
     * @param hotelServiceDAO Đối tượng thực hiện các thao tác CRUD với database.
     */
    public HotelServiceServiceImpl(HotelServiceDAO hotelServiceDAO) {
        this.hotelServiceDAO = hotelServiceDAO;
    }

    /**
     * Lấy toàn bộ danh sách dịch vụ khách sạn hiện có.
     * @return Danh sách các đối tượng HotelService.
     */
    @Override
    public List<HotelService> getAllHotelServices() {
        return hotelServiceDAO.findAll();
    }

    /**
     * Tìm kiếm dịch vụ theo tên hoặc từ khóa liên quan.
     * Nếu từ khóa rỗng, trả về toàn bộ danh sách.
     * @param keyword Từ khóa tìm kiếm.
     * @return Danh sách dịch vụ khớp với từ khóa.
     */
    @Override
    public List<HotelService> searchHotelServices(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return hotelServiceDAO.findAll();
        }
        return hotelServiceDAO.searchByKeyword(keyword.trim());
    }

    /**
     * Tìm kiếm một dịch vụ cụ thể dựa trên mã ID.
     * @param id Mã định danh của dịch vụ.
     * @return Đối tượng HotelService nếu tìm thấy.
     * @throws IllegalArgumentException Nếu không tìm thấy ID yêu cầu.
     */

    @Override
    public HotelService getHotelServiceById(Long id) {
        return hotelServiceDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Dịch vụ với ID = " + id));
    }

    /**
     * Thêm mới một dịch vụ vào hệ thống.
     * @param serviceName Tên dịch vụ mới.
     * @param unitPrice Đơn giá của dịch vụ.
     * @return Đối tượng HotelService sau khi đã lưu thành công.
     * @throws IllegalArgumentException Nếu dữ liệu đầu vào không hợp lệ.
     */
    @Override
    public HotelService createHotelService(String serviceName, BigDecimal unitPrice) {
        validate(serviceName, unitPrice);

        HotelService service = new HotelService();
        service.setServiceName(serviceName.trim());
        service.setUnitPrice(unitPrice);

        return hotelServiceDAO.save(service);
    }

    /**
     * Cập nhật thông tin của một dịch vụ đã tồn tại.
     * @param id ID của dịch vụ cần sửa.
     * @param serviceName Tên mới của dịch vụ.
     * @param unitPrice Đơn giá mới của dịch vụ.
     * @return Đối tượng HotelService sau khi cập nhật.
     */
    @Override
    public HotelService updateHotelService(Long id, String serviceName, BigDecimal unitPrice) {
        validate(serviceName, unitPrice);

        HotelService existing = getHotelServiceById(id);
        existing.setServiceName(serviceName.trim());
        existing.setUnitPrice(unitPrice);

        return hotelServiceDAO.update(existing);
    }

    /**
     * Xóa dịch vụ khỏi hệ thống dựa trên ID.
     * Trước khi xóa sẽ kiểm tra xem ID có tồn tại hay không.
     * @param id Mã định danh của dịch vụ cần xóa.
     */
    @Override
    public void deleteHotelService(Long id) {
        getHotelServiceById(id);
        hotelServiceDAO.deleteById(id);
    }

    /**
     * Hàm phụ trợ kiểm tra dữ liệu theo ràng buộc của database [1].
     */
    private void validate(String serviceName, BigDecimal unitPrice) {
        if (serviceName == null || serviceName.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên dịch vụ không được để trống.");
        }
        if (serviceName.trim().length() > 150) {
            throw new IllegalArgumentException("Tên dịch vụ tối đa 150 ký tự.");
        }
        // Ràng buộc ck_services_price: unit_price >= 0
        if (unitPrice == null || unitPrice.signum() < 0) {
            throw new IllegalArgumentException("Đơn giá dịch vụ phải lớn hơn hoặc bằng 0.");
        }
    }
}

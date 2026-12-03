package com.example.hotelmis.controller;

import com.example.hotelmis.model.entity.Customer;
import com.example.hotelmis.service.CustomerService;
import java.util.List;

/**
 * Lớp Điều khiển (Controller) quản lý các thao tác liên quan đến Khách hàng.
 * Đóng vai trò là trung gian tiếp nhận yêu cầu từ giao diện người dùng (View)
 * và chuyển tiếp xuống tầng xử lý nghiệp vụ (Service).
 */
public class CustomerController {

    // Khai báo service để thực hiện các thao tác thao tác với CSDL khách hàng
    private final CustomerService customerService;

    /**
     * Constructor sử dụng cơ chế Dependency Injection.
     * Tiêm CustomerService vào Controller khi khởi tạo.
     */
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    /**
     * Lấy danh sách toàn bộ khách hàng hiện có trong hệ thống.
     * Thường dùng để hiển thị dữ liệu lên bảng (Table) trên giao diện.
     */
    public List<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    /**
     * Tìm kiếm khách hàng dựa trên một từ khóa.
     * Từ khóa (keyword) này thường được Service xử lý để tìm theo tên, CCCD/CMND, hoặc số điện thoại.
     */
    public List<Customer> searchCustomers(String keyword) {
        return customerService.searchCustomers(keyword);
    }

    /**
     * Tạo mới một hồ sơ khách hàng.
     * Nhận các thông tin từ form giao diện (Họ tên, CCCD, SĐT, Email) và gửi xuống Service để lưu vào CSDL.
     */
    public Customer createCustomer(String fullName, String identityNumber, String phone, String email) {
        return customerService.createCustomer(fullName, identityNumber, phone, email);
    }

    /**
     * Cập nhật thông tin của một khách hàng đã tồn tại.
     * Dựa vào ID để xác định chính xác khách hàng cần sửa, sau đó cập nhật các thông tin mới.
     */
    public Customer updateCustomer(Long id, String fullName, String identityNumber, String phone, String email) {
        return customerService.updateCustomer(id, fullName, identityNumber, phone, email);
    }

    /**
     * Xóa một khách hàng khỏi hệ thống dựa vào ID.
     */
    public void deleteCustomer(Long id) {
        customerService.deleteCustomer(id);
    }
}
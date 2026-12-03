package com.example.hotelmis.service;

import com.example.hotelmis.model.entity.Customer;
import java.util.List;

/**
 * Interface định nghĩa các nghiệp vụ quản lý Khách hàng.
 */
public interface CustomerService {
    // Lấy danh sách tất cả khách hàng trong hệ thống
    List<Customer> getAllCustomers();

    // Tìm kiếm khách hàng theo tên hoặc số định danh
    List<Customer> searchCustomers(String keyword);

    // Lấy thông tin khách hàng cụ thể theo ID
    Customer getCustomerById(Long id);

    // Tạo mới một bản ghi khách hàng
    Customer createCustomer(String fullName, String identityNumber, String phone, String email);

    // Cập nhật thông tin khách hàng đã tồn tại
    Customer updateCustomer(Long id, String fullName, String identityNumber, String phone, String email);

    // Xóa khách hàng khỏi hệ thống theo ID
    void deleteCustomer(Long id);
}
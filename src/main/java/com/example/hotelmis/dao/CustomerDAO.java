package com.example.hotelmis.dao;

import com.example.hotelmis.model.entity.Customer;
import java.util.List;
import java.util.Optional;

/**
 * Interface quản lý dữ liệu Khách hàng (Customer).
 */
public interface CustomerDAO {
    // Lấy toàn bộ danh sách khách hàng
    List<Customer> findAll();

    // Tìm khách hàng theo ID
    Optional<Customer> findById(Long id);

    // Tìm khách hàng theo CMND/CCCD
    Optional<Customer> findByIdentityNumber(String identityNumber);

    // Tìm kiếm theo từ khóa (Tên, SĐT hoặc Email)
    List<Customer> searchByKeyword(String keyword);

    // Thêm mới khách hàng
    Customer save(Customer customer);

    // Cập nhật thông tin khách hàng
    Customer update(Customer customer);

    // Xóa khách hàng theo ID
    void deleteById(Long id);

    // Kiểm tra trùng CMND/CCCD trong database
    boolean existsByIdentityNumber(String identityNumber);
}
package com.example.hotelmis.service.impl;

import com.example.hotelmis.dao.EmployeeDAO;
import com.example.hotelmis.dao.RoleDAO;
import com.example.hotelmis.model.entity.Employee;
import com.example.hotelmis.model.entity.Role;
import com.example.hotelmis.service.EmployeeService;
import java.time.LocalDate;
import java.util.List;

public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeDAO employeeDAO;
    private final RoleDAO roleDAO; // Cần RoleDAO để kiểm tra và lấy thông tin chức vụ

    // Khởi tạo Service với các DAO tương ứng
    public EmployeeServiceImpl(EmployeeDAO employeeDAO, RoleDAO roleDAO) {
        this.employeeDAO = employeeDAO;
        this.roleDAO = roleDAO;
    }

    // Lấy toàn bộ danh sách nhân viên
    @Override
    public List<Employee> getAllEmployees() {
        return employeeDAO.findAll();
    }

    // Tìm kiếm nhân viên theo từ khóa (hỗ trợ xóa khoảng trắng)
    @Override
    public List<Employee> searchEmployees(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return employeeDAO.findAll();
        }
        return employeeDAO.searchByKeyword(keyword.trim());
    }

    // Lấy nhân viên theo ID, báo lỗi nếu không thấy
    @Override
    public Employee getEmployeeById(Long id) {
        return employeeDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhân viên với id = " + id));
    }

    // Tạo mới nhân viên với đầy đủ kiểm tra ràng buộc
    @Override
    public Employee createEmployee(String employeeCode, String fullName, LocalDate dateOfBirth,
                                   String phone, Long roleId, Boolean active) {
        // 1. Validate dữ liệu cơ bản (độ dài, null) theo cấu trúc DB
        validate(employeeCode, fullName, dateOfBirth, phone);

        // 2. Kiểm tra mã nhân viên đã tồn tại chưa (Ràng buộc UNIQUE uk_employees_code)
        if (employeeDAO.existsByCode(employeeCode.trim())) {
            throw new IllegalArgumentException("Mã nhân viên đã tồn tại: " + employeeCode);
        }

        // 3. Kiểm tra xem Role ID có tồn tại trong hệ thống không (Ràng buộc Khóa ngoại fk_employees_role)
        Role role = roleDAO.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Chức vụ không tồn tại, vui lòng chọn lại."));

        // 4. Khởi tạo và gán dữ liệu
        Employee employee = new Employee();
        employee.setEmployeeCode(employeeCode.trim());
        employee.setFullName(fullName.trim());
        employee.setDateOfBirth(dateOfBirth);
        employee.setPhone(normalize(phone));
        employee.setRole(role); // Gán object Role (khóa ngoại) vào Employee
        employee.setActive(active != null ? active : Boolean.TRUE);

        return employeeDAO.save(employee); // Lưu xuống DB
    }

    // Cập nhật thông tin nhân viên hiện có
    @Override
    public Employee updateEmployee(Long id, String employeeCode, String fullName, LocalDate dateOfBirth,
                                   String phone, Long roleId, Boolean active) {
        validate(employeeCode, fullName, dateOfBirth, phone);

        Employee existing = getEmployeeById(id);

        // Kiểm tra xem mã nhân viên mới có bị trùng với nhân viên khác không
        Employee sameCode = employeeDAO.findByCode(employeeCode.trim()).orElse(null);
        if (sameCode != null && !sameCode.getId().equals(id)) {
            throw new IllegalArgumentException("Mã nhân viên đã được sử dụng bởi người khác.");
        }

        // Lấy lại Role mới nếu người dùng thay đổi chức vụ
        Role role = roleDAO.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Chức vụ không tồn tại."));

        // Cập nhật các trường
        existing.setEmployeeCode(employeeCode.trim());
        existing.setFullName(fullName.trim());
        existing.setDateOfBirth(dateOfBirth);
        existing.setPhone(normalize(phone));
        existing.setRole(role);
        existing.setActive(active != null ? active : Boolean.TRUE);

        return employeeDAO.update(existing);
    }

    // Xóa nhân viên theo ID
    @Override
    public void deleteEmployee(Long id) {
        getEmployeeById(id); // Check xem có tồn tại không
        employeeDAO.deleteById(id);
    }

    // --- HÀM PHỤ TRỢ (Helper methods) ---

    // Hàm kiểm tra các quy tắc ràng buộc của CSDL
    private void validate(String employeeCode, String fullName, LocalDate dateOfBirth, String phone) {
        if (employeeCode == null || employeeCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã nhân viên không được để trống.");
        }
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Họ tên nhân viên không được để trống.");
        }
        if (dateOfBirth == null) {
            throw new IllegalArgumentException("Ngày sinh không được để trống.");
        }
        if (employeeCode.trim().length() > 20) {
            throw new IllegalArgumentException("Mã nhân viên tối đa 20 ký tự.");
        }
        // Giới hạn full_name là 150 ký tự theo đúng database schema
        if (fullName.trim().length() > 150) {
            throw new IllegalArgumentException("Họ tên tối đa 150 ký tự.");
        }
        if (phone != null && phone.trim().length() > 20) {
            throw new IllegalArgumentException("Số điện thoại tối đa 20 ký tự.");
        }
    }

    // Hàm loại bỏ khoảng trắng thừa hoặc chuyển chuỗi rỗng thành null
    private String normalize(String value) {
        return (value == null || value.trim().isEmpty()) ? null : value.trim();
    }
}

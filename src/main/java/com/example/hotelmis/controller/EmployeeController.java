package com.example.hotelmis.controller;

import com.example.hotelmis.model.entity.Employee;
import com.example.hotelmis.model.entity.Role;
import com.example.hotelmis.service.EmployeeService;
import com.example.hotelmis.service.RoleService;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Lớp Điều khiển (Controller) quản lý các thao tác liên quan đến Nhân viên.
 * Nơi này tiếp nhận yêu cầu từ giao diện (View), chuẩn bị và ép kiểu dữ liệu
 * trước khi chuyển xuống tầng nghiệp vụ (Service) xử lý.
 */
public class EmployeeController {

    // Khai báo các service cần thiết để thực hiện tương tác với CSDL
    private final EmployeeService employeeService;
    private final RoleService roleService; // Cần RoleService để nạp danh sách Chức vụ lên View (ComboBox)

    /**
     * Constructor sử dụng cơ chế Dependency Injection.
     * Tiêm cả 2 Service vào Controller khi khởi tạo để giảm bớt sự phụ thuộc chặt chẽ (tight coupling).
     */
    public EmployeeController(EmployeeService employeeService, RoleService roleService) {
        this.employeeService = employeeService;
        this.roleService = roleService;
    }

    /**
     * Lấy toàn bộ danh sách nhân viên hiện có trong hệ thống.
     * Thường được gọi để hiển thị dữ liệu ban đầu lên bảng (Table) trên giao diện.
     */
    public List<Employee> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

    /**
     * Tìm kiếm nhân viên dựa trên từ khóa (keyword).
     * Từ khóa này có thể là mã nhân viên, tên nhân viên, hoặc số điện thoại tùy vào logic của Service.
     */
    public List<Employee> searchEmployees(String keyword) {
        return employeeService.searchEmployees(keyword);
    }

    /**
     * Lấy danh sách toàn bộ Chức vụ (Roles).
     * Dùng để đổ dữ liệu vào danh sách chọn (ComboBox/Dropdown) trên Form thêm/sửa nhân viên,
     * giúp người dùng chọn chức vụ thay vì phải gõ tay (tránh sai sót dữ liệu).
     */
    public List<Role> getAllRoles() {
        return roleService.getAllRoles();
    }

    /**
     * Xử lý yêu cầu tạo mới nhân viên.
     * Hàm này nhận dữ liệu nguyên bản dạng chuỗi (String) từ các ô nhập liệu (TextField) trên View.
     */
    public Employee createEmployee(String employeeCode, String fullName, String dobText,
                                   String phone, Long roleId, boolean active) {
        // Parse (ép kiểu) chuỗi String sang đối tượng LocalDate theo định dạng chuẩn yyyy-MM-dd
        LocalDate dateOfBirth = parseLocalDate(dobText, "Ngày sinh");

        // Sau khi dữ liệu đã chuẩn hóa, đẩy xuống Service để lưu vào cơ sở dữ liệu
        return employeeService.createEmployee(employeeCode, fullName, dateOfBirth, phone, roleId, active);
    }

    /**
     * Xử lý yêu cầu cập nhật thông tin nhân viên đã tồn tại dựa vào ID.
     * Tương tự như hàm tạo mới, dữ liệu văn bản cần được ép kiểu trước khi đẩy xuống Service.
     */
    public Employee updateEmployee(Long id, String employeeCode, String fullName, String dobText,
                                   String phone, Long roleId, boolean active) {
        // Parse (ép kiểu) chuỗi String sang đối tượng LocalDate
        LocalDate dateOfBirth = parseLocalDate(dobText, "Ngày sinh");

        return employeeService.updateEmployee(id, employeeCode, fullName, dateOfBirth, phone, roleId, active);
    }

    /**
     * Xóa một nhân viên khỏi hệ thống dựa vào ID cung cấp.
     */
    public void deleteEmployee(Long id) {
        employeeService.deleteEmployee(id);
    }

    // --- HÀM PHỤ TRỢ (Helper methods) ---

    /**
     * Hàm tiện ích giúp kiểm tra và chuyển đổi chuỗi ngày tháng (String) thành đối tượng LocalDate.
     * - Cảnh báo lỗi nếu người dùng để trống ô nhập.
     * - Bắt lỗi (Exception) và thông báo cụ thể nếu người dùng nhập sai định dạng.
     */
    private LocalDate parseLocalDate(String dateText, String fieldName) {
        try {
            // Kiểm tra rỗng hoặc chỉ toàn khoảng trắng
            if (dateText == null || dateText.trim().isEmpty()) {
                throw new IllegalArgumentException(fieldName + " không được để trống.");
            }
            // Thực hiện ép kiểu chuỗi (ví dụ: "1995-10-25") thành đối tượng LocalDate
            return LocalDate.parse(dateText.trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        } catch (DateTimeParseException e) {
            // Nếu parse thất bại (do nhập sai chuẩn), ném ra lỗi để giao diện hiển thị thông báo cho người dùng
            throw new IllegalArgumentException(fieldName + " sai định dạng. Vui lòng nhập chuẩn yyyy-MM-dd (VD: 1990-12-31).");
        }
    }
}
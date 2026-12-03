package com.example.hotelmis.service.impl;

import com.example.hotelmis.dao.CustomerDAO;
import com.example.hotelmis.model.entity.Customer;
import com.example.hotelmis.service.CustomerService;
import java.util.List;

/**
 * Lớp triển khai (Implementation) của tầng Service xử lý các nghiệp vụ liên quan đến Khách hàng (Customer).
 * Đóng vai trò là cầu nối giữa giao diện/controller và tầng truy cập dữ liệu (DAO).
 * Chứa các quy tắc kiểm tra (validation) và logic nghiệp vụ trước khi tương tác với cơ sở dữ liệu.
 */
public class CustomerServiceImpl implements CustomerService {

    // Khai báo DAO để thực hiện các thao tác với CSDL
    private final CustomerDAO customerDAO;

    /**
     * Constructor sử dụng Dependency Injection (Tiêm phụ thuộc).
     * @param customerDAO Đối tượng DAO được truyền vào để service sử dụng.
     */
    public CustomerServiceImpl(CustomerDAO customerDAO) {
        this.customerDAO = customerDAO;
    }

    /**
     * Lấy toàn bộ danh sách khách hàng có trong hệ thống.
     */
    @Override
    public List<Customer> getAllCustomers() {
        return customerDAO.findAll();
    }

    /**
     * Tìm kiếm khách hàng theo từ khóa (có thể là tên, CMND, số điện thoại...).
     */
    @Override
    public List<Customer> searchCustomers(String keyword) {
        // Xử lý an toàn: Nếu từ khóa bị null hoặc chỉ chứa khoảng trắng, trả về toàn bộ danh sách
        if (keyword == null || keyword.trim().isEmpty()) {
            return customerDAO.findAll();
        }
        return customerDAO.searchByKeyword(keyword.trim());
    }

    /**
     * Tìm khách hàng theo ID.
     * Hàm này được tái sử dụng trong các phương thức khác để kiểm tra xem khách hàng có tồn tại không.
     */
    @Override
    public Customer getCustomerById(Long id) {
        // Sử dụng Optional.orElseThrow để ném ra ngoại lệ ngay lập tức nếu không tìm thấy bản ghi
        return customerDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khách hàng với ID = " + id));
    }

    /**
     * Thêm mới một khách hàng vào hệ thống.
     */
    @Override
    public Customer createCustomer(String fullName, String identityNumber, String phone, String email) {
        // 1. Kiểm tra độ dài, định dạng và giá trị rỗng của dữ liệu đầu vào
        validate(fullName, identityNumber, phone, email);

        // 2. Nghiệp vụ: Kiểm tra ràng buộc duy nhất (UNIQUE uk_customers_identity) [1] trong CSDL
        // Đảm bảo không có 2 khách hàng nào dùng chung 1 số CMND/CCCD
        if (customerDAO.existsByIdentityNumber(identityNumber.trim())) {
            throw new IllegalArgumentException("Số CMND/CCCD này đã tồn tại trong hệ thống: " + identityNumber);
        }

        // 3. Khởi tạo đối tượng Customer và gán các giá trị đã được làm sạch (trim/normalize)
        Customer customer = new Customer();
        customer.setFullName(fullName.trim());
        customer.setIdentityNumber(identityNumber.trim());
        customer.setPhone(normalize(phone));
        customer.setEmail(normalize(email));

        // 4. Lưu xuống CSDL thông qua DAO
        return customerDAO.save(customer);
    }

    /**
     * Cập nhật thông tin của một khách hàng đã tồn tại.
     */
    @Override
    public Customer updateCustomer(Long id, String fullName, String identityNumber, String phone, String email) {
        // 1. Kiểm tra tính hợp lệ của dữ liệu đầu vào
        validate(fullName, identityNumber, phone, email);

        // 2. Lấy thông tin khách hàng hiện tại từ CSDL (sẽ ném lỗi nếu ID không tồn tại)
        Customer existing = getCustomerById(id);

        // 3. Nghiệp vụ: Kiểm tra xem CMND sửa lại có bị trùng với người khác không [8]
        Customer sameIdNum = customerDAO.findByIdentityNumber(identityNumber.trim()).orElse(null);
        // Nếu tìm thấy một người có cùng CMND, nhưng ID của người đó lại khác với ID của khách hàng đang được cập nhật
        if (sameIdNum != null && !sameIdNum.getId().equals(id)) {
            throw new IllegalArgumentException("Số CMND/CCCD đã được sử dụng bởi khách hàng khác.");
        }

        // 4. Cập nhật dữ liệu mới
        existing.setFullName(fullName.trim());
        existing.setIdentityNumber(identityNumber.trim());
        existing.setPhone(normalize(phone));
        existing.setEmail(normalize(email));

        // 5. Lưu các thay đổi
        return customerDAO.update(existing);
    }

    /**
     * Xóa một khách hàng khỏi hệ thống theo ID.
     */
    @Override
    public void deleteCustomer(Long id) {
        // Gọi hàm getCustomerById để đảm bảo bản ghi có tồn tại trước khi phát lệnh xóa
        getCustomerById(id);
        customerDAO.deleteById(id);
    }

    /**
     * Hàm phụ trợ (Helper method) kiểm tra dữ liệu đầu vào (Validation) dựa trên cấu trúc DB [1].
     * Giúp bắt lỗi ngay từ tầng Service, tránh để CSDL văng ra các lỗi khó hiểu.
     */
    private void validate(String fullName, String identityNumber, String phone, String email) {
        // Ràng buộc NOT NULL
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên khách hàng không được để trống.");
        }
        if (identityNumber == null || identityNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Số CMND/CCCD không được để trống.");
        }

        // Ràng buộc độ dài tối đa (VARCHAR length)
        if (fullName.trim().length() > 150) {
            throw new IllegalArgumentException("Tên khách hàng tối đa 150 ký tự.");
        }
        if (identityNumber.trim().length() > 50) {
            throw new IllegalArgumentException("Số CMND/CCCD tối đa 50 ký tự.");
        }
        if (phone != null && phone.trim().length() > 20) {
            throw new IllegalArgumentException("Số điện thoại tối đa 20 ký tự.");
        }
        if (email != null && email.trim().length() > 150) {
            throw new IllegalArgumentException("Email tối đa 150 ký tự.");
        }

        // Kiểm tra định dạng email cơ bản bằng biểu thức chính quy (Regex) nếu người dùng có nhập
        if (email != null && !email.trim().isEmpty() && !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException("Email không đúng định dạng.");
        }
    }

    /**
     * Hàm phụ trợ để chuẩn hóa chuỗi.
     * Đưa các chuỗi trống hoặc chỉ có khoảng trắng về dạng `null` để lưu xuống CSDL cho đồng nhất,
     * tránh việc lưu các chuỗi rỗng ("") vô nghĩa.
     */
    private String normalize(String value) {
        return (value == null || value.trim().isEmpty()) ? null : value.trim();
    }
}
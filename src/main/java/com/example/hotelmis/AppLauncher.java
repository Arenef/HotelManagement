package com.example.hotelmis;

// Import đầy đủ các gói
import com.example.hotelmis.dao.impl.*;
import com.example.hotelmis.service.impl.*;
import com.example.hotelmis.controller.*;
import com.example.hotelmis.view.*;

import javax.swing.*;

/**
 * Lớp AppLauncher đóng vai trò là điểm neo (Entry Point) của toàn bộ ứng dụng.
 * Chức năng chính:
 * 1. Khởi tạo toàn bộ các thành phần của hệ thống theo kiến trúc 3 lớp (DAO -> Service -> Controller).
 * 2. Thực hiện Tiêm phụ thuộc (Dependency Injection) thủ công bằng cách truyền object lớp dưới lên lớp trên.
 * 3. Khởi chạy giao diện chính (MainFrame).
 */
public class AppLauncher {
    public static void main(String[] args) {
        // --- ĐOẠN NÀY ĐỂ LÀM MƯỢT GIAO DIỆN (System Look & Feel) ---
        try {
            // Thay đổi giao diện mặc định của Java (Metal) thành giao diện chuẩn của Hệ điều hành đang chạy (Windows/macOS/Linux)
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // =====================================================================
        // BƯỚC 1: KHỞI TẠO TẦNG DAO (Data Access Object)
        // Lớp DAO chịu trách nhiệm giao tiếp trực tiếp với cơ sở dữ liệu (MySQL).
        // =====================================================================
        RoleDAOImpl roleDAO = new RoleDAOImpl();
        EmployeeDAOImpl employeeDAO = new EmployeeDAOImpl();
        CustomerDAOImpl customerDAO = new CustomerDAOImpl();
        RoomTypeDAOImpl roomTypeDAO = new RoomTypeDAOImpl();
        RoomDAOImpl roomDAO = new RoomDAOImpl();
        HotelServiceDAOImpl hotelServiceDAO = new HotelServiceDAOImpl();
        BookingDAOImpl bookingDAO = new BookingDAOImpl();
        BookingDetailDAOImpl bookingDetailDAO = new BookingDetailDAOImpl();
        ServiceUsageDAOImpl serviceUsageDAO = new ServiceUsageDAOImpl();
        InvoiceDAOImpl invoiceDAO = new InvoiceDAOImpl();
        ReportDAOImpl reportDAO = new ReportDAOImpl(); // <-- Khởi tạo ReportDAO để truy vấn dữ liệu thống kê

        // =====================================================================
        // BƯỚC 2: KHỞI TẠO TẦNG SERVICE (Logic nghiệp vụ)
        // Tiêm (Inject) các đối tượng DAO tương ứng vào Service thông qua Constructor.
        // Tầng này chứa các quy tắc nghiệp vụ, tính toán tiền, validate dữ liệu trước khi đẩy xuống DAO.
        // =====================================================================
        RoleServiceImpl roleService = new RoleServiceImpl(roleDAO);
        EmployeeServiceImpl employeeService = new EmployeeServiceImpl(employeeDAO, roleDAO);
        CustomerServiceImpl customerService = new CustomerServiceImpl(customerDAO);
        RoomTypeServiceImpl roomTypeService = new RoomTypeServiceImpl(roomTypeDAO);
        RoomServiceImpl roomService = new RoomServiceImpl(roomDAO, roomTypeDAO);
        HotelServiceServiceImpl hotelServiceService = new HotelServiceServiceImpl(hotelServiceDAO);

        // Các Service phức tạp cần truy xuất chéo nhiều bảng sẽ được tiêm nhiều DAO
        BookingServiceImpl bookingService = new BookingServiceImpl(bookingDAO, customerDAO, employeeDAO);
        BookingDetailServiceImpl bookingDetailService = new BookingDetailServiceImpl(bookingDetailDAO, bookingDAO, roomDAO);
        ServiceUsageServiceImpl serviceUsageService = new ServiceUsageServiceImpl(serviceUsageDAO, bookingDAO, hotelServiceDAO);
        InvoiceServiceImpl invoiceService = new InvoiceServiceImpl(invoiceDAO, bookingDAO, employeeDAO);

        // =====================================================================
        // BƯỚC 3: KHỞI TẠO TẦNG CONTROLLER (Điều hướng)
        // Tiêm các Service vào Controller tương ứng.
        // Tầng này làm trung gian nhận yêu cầu từ Giao diện (View), gọi Service xử lý và trả kết quả về lại View.
        // =====================================================================
        RoleController roleController = new RoleController(roleService);
        EmployeeController employeeController = new EmployeeController(employeeService, roleService);
        CustomerController customerController = new CustomerController(customerService);
        RoomTypeController roomTypeController = new RoomTypeController(roomTypeService);
        RoomController roomController = new RoomController(roomService, roomTypeService);
        HotelServiceController hotelServiceController = new HotelServiceController(hotelServiceService);

        BookingController bookingController = new BookingController(bookingService, customerService, employeeService);
        BookingDetailController bookingDetailController = new BookingDetailController(bookingDetailService, bookingService, roomService);
        ServiceUsageController serviceUsageController = new ServiceUsageController(serviceUsageService, bookingService, hotelServiceService);
        InvoiceController invoiceController = new InvoiceController(invoiceService, bookingService, employeeService);
        ReportController reportController = new ReportController(reportDAO); // <-- Khởi tạo ReportController (Nhận thẳng DAO hoặc Service tùy thiết kế của bạn)

        // =====================================================================
        // BƯỚC 4: KHỞI CHẠY GIAO DIỆN (VIEW)
        // =====================================================================
        // Khởi chạy UI trên Event Dispatch Thread (EDT) để đảm bảo an toàn luồng (Thread-safe) trong Java Swing
        SwingUtilities.invokeLater(() -> {

            // Khởi tạo cửa sổ chính và Tiêm tất cả các Panel chức năng (cùng Controller của chúng) vào MainFrame
            MainFrame frame = new MainFrame(
                    new RoleManagementPanel(roleController),
                    new EmployeeManagementPanel(employeeController),
                    new CustomerManagementPanel(customerController),
                    new RoomTypeManagementPanel(roomTypeController),
                    new RoomManagementPanel(roomController),
                    new HotelServiceManagementPanel(hotelServiceController),
                    new BookingManagementPanel(bookingController),
                    new BookingDetailManagementPanel(bookingDetailController),
                    new ServiceUsageManagementPanel(serviceUsageController),
                    new InvoiceManagementPanel(invoiceController),
                    new ReportManagementPanel(reportController)
            );

            // Hiển thị giao diện lên màn hình
            frame.setVisible(true);
        });
    }
}
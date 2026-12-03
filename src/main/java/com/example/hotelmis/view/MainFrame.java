package com.example.hotelmis.view;

import com.example.hotelmis.view.LoginDialog;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// Lớp MainFrame kế thừa JFrame, đóng vai trò là Cửa sổ chính (Dashboard) của toàn bộ ứng dụng
public class MainFrame extends JFrame {

    // Panel chính chứa các màn hình chức năng (sẽ dùng CardLayout để chuyển đổi qua lại)
    private JPanel mainContentPanel;
    // CardLayout cho phép xếp chồng nhiều Panel lên nhau và chỉ hiển thị 1 Panel tại một thời điểm
    private CardLayout cardLayout;

    /**
     * Constructor khởi tạo Giao diện Chính của hệ thống.
     * Áp dụng Dependency Injection: Nhận toàn bộ các Panel chức năng từ bên ngoài truyền vào.
     * * @param rolePanel          Panel Quản lý Chức vụ
     * @param employeePanel      Panel Quản lý Nhân viên
     * @param customerPanel      Panel Quản lý Khách hàng
     * @param roomTypePanel      Panel Quản lý Loại phòng
     * @param roomPanel          Panel Quản lý Phòng thực tế
     * @param servicePanel       Panel Quản lý Dịch vụ
     * @param bookingPanel       Panel Quản lý Đơn đặt phòng
     * @param bookingDetailPanel Panel Quản lý Chi tiết đặt phòng
     * @param serviceUsagePanel  Panel Quản lý Sử dụng dịch vụ
     * @param invoicePanel       Panel Quản lý Hóa đơn
     * @param reportPanel        Panel Báo cáo thống kê
     */
    public MainFrame(RoleManagementPanel rolePanel,
                     EmployeeManagementPanel employeePanel,
                     CustomerManagementPanel customerPanel,
                     RoomTypeManagementPanel roomTypePanel,
                     RoomManagementPanel roomPanel,
                     HotelServiceManagementPanel servicePanel,
                     BookingManagementPanel bookingPanel,
                     BookingDetailManagementPanel bookingDetailPanel,
                     ServiceUsageManagementPanel serviceUsagePanel,
                     InvoiceManagementPanel invoicePanel,
                     ReportManagementPanel reportPanel) {

        // Cấu hình cơ bản cho JFrame
        setTitle("Hotel Management System - Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Đóng ứng dụng khi bấm nút X
        setSize(1280, 768); // Kích thước cửa sổ mặc định
        setLocationRelativeTo(null); // Hiển thị ở chính giữa màn hình

        // ================= LOGIN DIALOG =================
        // Khởi tạo và hiển thị Hộp thoại Đăng nhập trước khi cho phép vào Dashboard
        LoginDialog loginDialog = new LoginDialog(this);
        loginDialog.setVisible(true); // Cửa sổ này là Modal, code sẽ tạm dừng ở đây chờ người dùng xử lý

        // Nếu login thất bại (hoặc người dùng bấm nút Thoát/Close popup) → Tắt toàn bộ chương trình
        if (!loginDialog.isSucceeded()) {
            System.exit(0);
        }

        // Thiết lập bố cục chính cho MainFrame: BorderLayout (Bắc, Nam, Đông, Tây, Trung tâm)
        setLayout(new BorderLayout());

        // ==========================================
        // 1. TOP BAR (Header - Thanh tiêu đề phía trên)
        // ==========================================
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(236, 240, 241)); // Màu nền xám nhạt
        headerPanel.setPreferredSize(new Dimension(0, 60)); // Chiều cao cố định là 60px
        // Tạo một đường viền (border) mỏng 1px ở phía dưới (BOTTOM) để phân cách với phần nội dung
        headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(189, 195, 199)));

        // Lấy tên đăng nhập từ LoginDialog để hiển thị lời chào
        String username = loginDialog.getUsername();

        JLabel titleLabel = new JLabel("HỆ THỐNG QUẢN LÍ KHÁCH SẠN");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(44, 62, 80));
        headerPanel.add(titleLabel, BorderLayout.WEST); // Đặt lời chào bên trái

        // Nút Logout (Đăng xuất)
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            dispose(); // Đóng và giải phóng cửa sổ hiện tại
            // Mở lại MainFrame mới, luồng code sẽ tự động gọi lại LoginDialog ở trên
            new MainFrame(rolePanel, employeePanel, customerPanel,
                    roomTypePanel, roomPanel, servicePanel,
                    bookingPanel, bookingDetailPanel,
                    serviceUsagePanel, invoicePanel, reportPanel)
                    .setVisible(true);
        });
        headerPanel.add(logoutBtn, BorderLayout.EAST); // Đặt nút Logout bên phải

        // ==========================================
        // 2. SIDEBAR MENU (Thanh điều hướng bên trái)
        // ==========================================
        JPanel sidebarPanel = new JPanel();
        sidebarPanel.setBackground(new Color(44, 62, 80)); // Màu nền xanh đen đặc trưng của Sidebar admin
        sidebarPanel.setPreferredSize(new Dimension(250, 0)); // Chiều rộng cố định 250px
        // Dùng BoxLayout xếp theo chiều dọc (Y_AXIS) để các nút bấm xếp chồng lên nhau từ trên xuống
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBorder(new EmptyBorder(20, 10, 20, 10)); // Căn lề padding

        // Tiêu đề Logo của Sidebar
        JLabel logoLabel = new JLabel("HOTEL MIS");
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        logoLabel.setForeground(new Color(241, 196, 15)); // Màu vàng chữ
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT); // Căn giữa theo chiều ngang
        sidebarPanel.add(logoLabel);
        // Tạo một khoảng trống vô hình cao 30px để cách biệt Logo và Menu
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        // ==========================================
        // 3. MAIN CONTENT (Khu vực nội dung chính ở giữa)
        // ==========================================
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(Color.WHITE);

        // Đưa tất cả các Panel chức năng vào CardLayout.
        // Mỗi Panel được gán một "Tên thẻ" (String) để gọi ra khi cần thiết.
        mainContentPanel.add(bookingPanel, "Booking");
        mainContentPanel.add(rolePanel, "Role");
        mainContentPanel.add(employeePanel, "Employee");
        mainContentPanel.add(customerPanel, "Customer");
        mainContentPanel.add(roomTypePanel, "RoomType");
        mainContentPanel.add(roomPanel, "Room");
        mainContentPanel.add(servicePanel, "Service");
        mainContentPanel.add(bookingDetailPanel, "BookingDetail");
        mainContentPanel.add(serviceUsagePanel, "ServiceUsage");
        mainContentPanel.add(invoicePanel, "Invoice");
        mainContentPanel.add(reportPanel, "Report");

        // ==========================================
        // 4. MENU (Khởi tạo các nút bấm trên Sidebar)
        // ==========================================

        // Nhóm: Giao dịch & Dịch vụ
        addMenuLabel(sidebarPanel, "GIAO DỊCH & DỊCH VỤ");
        addMenuButton(sidebarPanel, "Đơn Đặt Phòng", "Booking");
        addMenuButton(sidebarPanel, "Chi tiết Đặt Phòng", "BookingDetail");
        addMenuButton(sidebarPanel, "Sử Dụng Dịch Vụ", "ServiceUsage");
        addMenuButton(sidebarPanel, "Hóa Đơn", "Invoice");

        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 15))); // Khoảng cách giữa các nhóm

        // Nhóm: Quản lý danh mục
        addMenuLabel(sidebarPanel, "QUẢN LÝ DANH MỤC");
        addMenuButton(sidebarPanel, "Khách Hàng", "Customer");
        addMenuButton(sidebarPanel, "Phòng Thực Tế", "Room");
        addMenuButton(sidebarPanel, "Loại Phòng", "RoomType");
        addMenuButton(sidebarPanel, "Dịch Vụ Khách Sạn", "Service");

        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Nhóm: Quản trị hệ thống
        addMenuLabel(sidebarPanel, "QUẢN TRỊ HỆ THỐNG");
        addMenuButton(sidebarPanel, "Nhân Viên", "Employee");
        addMenuButton(sidebarPanel, "Chức Vụ", "Role");
        addMenuButton(sidebarPanel, "Báo Cáo Thống Kê", "Report");

        // ==========================================
        // Lắp ráp các vùng (Header, Sidebar, MainContent) vào khung chính (MainFrame)
        // ==========================================
        add(headerPanel, BorderLayout.NORTH); // Header nằm trên cùng
        add(sidebarPanel, BorderLayout.WEST); // Sidebar nằm bên trái
        add(mainContentPanel, BorderLayout.CENTER); // MainContent chiếm hết phần không gian còn lại
    }

    // ==========================================
    // HELPER UI (Các hàm hỗ trợ vẽ giao diện)
    // ==========================================

    /**
     * Hàm tạo một nhãn tiêu đề nhỏ (Label) để phân loại các nhóm menu trên Sidebar.
     * * @param sidebar Panel sidebar để add Label vào
     * @param text    Nội dung text (VD: "QUẢN TRỊ HỆ THỐNG")
     */
    private void addMenuLabel(JPanel sidebar, String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(new Color(149, 165, 166)); // Màu xám nhạt
        label.setAlignmentX(Component.CENTER_ALIGNMENT); // Căn giữa
        sidebar.add(label);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5))); // Thêm khoảng cách nhỏ 5px dưới label
    }

    /**
     * Hàm tạo nút bấm (Button) cho Sidebar, kèm hiệu ứng di chuột (Hover) và sự kiện chuyển trang.
     * * @param sidebar    Panel sidebar để add Button vào
     * @param buttonText Text hiển thị trên nút (VD: "Nhân Viên")
     * @param cardName   Tên của Card (phải khớp với tên lúc add vào mainContentPanel ở trên)
     */
    private void addMenuButton(JPanel sidebar, String buttonText, String cardName) {
        JButton button = new JButton(buttonText);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        button.setForeground(Color.WHITE); // Chữ màu trắng
        button.setBackground(new Color(44, 62, 80)); // Trùng với màu nền Sidebar
        button.setFocusPainted(false);  // Bỏ viền bao quanh text khi được focus
        button.setBorderPainted(false); // Bỏ viền button mặc định
        button.setAlignmentX(Component.CENTER_ALIGNMENT); // Căn giữa
        button.setMaximumSize(new Dimension(230, 40)); // Cố định kích thước nút bấm
        button.setCursor(new Cursor(Cursor.HAND_CURSOR)); // Đổi con trỏ chuột thành hình bàn tay khi trỏ vào

        // Gắn sự kiện Hover (Chuột lướt qua)
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                // Khi chuột lướt vào -> Đổi màu nền sáng hơn một chút
                button.setBackground(new Color(52, 73, 94));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                // Khi chuột đi ra -> Trả về màu nền ban đầu
                button.setBackground(new Color(44, 62, 80));
            }
        });

        // Gắn sự kiện Click chuyển trang
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Lệnh quan trọng nhất: Yêu cầu CardLayout hiển thị Panel có tên tương ứng với biến cardName
                cardLayout.show(mainContentPanel, cardName);
            }
        });

        sidebar.add(button);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5))); // Khoảng cách 5px giữa các nút
    }
}
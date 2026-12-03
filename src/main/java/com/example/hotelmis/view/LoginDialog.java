package com.example.hotelmis.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * Lớp giao diện LoginDialog.
 * Chức năng: Khởi tạo và hiển thị hộp thoại xác thực người dùng.
 * Đóng vai trò là cổng kiểm soát truy cập (Access Control) trước khi người dùng tiến vào hệ thống chính.
 */
public class LoginDialog extends JDialog {
    // Các thành phần giao diện nhập liệu
    private JTextField txtUsername;
    private JPasswordField txtPassword;

    // Biến cờ (Flag) lưu trữ trạng thái kiểm định xác thực
    private boolean succeeded;

    // Khai báo hệ thống hằng số màu sắc và phông chữ chuẩn UI
    private final Color COLOR_CARD_BG = Color.WHITE;
    private final Color COLOR_PRIMARY = new Color(0, 123, 255);
    private final Color COLOR_SECONDARY = new Color(108, 117, 125);
    private final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 14);

    /**
     * Constructor khởi tạo hộp thoại xác thực.
     * Cấu hình chế độ Modal nhằm ngăn chặn tương tác với cửa sổ cha cho đến khi tiến trình xác thực hoàn tất.
     * * @param parent Cửa sổ cha (Frame) quản lý vòng đời của hộp thoại này. Truyền null nếu chạy độc lập.
     */
    public LoginDialog(Frame parent) {
        super(parent, "Đăng nhập hệ thống", true);
        initComponents();
    }

    /**
     * Khởi tạo và lắp ráp cấu trúc layout tổng thể của hộp thoại.
     * Phân bổ không gian bao gồm: Header chứa tiêu đề, Center chứa Form nhập liệu và South chứa hệ thống nút điều hướng.
     */
    private void initComponents() {
        // Cấu hình panel chính đóng vai trò như một thẻ (Card) với nền trắng
        JPanel mainPanel = new JPanel(new BorderLayout(15, 20));
        mainPanel.setBackground(COLOR_CARD_BG);
        mainPanel.setBorder(new EmptyBorder(25, 35, 25, 35));

        // Khởi tạo vùng Tiêu đề (Header)
        JLabel lblHeader = new JLabel("ĐĂNG NHẬP", SwingConstants.CENTER);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblHeader.setForeground(new Color(51, 51, 51));
        mainPanel.add(lblHeader, BorderLayout.NORTH);

        // Khởi tạo vùng nhập liệu trung tâm sử dụng GridLayout
        JPanel formPanel = new JPanel(new GridLayout(2, 1, 0, 15));
        formPanel.setBackground(COLOR_CARD_BG);

        txtUsername = createStyledTextField();
        txtPassword = createStyledPasswordField();

        formPanel.add(createInputGroup("Tên đăng nhập", txtUsername));
        formPanel.add(createInputGroup("Mật khẩu", txtPassword));

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Khởi tạo vùng chứa các nút tác vụ (Buttons) sử dụng GridLayout để đồng bộ kích thước
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        buttonPanel.setBackground(COLOR_CARD_BG);
        buttonPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        JButton btnLogin = createStyledButton("Đăng nhập", COLOR_PRIMARY, Color.WHITE);
        JButton btnCancel = createStyledButton("Thoát", COLOR_SECONDARY, Color.WHITE);

        // Đăng ký luồng sự kiện kiểm định thông tin đăng nhập
        btnLogin.addActionListener((ActionEvent e) -> {
            // Xác thực định danh (Authentication) - Dữ liệu đang được hardcode tạm thời
            if (getUsername().equals("admin") && getPassword().equals("123")) {
                succeeded = true;
                dispose(); // Giải phóng tài nguyên bộ nhớ và đóng hộp thoại
            } else {
                JOptionPane.showMessageDialog(this,
                        "Sai tên đăng nhập hoặc mật khẩu. Vui lòng kiểm tra lại.",
                        "Lỗi Xác Thực",
                        JOptionPane.ERROR_MESSAGE);
                txtUsername.setText("");
                txtPassword.setText("");
                txtUsername.requestFocus(); // Đưa con trỏ chuột về lại ô tên đăng nhập
            }
        });

        // Đăng ký luồng sự kiện kết thúc tiến trình ứng dụng
        btnCancel.addActionListener(e -> System.exit(0));

        buttonPanel.add(btnLogin);
        buttonPanel.add(btnCancel);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Tích hợp panel chính vào Hộp thoại và thiết lập tham số hiển thị
        getContentPane().add(mainPanel);
        pack(); // Tính toán và tự động thu gọn kích thước cửa sổ vừa khớp với các Component
        setResizable(false); // Khóa tính năng thay đổi kích thước cửa sổ
        setLocationRelativeTo(getParent()); // Điều hướng hiển thị hộp thoại ra chính giữa màn hình
    }

    // ==========================================
    // KHỐI HÀM CẤU TRÚC GIAO DIỆN CHUẨN (UI HELPERS)
    // ==========================================

    /**
     * Tổ hợp một nhãn tiêu đề (JLabel) và một thành phần nhập liệu (JComponent)
     * thành một khối quản lý trực quan thống nhất (Input Group).
     * * @param labelText Tiêu đề định danh cho trường dữ liệu
     * @param component Thành phần giao diện cần ghép nối (TextField, PasswordField...)
     * @return JPanel chứa khối giao diện đã được định dạng
     */
    private JPanel createInputGroup(String labelText, JComponent component) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setBackground(COLOR_CARD_BG);

        JLabel label = new JLabel(labelText);
        label.setFont(FONT_BOLD);
        label.setForeground(new Color(80, 80, 80));

        panel.add(label, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Khởi tạo trường nhập liệu dạng văn bản (JTextField) với các thuộc tính viền,
     * khoảng không đệm (padding) và phông chữ theo chuẩn thiết kế Flat UI của hệ thống.
     * * @return JTextField đã được tinh chỉnh giao diện
     */
    private JTextField createStyledTextField() {
        JTextField txt = new JTextField(20);
        txt.setFont(FONT_REGULAR);
        txt.setPreferredSize(new Dimension(250, 38));
        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(204, 204, 204)),
                new EmptyBorder(5, 10, 5, 10)
        ));
        return txt;
    }

    /**
     * Khởi tạo trường nhập liệu bảo mật (JPasswordField) chuyên dụng cho việc mã hóa ký tự hiển thị.
     * Kế thừa phong cách định dạng tương đồng với JTextField chuẩn.
     * * @return JPasswordField đã được tinh chỉnh giao diện
     */
    private JPasswordField createStyledPasswordField() {
        JPasswordField pwd = new JPasswordField(20);
        pwd.setFont(FONT_REGULAR);
        pwd.setPreferredSize(new Dimension(250, 38));
        pwd.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(204, 204, 204)),
                new EmptyBorder(5, 10, 5, 10)
        ));
        return pwd;
    }

    /**
     * Cấu hình và khởi tạo một đối tượng JButton với phong cách thiết kế phẳng.
     * Bao gồm bộ lắng nghe sự kiện MouseAdapter để xử lý hiệu ứng thay đổi màu sắc khi tương tác (Hover).
     * * @param text Nội dung văn bản định danh cho nút
     * @param bgColor Màu nền tĩnh của nút
     * @param fgColor Màu sắc văn bản hiển thị
     * @return JButton đã được cấu hình toàn diện
     */
    private JButton createStyledButton(String text, Color bgColor, Color fgColor) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(bgColor);
        btn.setForeground(fgColor);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(120, 40));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (btn.isEnabled()) btn.setBackground(bgColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (btn.isEnabled()) btn.setBackground(bgColor);
            }
        });
        return btn;
    }

    // ==========================================
    // KHỐI HÀM CUNG CẤP DỮ LIỆU VÀ TRẠNG THÁI (GETTERS)
    // ==========================================

    /**
     * Trích xuất thông tin tài khoản người dùng đã nhập, đồng thời thực thi
     * thao tác loại bỏ khoảng trắng thừa (trim) để đảm bảo tính toàn vẹn dữ liệu.
     * * @return Chuỗi văn bản chứa Tên đăng nhập
     */
    public String getUsername() {
        return txtUsername.getText().trim();
    }

    /**
     * Trích xuất chuỗi mật khẩu được cung cấp bởi người dùng.
     * Thu thập mảng ký tự an toàn (char[]) từ JPasswordField và chuyển đổi về định dạng String.
     * * @return Chuỗi văn bản chứa Mật khẩu
     */
    public String getPassword() {
        return new String(txtPassword.getPassword());
    }

    /**
     * Truy xuất trạng thái kết quả của phiên làm việc (Session) sau khi hộp thoại đóng lại.
     * * @return true nếu quá trình xác thực thành công, ngược lại trả về false.
     */
    public boolean isSucceeded() {
        return succeeded;
    }
}
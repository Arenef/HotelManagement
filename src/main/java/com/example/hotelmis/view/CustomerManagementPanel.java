package com.example.hotelmis.view;

import com.example.hotelmis.controller.CustomerController;
import com.example.hotelmis.model.entity.Customer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Lớp giao diện CustomerManagementPanel.
 * Chức năng: Hiển thị và quản lý thông tin hồ sơ Khách hàng (Master Data).
 * Hỗ trợ các thao tác CRUD (Thêm, Cập nhật, Xóa), tìm kiếm nhanh và phân trang dữ liệu.
 */
public class CustomerManagementPanel extends JPanel {
    private final CustomerController customerController;

    // Các thành phần giao diện (UI components)
    private JTextField txtId, txtFullName, txtIdentityNumber, txtPhone, txtEmail, txtSearch;
    private JTable tblCustomers;
    private DefaultTableModel tableModel;
    private JPanel paginationPanel;

    // Trạng thái lưu trữ ID của bản ghi đang được chọn trên bảng
    private Long selectedCustomerId;

    // Các biến phục vụ thuật toán phân trang và lọc dữ liệu
    private List<Customer> allCustomersList = new ArrayList<>();
    private String currentSearchKeyword = "";
    private int currentPage = 1;
    private int rowsPerPage = 12; // Số lượng bản ghi tối đa hiển thị trên 1 trang
    private int totalPages = 1;

    // Khai báo cấu hình màu sắc và font chữ chuẩn UI hiện đại
    private final Color COLOR_BACKGROUND = new Color(244, 246, 248);
    private final Color COLOR_CARD_BG = Color.WHITE;
    private final Color COLOR_PRIMARY = new Color(0, 123, 255);
    private final Color COLOR_SUCCESS = new Color(40, 167, 69);
    private final Color COLOR_DANGER = new Color(220, 53, 69);
    private final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    /**
     * Constructor khởi tạo giao diện.
     * @param customerController Controller điều phối logic tương tác CSDL của Khách hàng
     */
    public CustomerManagementPanel(CustomerController customerController) {
        this.customerController = customerController;
        initComponents();
        loadTableData();
    }

    /**
     * Khởi tạo cấu trúc layout tổng thể của màn hình.
     */
    private void initComponents() {
        setBackground(COLOR_BACKGROUND);
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel lblHeader = new JLabel("Quản lý khách hàng");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblHeader.setForeground(new Color(51, 51, 51));
        add(lblHeader, BorderLayout.NORTH);

        JPanel mainContent = new JPanel(new BorderLayout(10, 10));
        mainContent.setOpaque(false);
        add(mainContent, BorderLayout.CENTER);

        mainContent.add(buildFormCard(), BorderLayout.NORTH);
        mainContent.add(buildTableCard(), BorderLayout.CENTER);
    }

    /**
     * Dựng Card chứa Form nhập liệu và các nút chức năng.
     * Phân bổ các trường dữ liệu theo cấu trúc Grid 2 hàng, 4 cột.
     */
    private JPanel buildFormCard() {
        JPanel cardPanel = new JPanel(new BorderLayout(5, 5));
        cardPanel.setBackground(COLOR_CARD_BG);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                new EmptyBorder(10, 15, 10, 15)
        ));

        // Khởi tạo vùng nhập liệu
        JPanel inputPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        inputPanel.setBackground(COLOR_CARD_BG);

        txtId = createStyledTextField();
        txtId.setEditable(false);
        txtId.setBackground(new Color(240, 240, 240)); // Vô hiệu hóa ô ID do tự động tăng

        txtFullName = createStyledTextField();
        txtIdentityNumber = createStyledTextField();
        txtPhone = createStyledTextField();
        txtEmail = createStyledTextField();

        // Phân bổ trường dữ liệu cho Hàng 1
        inputPanel.add(createInputGroup("ID (Tự động)", txtId));
        inputPanel.add(createInputGroup("Họ và Tên", txtFullName));
        inputPanel.add(createInputGroup("Số CMND/CCCD", txtIdentityNumber));
        inputPanel.add(createInputGroup("Điện thoại", txtPhone));

        // Phân bổ trường dữ liệu cho Hàng 2
        inputPanel.add(createInputGroup("Email", txtEmail));

        // Thêm các panel trống để lấp đầy cấu trúc Grid của hàng 2
        for (int i = 0; i < 3; i++) {
            JPanel emptyPanel = new JPanel();
            emptyPanel.setOpaque(false);
            inputPanel.add(emptyPanel);
        }

        cardPanel.add(inputPanel, BorderLayout.CENTER);

        // Khởi tạo vùng nút bấm chức năng (đặt bên phải)
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(COLOR_CARD_BG);

        JButton btnAdd = createStyledButton("Thêm", COLOR_SUCCESS, Color.WHITE);
        JButton btnUpdate = createStyledButton("Cập nhật", COLOR_PRIMARY, Color.WHITE);
        JButton btnDelete = createStyledButton("Xóa", COLOR_DANGER, Color.WHITE);
        JButton btnRefresh = createStyledButton("Làm mới", new Color(108, 117, 125), Color.WHITE);

        btnAdd.addActionListener(e -> createCustomer());
        btnUpdate.addActionListener(e -> updateCustomer());
        btnDelete.addActionListener(e -> deleteCustomer());
        btnRefresh.addActionListener(e -> {
            clearForm();
            currentSearchKeyword = "";
            txtSearch.setText("");
            currentPage = 1;
            loadTableData();
        });

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);

        cardPanel.add(buttonPanel, BorderLayout.SOUTH);
        return cardPanel;
    }

    /**
     * Dựng Card chứa Thanh công cụ tìm kiếm, Bảng hiển thị dữ liệu và Thanh phân trang.
     */
    private JPanel buildTableCard() {
        JPanel cardPanel = new JPanel(new BorderLayout(5, 5));
        cardPanel.setBackground(COLOR_CARD_BG);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                new EmptyBorder(10, 10, 10, 10)
        ));

        // Khởi tạo Thanh tìm kiếm nhanh
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setBackground(COLOR_CARD_BG);

        JLabel lblSearch = new JLabel("Lọc theo Tên/CMND/SĐT:");
        lblSearch.setFont(FONT_BOLD);
        txtSearch = createStyledTextField();
        txtSearch.setPreferredSize(new Dimension(250, 30));

        JButton btnSearch = createStyledButton("Tìm kiếm", COLOR_PRIMARY, Color.WHITE);

        toolbar.add(lblSearch);
        toolbar.add(txtSearch);
        toolbar.add(btnSearch);

        cardPanel.add(toolbar, BorderLayout.NORTH);

        // Khởi tạo Bảng dữ liệu (JTable)
        String[] columns = {"ID", "Họ tên", "CMND/CCCD", "Điện thoại", "Email"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        tblCustomers = new JTable(tableModel);
        tblCustomers.setFont(FONT_REGULAR);
        tblCustomers.setRowHeight(30);

        // Cố định chiều cao vùng cuộn để bảng luôn giữ form ổn định
        tblCustomers.setPreferredScrollableViewportSize(new Dimension(800, 30 * rowsPerPage));
        tblCustomers.setShowVerticalLines(false);
        tblCustomers.setGridColor(new Color(235, 235, 235));
        tblCustomers.setSelectionBackground(new Color(226, 240, 255));
        tblCustomers.setSelectionForeground(Color.BLACK);

        JTableHeader header = tblCustomers.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(new Color(248, 249, 250));
        header.setForeground(new Color(51, 51, 51));
        header.setPreferredSize(new Dimension(100, 35));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < tblCustomers.getColumnCount(); i++) {
            tblCustomers.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Lắng nghe sự kiện chọn bản ghi để đẩy dữ liệu ngược lên Form
        tblCustomers.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblCustomers.getSelectedRow() != -1) {
                fillFormFromSelectedRow();
            }
        });

        // Xử lý sự kiện tìm kiếm
        btnSearch.addActionListener(e -> {
            currentSearchKeyword = txtSearch.getText().trim().toLowerCase();
            currentPage = 1;
            loadTableData();
        });

        JScrollPane scrollPane = new JScrollPane(tblCustomers);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(COLOR_CARD_BG);

        cardPanel.add(scrollPane, BorderLayout.CENTER);

        // Vùng chứa các nút phân trang
        paginationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        paginationPanel.setBackground(COLOR_CARD_BG);
        cardPanel.add(paginationPanel, BorderLayout.SOUTH);

        return cardPanel;
    }

    // ==========================================
    // KHỐI HÀM KHỞI TẠO VÀ CẤU HÌNH GIAO DIỆN (UI HELPERS)
    // ==========================================

    /**
     * Ghép nối một Label tiêu đề và một trường Component thành nhóm nhập liệu thống nhất.
     */
    private JPanel createInputGroup(String labelText, JComponent component) {
        JPanel panel = new JPanel(new BorderLayout(0, 2));
        panel.setBackground(COLOR_CARD_BG);
        JLabel label = new JLabel(labelText);
        label.setFont(FONT_BOLD);
        panel.add(label, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Khởi tạo trường nhập liệu (JTextField) với giao diện viền phẳng.
     */
    private JTextField createStyledTextField() {
        JTextField txt = new JTextField();
        txt.setFont(FONT_REGULAR);
        txt.setPreferredSize(new Dimension(150, 30));
        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(204, 204, 204)),
                new EmptyBorder(2, 8, 2, 8)
        ));
        return txt;
    }

    /**
     * Khởi tạo các nút chức năng chính với hiệu ứng Hover và loại bỏ giao diện mặc định.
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
        btn.setBorder(BorderFactory.createEmptyBorder(6, 15, 6, 15));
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

    /**
     * Khởi tạo các nút phân trang nhỏ gọn, hỗ trợ highlight trạng thái đang chọn (Active).
     */
    private JButton createPageButton(String text, boolean isCurrentPage) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setPreferredSize(new Dimension(32, 32));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        if (isCurrentPage) {
            btn.setBackground(COLOR_PRIMARY);
            btn.setForeground(Color.WHITE);
            btn.setBorder(BorderFactory.createLineBorder(COLOR_PRIMARY, 1));
        } else {
            btn.setBackground(Color.WHITE);
            btn.setForeground(COLOR_PRIMARY);
            btn.setBorder(BorderFactory.createLineBorder(new Color(222, 226, 230), 1));
        }

        return btn;
    }

    // ==========================================
    // KHỐI HÀM XỬ LÝ LOGIC NGHIỆP VỤ VÀ LIÊN KẾT DỮ LIỆU
    // ==========================================

    /**
     * Trích xuất dữ liệu từ bản ghi đang chọn trên bảng và ánh xạ lên Form nhập liệu.
     */
    private void fillFormFromSelectedRow() {
        int row = tblCustomers.getSelectedRow();
        if (row == -1) return;

        selectedCustomerId = Long.valueOf(tableModel.getValueAt(row, 0).toString());
        txtId.setText(String.valueOf(selectedCustomerId));
        txtFullName.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        txtIdentityNumber.setText(String.valueOf(tableModel.getValueAt(row, 2)));

        // Xử lý an toàn cho các trường có thể Null (Điện thoại, Email)
        txtPhone.setText(tableModel.getValueAt(row, 3) != null ? tableModel.getValueAt(row, 3).toString() : "");
        txtEmail.setText(tableModel.getValueAt(row, 4) != null ? tableModel.getValueAt(row, 4).toString() : "");
    }

    /**
     * Thực thi truy xuất dữ liệu, lọc theo điều kiện tìm kiếm, tính toán phân trang và vẽ bảng.
     */
    private void loadTableData() {
        allCustomersList = customerController.getAllCustomers();

        // Áp dụng bộ lọc tìm kiếm đa trường (Tên, CMND, SĐT)
        List<Customer> filteredList = allCustomersList;
        if (!currentSearchKeyword.isEmpty()) {
            filteredList = allCustomersList.stream()
                    .filter(c -> c.getFullName().toLowerCase().contains(currentSearchKeyword) ||
                            c.getIdentityNumber().toLowerCase().contains(currentSearchKeyword) ||
                            (c.getPhone() != null && c.getPhone().toLowerCase().contains(currentSearchKeyword)))
                    .collect(Collectors.toList());
        }

        // Tính toán thông số phân trang
        int totalRows = filteredList.size();
        totalPages = (int) Math.ceil((double) totalRows / rowsPerPage);

        if (totalPages == 0) totalPages = 1;
        if (currentPage > totalPages) currentPage = totalPages;

        // Trích xuất mảng dữ liệu con cho trang hiện hành
        int startIndex = (currentPage - 1) * rowsPerPage;
        int endIndex = Math.min(startIndex + rowsPerPage, totalRows);
        List<Customer> pageList = filteredList.subList(startIndex, endIndex);

        // Nạp dữ liệu vào Model
        tableModel.setRowCount(0);
        for (Customer c : pageList) {
            tableModel.addRow(new Object[]{
                    c.getId(),
                    c.getFullName(),
                    c.getIdentityNumber(),
                    c.getPhone(),
                    c.getEmail()
            });
        }

        // Vẽ lại thanh điều hướng phân trang
        renderPaginationUI();
    }

    /**
     * Xây dựng và hiển thị dãy nút điều hướng phân trang động.
     */
    private void renderPaginationUI() {
        paginationPanel.removeAll();

        // Khởi tạo nút Lùi
        JButton btnPrev = createPageButton("<", false);
        btnPrev.setEnabled(currentPage > 1);
        btnPrev.addActionListener(e -> {
            currentPage--;
            loadTableData();
        });
        paginationPanel.add(btnPrev);

        // Khởi tạo danh sách các nút Số trang
        for (int i = 1; i <= totalPages; i++) {
            final int pageNumber = i;
            JButton btnPage = createPageButton(String.valueOf(i), i == currentPage);

            btnPage.addActionListener(e -> {
                currentPage = pageNumber;
                loadTableData();
            });
            paginationPanel.add(btnPage);
        }

        // Khởi tạo nút Tiến
        JButton btnNext = createPageButton(">", false);
        btnNext.setEnabled(currentPage < totalPages);
        btnNext.addActionListener(e -> {
            currentPage++;
            loadTableData();
        });
        paginationPanel.add(btnNext);

        // Cập nhật lại giao diện Component
        paginationPanel.revalidate();
        paginationPanel.repaint();
    }

    /**
     * Gửi yêu cầu lưu bản ghi mới thông qua Controller.
     */
    private void createCustomer() {
        try {
            Customer customer = customerController.createCustomer(
                    txtFullName.getText(),
                    txtIdentityNumber.getText(),
                    txtPhone.getText(),
                    txtEmail.getText()
            );
            JOptionPane.showMessageDialog(this, "Thêm khách hàng thành công: " + customer.getFullName());
            clearForm();
            loadTableData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi thêm khách hàng", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Gửi yêu cầu cập nhật bản ghi đang chọn thông qua Controller.
     */
    private void updateCustomer() {
        try {
            if (selectedCustomerId == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn khách hàng cần cập nhật.");
                return;
            }
            Customer customer = customerController.updateCustomer(
                    selectedCustomerId,
                    txtFullName.getText(),
                    txtIdentityNumber.getText(),
                    txtPhone.getText(),
                    txtEmail.getText()
            );
            JOptionPane.showMessageDialog(this, "Cập nhật thành công: " + customer.getFullName());
            clearForm();
            loadTableData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi cập nhật", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Xác nhận và gửi yêu cầu xóa bản ghi dựa trên ID hiện tại.
     */
    private void deleteCustomer() {
        try {
            if (selectedCustomerId == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn khách hàng cần xóa.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa khách hàng này?", "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                customerController.deleteCustomer(selectedCustomerId);
                JOptionPane.showMessageDialog(this, "Xóa khách hàng thành công.");
                clearForm();
                loadTableData();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi xóa", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Reset nội dung Form và trạng thái UI để chuẩn bị cho tác vụ mới.
     */
    private void clearForm() {
        selectedCustomerId = null;
        txtId.setText("");
        txtFullName.setText("");
        txtIdentityNumber.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        tblCustomers.clearSelection();
    }
}
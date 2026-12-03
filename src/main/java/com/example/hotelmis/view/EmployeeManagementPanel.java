package com.example.hotelmis.view;

import com.example.hotelmis.controller.EmployeeController;
import com.example.hotelmis.model.entity.Employee;
import com.example.hotelmis.model.entity.Role;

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
 * Lớp giao diện EmployeeManagementPanel.
 * Chức năng: Quản lý hồ sơ nhân viên và phân quyền chức vụ.
 * Hỗ trợ các thao tác CRUD, tìm kiếm đa trường và phân trang dữ liệu hiển thị.
 */
public class EmployeeManagementPanel extends JPanel {
    private final EmployeeController employeeController;

    // Các thành phần giao diện nhập liệu (Form Components)
    private JTextField txtId, txtEmployeeCode, txtFullName, txtDob, txtPhone, txtSearch;
    private JComboBox<Role> cboRole;
    private JCheckBox chkActive;

    // Các thành phần giao diện bảng và phân trang (Table Components)
    private JTable tblEmployees;
    private DefaultTableModel tableModel;
    private JPanel paginationPanel;

    // Biến trạng thái lưu trữ khóa chính của bản ghi đang được thao tác
    private Long selectedEmployeeId;

    // Các thông số điều khiển thuật toán phân trang
    private List<Employee> allEmployeesList = new ArrayList<>();
    private String currentSearchKeyword = "";
    private int currentPage = 1;
    private int rowsPerPage = 12; // Cấu hình số lượng bản ghi tối đa trên một trang
    private int totalPages = 1;

    // Khai báo hệ thống hằng số màu sắc và phông chữ chuẩn UI
    private final Color COLOR_BACKGROUND = new Color(244, 246, 248);
    private final Color COLOR_CARD_BG = Color.WHITE;
    private final Color COLOR_PRIMARY = new Color(0, 123, 255);
    private final Color COLOR_SUCCESS = new Color(40, 167, 69);
    private final Color COLOR_DANGER = new Color(220, 53, 69);
    private final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    /**
     * Constructor khởi tạo toàn bộ giao diện và nạp dữ liệu ban đầu.
     * @param employeeController Controller điều phối nghiệp vụ Nhân viên
     */
    public EmployeeManagementPanel(EmployeeController employeeController) {
        this.employeeController = employeeController;
        initComponents();
        loadRolesToComboBox();
        loadTableData();
    }

    /**
     * Khởi tạo cấu trúc layout tổng thể theo mô hình thẻ (Card Layout).
     */
    private void initComponents() {
        setBackground(COLOR_BACKGROUND);
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel lblHeader = new JLabel("Quản lý nhân viên");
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
     * Dựng khu vực Form nhập liệu và các nút chức năng thao tác dữ liệu.
     * Áp dụng bố cục lưới (GridLayout) 2 hàng, 4 cột để tối ưu không gian hiển thị.
     */
    private JPanel buildFormCard() {
        JPanel cardPanel = new JPanel(new BorderLayout(5, 5));
        cardPanel.setBackground(COLOR_CARD_BG);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                new EmptyBorder(10, 15, 10, 15)
        ));

        JPanel inputPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        inputPanel.setBackground(COLOR_CARD_BG);

        // Khởi tạo và cấu hình các trường nhập liệu
        txtId = createStyledTextField();
        txtId.setEditable(false);
        txtId.setBackground(new Color(240, 240, 240));

        txtEmployeeCode = createStyledTextField();
        txtFullName = createStyledTextField();

        txtDob = createStyledTextField();
        txtDob.setToolTipText("Định dạng: yyyy-MM-dd");

        txtPhone = createStyledTextField();
        cboRole = new JComboBox<>();
        styleComboBox(cboRole);

        chkActive = new JCheckBox("Đang hoạt động");
        chkActive.setFont(FONT_REGULAR);
        chkActive.setBackground(COLOR_CARD_BG);
        chkActive.setFocusPainted(false);
        chkActive.setSelected(true);

        // Phân bổ các Component vào Hàng 1
        inputPanel.add(createInputGroup("ID (Tự động)", txtId));
        inputPanel.add(createInputGroup("Mã Nhân viên", txtEmployeeCode));
        inputPanel.add(createInputGroup("Họ và Tên", txtFullName));
        inputPanel.add(createInputGroup("Ngày sinh", txtDob));

        // Phân bổ các Component vào Hàng 2
        inputPanel.add(createInputGroup("Điện thoại", txtPhone));
        inputPanel.add(createInputGroup("Chức vụ", cboRole));
        inputPanel.add(createInputGroup("Trạng thái", chkActive));

        // Cân bằng layout bằng một Panel trống
        JPanel emptyPanel = new JPanel();
        emptyPanel.setOpaque(false);
        inputPanel.add(emptyPanel);

        cardPanel.add(inputPanel, BorderLayout.CENTER);

        // Khởi tạo vùng chứa các nút tác vụ nghiệp vụ
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(COLOR_CARD_BG);

        JButton btnAdd = createStyledButton("Thêm", COLOR_SUCCESS, Color.WHITE);
        JButton btnUpdate = createStyledButton("Cập nhật", COLOR_PRIMARY, Color.WHITE);
        JButton btnDelete = createStyledButton("Xóa", COLOR_DANGER, Color.WHITE);
        JButton btnRefresh = createStyledButton("Làm mới", new Color(108, 117, 125), Color.WHITE);

        // Cấu hình luồng sự kiện cho các tác vụ
        btnAdd.addActionListener(e -> createEmployee());
        btnUpdate.addActionListener(e -> updateEmployee());
        btnDelete.addActionListener(e -> deleteEmployee());
        btnRefresh.addActionListener(e -> {
            clearForm();
            currentSearchKeyword = "";
            txtSearch.setText("");
            currentPage = 1;
            loadRolesToComboBox();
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
     * Dựng khu vực bảng dữ liệu tổng hợp, thanh tìm kiếm nhanh và bộ điều hướng phân trang.
     */
    private JPanel buildTableCard() {
        JPanel cardPanel = new JPanel(new BorderLayout(5, 5));
        cardPanel.setBackground(COLOR_CARD_BG);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                new EmptyBorder(10, 10, 10, 10)
        ));

        // Thanh công cụ tìm kiếm
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setBackground(COLOR_CARD_BG);

        JLabel lblSearch = new JLabel("Tìm theo Mã NV / Tên / SĐT:");
        lblSearch.setFont(FONT_BOLD);
        txtSearch = createStyledTextField();
        txtSearch.setPreferredSize(new Dimension(250, 30));

        JButton btnSearch = createStyledButton("Tìm kiếm", COLOR_PRIMARY, Color.WHITE);

        toolbar.add(lblSearch);
        toolbar.add(txtSearch);
        toolbar.add(btnSearch);

        cardPanel.add(toolbar, BorderLayout.NORTH);

        // Cấu hình Data Model và JTable
        String[] columns = {"ID", "Mã NV", "Họ tên", "Ngày sinh", "SĐT", "Chức vụ", "Active"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        tblEmployees = new JTable(tableModel);
        tblEmployees.setFont(FONT_REGULAR);
        tblEmployees.setRowHeight(30);

        tblEmployees.setPreferredScrollableViewportSize(new Dimension(800, 30 * rowsPerPage));
        tblEmployees.setShowVerticalLines(false);
        tblEmployees.setGridColor(new Color(235, 235, 235));
        tblEmployees.setSelectionBackground(new Color(226, 240, 255));
        tblEmployees.setSelectionForeground(Color.BLACK);

        JTableHeader header = tblEmployees.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(new Color(248, 249, 250));
        header.setForeground(new Color(51, 51, 51));
        header.setPreferredSize(new Dimension(100, 35));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < tblEmployees.getColumnCount(); i++) {
            tblEmployees.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Đồng bộ hóa dữ liệu từ bảng lên Form khi người dùng tương tác
        tblEmployees.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblEmployees.getSelectedRow() != -1) {
                fillFormFromSelectedRow();
            }
        });

        // Xử lý luồng sự kiện tìm kiếm
        btnSearch.addActionListener(e -> {
            currentSearchKeyword = txtSearch.getText().trim().toLowerCase();
            currentPage = 1;
            loadTableData();
        });

        JScrollPane scrollPane = new JScrollPane(tblEmployees);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(COLOR_CARD_BG);

        cardPanel.add(scrollPane, BorderLayout.CENTER);

        // Bộ chứa linh kiện điều hướng phân trang
        paginationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        paginationPanel.setBackground(COLOR_CARD_BG);
        cardPanel.add(paginationPanel, BorderLayout.SOUTH);

        return cardPanel;
    }

    // ==========================================
    // KHỐI HÀM CẤU TRÚC GIAO DIỆN CHUẨN (UI HELPERS)
    // ==========================================

    private JPanel createInputGroup(String labelText, JComponent component) {
        JPanel panel = new JPanel(new BorderLayout(0, 2));
        panel.setBackground(COLOR_CARD_BG);
        JLabel label = new JLabel(labelText);
        label.setFont(FONT_BOLD);
        panel.add(label, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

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

    private void styleComboBox(JComboBox<?> cbo) {
        cbo.setFont(FONT_REGULAR);
        cbo.setPreferredSize(new Dimension(150, 30));
        cbo.setBackground(Color.WHITE);
    }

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
    // KHỐI HÀM XỬ LÝ LOGIC NGHIỆP VỤ VÀ DATA BINDING
    // ==========================================

    /**
     * Đồng bộ hóa dữ liệu từ dòng được chọn trong JTable lên các trường nhập liệu của Form.
     */
    private void fillFormFromSelectedRow() {
        int row = tblEmployees.getSelectedRow();
        if (row == -1) return;

        selectedEmployeeId = Long.valueOf(tableModel.getValueAt(row, 0).toString());
        txtId.setText(String.valueOf(selectedEmployeeId));
        txtEmployeeCode.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        txtFullName.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        txtDob.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        txtPhone.setText(tableModel.getValueAt(row, 4) != null ? tableModel.getValueAt(row, 4).toString() : "");

        String roleName = String.valueOf(tableModel.getValueAt(row, 5));
        for (int i = 0; i < cboRole.getItemCount(); i++) {
            if (cboRole.getItemAt(i).getRoleName().equals(roleName)) {
                cboRole.setSelectedIndex(i);
                break;
            }
        }

        chkActive.setSelected(Boolean.parseBoolean(String.valueOf(tableModel.getValueAt(row, 6))));
    }

    /**
     * Truy xuất và nạp danh sách cấu hình phân quyền (Role) vào ComboBox.
     */
    private void loadRolesToComboBox() {
        cboRole.removeAllItems();
        List<Role> roles = employeeController.getAllRoles();
        for (Role r : roles) {
            cboRole.addItem(r);
        }
    }

    /**
     * Tiến trình xử lý hiển thị bảng: Lấy dữ liệu -> Lọc -> Phân trang -> Đẩy lên Model.
     */
    private void loadTableData() {
        allEmployeesList = employeeController.getAllEmployees();

        List<Employee> filteredList = allEmployeesList;
        if (!currentSearchKeyword.isEmpty()) {
            filteredList = allEmployeesList.stream()
                    .filter(e -> e.getFullName().toLowerCase().contains(currentSearchKeyword) ||
                            e.getEmployeeCode().toLowerCase().contains(currentSearchKeyword) ||
                            (e.getPhone() != null && e.getPhone().toLowerCase().contains(currentSearchKeyword)))
                    .collect(Collectors.toList());
        }

        int totalRows = filteredList.size();
        totalPages = (int) Math.ceil((double) totalRows / rowsPerPage);

        if (totalPages == 0) totalPages = 1;
        if (currentPage > totalPages) currentPage = totalPages;

        int startIndex = (currentPage - 1) * rowsPerPage;
        int endIndex = Math.min(startIndex + rowsPerPage, totalRows);
        List<Employee> pageList = filteredList.subList(startIndex, endIndex);

        tableModel.setRowCount(0);
        for (Employee e : pageList) {
            tableModel.addRow(new Object[]{
                    e.getId(),
                    e.getEmployeeCode(),
                    e.getFullName(),
                    e.getDateOfBirth(),
                    e.getPhone(),
                    e.getRole() != null ? e.getRole().getRoleName() : "",
                    e.getActive()
            });
        }

        renderPaginationUI();
    }

    /**
     * Tính toán và khởi tạo giao diện thanh điều hướng phân trang.
     */
    private void renderPaginationUI() {
        paginationPanel.removeAll();

        JButton btnPrev = createPageButton("<", false);
        btnPrev.setEnabled(currentPage > 1);
        btnPrev.addActionListener(e -> {
            currentPage--;
            loadTableData();
        });
        paginationPanel.add(btnPrev);

        for (int i = 1; i <= totalPages; i++) {
            final int pageNumber = i;
            JButton btnPage = createPageButton(String.valueOf(i), i == currentPage);

            btnPage.addActionListener(e -> {
                currentPage = pageNumber;
                loadTableData();
            });
            paginationPanel.add(btnPage);
        }

        JButton btnNext = createPageButton(">", false);
        btnNext.setEnabled(currentPage < totalPages);
        btnNext.addActionListener(e -> {
            currentPage++;
            loadTableData();
        });
        paginationPanel.add(btnNext);

        paginationPanel.revalidate();
        paginationPanel.repaint();
    }

    /**
     * Yêu cầu Controller thực thi tạo mới bản ghi Nhân viên dựa trên thông tin Form.
     */
    private void createEmployee() {
        try {
            Role selectedRole = (Role) cboRole.getSelectedItem();
            if (selectedRole == null) throw new IllegalArgumentException("Vui lòng chọn Chức vụ.");

            Employee emp = employeeController.createEmployee(
                    txtEmployeeCode.getText(),
                    txtFullName.getText(),
                    txtDob.getText(),
                    txtPhone.getText(),
                    selectedRole.getId(),
                    chkActive.isSelected()
            );
            JOptionPane.showMessageDialog(this, "Thêm nhân viên thành công: " + emp.getFullName());
            clearForm();
            loadTableData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi thao tác", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Yêu cầu Controller thực thi cập nhật bản ghi Nhân viên đang được chọn.
     */
    private void updateEmployee() {
        try {
            if (selectedEmployeeId == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn nhân viên cần cập nhật.");
                return;
            }
            Role selectedRole = (Role) cboRole.getSelectedItem();
            if (selectedRole == null) throw new IllegalArgumentException("Vui lòng chọn Chức vụ.");

            Employee emp = employeeController.updateEmployee(
                    selectedEmployeeId,
                    txtEmployeeCode.getText(),
                    txtFullName.getText(),
                    txtDob.getText(),
                    txtPhone.getText(),
                    selectedRole.getId(),
                    chkActive.isSelected()
            );
            JOptionPane.showMessageDialog(this, "Cập nhật thành công: " + emp.getFullName());
            clearForm();
            loadTableData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi cập nhật", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Khởi tạo quá trình xóa bản ghi khỏi hệ thống thông qua Controller.
     */
    private void deleteEmployee() {
        try {
            if (selectedEmployeeId == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn nhân viên cần xóa.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Hành động này không thể hoàn tác. Bạn có chắc chắn xóa?", "Cảnh báo bảo mật", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                employeeController.deleteEmployee(selectedEmployeeId);
                JOptionPane.showMessageDialog(this, "Xóa bản ghi thành công.");
                clearForm();
                loadTableData();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi xóa", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Thiết lập lại trạng thái ban đầu cho toàn bộ trường dữ liệu trên Form nhập liệu.
     */
    private void clearForm() {
        selectedEmployeeId = null;
        txtId.setText("");
        txtEmployeeCode.setText("");
        txtFullName.setText("");
        txtDob.setText("");
        txtPhone.setText("");

        if (cboRole.getItemCount() > 0) cboRole.setSelectedIndex(0);

        chkActive.setSelected(true);
        tblEmployees.clearSelection();
    }
}
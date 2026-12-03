package com.example.hotelmis.view;

import com.example.hotelmis.controller.BookingController;
import com.example.hotelmis.model.entity.Booking;
import com.example.hotelmis.model.entity.Customer;
import com.example.hotelmis.model.entity.Employee;
import com.example.hotelmis.model.enumtype.BookingStatus;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Lớp giao diện BookingManagementPanel.
 * Chức năng: Hiển thị và quản lý danh sách Đơn đặt phòng tổng quát.
 * Hỗ trợ các thao tác CRUD (Thêm, Cập nhật, Xóa), tìm kiếm nhanh và phân trang dữ liệu.
 */
public class BookingManagementPanel extends JPanel {
    private final BookingController bookingController;

    // Các thành phần giao diện (UI components)
    private JTextField txtId, txtBookingCode, txtBookingDate, txtDeposit, txtSearch;
    private JComboBox<Customer> cboCustomer;
    private JComboBox<Employee> cboEmployee;
    private JComboBox<String> cboStatus;

    private JTable tblBookings;
    private DefaultTableModel tableModel;
    private JPanel paginationPanel;

    // Trạng thái lưu trữ ID của bản ghi đang được chọn
    private Long selectedId;

    // Các biến phục vụ thuật toán phân trang và lọc dữ liệu
    private List<Booking> allBookingsList = new ArrayList<>();
    private String currentSearchKeyword = "";
    private int currentPage = 1;
    private int rowsPerPage = 12;             // Số lượng dòng tối đa trên 1 trang
    private int totalPages = 1;

    // Khai báo cấu hình màu sắc và font chữ chuẩn Modern UI
    private final Color COLOR_BACKGROUND = new Color(244, 246, 248);
    private final Color COLOR_CARD_BG = Color.WHITE;
    private final Color COLOR_PRIMARY = new Color(0, 123, 255);
    private final Color COLOR_SUCCESS = new Color(40, 167, 69);
    private final Color COLOR_DANGER = new Color(220, 53, 69);
    private final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    /**
     * Constructor khởi tạo giao diện.
     * @param bookingController Controller chứa các logic tương tác CSDL của Đơn đặt phòng
     */
    public BookingManagementPanel(BookingController bookingController) {
        this.bookingController = bookingController;
        initComponents();
        loadComboBoxData();
        loadTableData();
    }

    /**
     * Khởi tạo cấu trúc layout tổng thể của màn hình.
     */
    private void initComponents() {
        setBackground(COLOR_BACKGROUND);
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel lblHeader = new JLabel("Quản lý đơn đặt phòng");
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
     * Sử dụng GridLayout(2, 4) để hiển thị 7 trường dữ liệu trên 2 hàng ngang gọn gàng.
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
        txtId.setBackground(new Color(240, 240, 240)); // Tô xám để báo hiệu đây là trường không được sửa

        txtBookingCode = createStyledTextField();
        cboCustomer = new JComboBox<>();
        cboEmployee = new JComboBox<>();
        txtBookingDate = createStyledTextField();
        txtBookingDate.setToolTipText("yyyy-MM-dd HH:mm:ss");
        txtDeposit = createStyledTextField();
        txtDeposit.setText("0");

        cboStatus = new JComboBox<>(new String[]{
                BookingStatus.CONFIRMED.name(),
                BookingStatus.CHECKED_IN.name(),
                BookingStatus.COMPLETED.name(),
                BookingStatus.CANCELLED.name()
        });

        styleComboBox(cboCustomer);
        styleComboBox(cboEmployee);
        styleComboBox(cboStatus);

        // Hàng 1
        inputPanel.add(createInputGroup("ID", txtId));
        inputPanel.add(createInputGroup("Mã Đơn", txtBookingCode));
        inputPanel.add(createInputGroup("Khách hàng", cboCustomer));
        inputPanel.add(createInputGroup("Nhân viên tạo", cboEmployee));

        // Hàng 2
        inputPanel.add(createInputGroup("Ngày tạo (yyyy-MM-dd...)", txtBookingDate));
        inputPanel.add(createInputGroup("Tiền cọc (VND)", txtDeposit));
        inputPanel.add(createInputGroup("Trạng thái", cboStatus));
        // Thêm một panel trống để lấp đầy ô lưới cuối cùng của hàng 2
        JPanel emptyPanel = new JPanel();
        emptyPanel.setOpaque(false);
        inputPanel.add(emptyPanel);

        cardPanel.add(inputPanel, BorderLayout.CENTER);

        // Khởi tạo vùng nút bấm chức năng (đặt bên phải)
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(COLOR_CARD_BG);

        JButton btnAdd = createStyledButton("Thêm", COLOR_SUCCESS, Color.WHITE);
        JButton btnUpdate = createStyledButton("Cập nhật", COLOR_PRIMARY, Color.WHITE);
        JButton btnDelete = createStyledButton("Xóa", COLOR_DANGER, Color.WHITE);
        JButton btnRefresh = createStyledButton("Làm mới", new Color(108, 117, 125), Color.WHITE);

        btnAdd.addActionListener(e -> createBooking());
        btnUpdate.addActionListener(e -> updateBooking());
        btnDelete.addActionListener(e -> deleteBooking());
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

        JLabel lblSearch = new JLabel("Lọc theo Mã Đơn / Tên Khách:");
        lblSearch.setFont(FONT_BOLD);
        txtSearch = createStyledTextField();
        txtSearch.setPreferredSize(new Dimension(250, 30));

        JButton btnSearch = createStyledButton("Tìm kiếm", COLOR_PRIMARY, Color.WHITE);

        toolbar.add(lblSearch);
        toolbar.add(txtSearch);
        toolbar.add(btnSearch);

        cardPanel.add(toolbar, BorderLayout.NORTH);

        // Khởi tạo Bảng dữ liệu (JTable)
        String[] columns = {"ID", "Mã Đơn", "Khách hàng", "Nhân viên tạo", "Ngày đặt", "Tiền cọc", "Trạng thái"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        tblBookings = new JTable(tableModel);
        tblBookings.setFont(FONT_REGULAR);
        tblBookings.setRowHeight(30);

        // Cố định chiều cao vùng cuộn
        tblBookings.setPreferredScrollableViewportSize(new Dimension(800, 30 * rowsPerPage));
        tblBookings.setShowVerticalLines(false);
        tblBookings.setGridColor(new Color(235, 235, 235));
        tblBookings.setSelectionBackground(new Color(226, 240, 255));
        tblBookings.setSelectionForeground(Color.BLACK);

        JTableHeader header = tblBookings.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(new Color(248, 249, 250));
        header.setForeground(new Color(51, 51, 51));
        header.setPreferredSize(new Dimension(100, 35));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < tblBookings.getColumnCount(); i++) {
            tblBookings.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        tblBookings.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblBookings.getSelectedRow() != -1) {
                fillFormFromSelectedRow();
            }
        });

        // Xử lý sự kiện tìm kiếm
        btnSearch.addActionListener(e -> {
            currentSearchKeyword = txtSearch.getText().trim().toLowerCase();
            currentPage = 1;
            loadTableData();
        });

        JScrollPane scrollPane = new JScrollPane(tblBookings);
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
    // KHỐI HÀM XỬ LÝ LOGIC NGHIỆP VỤ VÀ LIÊN KẾT DỮ LIỆU
    // ==========================================

    /**
     * Truy xuất dữ liệu từ bảng để đẩy ngược lên các ô nhập liệu của Form.
     */
    private void fillFormFromSelectedRow() {
        int row = tblBookings.getSelectedRow();
        if (row == -1) return;

        selectedId = Long.valueOf(tableModel.getValueAt(row, 0).toString());
        txtId.setText(String.valueOf(selectedId));
        txtBookingCode.setText(String.valueOf(tableModel.getValueAt(row, 1)));

        String customerName = String.valueOf(tableModel.getValueAt(row, 2));
        String employeeName = String.valueOf(tableModel.getValueAt(row, 3));
        txtBookingDate.setText(String.valueOf(tableModel.getValueAt(row, 4)));
        txtDeposit.setText(String.valueOf(tableModel.getValueAt(row, 5)));
        cboStatus.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 6)));

        for (int i = 0; i < cboCustomer.getItemCount(); i++) {
            if (cboCustomer.getItemAt(i).getFullName().equals(customerName)) {
                cboCustomer.setSelectedIndex(i);
                break;
            }
        }

        for (int i = 0; i < cboEmployee.getItemCount(); i++) {
            if (cboEmployee.getItemAt(i).getFullName().equals(employeeName)) {
                cboEmployee.setSelectedIndex(i);
                break;
            }
        }
    }

    /**
     * Nạp dữ liệu các đối tượng liên kết vào ComboBox.
     */
    private void loadComboBoxData() {
        cboCustomer.removeAllItems();
        cboEmployee.removeAllItems();
        for (Customer c : bookingController.getAllCustomers()) cboCustomer.addItem(c);
        for (Employee emp : bookingController.getAllEmployees()) cboEmployee.addItem(emp);
    }

    /**
     * Lấy toàn bộ dữ liệu, thực hiện tìm kiếm, cắt trang và nạp lên bảng.
     */
    private void loadTableData() {
        allBookingsList = bookingController.getAllBookings();

        // Lọc dữ liệu theo Mã đơn hoặc Tên khách hàng
        List<Booking> filteredList = allBookingsList;
        if (!currentSearchKeyword.isEmpty()) {
            filteredList = allBookingsList.stream()
                    .filter(b -> b.getBookingCode().toLowerCase().contains(currentSearchKeyword) ||
                            b.getCustomer().getFullName().toLowerCase().contains(currentSearchKeyword))
                    .collect(Collectors.toList());
        }

        int totalRows = filteredList.size();
        totalPages = (int) Math.ceil((double) totalRows / rowsPerPage);

        if (totalPages == 0) totalPages = 1;
        if (currentPage > totalPages) currentPage = totalPages;

        int startIndex = (currentPage - 1) * rowsPerPage;
        int endIndex = Math.min(startIndex + rowsPerPage, totalRows);
        List<Booking> pageList = filteredList.subList(startIndex, endIndex);

        tableModel.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (Booking b : pageList) {
            tableModel.addRow(new Object[]{
                    b.getId(),
                    b.getBookingCode(),
                    b.getCustomer().getFullName(),
                    b.getEmployee().getFullName(),
                    b.getBookingDate() != null ? b.getBookingDate().format(formatter) : "",
                    b.getDepositAmount(),
                    b.getStatus() != null ? b.getStatus().name() : ""
            });
        }

        renderPaginationUI();
    }

    /**
     * Hiển thị và gắn sự kiện tương tác cho thanh phân trang.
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
     * Lưu bản ghi Đơn đặt phòng mới vào Cơ sở dữ liệu.
     */
    private void createBooking() {
        try {
            Customer selectedCustomer = (Customer) cboCustomer.getSelectedItem();
            Employee selectedEmployee = (Employee) cboEmployee.getSelectedItem();
            if (selectedCustomer == null || selectedEmployee == null) {
                throw new IllegalArgumentException("Vui lòng chọn Khách hàng và Nhân viên.");
            }

            Booking booking = bookingController.createBooking(
                    txtBookingCode.getText(),
                    selectedCustomer.getId(),
                    selectedEmployee.getId(),
                    txtBookingDate.getText(),
                    txtDeposit.getText(),
                    cboStatus.getSelectedItem().toString()
            );
            JOptionPane.showMessageDialog(this, "Thêm Đơn đặt phòng thành công: " + booking.getBookingCode());
            clearForm();
            loadTableData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Cập nhật thông tin bản ghi đang được chọn.
     */
    private void updateBooking() {
        try {
            if (selectedId == null) throw new IllegalArgumentException("Vui lòng chọn 1 Đơn đặt phòng để cập nhật.");

            Customer selectedCustomer = (Customer) cboCustomer.getSelectedItem();
            Employee selectedEmployee = (Employee) cboEmployee.getSelectedItem();

            Booking booking = bookingController.updateBooking(
                    selectedId,
                    txtBookingCode.getText(),
                    selectedCustomer.getId(),
                    selectedEmployee.getId(),
                    txtBookingDate.getText(),
                    txtDeposit.getText(),
                    cboStatus.getSelectedItem().toString()
            );
            JOptionPane.showMessageDialog(this, "Cập nhật thành công: " + booking.getBookingCode());
            clearForm();
            loadTableData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Xóa bản ghi khỏi Cơ sở dữ liệu dựa trên ID.
     */
    private void deleteBooking() {
        try {
            if (selectedId == null) return;

            int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa Đơn đặt phòng này?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                bookingController.deleteBooking(selectedId);
                JOptionPane.showMessageDialog(this, "Xóa thành công.");
                clearForm();
                loadTableData();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không thể xóa đơn: Có thể Đơn này đã có Dịch vụ/Hóa đơn liên quan.", "Lỗi Xóa", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Reset toàn bộ các trường nhập liệu trên Form về trạng thái ban đầu.
     */
    private void clearForm() {
        selectedId = null;
        txtId.setText("");
        txtBookingCode.setText("");
        txtBookingDate.setText("");
        txtDeposit.setText("0");
        cboStatus.setSelectedIndex(0);

        if (cboCustomer.getItemCount() > 0) cboCustomer.setSelectedIndex(0);
        if (cboEmployee.getItemCount() > 0) cboEmployee.setSelectedIndex(0);
        tblBookings.clearSelection();
    }
}
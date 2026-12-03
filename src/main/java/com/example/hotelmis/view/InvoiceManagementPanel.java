package com.example.hotelmis.view;

import com.example.hotelmis.controller.InvoiceController;
import com.example.hotelmis.model.entity.Booking;
import com.example.hotelmis.model.entity.Employee;
import com.example.hotelmis.model.entity.Invoice;
import com.example.hotelmis.model.enumtype.PaymentMethod;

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
import java.io.File;

/**
 * Lớp giao diện InvoiceManagementPanel.
 * Chức năng: Quản lý hồ sơ hóa đơn thanh toán của hệ thống.
 * Hỗ trợ các thao tác CRUD, tìm kiếm nhanh, phân trang dữ liệu và xuất file PDF.
 */
public class InvoiceManagementPanel extends JPanel {
    private final InvoiceController invoiceController;

    // Các thành phần giao diện nhập liệu (Form Components)
    private JTextField txtId, txtInvoiceNo, txtInvoiceDate, txtNotes, txtSearch;
    private JComboBox<Booking> cboBooking;
    private JComboBox<Employee> cboEmployee;
    private JComboBox<String> cboPaymentMethod;

    // Các thành phần giao diện bảng và phân trang (Table Components)
    private JTable tblInvoices;
    private DefaultTableModel tableModel;
    private JPanel paginationPanel;

    // Biến trạng thái lưu trữ khóa chính của bản ghi đang được thao tác
    private Long selectedId;

    // Các thông số điều khiển thuật toán phân trang
    private List<Invoice> allInvoicesList = new ArrayList<>();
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
    private final Color COLOR_INFO = new Color(23, 162, 184); // Màu xanh ngọc cho nút xuất PDF
    private final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    /**
     * Constructor khởi tạo toàn bộ giao diện và nạp dữ liệu ban đầu.
     * @param invoiceController Controller điều phối nghiệp vụ Hóa đơn
     */
    public InvoiceManagementPanel(InvoiceController invoiceController) {
        this.invoiceController = invoiceController;
        initComponents();
        loadComboBoxData();
        loadTableData();
    }

    /**
     * Khởi tạo cấu trúc layout tổng thể theo mô hình thẻ (Card Layout).
     * Phân chia không gian làm việc thành Header và Khu vực nội dung chính.
     */
    private void initComponents() {
        setBackground(COLOR_BACKGROUND);
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel lblHeader = new JLabel("Quản lý hóa đơn thanh toán");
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
     * Khởi tạo và thiết lập khu vực Form nhập liệu, gắn kết các nút chức năng.
     * Áp dụng GridLayout để tổ chức các trường dữ liệu theo lưới 2 hàng x 4 cột.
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

        txtInvoiceNo = createStyledTextField();
        cboBooking = new JComboBox<>();
        cboEmployee = new JComboBox<>();

        txtInvoiceDate = createStyledTextField();
        txtInvoiceDate.setToolTipText("Định dạng: yyyy-MM-dd HH:mm:ss");

        cboPaymentMethod = new JComboBox<>(new String[]{
                PaymentMethod.CASH.name(),
                PaymentMethod.CREDIT_CARD.name(),
                PaymentMethod.TRANSFER.name()
        });

        txtNotes = createStyledTextField();

        styleComboBox(cboBooking);
        styleComboBox(cboEmployee);
        styleComboBox(cboPaymentMethod);

        // Phân bổ các Component vào Hàng 1
        inputPanel.add(createInputGroup("ID (Tự động)", txtId));
        inputPanel.add(createInputGroup("Số Hóa đơn", txtInvoiceNo));
        inputPanel.add(createInputGroup("Đơn đặt phòng", cboBooking));
        inputPanel.add(createInputGroup("Thu ngân lập", cboEmployee));

        // Phân bổ các Component vào Hàng 2
        inputPanel.add(createInputGroup("Ngày lập", txtInvoiceDate));
        inputPanel.add(createInputGroup("PT Thanh toán", cboPaymentMethod));
        inputPanel.add(createInputGroup("Ghi chú", txtNotes));

        // Cân bằng layout bằng một Panel trống tại cột thứ 4
        JPanel emptyPanel = new JPanel();
        emptyPanel.setOpaque(false);
        inputPanel.add(emptyPanel);

        cardPanel.add(inputPanel, BorderLayout.CENTER);

        // Khởi tạo vùng chứa các nút tác vụ nghiệp vụ
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(COLOR_CARD_BG);

        JButton btnAdd = createStyledButton("Thêm Hóa đơn", COLOR_SUCCESS, Color.WHITE);
        JButton btnUpdate = createStyledButton("Cập nhật", COLOR_PRIMARY, Color.WHITE);
        JButton btnDelete = createStyledButton("Xóa", COLOR_DANGER, Color.WHITE);
        JButton btnExportPdf = createStyledButton("Xuất PDF", COLOR_INFO, Color.WHITE);
        JButton btnRefresh = createStyledButton("Làm mới", new Color(108, 117, 125), Color.WHITE);

        // Cấu hình luồng sự kiện cho các tác vụ
        btnAdd.addActionListener(e -> createInvoice());
        btnUpdate.addActionListener(e -> updateInvoice());
        btnDelete.addActionListener(e -> deleteInvoice());
        btnExportPdf.addActionListener(e -> exportPdf());
        btnRefresh.addActionListener(e -> {
            clearForm();
            currentSearchKeyword = "";
            txtSearch.setText("");
            currentPage = 1;
            loadComboBoxData();
            loadTableData();
        });

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnExportPdf);
        buttonPanel.add(btnRefresh);

        cardPanel.add(buttonPanel, BorderLayout.SOUTH);
        return cardPanel;
    }

    /**
     * Khởi tạo khu vực hiển thị bảng dữ liệu tổng hợp, thanh tìm kiếm và bộ điều hướng phân trang.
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

        JLabel lblSearch = new JLabel("Lọc theo Mã HĐ / Đơn / Thu ngân:");
        lblSearch.setFont(FONT_BOLD);
        txtSearch = createStyledTextField();
        txtSearch.setPreferredSize(new Dimension(250, 30));

        JButton btnSearch = createStyledButton("Tìm kiếm", COLOR_PRIMARY, Color.WHITE);

        toolbar.add(lblSearch);
        toolbar.add(txtSearch);
        toolbar.add(btnSearch);

        cardPanel.add(toolbar, BorderLayout.NORTH);

        // Cấu hình Data Model và JTable
        String[] columns = {"ID", "Số HĐ", "Mã Đơn Đặt", "Thu ngân", "Ngày lập", "Thanh toán", "Ghi chú"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        tblInvoices = new JTable(tableModel);
        tblInvoices.setFont(FONT_REGULAR);
        tblInvoices.setRowHeight(30);

        // Cố định kích thước Viewport để duy trì cấu trúc khung hiển thị
        tblInvoices.setPreferredScrollableViewportSize(new Dimension(800, 30 * rowsPerPage));
        tblInvoices.setShowVerticalLines(false);
        tblInvoices.setGridColor(new Color(235, 235, 235));
        tblInvoices.setSelectionBackground(new Color(226, 240, 255));
        tblInvoices.setSelectionForeground(Color.BLACK);

        JTableHeader header = tblInvoices.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(new Color(248, 249, 250));
        header.setForeground(new Color(51, 51, 51));
        header.setPreferredSize(new Dimension(100, 35));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < tblInvoices.getColumnCount(); i++) {
            tblInvoices.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Đồng bộ hóa dữ liệu từ bản ghi đang chọn lên Form nhập liệu
        tblInvoices.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblInvoices.getSelectedRow() != -1) {
                fillFormFromSelectedRow();
            }
        });

        // Xử lý luồng sự kiện truy vấn dữ liệu tìm kiếm
        btnSearch.addActionListener(e -> {
            currentSearchKeyword = txtSearch.getText().trim().toLowerCase();
            currentPage = 1;
            loadTableData();
        });

        JScrollPane scrollPane = new JScrollPane(tblInvoices);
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

    /**
     * Tổ hợp một nhãn tiêu đề (JLabel) và một thành phần nhập liệu (JComponent)
     * thành một khối quản lý trực quan thống nhất (Input Group).
     * @param labelText Tiêu đề hiển thị cho trường dữ liệu
     * @param component Thành phần giao diện cần ghép nối (TextField, ComboBox...)
     * @return JPanel chứa khối giao diện đã được định dạng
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
     * Khởi tạo trường nhập liệu dạng văn bản (JTextField) với các thuộc tính viền
     * và phông chữ theo chuẩn thiết kế Flat UI của hệ thống.
     * @return JTextField đã được tinh chỉnh giao diện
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
     * Áp dụng các thuộc tính định dạng chuẩn của hệ thống lên đối tượng JComboBox.
     * @param cbo Đối tượng JComboBox cần tinh chỉnh
     */
    private void styleComboBox(JComboBox<?> cbo) {
        cbo.setFont(FONT_REGULAR);
        cbo.setPreferredSize(new Dimension(150, 30));
        cbo.setBackground(Color.WHITE);
    }

    /**
     * Cấu hình và khởi tạo một đối tượng JButton với phong cách thiết kế phẳng,
     * bao gồm bộ lắng nghe sự kiện để xử lý hiệu ứng thay đổi màu sắc khi tương tác (Hover).
     * @param text Nội dung văn bản hiển thị trên nút
     * @param bgColor Màu nền tĩnh của nút
     * @param fgColor Màu sắc văn bản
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
     * Khởi tạo nút bấm điều hướng được sử dụng chuyên biệt cho bộ điều khiển phân trang.
     * @param text Chỉ mục trang hoặc ký hiệu điều hướng
     * @param isCurrentPage Cờ xác định trạng thái kích hoạt (Active) của nút
     * @return JButton được định dạng hiển thị cho thanh phân trang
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
    // KHỐI HÀM XỬ LÝ LOGIC NGHIỆP VỤ VÀ DATA BINDING
    // ==========================================

    /**
     * Trích xuất thông tin chi tiết từ bản ghi đang được chọn trên JTable
     * và thực hiện quy trình nội suy ngược (Reverse Binding) vào Form nhập liệu.
     */
    private void fillFormFromSelectedRow() {
        int row = tblInvoices.getSelectedRow();
        if (row == -1) return;

        selectedId = Long.valueOf(tableModel.getValueAt(row, 0).toString());
        txtId.setText(String.valueOf(selectedId));
        txtInvoiceNo.setText(String.valueOf(tableModel.getValueAt(row, 1)));

        String bookingCode = String.valueOf(tableModel.getValueAt(row, 2));
        String employeeName = String.valueOf(tableModel.getValueAt(row, 3));

        txtInvoiceDate.setText(String.valueOf(tableModel.getValueAt(row, 4)));
        cboPaymentMethod.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 5)));
        txtNotes.setText(tableModel.getValueAt(row, 6) != null ? tableModel.getValueAt(row, 6).toString() : "");

        for (int i = 0; i < cboBooking.getItemCount(); i++) {
            if (cboBooking.getItemAt(i).getBookingCode().equals(bookingCode)) {
                cboBooking.setSelectedIndex(i);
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
     * Thực hiện truy vấn danh sách Đơn đặt phòng và Nhân sự từ Database,
     * thiết lập dữ liệu tham chiếu cho các thẻ ComboBox.
     */
    private void loadComboBoxData() {
        cboBooking.removeAllItems();
        cboEmployee.removeAllItems();

        for (Booking b : invoiceController.getAllBookings()) cboBooking.addItem(b);
        for (Employee emp : invoiceController.getAllEmployees()) cboEmployee.addItem(emp);
    }

    /**
     * Tiến trình đồng bộ hóa dữ liệu hiển thị: Truy vấn toàn bộ bản ghi,
     * áp dụng bộ lọc tham số tìm kiếm, thực thi chia cắt mảng dữ liệu theo quy mô phân trang
     * và cập nhật mô hình dữ liệu (Data Model) của JTable.
     */
    private void loadTableData() {
        allInvoicesList = invoiceController.getAllInvoices();

        List<Invoice> filteredList = allInvoicesList;
        if (!currentSearchKeyword.isEmpty()) {
            filteredList = allInvoicesList.stream()
                    .filter(i -> i.getInvoiceNo().toLowerCase().contains(currentSearchKeyword) ||
                            i.getBooking().getBookingCode().toLowerCase().contains(currentSearchKeyword) ||
                            i.getCreatedByEmployee().getFullName().toLowerCase().contains(currentSearchKeyword))
                    .collect(Collectors.toList());
        }

        int totalRows = filteredList.size();
        totalPages = (int) Math.ceil((double) totalRows / rowsPerPage);

        if (totalPages == 0) totalPages = 1;
        if (currentPage > totalPages) currentPage = totalPages;

        int startIndex = (currentPage - 1) * rowsPerPage;
        int endIndex = Math.min(startIndex + rowsPerPage, totalRows);
        List<Invoice> pageList = filteredList.subList(startIndex, endIndex);

        tableModel.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        for (Invoice i : pageList) {
            tableModel.addRow(new Object[]{
                    i.getId(),
                    i.getInvoiceNo(),
                    i.getBooking().getBookingCode(),
                    i.getCreatedByEmployee().getFullName(),
                    i.getInvoiceDate() != null ? i.getInvoiceDate().format(formatter) : "",
                    i.getPaymentMethod() != null ? i.getPaymentMethod().name() : "",
                    i.getNotes()
            });
        }

        renderPaginationUI();
    }

    /**
     * Thuật toán phân bổ và kết xuất hệ thống nút điều hướng dựa trên tổng số trang dữ liệu.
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
     * Tiếp nhận dữ liệu khởi tạo, kiểm định tính toàn vẹn (Validation)
     * và yêu cầu hệ thống định tuyến (Controller) lưu trữ bản ghi hóa đơn mới.
     */
    private void createInvoice() {
        try {
            Booking selectedBooking = (Booking) cboBooking.getSelectedItem();
            Employee selectedEmployee = (Employee) cboEmployee.getSelectedItem();

            if (selectedBooking == null || selectedEmployee == null) {
                throw new IllegalArgumentException("Vui lòng chọn Đơn đặt phòng và Thu ngân.");
            }

            invoiceController.createInvoice(
                    txtInvoiceNo.getText(),
                    selectedBooking.getId(),
                    selectedEmployee.getId(),
                    txtInvoiceDate.getText(),
                    cboPaymentMethod.getSelectedItem().toString(),
                    txtNotes.getText()
            );
            JOptionPane.showMessageDialog(this, "Lập hóa đơn thành công!");
            clearForm();
            loadTableData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi thao tác", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Thu thập các luồng dữ liệu thay đổi trên hệ thống Form
     * và chuyển giao cho Controller để ghi nhận bản vá cập nhật vào Cơ sở dữ liệu.
     */
    private void updateInvoice() {
        try {
            if (selectedId == null) throw new IllegalArgumentException("Vui lòng chọn dòng cần cập nhật.");
            Booking selectedBooking = (Booking) cboBooking.getSelectedItem();
            Employee selectedEmployee = (Employee) cboEmployee.getSelectedItem();

            invoiceController.updateInvoice(
                    selectedId,
                    txtInvoiceNo.getText(),
                    selectedBooking.getId(),
                    selectedEmployee.getId(),
                    txtInvoiceDate.getText(),
                    cboPaymentMethod.getSelectedItem().toString(),
                    txtNotes.getText()
            );
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            clearForm();
            loadTableData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi cập nhật", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Xác thực phân quyền cảnh báo và phát lệnh xóa cứng (Hard Delete) bản ghi trên CSDL thông qua Controller.
     */
    private void deleteInvoice() {
        try {
            if (selectedId == null) return;

            int confirm = JOptionPane.showConfirmDialog(this, "Hành động này không thể hoàn tác. Bạn có chắc chắn xóa hóa đơn này?", "Cảnh báo bảo mật", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                invoiceController.deleteInvoice(selectedId);
                JOptionPane.showMessageDialog(this, "Xóa bản ghi thành công.");
                clearForm();
                loadTableData();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi Ràng Buộc", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Giải phóng vùng nhớ tạm của bản ghi đang chọn, xóa nội dung các Component nhập liệu
     * nhằm tái lập trạng thái mặc định của Form.
     */
    private void clearForm() {
        selectedId = null;
        txtId.setText("");
        txtInvoiceNo.setText("");
        txtInvoiceDate.setText("");
        cboPaymentMethod.setSelectedIndex(0);
        txtNotes.setText("");

        if (cboBooking.getItemCount() > 0) cboBooking.setSelectedIndex(0);
        if (cboEmployee.getItemCount() > 0) cboEmployee.setSelectedIndex(0);

        tblInvoices.clearSelection();
    }

    /**
     * Kiểm tra trạng thái lựa chọn của bản ghi, khởi tạo tiến trình trích xuất văn bản hóa đơn
     * thông qua Controller và lưu trữ định dạng tệp tin PDF tĩnh vào ổ cứng.
     */
    private void exportPdf() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một hóa đơn từ bảng để xuất PDF!", "Yêu cầu cung cấp dữ liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String savedPath = invoiceController.exportInvoiceToPdfAuto(selectedId);
            JOptionPane.showMessageDialog(this,
                    "Xuất hóa đơn thành công!\nĐường dẫn: " + savedPath,
                    "Hoàn tất quy trình",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gặp sự cố khi thực thi luồng xuất tệp: " + ex.getMessage(), "Lỗi Hệ Thống", JOptionPane.ERROR_MESSAGE);
        }
    }
}
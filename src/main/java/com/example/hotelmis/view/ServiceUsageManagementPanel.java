package com.example.hotelmis.view;

import com.example.hotelmis.controller.ServiceUsageController;
import com.example.hotelmis.model.entity.Booking;
import com.example.hotelmis.model.entity.HotelService;
import com.example.hotelmis.model.entity.ServiceUsage;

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
 * Lớp giao diện ServiceUsageManagementPanel.
 * Chức năng: Quản lý và theo dõi các luồng giao dịch sử dụng dịch vụ nội bộ (Spa, Giặt ủi...)
 * được phát sinh từ khách hàng thông qua đơn đặt phòng.
 * Cung cấp khả năng truy xuất, thao tác dữ liệu (CRUD) và phân trang kết quả hiển thị.
 */
public class ServiceUsageManagementPanel extends JPanel {
    private final ServiceUsageController serviceUsageController;

    // Các thành phần giao diện nhập liệu (Form Components)
    private JTextField txtId, txtUsageDate, txtQuantity, txtSearch;
    private JComboBox<Booking> cboBooking;
    private JComboBox<HotelService> cboService;

    // Các thành phần giao diện bảng và phân trang (Table Components)
    private JTable tblServiceUsages;
    private DefaultTableModel tableModel;
    private JPanel paginationPanel;

    // Biến trạng thái định vị khóa chính của bản ghi đang được tương tác
    private Long selectedId;

    // Các thông số điều khiển thuật toán phân trang
    private List<ServiceUsage> allUsagesList = new ArrayList<>();
    private String currentSearchKeyword = "";
    private int currentPage = 1;
    private int rowsPerPage = 12; // Cấu hình số lượng bản ghi tối đa hiển thị trên mỗi không gian trang
    private int totalPages = 1;

    // Khai báo hệ thống hằng số cấu hình không gian màu sắc (Color Palette) và phông chữ
    private final Color COLOR_BACKGROUND = new Color(244, 246, 248);
    private final Color COLOR_CARD_BG = Color.WHITE;
    private final Color COLOR_PRIMARY = new Color(0, 123, 255);
    private final Color COLOR_SUCCESS = new Color(40, 167, 69);
    private final Color COLOR_DANGER = new Color(220, 53, 69);
    private final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    /**
     * Constructor khởi tạo toàn bộ cấu trúc giao diện và nạp dữ liệu định tuyến.
     * @param serviceUsageController Controller định tuyến xử lý nghiệp vụ cho thực thể ServiceUsage
     */
    public ServiceUsageManagementPanel(ServiceUsageController serviceUsageController) {
        this.serviceUsageController = serviceUsageController;
        initComponents();
        loadComboBoxData();
        loadTableData();
    }

    /**
     * Khởi tạo cấu trúc layout tổng thể theo mô hình thẻ (Card Layout).
     * Phân chia không gian làm việc thành vùng định danh Tiêu đề và Khu vực quản lý dữ liệu.
     */
    private void initComponents() {
        setBackground(COLOR_BACKGROUND);
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel lblHeader = new JLabel("Quản lý sử dụng dịch vụ");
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
     * Khởi tạo và thiết lập khu vực Form nhập liệu, gắn kết các khối lệnh điều hướng tác vụ.
     * Áp dụng bố cục lưới (GridLayout) tỷ lệ 2 hàng x 3 cột để dàn trải cấu trúc thông tin.
     * @return JPanel chứa cấu trúc Form nhập liệu và khối điều khiển
     */
    private JPanel buildFormCard() {
        JPanel cardPanel = new JPanel(new BorderLayout(5, 5));
        cardPanel.setBackground(COLOR_CARD_BG);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                new EmptyBorder(10, 15, 10, 15)
        ));

        // Thiết lập bộ chứa các trường dữ liệu
        JPanel inputPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        inputPanel.setBackground(COLOR_CARD_BG);

        // Khởi tạo và cấp phát thuộc tính cấu hình cho các Component
        txtId = createStyledTextField();
        txtId.setEditable(false);
        txtId.setBackground(new Color(240, 240, 240));

        cboBooking = new JComboBox<>();
        cboService = new JComboBox<>();
        styleComboBox(cboBooking);
        styleComboBox(cboService);

        txtUsageDate = createStyledTextField();
        txtUsageDate.setToolTipText("Định dạng yêu cầu: yyyy-MM-dd HH:mm:ss");

        txtQuantity = createStyledTextField();
        txtQuantity.setText("1"); // Khởi tạo định mức số lượng giao dịch tối thiểu

        // Phân bổ các luồng dữ liệu vào Hàng 1
        inputPanel.add(createInputGroup("ID (Tự động)", txtId));
        inputPanel.add(createInputGroup("Đơn đặt phòng", cboBooking));
        inputPanel.add(createInputGroup("Dịch vụ sử dụng", cboService));

        // Phân bổ các luồng dữ liệu vào Hàng 2
        inputPanel.add(createInputGroup("Ngày giờ ghi nhận", txtUsageDate));
        inputPanel.add(createInputGroup("Số lượng", txtQuantity));

        // Hợp nhất cấu trúc lưới bằng một Panel trống để đảm bảo tính đối xứng
        JPanel emptyPanel = new JPanel();
        emptyPanel.setOpaque(false);
        inputPanel.add(emptyPanel);

        cardPanel.add(inputPanel, BorderLayout.CENTER);

        // Khởi tạo vùng chứa các nút phát lệnh nghiệp vụ
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(COLOR_CARD_BG);

        JButton btnAdd = createStyledButton("Thêm", COLOR_SUCCESS, Color.WHITE);
        JButton btnUpdate = createStyledButton("Cập nhật", COLOR_PRIMARY, Color.WHITE);
        JButton btnDelete = createStyledButton("Xóa", COLOR_DANGER, Color.WHITE);
        JButton btnRefresh = createStyledButton("Làm mới", new Color(108, 117, 125), Color.WHITE);

        // Đăng ký bộ lắng nghe sự kiện (Event Listeners) cho các tác vụ
        btnAdd.addActionListener(e -> createUsage());
        btnUpdate.addActionListener(e -> updateUsage());
        btnDelete.addActionListener(e -> deleteUsage());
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
        buttonPanel.add(btnRefresh);

        cardPanel.add(buttonPanel, BorderLayout.SOUTH);
        return cardPanel;
    }

    /**
     * Khởi tạo khu vực hiển thị bảng dữ liệu tổng hợp (Data Grid),
     * tích hợp thanh công cụ truy vấn văn bản và bộ điều hướng phân trang dữ liệu.
     * @return JPanel chứa hệ thống lưới và các công cụ bổ trợ
     */
    private JPanel buildTableCard() {
        JPanel cardPanel = new JPanel(new BorderLayout(5, 5));
        cardPanel.setBackground(COLOR_CARD_BG);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                new EmptyBorder(10, 10, 10, 10)
        ));

        // Thiết lập bộ tham số đầu vào cho thanh công cụ tìm kiếm
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setBackground(COLOR_CARD_BG);

        JLabel lblSearch = new JLabel("Lọc theo Mã Đơn / Tên Dịch vụ:");
        lblSearch.setFont(FONT_BOLD);
        txtSearch = createStyledTextField();
        txtSearch.setPreferredSize(new Dimension(250, 30));

        JButton btnSearch = createStyledButton("Tìm kiếm", COLOR_PRIMARY, Color.WHITE);

        toolbar.add(lblSearch);
        toolbar.add(txtSearch);
        toolbar.add(btnSearch);

        cardPanel.add(toolbar, BorderLayout.NORTH);

        // Khởi tạo cấu trúc Data Model và tham số tĩnh của JTable
        String[] columns = {"ID", "Mã Booking", "Khách hàng", "Tên Dịch vụ", "Ngày giờ", "Số lượng"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        tblServiceUsages = new JTable(tableModel);
        tblServiceUsages.setFont(FONT_REGULAR);
        tblServiceUsages.setRowHeight(30);

        tblServiceUsages.setPreferredScrollableViewportSize(new Dimension(800, 30 * rowsPerPage));
        tblServiceUsages.setShowVerticalLines(false);
        tblServiceUsages.setGridColor(new Color(235, 235, 235));
        tblServiceUsages.setSelectionBackground(new Color(226, 240, 255));
        tblServiceUsages.setSelectionForeground(Color.BLACK);

        JTableHeader header = tblServiceUsages.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(new Color(248, 249, 250));
        header.setForeground(new Color(51, 51, 51));
        header.setPreferredSize(new Dimension(100, 35));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < tblServiceUsages.getColumnCount(); i++) {
            tblServiceUsages.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Đăng ký bộ lắng nghe sự kiện đồng bộ ngược dữ liệu từ lưới (Grid) lên biểu mẫu (Form)
        tblServiceUsages.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblServiceUsages.getSelectedRow() != -1) {
                fillFormFromSelectedRow();
            }
        });

        // Khởi tạo luồng truy vấn tham số tìm kiếm và tái lập tiến trình phân trang
        btnSearch.addActionListener(e -> {
            currentSearchKeyword = txtSearch.getText().trim().toLowerCase();
            currentPage = 1;
            loadTableData();
        });

        JScrollPane scrollPane = new JScrollPane(tblServiceUsages);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(COLOR_CARD_BG);

        cardPanel.add(scrollPane, BorderLayout.CENTER);

        // Cấp phát không gian bố cục cho khối điều khiển phân trang
        paginationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        paginationPanel.setBackground(COLOR_CARD_BG);
        cardPanel.add(paginationPanel, BorderLayout.SOUTH);

        return cardPanel;
    }

    // ==========================================
    // KHỐI HÀM CẤU TRÚC GIAO DIỆN CHUẨN (UI HELPERS)
    // ==========================================

    /**
     * Hợp nhất nhãn định danh (JLabel) và bộ phận nhập liệu (JComponent)
     * thành một khối điều khiển giao diện (Input Group) thống nhất theo trục dọc.
     * @param labelText Chuỗi văn bản hiển thị trên nhãn
     * @param component Bộ phận giao diện tương tác
     * @return JPanel chứa khối giao diện hoàn thiện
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
     * Cấp phát và cấu hình đối tượng trường văn bản (JTextField)
     * áp dụng các tiêu chuẩn thiết kế về không gian màu, kích thước và biên độ an toàn.
     * @return JTextField đã được tinh chỉnh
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
     * Cấu hình và chuẩn hóa các thuộc tính giao diện của đối tượng JComboBox
     * để tương thích với không gian thiết kế chung của hệ thống.
     * @param cbo Đối tượng JComboBox cần định dạng
     */
    private void styleComboBox(JComboBox<?> cbo) {
        cbo.setFont(FONT_REGULAR);
        cbo.setPreferredSize(new Dimension(150, 30));
        cbo.setBackground(Color.WHITE);
    }

    /**
     * Khởi tạo đối tượng nút bấm (JButton), thiết lập thuộc tính hiển thị cơ bản,
     * loại bỏ giao diện hệ điều hành và bổ sung luồng sự kiện thay đổi độ tương phản khi tương tác (Hover).
     * @param text Văn bản mô tả định hướng tác vụ trên nút
     * @param bgColor Không gian màu nền của đối tượng ở trạng thái nghỉ
     * @param fgColor Không gian màu hiển thị của văn bản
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
     * Khởi tạo nút thao tác điều hướng cho cơ chế phân trang.
     * Thiết lập khả năng tự động chuyển đổi màu sắc báo hiệu chu kỳ trang hiện tại (Active State).
     * @param text Ký hiệu hoặc chỉ số định vị trang
     * @param isCurrentPage Cờ xác định trạng thái kích hoạt của nút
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
     * Xác định vùng không gian (Row) đang được thao tác trên lưới (Grid),
     * trích xuất nội dung và thực hiện ánh xạ dữ liệu (Mapping) ngược vào các trường nhập liệu của Form.
     */
    private void fillFormFromSelectedRow() {
        int row = tblServiceUsages.getSelectedRow();
        if (row == -1) return;

        selectedId = Long.valueOf(tableModel.getValueAt(row, 0).toString());
        txtId.setText(String.valueOf(selectedId));

        String bookingCode = String.valueOf(tableModel.getValueAt(row, 1));
        String serviceName = String.valueOf(tableModel.getValueAt(row, 3));

        txtUsageDate.setText(String.valueOf(tableModel.getValueAt(row, 4)));
        txtQuantity.setText(String.valueOf(tableModel.getValueAt(row, 5)));

        // Ánh xạ chuỗi định danh để tìm kiếm và xác lập giá trị đang chọn trong cấu trúc ComboBox
        for (int i = 0; i < cboBooking.getItemCount(); i++) {
            if (cboBooking.getItemAt(i).getBookingCode().equals(bookingCode)) {
                cboBooking.setSelectedIndex(i);
                break;
            }
        }

        for (int i = 0; i < cboService.getItemCount(); i++) {
            if (cboService.getItemAt(i).getServiceName().equals(serviceName)) {
                cboService.setSelectedIndex(i);
                break;
            }
        }
    }

    /**
     * Khởi tạo quá trình truy xuất dữ liệu từ các danh mục liên kết (Booking, HotelService)
     * và nạp vào cấu trúc tham chiếu của ComboBox.
     */
    private void loadComboBoxData() {
        cboBooking.removeAllItems();
        cboService.removeAllItems();
        for (Booking b : serviceUsageController.getAllBookings()) cboBooking.addItem(b);
        for (HotelService s : serviceUsageController.getAllHotelServices()) cboService.addItem(s);
    }

    /**
     * Khởi tạo tiến trình đồng bộ dữ liệu tổng hợp: Truy xuất bản ghi giao dịch,
     * áp dụng bộ lọc tham số tìm kiếm đa trường, cắt mảnh phân trang dữ liệu
     * và tái cấu trúc Data Model của JTable.
     */
    private void loadTableData() {
        allUsagesList = serviceUsageController.getAllServiceUsages();

        List<ServiceUsage> filteredList = allUsagesList;
        if (!currentSearchKeyword.isEmpty()) {
            filteredList = allUsagesList.stream()
                    .filter(u -> u.getBooking().getBookingCode().toLowerCase().contains(currentSearchKeyword) ||
                            u.getService().getServiceName().toLowerCase().contains(currentSearchKeyword))
                    .collect(Collectors.toList());
        }

        int totalRows = filteredList.size();
        totalPages = (int) Math.ceil((double) totalRows / rowsPerPage);

        if (totalPages == 0) totalPages = 1;
        if (currentPage > totalPages) currentPage = totalPages;

        int startIndex = (currentPage - 1) * rowsPerPage;
        int endIndex = Math.min(startIndex + rowsPerPage, totalRows);
        List<ServiceUsage> pageList = filteredList.subList(startIndex, endIndex);

        tableModel.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        for (ServiceUsage su : pageList) {
            tableModel.addRow(new Object[]{
                    su.getId(),
                    su.getBooking().getBookingCode(),
                    su.getBooking().getCustomer().getFullName(),
                    su.getService().getServiceName(),
                    su.getUsageDate() != null ? su.getUsageDate().format(formatter) : "",
                    su.getQuantity()
            });
        }

        renderPaginationUI();
    }

    /**
     * Tính toán tổng số lượng phân mảnh và khởi tạo, cấu hình luồng sự kiện
     * cho danh sách các nút điều hướng phân trang động trên giao diện.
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
     * Trích xuất các tham số từ bộ phận nhập liệu, khởi tạo quy trình kiểm định đầu vào (Validation)
     * và phát lệnh yêu cầu Controller tạo lập bản ghi giao dịch dịch vụ mới.
     */
    private void createUsage() {
        try {
            Booking b = (Booking) cboBooking.getSelectedItem();
            HotelService s = (HotelService) cboService.getSelectedItem();

            if (b == null || s == null) throw new IllegalArgumentException("Dữ liệu liên kết (Đơn phòng hoặc Dịch vụ) không được để trống.");

            serviceUsageController.createServiceUsage(b.getId(), s.getId(), txtUsageDate.getText(), txtQuantity.getText());
            JOptionPane.showMessageDialog(this, "Đã ghi nhận giao dịch sử dụng dịch vụ thành công.");
            clearForm();
            loadTableData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi phát sinh dữ liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Thu thập thay đổi tham số từ Form, đối chiếu khóa định danh bản ghi
     * và yêu cầu Controller thực thi bản vá cập nhật vào CSDL.
     */
    private void updateUsage() {
        try {
            if (selectedId == null) {
                JOptionPane.showMessageDialog(this, "Chưa xác định được đối tượng cần điều chỉnh. Vui lòng chọn dòng tương ứng.");
                return;
            }

            Booking b = (Booking) cboBooking.getSelectedItem();
            HotelService s = (HotelService) cboService.getSelectedItem();

            if (b == null || s == null) throw new IllegalArgumentException("Dữ liệu liên kết (Đơn phòng hoặc Dịch vụ) không được để trống.");

            serviceUsageController.updateServiceUsage(selectedId, b.getId(), s.getId(), txtUsageDate.getText(), txtQuantity.getText());
            JOptionPane.showMessageDialog(this, "Tiến trình cập nhật thuộc tính thành công.");
            clearForm();
            loadTableData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi thao tác cập nhật", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Xác thực đặc quyền bảo mật qua hộp thoại xác nhận
     * và điều hướng Controller phát lệnh xóa cứng bản ghi giao dịch.
     */
    private void deleteUsage() {
        try {
            if (selectedId == null) {
                JOptionPane.showMessageDialog(this, "Chưa xác định được đối tượng. Vui lòng chọn dòng tương ứng.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Hành động này sẽ làm mất mát dữ liệu giao dịch vĩnh viễn. Có tiếp tục không?", "Cảnh báo Bảo mật", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                serviceUsageController.deleteServiceUsage(selectedId);
                JOptionPane.showMessageDialog(this, "Tiến trình xóa dữ liệu hoàn tất.");
                clearForm();
                loadTableData();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không thể tiến hành hủy dữ liệu do lỗi hệ thống máy chủ CSDL: " + ex.getMessage(), "Lỗi Hệ Thống", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Thu hồi biến trạng thái lưu trữ khóa chính, giải phóng bộ đệm hiển thị
     * nhằm tái lập vùng Form nhập liệu về trạng thái ban đầu.
     */
    private void clearForm() {
        selectedId = null;
        txtId.setText("");
        txtUsageDate.setText("");
        txtQuantity.setText("1");
        txtSearch.setText("");

        if (cboBooking.getItemCount() > 0) cboBooking.setSelectedIndex(0);
        if (cboService.getItemCount() > 0) cboService.setSelectedIndex(0);

        tblServiceUsages.clearSelection();
    }
}
package com.example.hotelmis.view;

import com.example.hotelmis.controller.RoomTypeController;
import com.example.hotelmis.model.entity.RoomType;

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
 * Lớp giao diện RoomTypeManagementPanel.
 * Chức năng: Quản lý danh mục định nghĩa phân loại phòng (Phòng Đơn, Suite, VIP...) và bảng giá.
 * Cung cấp hệ thống tương tác dữ liệu (CRUD), bộ lọc tìm kiếm nhanh và thuật toán phân trang hiển thị.
 */
public class RoomTypeManagementPanel extends JPanel {
    private final RoomTypeController roomTypeController;

    // Các thành phần giao diện nhập liệu (Form Components)
    private JTextField txtId, txtRoomTypeName, txtDailyRate, txtMaxOccupancy, txtSearch;

    // Các thành phần giao diện bảng và phân trang (Table Components)
    private JTable tblRoomTypes;
    private DefaultTableModel tableModel;
    private JPanel paginationPanel;

    // Biến trạng thái lưu trữ khóa chính của bản ghi đang được thao tác
    private Long selectedId;

    // Các thông số cấu hình và lưu trữ của bộ điều khiển thuật toán phân trang
    private List<RoomType> allRoomTypesList = new ArrayList<>();
    private String currentSearchKeyword = "";
    private int currentPage = 1;
    private int rowsPerPage = 12; // Định mức số lượng bản ghi hiển thị trên một không gian phân trang
    private int totalPages = 1;

    // Khai báo hệ thống hằng số không gian màu sắc (Color Palette) và phông chữ
    private final Color COLOR_BACKGROUND = new Color(244, 246, 248);
    private final Color COLOR_CARD_BG = Color.WHITE;
    private final Color COLOR_PRIMARY = new Color(0, 123, 255);
    private final Color COLOR_SUCCESS = new Color(40, 167, 69);
    private final Color COLOR_DANGER = new Color(220, 53, 69);
    private final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    /**
     * Constructor khởi tạo toàn bộ cấu trúc giao diện và nạp luồng dữ liệu ban đầu.
     * @param roomTypeController Controller định tuyến xử lý nghiệp vụ cho thực thể RoomType
     */
    public RoomTypeManagementPanel(RoomTypeController roomTypeController) {
        this.roomTypeController = roomTypeController;
        initComponents();
        loadTableData();
    }

    /**
     * Khởi tạo và thiết lập kiến trúc bố cục tổng thể theo mô hình thẻ (Card Layout).
     * Phân chia không gian làm việc thành vùng Tiêu đề và Khu vực tương tác dữ liệu.
     */
    private void initComponents() {
        setBackground(COLOR_BACKGROUND);
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel lblHeader = new JLabel("Quản lý danh mục loại phòng");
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
     * Khởi tạo cấu trúc và thành phần giao diện của khu vực Form nhập liệu.
     * Tích hợp hệ thống các nút chức năng điều hướng tác vụ.
     * @return JPanel chứa cấu trúc Form nhập liệu
     */
    private JPanel buildFormCard() {
        JPanel cardPanel = new JPanel(new BorderLayout(5, 5));
        cardPanel.setBackground(COLOR_CARD_BG);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                new EmptyBorder(10, 15, 10, 15)
        ));

        // Thiết lập vùng nhập liệu theo dạng lưới (Grid) 1 hàng x 4 cột
        JPanel inputPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        inputPanel.setBackground(COLOR_CARD_BG);

        // Khởi tạo và cấp phát thuộc tính cho các trường dữ liệu
        txtId = createStyledTextField();
        txtId.setEditable(false);
        txtId.setBackground(new Color(240, 240, 240));

        txtRoomTypeName = createStyledTextField();

        txtDailyRate = createStyledTextField();
        txtDailyRate.setText("0"); // Khởi tạo giá trị gốc tránh lỗi NumberFormatException

        txtMaxOccupancy = createStyledTextField();
        txtMaxOccupancy.setText("2"); // Khởi tạo định mức sức chứa mặc định của hệ thống

        // Đẩy tuần tự các khối nhập liệu vào kiến trúc lưới
        inputPanel.add(createInputGroup("ID (Tự động)", txtId));
        inputPanel.add(createInputGroup("Tên Loại phòng", txtRoomTypeName));
        inputPanel.add(createInputGroup("Giá phòng/ngày (VND)", txtDailyRate));
        inputPanel.add(createInputGroup("Sức chứa tối đa (Người)", txtMaxOccupancy));

        cardPanel.add(inputPanel, BorderLayout.CENTER);

        // Khởi tạo vùng chứa các nút phát lệnh nghiệp vụ
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(COLOR_CARD_BG);

        JButton btnAdd = createStyledButton("Thêm", COLOR_SUCCESS, Color.WHITE);
        JButton btnUpdate = createStyledButton("Cập nhật", COLOR_PRIMARY, Color.WHITE);
        JButton btnDelete = createStyledButton("Xóa", COLOR_DANGER, Color.WHITE);
        JButton btnRefresh = createStyledButton("Làm mới", new Color(108, 117, 125), Color.WHITE);

        // Khởi tạo và ràng buộc hệ thống lắng nghe sự kiện
        btnAdd.addActionListener(e -> createRoomType());
        btnUpdate.addActionListener(e -> updateRoomType());
        btnDelete.addActionListener(e -> deleteRoomType());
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
     * Khởi tạo cấu trúc hiển thị lưới dữ liệu (Data Grid), thanh công cụ truy vấn và bộ phận phân trang.
     * @return JPanel chứa hệ thống bảng và các chức năng bổ trợ tương tác dữ liệu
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

        JLabel lblSearch = new JLabel("Tìm theo Tên loại phòng:");
        lblSearch.setFont(FONT_BOLD);
        txtSearch = createStyledTextField();
        txtSearch.setPreferredSize(new Dimension(250, 30));

        JButton btnSearch = createStyledButton("Tìm kiếm", COLOR_PRIMARY, Color.WHITE);

        toolbar.add(lblSearch);
        toolbar.add(txtSearch);
        toolbar.add(btnSearch);

        cardPanel.add(toolbar, BorderLayout.NORTH);

        // Khởi tạo cấu trúc Data Model và tham số hiển thị của JTable
        String[] columns = {"ID", "Tên loại phòng", "Giá ngày (VND)", "Sức chứa (Người)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        tblRoomTypes = new JTable(tableModel);
        tblRoomTypes.setFont(FONT_REGULAR);
        tblRoomTypes.setRowHeight(30);

        tblRoomTypes.setPreferredScrollableViewportSize(new Dimension(800, 30 * rowsPerPage));
        tblRoomTypes.setShowVerticalLines(false);
        tblRoomTypes.setGridColor(new Color(235, 235, 235));
        tblRoomTypes.setSelectionBackground(new Color(226, 240, 255));
        tblRoomTypes.setSelectionForeground(Color.BLACK);

        JTableHeader header = tblRoomTypes.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(new Color(248, 249, 250));
        header.setForeground(new Color(51, 51, 51));
        header.setPreferredSize(new Dimension(100, 35));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < tblRoomTypes.getColumnCount(); i++) {
            tblRoomTypes.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Đăng ký bộ lắng nghe sự kiện đồng bộ ngược dữ liệu từ lưới (Grid) lên biểu mẫu (Form)
        tblRoomTypes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblRoomTypes.getSelectedRow() != -1) {
                fillFormFromSelectedRow();
            }
        });

        // Khởi tạo luồng truy vấn tham số tìm kiếm
        btnSearch.addActionListener(e -> {
            currentSearchKeyword = txtSearch.getText().trim().toLowerCase();
            currentPage = 1; // Reset chu kỳ phân trang khi áp dụng điều kiện truy vấn mới
            loadTableData();
        });

        JScrollPane scrollPane = new JScrollPane(tblRoomTypes);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(COLOR_CARD_BG);

        cardPanel.add(scrollPane, BorderLayout.CENTER);

        // Cấp phát không gian bố cục cho linh kiện phân trang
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
     * áp dụng các tiêu chuẩn thiết kế về không gian màu, kích thước và lề đệm.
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
     * Cấu hình tham số hiển thị, màu nền và hệ thống lắng nghe sự kiện Hover
     * cho đối tượng nút bấm (JButton) nhằm loại bỏ giao diện mặc định của hệ điều hành.
     * @param text Văn bản mô tả tác vụ trên nút
     * @param bgColor Thuộc tính không gian màu nền ở trạng thái tĩnh
     * @param fgColor Thuộc tính không gian màu văn bản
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
     * Cung cấp khả năng chuyển đổi màu sắc báo hiệu trạng thái hoạt động hiện tại (Active State).
     * @param text Ký hiệu hoặc chỉ số chu kỳ trang
     * @param isCurrentPage Cờ boolean định tuyến trạng thái hiển thị
     * @return JButton được định dạng hiển thị riêng biệt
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
     * Xác định bản ghi (Row) đang được người dùng thao tác trên lưới (Grid),
     * trích xuất dữ liệu định dạng chuỗi và nội suy ngược vào các khối nhập liệu.
     */
    private void fillFormFromSelectedRow() {
        int row = tblRoomTypes.getSelectedRow();
        if (row == -1) return;

        selectedId = Long.valueOf(tableModel.getValueAt(row, 0).toString());
        txtId.setText(String.valueOf(selectedId));
        txtRoomTypeName.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        txtDailyRate.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        txtMaxOccupancy.setText(String.valueOf(tableModel.getValueAt(row, 3)));
    }

    /**
     * Khởi tạo chuỗi đồng bộ dữ liệu: Truy xuất bản ghi từ cơ sở dữ liệu,
     * áp dụng thuật toán bộ lọc văn bản, phân mảnh chuỗi dữ liệu dựa trên định mức hàng
     * và tái cấu trúc lưới hiển thị (Table Model).
     */
    private void loadTableData() {
        allRoomTypesList = roomTypeController.getAllRoomTypes();

        List<RoomType> filteredList = allRoomTypesList;
        if (!currentSearchKeyword.isEmpty()) {
            filteredList = allRoomTypesList.stream()
                    .filter(rt -> rt.getRoomTypeName().toLowerCase().contains(currentSearchKeyword))
                    .collect(Collectors.toList());
        }

        int totalRows = filteredList.size();
        totalPages = (int) Math.ceil((double) totalRows / rowsPerPage);

        if (totalPages == 0) totalPages = 1;
        if (currentPage > totalPages) currentPage = totalPages;

        int startIndex = (currentPage - 1) * rowsPerPage;
        int endIndex = Math.min(startIndex + rowsPerPage, totalRows);
        List<RoomType> pageList = filteredList.subList(startIndex, endIndex);

        tableModel.setRowCount(0);
        for (RoomType rt : pageList) {
            tableModel.addRow(new Object[]{
                    rt.getId(),
                    rt.getRoomTypeName(),
                    rt.getDailyRate(),
                    rt.getMaxOccupancy()
            });
        }

        renderPaginationUI();
    }

    /**
     * Phân tích tổng số lượng mảnh phân trang thu thập được,
     * tự động tạo dựng và cấu hình sự kiện cho chuỗi nút điều hướng tuần tự.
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
     * Tập hợp tham số từ biểu mẫu và truyền phát yêu cầu (Request) cho bộ định tuyến (Controller)
     * để thiết lập định danh bản ghi mới.
     */
    private void createRoomType() {
        try {
            RoomType rt = roomTypeController.createRoomType(
                    txtRoomTypeName.getText(),
                    txtDailyRate.getText(),
                    txtMaxOccupancy.getText()
            );
            JOptionPane.showMessageDialog(this, "Đã khởi tạo thành công định danh Loại phòng: " + rt.getRoomTypeName());
            clearForm();
            loadTableData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi phát sinh dữ liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Kích hoạt luồng cập nhật thuộc tính cho bản ghi thông qua định danh khóa chính (ID).
     */
    private void updateRoomType() {
        try {
            if (selectedId == null) {
                JOptionPane.showMessageDialog(this, "Chưa xác định được đối tượng cần điều chỉnh. Vui lòng chọn dòng tương ứng.");
                return;
            }

            RoomType rt = roomTypeController.updateRoomType(
                    selectedId,
                    txtRoomTypeName.getText(),
                    txtDailyRate.getText(),
                    txtMaxOccupancy.getText()
            );
            JOptionPane.showMessageDialog(this, "Tiến trình cập nhật thuộc tính thành công.");
            clearForm();
            loadTableData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi thao tác cập nhật", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Khởi tạo quá trình đánh giá quyền ràng buộc bảo mật dữ liệu
     * và phát lệnh thu hồi vĩnh viễn (Delete) bản ghi.
     */
    private void deleteRoomType() {
        try {
            if (selectedId == null) {
                JOptionPane.showMessageDialog(this, "Chưa xác định được đối tượng. Vui lòng chọn dòng tương ứng.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Hành động này sẽ làm mất mát dữ liệu vĩnh viễn. Có tiếp tục không?", "Cảnh báo Bảo mật", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                roomTypeController.deleteRoomType(selectedId);
                JOptionPane.showMessageDialog(this, "Tiến trình xóa dữ liệu hoàn tất.");
                clearForm();
                loadTableData();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không thể tiến hành hủy dữ liệu. Đối tượng đang tồn tại tham chiếu ràng buộc ở các phân hệ khác.", "Lỗi Tính Toàn Vẹn CSDL", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Phục hồi trạng thái mặc định của vùng nhập liệu, khởi tạo lại các biến tham số hệ thống.
     */
    private void clearForm() {
        selectedId = null;
        txtId.setText("");
        txtRoomTypeName.setText("");
        txtDailyRate.setText("0");
        txtMaxOccupancy.setText("2");
        txtSearch.setText("");
        tblRoomTypes.clearSelection();
    }
}
package com.example.hotelmis.view;

import com.example.hotelmis.controller.RoomController;
import com.example.hotelmis.model.entity.Room;
import com.example.hotelmis.model.entity.RoomType;
import com.example.hotelmis.model.enumtype.RoomStatus;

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
 * Lớp giao diện RoomManagementPanel.
 * Chức năng: Quản lý danh sách và trạng thái các phòng thực tế của hệ thống khách sạn.
 * Cung cấp luồng giao tiếp tương tác dữ liệu (CRUD), bộ lọc tìm kiếm và phân trang hiển thị.
 */
public class RoomManagementPanel extends JPanel {
    private final RoomController roomController;

    // Các thành phần giao diện nhập liệu (Form Components)
    private JTextField txtId, txtRoomNumber, txtSearch;
    private JComboBox<RoomType> cboRoomType;
    private JComboBox<String> cboStatus;

    // Các thành phần giao diện bảng và phân trang (Table Components)
    private JTable tblRooms;
    private DefaultTableModel tableModel;
    private JPanel paginationPanel;

    // Biến trạng thái lưu trữ khóa chính của bản ghi đang được thao tác
    private Long selectedRoomId;

    // Các thông số điều khiển thuật toán phân trang
    private List<Room> allRoomsList = new ArrayList<>();
    private String currentSearchKeyword = "";
    private int currentPage = 1;
    private int rowsPerPage = 12; // Cấu hình số lượng bản ghi tối đa trên một trang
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
     * Constructor khởi tạo toàn bộ cấu trúc giao diện và nạp dữ liệu định tuyến.
     * @param roomController Controller định tuyến xử lý nghiệp vụ cho thực thể Room
     */
    public RoomManagementPanel(RoomController roomController) {
        this.roomController = roomController;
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

        JLabel lblHeader = new JLabel("Quản lý phòng (Rooms)");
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
     * Áp dụng GridLayout để tổ chức các trường dữ liệu theo lưới 1 hàng x 4 cột.
     * @return JPanel chứa cấu trúc Form nhập liệu và khối điều khiển
     */
    private JPanel buildFormCard() {
        JPanel cardPanel = new JPanel(new BorderLayout(5, 5));
        cardPanel.setBackground(COLOR_CARD_BG);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                new EmptyBorder(10, 15, 10, 15)
        ));

        JPanel inputPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        inputPanel.setBackground(COLOR_CARD_BG);

        // Khởi tạo và cấu hình các trường nhập liệu
        txtId = createStyledTextField();
        txtId.setEditable(false);
        txtId.setBackground(new Color(240, 240, 240));

        txtRoomNumber = createStyledTextField();
        cboRoomType = new JComboBox<>();
        cboStatus = new JComboBox<>(new String[]{
                RoomStatus.AVAILABLE.name(),
                RoomStatus.OCCUPIED.name(),
                RoomStatus.CLEANING.name(),
                RoomStatus.MAINTENANCE.name()
        });

        styleComboBox(cboRoomType);
        styleComboBox(cboStatus);

        // Phân bổ các Component vào cấu trúc lưới
        inputPanel.add(createInputGroup("ID (Tự động)", txtId));
        inputPanel.add(createInputGroup("Số phòng", txtRoomNumber));
        inputPanel.add(createInputGroup("Loại phòng", cboRoomType));
        inputPanel.add(createInputGroup("Trạng thái", cboStatus));

        cardPanel.add(inputPanel, BorderLayout.CENTER);

        // Khởi tạo vùng chứa các nút tác vụ nghiệp vụ
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(COLOR_CARD_BG);

        JButton btnAdd = createStyledButton("Thêm", COLOR_SUCCESS, Color.WHITE);
        JButton btnUpdate = createStyledButton("Cập nhật", COLOR_PRIMARY, Color.WHITE);
        JButton btnDelete = createStyledButton("Xóa", COLOR_DANGER, Color.WHITE);
        JButton btnRefresh = createStyledButton("Làm mới", new Color(108, 117, 125), Color.WHITE);

        // Đăng ký luồng sự kiện cho các tác vụ
        btnAdd.addActionListener(e -> createRoom());
        btnUpdate.addActionListener(e -> updateRoom());
        btnDelete.addActionListener(e -> deleteRoom());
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
     * Khởi tạo khu vực hiển thị bảng dữ liệu tổng hợp, thanh tìm kiếm và bộ điều hướng phân trang.
     * @return JPanel chứa hệ thống lưới dữ liệu và các công cụ bổ trợ
     */
    private JPanel buildTableCard() {
        JPanel cardPanel = new JPanel(new BorderLayout(5, 5));
        cardPanel.setBackground(COLOR_CARD_BG);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                new EmptyBorder(10, 10, 10, 10)
        ));

        // Thiết lập khu vực thanh công cụ tìm kiếm
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setBackground(COLOR_CARD_BG);

        JLabel lblSearch = new JLabel("Lọc theo Số phòng:");
        lblSearch.setFont(FONT_BOLD);
        txtSearch = createStyledTextField();
        txtSearch.setPreferredSize(new Dimension(250, 30));

        JButton btnSearch = createStyledButton("Tìm kiếm", COLOR_PRIMARY, Color.WHITE);

        toolbar.add(lblSearch);
        toolbar.add(txtSearch);
        toolbar.add(btnSearch);

        cardPanel.add(toolbar, BorderLayout.NORTH);

        // Khởi tạo và định dạng JTable
        String[] columns = {"ID", "Số phòng", "Loại phòng", "Giá ngày", "Sức chứa", "Trạng thái"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        tblRooms = new JTable(tableModel);
        tblRooms.setFont(FONT_REGULAR);
        tblRooms.setRowHeight(30);

        tblRooms.setPreferredScrollableViewportSize(new Dimension(800, 30 * rowsPerPage));
        tblRooms.setShowVerticalLines(false);
        tblRooms.setGridColor(new Color(235, 235, 235));
        tblRooms.setSelectionBackground(new Color(226, 240, 255));
        tblRooms.setSelectionForeground(Color.BLACK);

        JTableHeader header = tblRooms.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(new Color(248, 249, 250));
        header.setForeground(new Color(51, 51, 51));
        header.setPreferredSize(new Dimension(100, 35));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < tblRooms.getColumnCount(); i++) {
            tblRooms.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Đăng ký bộ lắng nghe sự kiện đồng bộ dữ liệu thao tác lên Form
        tblRooms.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblRooms.getSelectedRow() != -1) {
                fillFormFromSelectedRow();
            }
        });

        // Xử lý bộ lọc tìm kiếm
        btnSearch.addActionListener(e -> {
            currentSearchKeyword = txtSearch.getText().trim().toLowerCase();
            currentPage = 1;
            loadTableData();
        });

        JScrollPane scrollPane = new JScrollPane(tblRooms);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(COLOR_CARD_BG);

        cardPanel.add(scrollPane, BorderLayout.CENTER);

        // Thiết lập bộ chứa các nút phân trang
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
     * @param labelText Tiêu đề định danh cho trường dữ liệu
     * @param component Thành phần giao diện cần ghép nối (TextField, ComboBox...)
     * @return JPanel chứa khối giao diện đã được định dạng layout tĩnh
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
     * và phông chữ được thiết kế theo cấu trúc Flat UI của hệ thống.
     * @return JTextField đã được tinh chỉnh thông số giao diện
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
     * bao gồm việc loại bỏ giao diện hệ điều hành và bổ sung bộ lắng nghe thay đổi nền khi Hover.
     * @param text Nội dung văn bản định hướng trên nút
     * @param bgColor Màu nền tĩnh của đối tượng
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
     * Tự động thay đổi định dạng hiển thị dựa trên trạng thái kích hoạt (Active).
     * @param text Chỉ mục trang hoặc ký hiệu điều hướng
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
     * Trích xuất thông tin chi tiết từ bản ghi đang được chọn trên lưới (JTable)
     * và thực hiện quy trình nội suy ngược vào các trường nhập liệu của Form.
     */
    private void fillFormFromSelectedRow() {
        int row = tblRooms.getSelectedRow();
        if (row == -1) return;

        selectedRoomId = Long.valueOf(tableModel.getValueAt(row, 0).toString());
        txtId.setText(String.valueOf(selectedRoomId));
        txtRoomNumber.setText(String.valueOf(tableModel.getValueAt(row, 1)));

        String typeName = String.valueOf(tableModel.getValueAt(row, 2));
        String status = String.valueOf(tableModel.getValueAt(row, 5));

        for (int i = 0; i < cboRoomType.getItemCount(); i++) {
            if (cboRoomType.getItemAt(i).getRoomTypeName().equals(typeName)) {
                cboRoomType.setSelectedIndex(i);
                break;
            }
        }

        cboStatus.setSelectedItem(status);
    }

    /**
     * Truy xuất và nạp danh sách cấu hình phân loại phòng (RoomType) vào ComboBox.
     */
    private void loadComboBoxData() {
        cboRoomType.removeAllItems();
        for (RoomType type : roomController.getAllRoomTypes()) {
            cboRoomType.addItem(type);
        }
    }

    /**
     * Tiến trình đồng bộ hóa dữ liệu hiển thị: Truy vấn toàn bộ bản ghi,
     * áp dụng tham số tìm kiếm, thực thi chia cắt mảng dữ liệu theo quy mô trang
     * và cập nhật mô hình dữ liệu (Data Model) của JTable.
     */
    private void loadTableData() {
        allRoomsList = roomController.getAllRooms();

        List<Room> filteredList = allRoomsList;
        if (!currentSearchKeyword.isEmpty()) {
            filteredList = allRoomsList.stream()
                    .filter(r -> r.getRoomNumber().toLowerCase().contains(currentSearchKeyword))
                    .collect(Collectors.toList());
        }

        int totalRows = filteredList.size();
        totalPages = (int) Math.ceil((double) totalRows / rowsPerPage);

        if (totalPages == 0) totalPages = 1;
        if (currentPage > totalPages) currentPage = totalPages;

        int startIndex = (currentPage - 1) * rowsPerPage;
        int endIndex = Math.min(startIndex + rowsPerPage, totalRows);
        List<Room> pageList = filteredList.subList(startIndex, endIndex);

        tableModel.setRowCount(0);
        for (Room r : pageList) {
            tableModel.addRow(new Object[]{
                    r.getId(),
                    r.getRoomNumber(),
                    r.getRoomType().getRoomTypeName(),
                    r.getRoomType().getDailyRate(),
                    r.getRoomType().getMaxOccupancy(),
                    r.getStatus() != null ? r.getStatus().name() : ""
            });
        }

        renderPaginationUI();
    }

    /**
     * Thuật toán phân bổ và kết xuất hệ thống nút điều hướng (Pagination UI)
     * dựa trên quy mô dữ liệu và chỉ số trang hiện tại.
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
     * Tiếp nhận dữ liệu khởi tạo từ giao diện và yêu cầu hệ thống định tuyến (Controller)
     * lưu trữ thông tin thực thể Phòng mới vào CSDL.
     */
    private void createRoom() {
        try {
            RoomType selectedType = (RoomType) cboRoomType.getSelectedItem();
            if (selectedType == null) throw new IllegalArgumentException("Vui lòng chọn Loại phòng hợp lệ.");

            Room room = roomController.createRoom(
                    txtRoomNumber.getText(),
                    selectedType.getId(),
                    cboStatus.getSelectedItem().toString()
            );
            JOptionPane.showMessageDialog(this, "Thêm phòng thành công: " + room.getRoomNumber());
            clearForm();
            loadTableData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi thao tác", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Thu thập các luồng thay đổi trên giao diện Form và chuyển giao cho Controller
     * để ghi nhận bản vá cập nhật cho bản ghi đang chọn.
     */
    private void updateRoom() {
        try {
            if (selectedRoomId == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn phòng cần cập nhật.");
                return;
            }
            RoomType selectedType = (RoomType) cboRoomType.getSelectedItem();

            Room room = roomController.updateRoom(
                    selectedRoomId,
                    txtRoomNumber.getText(),
                    selectedType.getId(),
                    cboStatus.getSelectedItem().toString()
            );
            JOptionPane.showMessageDialog(this, "Cập nhật thành công: " + room.getRoomNumber());
            clearForm();
            loadTableData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi cập nhật", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Xác thực phân quyền cảnh báo và phát lệnh xóa cứng bản ghi thông qua Controller.
     */
    private void deleteRoom() {
        try {
            if (selectedRoomId == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn phòng cần xóa.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Hành động này không thể hoàn tác. Bạn có chắc chắn xóa phòng này?", "Cảnh báo bảo mật", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                roomController.deleteRoom(selectedRoomId);
                JOptionPane.showMessageDialog(this, "Xóa bản ghi thành công.");
                clearForm();
                loadTableData();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không thể xóa: Phòng này đang chứa các luồng dữ liệu giao dịch trong hệ thống.", "Lỗi Ràng Buộc", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Giải phóng biến trạng thái của bản ghi, làm sạch dữ liệu hiển thị
     * để tái lập chu trình sống ban đầu của đối tượng Form nhập liệu.
     */
    private void clearForm() {
        selectedRoomId = null;
        txtId.setText("");
        txtRoomNumber.setText("");

        if (cboRoomType.getItemCount() > 0) cboRoomType.setSelectedIndex(0);
        cboStatus.setSelectedIndex(0);

        txtSearch.setText("");
        tblRooms.clearSelection();
    }
}
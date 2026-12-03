package com.example.hotelmis.view;

import com.example.hotelmis.controller.BookingDetailController;
import com.example.hotelmis.model.entity.Booking;
import com.example.hotelmis.model.entity.BookingDetail;
import com.example.hotelmis.model.entity.Room;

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
 * Lớp giao diện BookingDetailManagementPanel.
 * Chức năng: Hiển thị và quản lý chi tiết các đơn đặt phòng (gắn phòng cụ thể vào đơn đặt).
 * Hỗ trợ các thao tác CRUD (Thêm, Cập nhật, Xóa), tìm kiếm nhanh và phân trang dữ liệu.
 */
public class BookingDetailManagementPanel extends JPanel {
    private final BookingDetailController detailController;

    // Các thành phần UI (User Interface)
    private JComboBox<Booking> cboBooking;
    private JComboBox<Room> cboRoom;
    private JTextField txtCheckIn, txtCheckOut, txtSearchBooking;
    private JTable tblDetails;
    private DefaultTableModel tableModel;
    private JPanel paginationPanel;

    // Trạng thái (State) lưu trữ ID của bản ghi đang được chọn trên bảng
    private Long selectedBookingId, selectedRoomId;

    // Các biến phục vụ tính năng lọc dữ liệu và phân trang
    private List<BookingDetail> allDetailsList = new ArrayList<>(); // Bộ nhớ đệm chứa toàn bộ dữ liệu
    private String currentSearchKeyword = "";                       // Từ khóa tìm kiếm hiện tại
    private int currentPage = 1;                                    // Vị trí trang hiện hành
    private int rowsPerPage = 12;                                   // Số lượng bản ghi tối đa hiển thị trên 1 trang
    private int totalPages = 1;                                     // Tổng số trang tính toán được

    // Khai báo các hằng số cấu hình màu sắc và font chữ cho toàn bộ giao diện
    private final Color COLOR_BACKGROUND = new Color(244, 246, 248);
    private final Color COLOR_CARD_BG = Color.WHITE;
    private final Color COLOR_PRIMARY = new Color(0, 123, 255);
    private final Color COLOR_SUCCESS = new Color(40, 167, 69);
    private final Color COLOR_DANGER = new Color(220, 53, 69);
    private final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    /**
     * Constructor khởi tạo giao diện.
     * @param detailController Controller xử lý logic nghiệp vụ
     */
    public BookingDetailManagementPanel(BookingDetailController detailController) {
        this.detailController = detailController;
        initComponents();
        loadComboBoxData();
        loadTableData();
    }

    /**
     * Khởi tạo cấu trúc layout tổng thể của màn hình.
     * Bao gồm phần Header và khu vực Content chính.
     */
    private void initComponents() {
        setBackground(COLOR_BACKGROUND);
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel lblHeader = new JLabel("Chi tiết đơn đặt phòng");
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
     * Dựng Card chứa Form nhập liệu và các nút chức năng thao tác dữ liệu.
     * Sử dụng GridLayout(1, 4) để hiển thị 4 trường dữ liệu trên cùng một hàng ngang.
     */
    private JPanel buildFormCard() {
        JPanel cardPanel = new JPanel(new BorderLayout(5, 5));
        cardPanel.setBackground(COLOR_CARD_BG);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                new EmptyBorder(10, 15, 10, 15)
        ));

        // Khởi tạo vùng nhập liệu
        JPanel inputPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        inputPanel.setBackground(COLOR_CARD_BG);

        cboBooking = new JComboBox<>();
        cboRoom = new JComboBox<>();
        txtCheckIn = createStyledTextField();
        txtCheckOut = createStyledTextField();

        styleComboBox(cboBooking);
        styleComboBox(cboRoom);

        inputPanel.add(createInputGroup("Đơn đặt phòng", cboBooking));
        inputPanel.add(createInputGroup("Phòng", cboRoom));
        inputPanel.add(createInputGroup("Check-in Thực tế", txtCheckIn));
        inputPanel.add(createInputGroup("Check-out Thực tế", txtCheckOut));

        cardPanel.add(inputPanel, BorderLayout.CENTER);

        // Khởi tạo vùng nút bấm chức năng (đặt bên phải)
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(COLOR_CARD_BG);

        JButton btnAdd = createStyledButton("Thêm", COLOR_SUCCESS, Color.WHITE);
        JButton btnUpdate = createStyledButton("Cập nhật", COLOR_PRIMARY, Color.WHITE);
        JButton btnDelete = createStyledButton("Xóa", COLOR_DANGER, Color.WHITE);
        JButton btnRefresh = createStyledButton("Làm mới", new Color(108, 117, 125), Color.WHITE);

        // Gắn các trình lắng nghe sự kiện thao tác dữ liệu cho các nút
        btnAdd.addActionListener(e -> createDetail());
        btnUpdate.addActionListener(e -> updateDetail());
        btnDelete.addActionListener(e -> deleteDetail());
        btnRefresh.addActionListener(e -> {
            clearForm();
            currentSearchKeyword = "";
            txtSearchBooking.setText("");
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

        JLabel lblSearch = new JLabel("Lọc theo Mã Đơn:");
        lblSearch.setFont(FONT_BOLD);
        txtSearchBooking = createStyledTextField();
        txtSearchBooking.setPreferredSize(new Dimension(200, 30));

        JButton btnSearch = createStyledButton("Tìm kiếm", COLOR_PRIMARY, Color.WHITE);

        toolbar.add(lblSearch);
        toolbar.add(txtSearchBooking);
        toolbar.add(btnSearch);

        cardPanel.add(toolbar, BorderLayout.NORTH);

        // Khởi tạo Bảng dữ liệu (JTable) với cấu hình Model chỉ đọc (Read-only)
        String[] columns = {"Mã Đơn Đặt", "Số Phòng", "Check-in Thực tế", "Check-out Thực tế", "Booking ID", "Room ID"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tblDetails = new JTable(tableModel);
        tblDetails.setFont(FONT_REGULAR);
        tblDetails.setRowHeight(30);

        // Cố định chiều cao vùng cuộn để bảng luôn hiển thị đủ số dòng đã cấu hình
        tblDetails.setPreferredScrollableViewportSize(new Dimension(800, 30 * rowsPerPage));
        tblDetails.setShowVerticalLines(false);
        tblDetails.setGridColor(new Color(235, 235, 235));
        tblDetails.setSelectionBackground(new Color(226, 240, 255));
        tblDetails.setSelectionForeground(Color.BLACK);

        // Cấu hình hiển thị tiêu đề các cột của bảng
        JTableHeader header = tblDetails.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(new Color(248, 249, 250));
        header.setForeground(new Color(51, 51, 51));
        header.setPreferredSize(new Dimension(100, 35));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)));

        // Căn giữa toàn bộ nội dung trong bảng
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < tblDetails.getColumnCount(); i++) {
            tblDetails.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Ẩn các cột chứa ID khóa chính/ngoại (Chỉ dùng cho logic ngầm)
        tblDetails.getColumnModel().getColumn(4).setMinWidth(0);
        tblDetails.getColumnModel().getColumn(4).setMaxWidth(0);
        tblDetails.getColumnModel().getColumn(5).setMinWidth(0);
        tblDetails.getColumnModel().getColumn(5).setMaxWidth(0);

        // Lắng nghe sự kiện người dùng chọn 1 bản ghi trên bảng để đẩy dữ liệu ngược lên Form
        tblDetails.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblDetails.getSelectedRow() != -1) {
                fillFormFromSelectedRow();
            }
        });

        // Xử lý sự kiện tìm kiếm: Lấy text từ ô nhập liệu và yêu cầu tải lại bảng
        btnSearch.addActionListener(e -> {
            currentSearchKeyword = txtSearchBooking.getText().trim().toLowerCase();
            currentPage = 1; // Khởi tạo lại trạng thái trang về 1 khi bắt đầu tìm kiếm mới
            loadTableData();
        });

        JScrollPane scrollPane = new JScrollPane(tblDetails);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(COLOR_CARD_BG);

        cardPanel.add(scrollPane, BorderLayout.CENTER);

        // Vùng chứa các nút phân trang (Được render động trong hàm renderPaginationUI)
        paginationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        paginationPanel.setBackground(COLOR_CARD_BG);
        cardPanel.add(paginationPanel, BorderLayout.SOUTH);

        return cardPanel;
    }

    // ==========================================
    // KHỐI HÀM KHỞI TẠO VÀ CẤU HÌNH GIAO DIỆN (UI HELPERS)
    // ==========================================

    /**
     * Nhóm một Label (Tiêu đề) và một trường nhập liệu vào chung một Panel.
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
     * Cấu hình giao diện và kích thước cho thành phần ComboBox.
     */
    private void styleComboBox(JComboBox<?> cbo) {
        cbo.setFont(FONT_REGULAR);
        cbo.setPreferredSize(new Dimension(150, 30));
        cbo.setBackground(Color.WHITE);
    }

    /**
     * Khởi tạo các nút chức năng chính (Thêm, Cập nhật, Xóa)
     * với thiết kế phẳng và loại bỏ giao diện hệ điều hành mặc định.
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

        // Thêm hiệu ứng thay đổi màu nền khi di chuột (Hover effect)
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
     * Khởi tạo các nút phân trang nhỏ gọn, hỗ trợ hiển thị trạng thái đang chọn (Active).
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
     * Lấy dữ liệu từ bản ghi đang được chọn trên JTable và hiển thị lên các ô nhập liệu tương ứng.
     */
    private void fillFormFromSelectedRow() {
        int viewRow = tblDetails.getSelectedRow();
        if (viewRow == -1) return;

        int modelRow = viewRow;

        // Truy xuất ID khóa từ các cột bị ẩn
        selectedBookingId = Long.valueOf(tableModel.getValueAt(modelRow, 4).toString());
        selectedRoomId = Long.valueOf(tableModel.getValueAt(modelRow, 5).toString());

        String checkIn = String.valueOf(tableModel.getValueAt(modelRow, 2));
        String checkOut = String.valueOf(tableModel.getValueAt(modelRow, 3));

        txtCheckIn.setText(checkIn.equals("Chưa Check-in") ? "" : checkIn);
        txtCheckOut.setText(checkOut.equals("Chưa Check-out") ? "" : checkOut);

        // Khớp ID với danh sách trong ComboBox để thiết lập trạng thái chọn
        for (int i = 0; i < cboBooking.getItemCount(); i++) {
            if (cboBooking.getItemAt(i).getId().equals(selectedBookingId)) {
                cboBooking.setSelectedIndex(i); break;
            }
        }
        for (int i = 0; i < cboRoom.getItemCount(); i++) {
            if (cboRoom.getItemAt(i).getId().equals(selectedRoomId)) {
                cboRoom.setSelectedIndex(i); break;
            }
        }

        // Khóa trường dữ liệu khóa (Primary Key) không cho phép chỉnh sửa
        cboBooking.setEnabled(false);
        cboRoom.setEnabled(false);
    }

    /**
     * Truy xuất dữ liệu từ Controller để đổ vào các mục chọn của ComboBox.
     */
    private void loadComboBoxData() {
        cboBooking.removeAllItems();
        cboRoom.removeAllItems();
        detailController.getAllBookings().forEach(cboBooking::addItem);
        detailController.getAllRooms().forEach(cboRoom::addItem);
    }

    /**
     * Quy trình chính để nạp dữ liệu lên Bảng.
     * Thực hiện tuần tự các bước: Lấy dữ liệu -> Lọc (Tìm kiếm) -> Tính toán phân trang -> Cập nhật View.
     */
    private void loadTableData() {
        allDetailsList = detailController.getAllDetails();

        // 1. Áp dụng bộ lọc tìm kiếm (Nếu có từ khóa)
        List<BookingDetail> filteredList = allDetailsList;
        if (!currentSearchKeyword.isEmpty()) {
            filteredList = allDetailsList.stream()
                    .filter(d -> d.getBooking().getBookingCode().toLowerCase().contains(currentSearchKeyword))
                    .collect(Collectors.toList());
        }

        // 2. Tính toán các thông số phân trang
        int totalRows = filteredList.size();
        totalPages = (int) Math.ceil((double) totalRows / rowsPerPage);

        if (totalPages == 0) totalPages = 1;
        if (currentPage > totalPages) currentPage = totalPages;

        // 3. Trích xuất mảng dữ liệu con (Sublist) tương ứng với trang hiện tại
        int startIndex = (currentPage - 1) * rowsPerPage;
        int endIndex = Math.min(startIndex + rowsPerPage, totalRows);
        List<BookingDetail> pageList = filteredList.subList(startIndex, endIndex);

        // 4. Cập nhật Model dữ liệu của JTable
        tableModel.setRowCount(0);
        DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (BookingDetail d : pageList) {
            tableModel.addRow(new Object[]{
                    d.getBooking().getBookingCode(),
                    d.getRoom().getRoomNumber(),
                    d.getActualCheckInDate() != null ? d.getActualCheckInDate().format(f) : "Chưa Check-in",
                    d.getActualCheckOutDate() != null ? d.getActualCheckOutDate().format(f) : "Chưa Check-out",
                    d.getBooking().getId(),
                    d.getRoom().getId()
            });
        }

        // 5. Cập nhật lại giao diện thanh phân trang
        renderPaginationUI();
    }

    /**
     * Vẽ lại danh sách các nút phân trang dựa vào tổng số trang và vị trí trang hiện tại.
     */
    private void renderPaginationUI() {
        paginationPanel.removeAll();

        // Khởi tạo nút Lùi (Trang trước)
        JButton btnPrev = createPageButton("<", false);
        btnPrev.setEnabled(currentPage > 1);
        btnPrev.addActionListener(e -> {
            currentPage--;
            loadTableData();
        });
        paginationPanel.add(btnPrev);

        // Khởi tạo các nút số đại diện cho từng trang
        for (int i = 1; i <= totalPages; i++) {
            final int pageNumber = i;
            JButton btnPage = createPageButton(String.valueOf(i), i == currentPage);

            btnPage.addActionListener(e -> {
                currentPage = pageNumber;
                loadTableData();
            });
            paginationPanel.add(btnPage);
        }

        // Khởi tạo nút Tiến (Trang sau)
        JButton btnNext = createPageButton(">", false);
        btnNext.setEnabled(currentPage < totalPages);
        btnNext.addActionListener(e -> {
            currentPage++;
            loadTableData();
        });
        paginationPanel.add(btnNext);

        // Kích hoạt render lại giao diện Component
        paginationPanel.revalidate();
        paginationPanel.repaint();
    }

    /**
     * Thu thập dữ liệu từ Form và gọi Controller xử lý lưu bản ghi mới.
     */
    private void createDetail() {
        try {
            Booking b = (Booking) cboBooking.getSelectedItem();
            Room r = (Room) cboRoom.getSelectedItem();
            detailController.createDetail(b.getId(), r.getId(), txtCheckIn.getText(), txtCheckOut.getText());
            JOptionPane.showMessageDialog(this, "Thêm thành công!");
            clearForm();
            loadTableData();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", 0); }
    }

    /**
     * Gửi yêu cầu cập nhật bản ghi đang được chọn thông qua Controller.
     */
    private void updateDetail() {
        try {
            if (selectedBookingId == null) return;
            detailController.updateDetail(selectedBookingId, selectedRoomId, txtCheckIn.getText(), txtCheckOut.getText());
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            clearForm();
            loadTableData();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", 0); }
    }

    /**
     * Xác nhận và gửi yêu cầu xóa bản ghi đang được chọn.
     */
    private void deleteDetail() {
        if (selectedBookingId == null) return;
        if (JOptionPane.showConfirmDialog(this, "Xác nhận xóa?", "Xác nhận", JOptionPane.YES_NO_OPTION) == 0) {
            detailController.deleteDetail(selectedBookingId, selectedRoomId);
            clearForm();
            loadTableData();
        }
    }

    /**
     * Xóa các dữ liệu đang nhập trên Form và reset trạng thái chọn (Selection State).
     */
    private void clearForm() {
        selectedBookingId = null; selectedRoomId = null;
        txtCheckIn.setText(""); txtCheckOut.setText("");
        cboBooking.setEnabled(true); cboRoom.setEnabled(true);
        if (cboBooking.getItemCount() > 0) cboBooking.setSelectedIndex(0);
        if (cboRoom.getItemCount() > 0) cboRoom.setSelectedIndex(0);
        tblDetails.clearSelection();
    }
}
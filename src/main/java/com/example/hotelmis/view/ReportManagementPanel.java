package com.example.hotelmis.view;

import com.example.hotelmis.controller.ReportController;
import com.example.hotelmis.model.dto.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

/**
 * Lớp giao diện ReportManagementPanel.
 * Chức năng: Hiển thị phân hệ thống kê và báo cáo tổng hợp của hệ thống.
 * Tích hợp công cụ JFreeChart để trực quan hóa dữ liệu dưới dạng biểu đồ và
 * sử dụng JTabbedPane để phân luồng các hạng mục báo cáo.
 */
public class ReportManagementPanel extends JPanel {
    private final ReportController reportController;

    // Hệ thống hằng số cấu hình không gian màu sắc (Color Palette) chuẩn UI
    private static final Color COLOR_BG = new Color(244, 246, 248);
    private static final Color COLOR_PANEL_BG = Color.WHITE;
    private static final Color COLOR_TITLE = new Color(43, 54, 116);
    private static final Color COLOR_PRIMARY = new Color(0, 123, 255);
    private static final Color COLOR_ROW_EVEN = Color.WHITE;
    private static final Color COLOR_ROW_ODD = new Color(248, 249, 250);
    private static final Color COLOR_SELECTION = new Color(226, 240, 255);
    private static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 14);

    /**
     * Constructor khởi tạo cấu trúc tổng thể của màn hình phân tích dữ liệu.
     * @param reportController Controller cung cấp các luồng truy vấn dữ liệu thống kê
     */
    public ReportManagementPanel(ReportController reportController) {
        this.reportController = reportController;
        initComponents();
    }

    /**
     * Khởi tạo và liên kết các thành phần giao diện chính của hệ thống.
     * Thiết lập khu vực điều hướng dạng thẻ (Tabs) và gắn kết các biểu đồ báo cáo.
     */
    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(COLOR_BG);

        JLabel lblTitle = new JLabel("BÁO CÁO & THỐNG KÊ");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(COLOR_TITLE);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 20));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabs.setBackground(COLOR_BG);
        tabs.setOpaque(true);
        tabs.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        tabs.addTab("  Doanh thu theo Tháng  ", createMonthlyRevenuePanel());
        tabs.addTab("  Khách hàng VIP  ", createCustomerSpendingPanel());
        tabs.addTab("  Hiệu quả Hạng phòng  ", createRoomTypeRevenuePanel());
        tabs.addTab("  Thống kê Trạng thái  ", createStatusCountPanel());

        add(lblTitle, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    // ==========================================
    // KHỐI HÀM KHỞI TẠO LUỒNG DỮ LIỆU & GIAO DIỆN TỪNG PHÂN HỆ
    // ==========================================

    /**
     * Xây dựng phân hệ báo cáo Doanh thu theo tháng.
     * Kết hợp bảng số liệu chi tiết và biểu đồ cột (Bar Chart) dọc để đối chiếu chu kỳ.
     * @return JPanel chứa cấu trúc hiển thị doanh thu
     */
    private JPanel createMonthlyRevenuePanel() {
        String[] cols = {"Năm", "Tháng", "Tổng Doanh Thu (VND)"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        JFreeChart barChart = ChartFactory.createBarChart(
                "Biểu Đồ Doanh Thu Theo Tháng",
                "Tháng/Năm",
                "Doanh Thu (VND)",
                dataset,
                PlotOrientation.VERTICAL,
                false, true, false
        );

        ChartPanel chartPanel = new ChartPanel(barChart);
        chartPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        chartPanel.setBackground(Color.WHITE);

        JPanel panel = createGenericReportTab("Tải Báo Cáo Doanh Thu", model, () -> {
            model.setRowCount(0);
            dataset.clear();

            for (MonthlyRevenueDTO dto : reportController.getMonthlyRevenue()) {
                model.addRow(new Object[]{dto.year(), dto.month(), String.format("%,.0f", dto.totalRevenue())});
                String monthYear = dto.month() + "/" + dto.year();
                dataset.addValue(dto.totalRevenue(), "Doanh Thu", monthYear);
            }
        });

        Component scrollPane = ((BorderLayout) panel.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        panel.remove(scrollPane);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollPane, chartPanel);
        splitPane.setResizeWeight(0.4);
        splitPane.setDividerSize(5);
        splitPane.setBorder(null);

        panel.add(splitPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Xây dựng phân hệ thống kê khách hàng có tần suất chi tiêu cao (VIP).
     * @return JPanel chứa bảng dữ liệu định danh khách hàng và tổng ngân sách đã chi.
     */
    private JPanel createCustomerSpendingPanel() {
        String[] cols = {"CMND/CCCD", "Tên Khách Hàng", "Tổng Chi Tiêu (VND)"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);

        return createGenericReportTab("Tải Danh Sách KH VIP", model, () -> {
            model.setRowCount(0);
            for (CustomerSpendingDTO dto : reportController.getTopSpendingCustomers()) {
                model.addRow(new Object[]{dto.identityNumber(), dto.customerName(), String.format("%,.0f", dto.totalSpent())});
            }
        });
    }

    /**
     * Xây dựng phân hệ phân tích cấu trúc doanh thu dựa trên phân loại hạng phòng.
     * Tích hợp biểu đồ tròn (Pie Chart) thể hiện tỷ trọng doanh thu đóng góp.
     * @return JPanel phân chia hiển thị lưới dữ liệu và biểu đồ tròn.
     */
    private JPanel createRoomTypeRevenuePanel() {
        String[] cols = {"Loại Phòng", "Số Lần Đặt", "Doanh Thu Ước Tính (VND)"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);

        DefaultPieDataset dataset = new DefaultPieDataset();

        JFreeChart pieChart = ChartFactory.createPieChart(
                "Cơ Cấu Doanh Thu Theo Loại Phòng",
                dataset,
                true, true, false
        );
        ChartPanel chartPanel = new ChartPanel(pieChart);
        chartPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        chartPanel.setBackground(Color.WHITE);

        JPanel panel = createGenericReportTab("Tải Báo Cáo Loại Phòng", model, () -> {
            model.setRowCount(0);
            dataset.clear();

            for (RoomTypeRevenueDTO dto : reportController.getRoomTypeRevenue()) {
                model.addRow(new Object[]{dto.roomTypeName(), dto.totalBookings(), String.format("%,.0f", dto.generatedRevenue())});
                dataset.setValue(dto.roomTypeName(), dto.generatedRevenue());
            }
        });

        Component scrollPane = ((BorderLayout) panel.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        panel.remove(scrollPane);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollPane, chartPanel);
        splitPane.setResizeWeight(0.5);
        splitPane.setDividerSize(5);
        splitPane.setBorder(null);
        panel.add(splitPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Xây dựng phân hệ đo lường và đếm số lượng Đơn đặt phòng theo từng trạng thái cụ thể.
     * @return JPanel chứa bảng thống kê tổng lượng đơn.
     */
    private JPanel createStatusCountPanel() {
        String[] cols = {"Trạng Thái Đơn", "Số Lượng"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);

        return createGenericReportTab("Tải Thống Kê Trạng Thái", model, () -> {
            model.setRowCount(0);
            for (BookingStatusCountDTO dto : reportController.countBookingsByStatus()) {
                model.addRow(new Object[]{dto.status(), dto.totalBookings()});
            }
        });
    }

    // ==========================================
    // KHỐI HÀM CẤU TRÚC GIAO DIỆN CHUẨN (UI HELPERS)
    // ==========================================

    /**
     * Khởi tạo cấu trúc giao diện chuẩn cho một thẻ báo cáo (Report Tab).
     * Bao gồm vùng điều khiển tác vụ tải dữ liệu và vùng bảng lưới (Grid) hiển thị.
     * @param buttonText Nhãn định danh cho thao tác tải dữ liệu
     * @param model Cấu trúc dữ liệu (Data Model) liên kết với bảng
     * @param loadAction Khối lệnh thực thi logic truy vấn dữ liệu từ Controller
     * @return JPanel chứa giao diện báo cáo hoàn chỉnh
     */
    private JPanel createGenericReportTab(String buttonText, DefaultTableModel model, Runnable loadAction) {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(COLOR_PANEL_BG);

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 235, 245), 1),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JTable table = new JTable(model) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230, 235, 245), 1));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        actionPanel.setBackground(COLOR_PANEL_BG);
        actionPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

        JButton btnLoad = new JButton(buttonText);
        styleButton(btnLoad);
        btnLoad.addActionListener(e -> loadAction.run());

        actionPanel.add(btnLoad);

        panel.add(actionPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Cấu hình hiển thị hệ thống lưới bảng (JTable) đáp ứng tiêu chuẩn giao diện người dùng.
     * Thiết lập chiều cao dòng, ẩn viền dọc, áp dụng dải màu xen kẽ (Zebra-striping) và màu vùng chọn.
     * @param table Đối tượng JTable cần tinh chỉnh hiển thị
     */
    private void styleTable(JTable table) {
        table.setRowHeight(40);
        table.setFont(FONT_REGULAR);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(240, 240, 240));
        table.setFillsViewportHeight(true);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? COLOR_ROW_EVEN : COLOR_ROW_ODD);
                    c.setForeground(new Color(50, 50, 50));
                } else {
                    c.setBackground(COLOR_SELECTION);
                    c.setForeground(Color.BLACK);
                }
                setBorder(new EmptyBorder(0, 15, 0, 15));
                return c;
            }
        });

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(COLOR_PRIMARY);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 45));
        header.setUI(new javax.swing.plaf.basic.BasicTableHeaderUI());

        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setBorder(new EmptyBorder(0, 15, 0, 15));
    }

    /**
     * Cấu hình và thiết lập phong cách thiết kế phẳng cho thành phần nút bấm (JButton).
     * Đăng ký bộ lắng nghe sự kiện chuột để xử lý hiệu ứng thay đổi độ sáng màu nền (Hover).
     * @param btn Đối tượng JButton cần tinh chỉnh hiển thị
     */
    private void styleButton(JButton btn) {
        btn.setFont(FONT_BOLD);
        btn.setBackground(COLOR_PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (btn.isEnabled()) btn.setBackground(COLOR_PRIMARY.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (btn.isEnabled()) btn.setBackground(COLOR_PRIMARY);
            }
        });
    }
}
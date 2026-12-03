package com.example.hotelmis.util;

import com.example.hotelmis.model.entity.Invoice;
import com.example.hotelmis.model.entity.Booking;
import com.example.hotelmis.model.entity.Customer;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import java.io.FileOutputStream;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;

public class InvoicePdfExporter {

    public static void exportToPdf(Invoice invoice, String destPath) throws Exception {
        Document document = new Document(PageSize.A4, 30, 30, 40, 40);
        PdfWriter.getInstance(document, new FileOutputStream(destPath));

        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, BaseColor.BLACK);
        Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.BLACK);
        Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 12, BaseColor.BLACK);
        Font italicFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 11, BaseColor.DARK_GRAY);

        // --- 1. HEADER ---
        Paragraph hotelName = new Paragraph("LUXURY HOTEL MIS", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16));
        Paragraph hotelAddress = new Paragraph("123 Nguyen Van Linh, Da Nang City | Tel: 0123-456-789", italicFont);
        hotelName.setAlignment(Element.ALIGN_CENTER);
        hotelAddress.setAlignment(Element.ALIGN_CENTER);
        document.add(hotelName);
        document.add(hotelAddress);
        document.add(new Paragraph("\n"));

        // --- 2. TIÊU ĐỀ ---
        Paragraph title = new Paragraph("INVOICE", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(20);
        document.add(title);

        // --- 3. THÔNG TIN CHUNG ---
        PdfPTable infoTable = new PdfPTable(2);
        infoTable.setWidthPercentage(100);
        infoTable.setWidths(new float[]{1.2f, 0.8f});

        // Lấy thông tin từ Entity của bạn
        Booking booking = invoice.getBooking();
        Customer customer = booking.getCustomer();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));

        // Xử lý dữ liệu khách hàng (Tránh Null)
        String customerName = (customer != null) ? customer.getFullName() : "Khach hang le";
        String customerId = (customer != null) ? customer.getIdentityNumber() : "N/A";

        // Cột Trái: Thông tin khách
        PdfPCell leftCell = new PdfPCell();
        leftCell.setBorder(Rectangle.NO_BORDER);
        leftCell.addElement(new Paragraph("Khach hang: " + customerName, boldFont));
        leftCell.addElement(new Paragraph("CMND/CCCD: " + customerId, normalFont));
        leftCell.addElement(new Paragraph("Ma Dat Phong: " + booking.getBookingCode(), normalFont));

        // Cột Phải: Thông tin hóa đơn
        PdfPCell rightCell = new PdfPCell();
        rightCell.setBorder(Rectangle.NO_BORDER);
        rightCell.setHorizontalAlignment(Element.ALIGN_RIGHT);

        Paragraph invNo = new Paragraph("So H.D: " + invoice.getInvoiceNo(), boldFont);
        invNo.setAlignment(Element.ALIGN_RIGHT);
        Paragraph invDate = new Paragraph("Ngay: " + (invoice.getInvoiceDate() != null ? invoice.getInvoiceDate().format(formatter) : "N/A"), normalFont);
        invDate.setAlignment(Element.ALIGN_RIGHT);
        Paragraph payMethod = new Paragraph("Thanh toan: " + (invoice.getPaymentMethod() != null ? invoice.getPaymentMethod().name() : "N/A"), normalFont);
        payMethod.setAlignment(Element.ALIGN_RIGHT);

        rightCell.addElement(invNo);
        rightCell.addElement(invDate);
        rightCell.addElement(payMethod);

        infoTable.addCell(leftCell);
        infoTable.addCell(rightCell);
        document.add(infoTable);
        document.add(new Paragraph("\n"));

        // --- 4. BẢNG CHI TIẾT ---
        PdfPTable itemTable = new PdfPTable(4);
        itemTable.setWidthPercentage(100);
        itemTable.setWidths(new float[]{0.8f, 4f, 2f, 2f});

        addTableHeader(itemTable, "STT", boldFont);
        addTableHeader(itemTable, "Mieu ta", boldFont);
        addTableHeader(itemTable, "So tien (VND)", boldFont);
        addTableHeader(itemTable, "Thanh tien (VND)", boldFont);

        // Lấy tiền cọc (Deposit Amount) đang lưu trong Booking của bạn
        double depositAmount = booking.getDepositAmount() != null ? booking.getDepositAmount().doubleValue() : 0.0;
        String formattedPrice = currencyFormat.format(depositAmount);

        addTableCell(itemTable, "1", Element.ALIGN_CENTER, normalFont);
        addTableCell(itemTable, "Tien coc (Deposit Amount)", Element.ALIGN_LEFT, normalFont);
        addTableCell(itemTable, formattedPrice, Element.ALIGN_RIGHT, normalFont);
        addTableCell(itemTable, formattedPrice, Element.ALIGN_RIGHT, normalFont);

        document.add(itemTable);

        // --- 5. TỔNG CỘNG ---
        PdfPTable totalTable = new PdfPTable(2);
        totalTable.setWidthPercentage(100);
        totalTable.setWidths(new float[]{6.8f, 2f});
        totalTable.setSpacingBefore(5);

        PdfPCell emptyCell = new PdfPCell(new Phrase(""));
        emptyCell.setBorder(Rectangle.NO_BORDER);

        PdfPCell totalTitleCell = new PdfPCell(new Phrase("TONG CONG:", boldFont));
        totalTitleCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        totalTitleCell.setBorder(Rectangle.NO_BORDER);

        PdfPCell totalValCell = new PdfPCell(new Phrase(formattedPrice, boldFont));
        totalValCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        totalValCell.setBorder(Rectangle.NO_BORDER);

        totalTable.addCell(emptyCell);
        totalTable.addCell(emptyCell);
        totalTable.addCell(totalTitleCell);
        totalTable.addCell(totalValCell);

        document.add(totalTable);

        // --- 6. CHỮ KÝ ---
        document.add(new Paragraph("\n\n"));
        PdfPTable signTable = new PdfPTable(2);
        signTable.setWidthPercentage(100);

        PdfPCell signLeft = new PdfPCell(new Phrase("Khach hang\n(Ky & Ghi ro ho ten)", boldFont));
        signLeft.setHorizontalAlignment(Element.ALIGN_CENTER);
        signLeft.setBorder(Rectangle.NO_BORDER);

        PdfPCell signRight = new PdfPCell(new Phrase("Thu ngan\n\n\n" + invoice.getCreatedByEmployee().getFullName(), boldFont));
        signRight.setHorizontalAlignment(Element.ALIGN_CENTER);
        signRight.setBorder(Rectangle.NO_BORDER);

        signTable.addCell(signLeft);
        signTable.addCell(signRight);
        document.add(signTable);

        document.close();
    }

    private static void addTableHeader(PdfPTable table, String headerTitle, Font font) {
        PdfPCell header = new PdfPCell(new Phrase(headerTitle, font));
        header.setBackgroundColor(new BaseColor(230, 230, 230));
        header.setHorizontalAlignment(Element.ALIGN_CENTER);
        header.setPaddingBottom(8);
        header.setPaddingTop(4);
        table.addCell(header);
    }

    private static void addTableCell(PdfPTable table, String text, int alignment, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(alignment);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPaddingBottom(6);
        cell.setPaddingTop(4);
        table.addCell(cell);
    }

    // Hàm 1: Tự động tạo thư mục và sinh đường dẫn file
    public static String getDefaultExportPath(Invoice invoice) throws Exception {
        // Lấy đường dẫn gốc của project hiện tại
        String projectRoot = System.getProperty("user.dir");

        // Kết hợp với tên thư mục bạn muốn lưu (vd: "invoicePDF")
        // File.separator giúp chạy đúng trên cả Windows (\) và Linux/macOS (/)
        String folderName = "invoicePDF";
        Path folderPath = Paths.get(projectRoot, folderName);

        // Tạo thư mục nếu chưa có
        if (!Files.exists(folderPath)) {
            Files.createDirectories(folderPath);
        }

        // Tạo tên file
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String invoiceNo = (invoice.getInvoiceNo() != null && !invoice.getInvoiceNo().isEmpty())
                ? invoice.getInvoiceNo()
                : "KhongSo";
        String fileName = "HoaDon_" + invoiceNo + "_" + timestamp + ".pdf";

        return folderPath.resolve(fileName).toAbsolutePath().toString();
    }

    // Hàm 2: Xuất PDF không cần truyền đường dẫn (Tự động lấy)
    public static String exportToPdfAuto(Invoice invoice) throws Exception {
        String destPath = getDefaultExportPath(invoice);
        exportToPdf(invoice, destPath); // Gọi lại hàm gốc của bạn
        return destPath; // Trả về đường dẫn để hiển thị thông báo
    }

}
# HotelMIS – Hệ thống Quản lý Khách sạn (Hotel Management System)

## Tài khoản & Mật khẩu Test

### Đăng nhập ứng dụng
- **Tên đăng nhập:** `admin`
- **Mật khẩu:** `123`

> Lưu ý: Thông tin đăng nhập được cấu hình tại `src/main/java/com/example/hotelmis/view/LoginDialog.java`.

### Cấu hình Cơ sở dữ liệu (MySQL)
- **URL:** `jdbc:mysql://localhost:3306/hotel_management_system`
- **User:** `root`
- **Password:** `4Nhan4Bang16@`

> Có thể thay đổi thông số kết nối tại `src/main/resources/META-INF/persistence.xml`.

---

## Giới thiệu dự án

**HotelMIS** là ứng dụng desktop quản lý nghiệp vụ khách sạn viết bằng **Java 17** và **Java Swing**, sử dụng **Hibernate ORM (JPA 3.2)** để làm việc với cơ sở dữ liệu **MySQL** chuẩn hóa 3NF.

Dự án được tổ chức theo **kiến trúc 3 lớp** (`DAO` → `Service` → `Controller` → `View`) kết hợp tiêm phụ thuộc thủ công (Manual Dependency Injection) tại `AppLauncher`.

---

## Công nghệ sử dụng

- **Ngôn ngữ & Nền tảng:** Java 17, Java Swing, Maven
- **ORM & Database:** Hibernate ORM `7.3.0.Final`, Jakarta Persistence `3.2.0`, MySQL (`mysql-connector-j 8.3.0`)
- **Xuất báo cáo & Biểu đồ:**
  - `iTextPDF 5.5.13.3` (Xuất hóa đơn PDF khổ A4)
  - `JFreeChart 1.5.3` (Biểu đồ thống kê doanh thu & đặt phòng)
- **Logging:** `SLF4J Simple 2.0.17`

---

## Chức năng chính

1. **Quản lý Nhân sự & Khách hàng**
   - Quản lý Chức vụ (`Role`) và lương cơ bản.
   - Quản lý Nhân viên (`Employee`) gắn với chức vụ và trạng thái hoạt động.
   - Quản lý thông tin Khách hàng (`Customer`).
2. **Quản lý Cơ sở vật chất & Dịch vụ**
   - Quản lý Loại phòng (`RoomType`), đơn giá ngày và sức chứa tối đa.
   - Quản lý Phòng (`Room`) và theo dõi trạng thái (`AVAILABLE`, `OCCUPIED`, `CLEANING`, `MAINTENANCE`).
   - Quản lý Dịch vụ khách sạn (`HotelService`).
3. **Quản lý Đặt phòng, Lưu trú & Thanh toán**
   - Quản lý Đơn đặt phòng (`Booking`) với các trạng thái (`CONFIRMED`, `CHECKED_IN`, `COMPLETED`, `CANCELLED`).
   - Quản lý Chi tiết đặt phòng (`BookingDetail`) cho nhiều phòng, thời gian Check-in / Check-out thực tế.
   - Quản lý Sử dụng dịch vụ (`ServiceUsage`) theo từng đơn đặt phòng.
   - Quản lý Hóa đơn (`Invoice`), phương thức thanh toán và **xuất hóa đơn PDF** vào thư mục `invoicePDF/`.
4. **Báo cáo & Thống kê**
   - Doanh thu theo tháng.
   - Doanh thu theo loại phòng.
   - Top khách hàng chi tiêu cao nhất.
   - Thống kê số lượng đơn đặt phòng theo trạng thái.

---

## Cấu trúc thư mục

```text
hotel_management/
├── Database/
│   ├── SQLCreate.sql          # Script tạo database và 10 bảng chuẩn 3NF
│   └── SQLInput.sql           # Dữ liệu mẫu
├── invoicePDF/                # Thư mục lưu hóa đơn PDF được xuất ra
├── src/main/java/com/example/hotelmis/
│   ├── AppLauncher.java       # Entry point & khởi tạo Dependency Injection
│   ├── config/                # JpaUtil (EntityManagerFactory)
│   ├── controller/            # 11 Controllers
│   ├── dao/                   # 11 DAO interfaces & implementations
│   ├── model/                 # 11 Entities, DTOs, Enums
│   ├── service/               # 10 Service interfaces & implementations
│   ├── util/                  # InvoicePdfExporter (iTextPDF)
│   └── view/                  # LoginDialog, MainFrame & 11 Panel quản lý
├── src/main/resources/META-INF/
│   └── persistence.xml        # Cấu hình JPA / Hibernate / MySQL
└── pom.xml
```

---

## Hướng dẫn cài đặt & chạy dự án

### 1. Chuẩn bị Database
1. Đảm bảo **MySQL Server** đang chạy tại cổng `3306`.
2. Chạy lần lượt 2 file SQL trong thư mục `Database/`:
   - `Database/SQLCreate.sql` (tạo schema `hotel_management_system` và các bảng)
   - `Database/SQLInput.sql` (thêm dữ liệu mẫu)
3. Kiểm tra lại `user` / `password` trong `src/main/resources/META-INF/persistence.xml` cho khớp với MySQL trên máy của bạn.

### 2. Chạy ứng dụng (IntelliJ IDEA)
1. Mở thư mục dự án bằng **IntelliJ IDEA**.
2. Mở tab **Maven** bên phải → bấm **Reload All Maven Projects** để tải các thư viện từ `pom.xml`.
3. Chọn **Project SDK** là **JDK 17 trở lên** (`File → Project Structure → Project`).
4. Mở file `src/main/java/com/example/hotelmis/AppLauncher.java` và bấm **Run `AppLauncher.main()`**.
5. Đăng nhập bằng tài khoản test ở đầu trang (`admin` / `123`).

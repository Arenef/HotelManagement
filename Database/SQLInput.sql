USE hotel_management_system;
-- 1. CHÈN DỮ LIỆU BẢNG CHA (Danh mục cơ sở)

-- Bảng: roles (Chức vụ)
INSERT INTO roles (role_code, role_name, base_salary) VALUES
('MGR', 'Manager', 15000000.00),
('REC', 'Receptionist', 7000000.00),
('ACC', 'Accountant', 9000000.00),
('HSK', 'Housekeeping', 6000000.00);

-- Bảng: room_types (Loại phòng)
INSERT INTO room_types (room_type_name, daily_rate, max_occupancy) VALUES
('Standard', 500000.00, 2),
('Superior', 800000.00, 2),
('Deluxe', 1200000.00, 3),
('Family Suite', 2000000.00, 5);

-- Bảng: customers (Khách hàng)
INSERT INTO customers (full_name, identity_number, phone, email) VALUES
('Nguyen Van An', '079090123456', '0901234567', 'an.nguyen@email.com'),
('Tran Thi Bich', '079091987654', '0912345678', 'bich.tran@email.com'),
('Le Hoang Nam', '001092555666', '0988777666', 'nam.le@email.com'),
('Pham Mai Lan', 'B1234567', '0933444555', 'lan.pham@email.com');

-- Bảng: services (Dịch vụ)
INSERT INTO services (service_name, unit_price) VALUES
('Mineral Water (Bottle)', 15000.00),
('Instant Noodles', 25000.00),
('Laundry (Set)', 50000.00),
('Breakfast Buffet', 150000.00),
('Motorbike Rental (Day)', 120000.00);

-- 2. CHÈN DỮ LIỆU BẢNG CON (Tham chiếu đến danh mục)

-- Bảng: employees (Nhân viên)
-- (role_id: 1=MGR, 2=REC, 3=ACC)
INSERT INTO employees (employee_code, full_name, date_of_birth, phone, role_id) VALUES
('EMP001', 'Hoang Thanh Tung', '1985-10-15', '0909111222', 1),
('EMP002', 'Dang Thu Thao', '1998-05-20', '0988222333', 2),
('EMP003', 'Nguyen Minh Tuan', '1995-12-01', '0977333444', 2),
('EMP004', 'Ly Hai Yen', '1990-08-08', '0933444111', 3);

-- Bảng: rooms (Phòng cụ thể)
-- (room_type_id: 1=Standard, 2=Superior, 3=Deluxe, 4=Family Suite)
INSERT INTO rooms (room_number, room_type_id, status) VALUES
('101', 1, 'AVAILABLE'),
('102', 1, 'AVAILABLE'),
('201', 2, 'OCCUPIED'),
('202', 2, 'CLEANING'),
('301', 3, 'OCCUPIED'),
('401', 4, 'MAINTENANCE');

-- 3. CHÈN DỮ LIỆU HOẠT ĐỘNG (Đặt phòng & Dịch vụ)

-- Bảng: bookings (Đơn đặt phòng)
-- Khách An (id=1) được NV Thảo (id=2) đặt, trạng thái COMPLETED
-- Khách Bích (id=2) được NV Tuấn (id=3) đặt, trạng thái CHECKED_IN
INSERT INTO bookings (booking_code, customer_id, employee_id, booking_date, deposit_amount, status) VALUES
('BK20231001-01', 1, 2, '2023-10-01 08:30:00', 500000.00, 'COMPLETED'),
('BK20231005-02', 2, 3, '2023-10-05 14:15:00', 1000000.00, 'CHECKED_IN');

-- Bảng: booking_details (Chi tiết đặt phòng)
-- Đơn 1 (id=1) thuê phòng 101 (id=1), đã trả phòng
-- Đơn 2 (id=2) thuê phòng 201 (id=3) và 301 (id=5), đang ở (chưa có actual_check_out_date)
INSERT INTO booking_details (booking_id, room_id, actual_check_in_date, actual_check_out_date) VALUES
(1, 1, '2023-10-01 14:00:00', '2023-10-03 12:00:00'),
(2, 3, '2023-10-10 13:30:00', NULL), 
(2, 5, '2023-10-10 13:30:00', NULL);

-- Bảng: service_usages (Sử dụng dịch vụ)
-- Đơn 1 dùng Nước suối (id=1, SL: 2), Mì ly (id=2, SL: 1)
-- Đơn 2 dùng Buffet sáng (id=4, SL: 2), Giặt ủi (id=3, SL: 1)
INSERT INTO service_usages (booking_id, service_id, usage_date, quantity) VALUES
(1, 1, '2023-10-01 20:00:00', 2),
(1, 2, '2023-10-02 22:30:00', 1),
(2, 4, '2023-10-11 07:00:00', 2),
(2, 3, '2023-10-11 09:00:00', 1);

-- 4. CHÈN DỮ LIỆU THANH TOÁN

-- Bảng: invoices (Hóa đơn)
-- Chỉ xuất hóa đơn cho Đơn đặt phòng 1 (đã COMPLETED). NV Kế toán Yến (id=4) lập.
INSERT INTO invoices (invoice_no, booking_id, created_by_employee_id, invoice_date, payment_method, notes) VALUES
('INV-231003-001', 1, 4, '2023-10-03 12:15:00', 'CREDIT_CARD', 'Paid via Visa card, deposit deducted.');


-- 5. THÊM DỮ LIỆU BẢNG CHA (Danh mục cơ sở mở rộng)

-- Bảng: roles (Thêm bộ phận Bảo vệ và Hành lý)
INSERT INTO roles (role_code, role_name, base_salary) VALUES
('SEC', 'Security Guard', 5500000.00),
('BEL', 'Bellboy', 5000000.00);

-- Bảng: room_types (Thêm phòng Tổng thống và Phòng đơn)
INSERT INTO room_types (room_type_name, daily_rate, max_occupancy) VALUES
('Presidential Suite', 5000000.00, 4),
('Single Room', 350000.00, 1);

-- Bảng: customers (Thêm khách nước ngoài và khách nội địa)
INSERT INTO customers (full_name, identity_number, phone, email) VALUES
('John Smith', 'P1239874', '0911222333', 'john.smith@email.com'),
('Vo Thi Sau', '079099887766', '0905555444', 'sau.vo@email.com'),
('Chen Wei', 'C9876543', '0988111222', 'chen.wei@email.com');

-- Bảng: services (Thêm dịch vụ cao cấp và di chuyển)
INSERT INTO services (service_name, unit_price) VALUES
('Airport Transfer', 250000.00),
('Spa Massage (60 mins)', 350000.00),
('Extra Bed', 200000.00);

-- 6. THÊM DỮ LIỆU BẢNG CON (Tham chiếu đến danh mục mới)

-- Bảng: employees (Thêm nhân viên Buồng phòng và Lễ tân mới)
-- (role_id: 4=HSK, 2=REC)
INSERT INTO employees (employee_code, full_name, date_of_birth, phone, role_id) VALUES
('EMP005', 'Tran Van Bao', '1992-02-28', '0901112233', 4), 
('EMP006', 'Phan Thi Mai', '1999-11-11', '0977666555', 2); 

-- Bảng: rooms (Thêm phòng cho các loại phòng mới và cũ)
-- (room_type_id: 1=Standard, 2=Superior, 5=Presidential Suite, 6=Single Room)
INSERT INTO rooms (room_number, room_type_id, status) VALUES
('103', 1, 'AVAILABLE'),
('203', 2, 'AVAILABLE'),
('501', 5, 'AVAILABLE'), -- Phòng Tổng thống
('601', 6, 'AVAILABLE'); -- Phòng đơn

-- 7. THÊM DỮ LIỆU HOẠT ĐỘNG (Đa dạng các trạng thái Booking)

-- Bảng: bookings (Thêm đơn Hủy, đơn Hoàn thành của khách VIP, đơn Chờ nhận phòng)
-- Đơn 3: Khách Chen (id=7) đặt nhưng HỦY (CANCELLED)
-- Đơn 4: Khách John (id=5) đặt phòng Tổng thống, đã trả phòng (COMPLETED)
-- Đơn 5: Khách Sau (id=6) đặt trước nhưng chưa tới (CONFIRMED)
INSERT INTO bookings (booking_code, customer_id, employee_id, booking_date, deposit_amount, status) VALUES
('BK20231015-03', 7, 6, '2023-10-15 09:00:00', 0.00, 'CANCELLED'), 
('BK20231020-04', 5, 2, '2023-10-20 10:00:00', 2000000.00, 'COMPLETED'), 
('BK20231025-05', 6, 3, '2023-10-25 15:30:00', 500000.00, 'CONFIRMED');

-- Bảng: booking_details (Chi tiết tương ứng với các đơn trên)
-- ID phòng giả định: 103(id=7), 203(id=8), 501(id=9), 601(id=10)
INSERT INTO booking_details (booking_id, room_id, actual_check_in_date, actual_check_out_date) VALUES
(3, 8, NULL, NULL), -- Đơn bị hủy nên không có ngày check-in/out 
(4, 9, '2023-10-22 14:00:00', '2023-10-24 12:00:00'), -- Khách VIP ở phòng Tổng thống
(5, 7, NULL, NULL); -- Đơn chờ nhận phòng nên chưa có ngày thực tế 

-- Bảng: service_usages (Khách VIP dùng dịch vụ cao cấp)
-- Đơn 4 dùng Xe đưa đón (id=6) và Spa (id=7)
INSERT INTO service_usages (booking_id, service_id, usage_date, quantity) VALUES
(4, 6, '2023-10-22 14:30:00', 1), 
(4, 7, '2023-10-23 19:00:00', 2); 

-- 8. THÊM DỮ LIỆU THANH TOÁN

-- Bảng: invoices (Hóa đơn cho Đơn đặt phòng số 4 đã COMPLETED)
-- NV Kế toán Yến (id=4) lập 
INSERT INTO invoices (invoice_no, booking_id, created_by_employee_id, invoice_date, payment_method, notes) VALUES
('INV-231024-002', 4, 4, '2023-10-24 12:30:00', 'CASH', 'Thanh toán bằng tiền mặt, đã trừ tiền cọc.');

-- 9. THÊM KHÁCH HÀNG MỚI (Tăng độ đa dạng)

INSERT INTO customers (full_name, identity_number, phone, email) VALUES
('Hoang Tuan Anh', '048099123123', '0911222999', 'tuananh.hoang@email.com'),
('Ly Nha Ky', '079088456456', '0903333888', 'nhaky.ly@email.com');
-- ID khách hàng mới sẽ là 8 và 9 (tiếp nối từ 7 ID trước đó)

-- 10. THÊM ĐƠN ĐẶT PHÒNG (Trải dài các năm 2024, 2025)

-- Các Booking mới (ID tiếp nối từ 6 đến 11)
INSERT INTO bookings (booking_code, customer_id, employee_id, booking_date, deposit_amount, status) VALUES
-- Năm 2024
('BK20240214-06', 8, 2, '2024-02-14 10:00:00', 500000.00, 'COMPLETED'), 
 -- Lễ tình nhân 2024
('BK20240710-07', 9, 3, '2024-07-10 14:30:00', 1500000.00, 'COMPLETED'),
 -- Nghỉ hè 2024
('BK20241230-08', 1, 6, '2024-12-30 09:00:00', 0.00, 'CANCELLED'),       
-- Khách hủy Tết Dương Lịch 2024

-- Năm 2025
('BK20250128-09', 2, 2, '2025-01-28 15:00:00', 1000000.00, 'COMPLETED'), -- Tết Nguyên Đán 2025
('BK20250430-10', 8, 3, '2025-04-25 11:00:00', 2000000.00, 'COMPLETED'), -- Lễ 30/4 năm 2025
('BK20251110-11', 7, 6, '2025-11-05 08:00:00', 500000.00, 'COMPLETED');  -- Tháng 11/2025

-- ==============================================================================
-- 11. THÊM CHI TIẾT NHẬN/TRẢ PHÒNG (Khớp với thời gian Booking)
-- ==============================================================================
-- Nhắc lại ID Phòng: 1(101), 2(102), 3(201), 4(202), 5(301), 6(401), 7(103), 8(203), 9(501), 10(601)
INSERT INTO booking_details (booking_id, room_id, actual_check_in_date, actual_check_out_date) VALUES
-- Dữ liệu 2024
(6, 1, '2024-02-14 14:00:00', '2024-02-16 12:00:00'), -- Ở 2 đêm
(7, 5, '2024-07-10 14:00:00', '2024-07-15 12:00:00'), -- Thuê phòng Deluxe (id=5) 5 đêm
(7, 6, '2024-07-10 14:00:00', '2024-07-15 12:00:00'), -- Thuê thêm phòng Family Suite (id=6)
(8, 9, NULL, NULL),                                   -- Bị hủy nên không có ngày nhận/trả

-- Dữ liệu 2025
(9, 3, '2025-01-28 13:30:00', '2025-01-31 12:00:00'), -- Ở 3 đêm
(10, 9, '2025-04-30 14:00:00', '2025-05-03 12:00:00'),-- Ở 3 đêm phòng Tổng thống
(11, 10, '2025-11-10 15:00:00', '2025-11-12 12:00:00');-- Ở 2 đêm phòng Đơn

-- ==============================================================================
-- 12. THÊM DỊCH VỤ SỬ DỤNG (Tăng thêm doanh thu phụ cho các tháng)
-- ==============================================================================
-- Nhắc lại ID Dịch vụ: 1(Nước), 2(Mì), 3(Giặt ủi), 4(Buffet), 5(Thuê xe), 6(Xe đưa đón), 7(Spa), 8(Giường phụ)
INSERT INTO service_usages (booking_id, service_id, usage_date, quantity) VALUES
-- 2024
(6, 7, '2024-02-14 19:00:00', 2), -- Spa massage 2 người
(6, 1, '2024-02-15 08:00:00', 4), -- 4 chai nước
(7, 6, '2024-07-10 15:00:00', 1), -- Đưa đón sân bay
(7, 4, '2024-07-11 07:30:00', 5), -- Buffet sáng 5 suất

-- 2025
(9, 4, '2025-01-29 08:00:00', 2), -- Buffet sáng
(10, 5, '2025-05-01 07:00:00', 2),-- Thuê 2 xe máy đi chơi lễ
(10, 7, '2025-05-02 20:00:00', 2),-- Spa massage
(11, 3, '2025-11-11 09:00:00', 1);-- Giặt ủi

-- ==============================================================================
-- 13. THÊM HÓA ĐƠN THANH TOÁN (Chốt doanh thu vào tháng trả phòng)
-- ==============================================================================
-- Kế toán xuất hóa đơn (id=3 hoặc id=4)
INSERT INTO invoices (invoice_no, booking_id, created_by_employee_id, invoice_date, payment_method, notes) VALUES
-- Hóa đơn 2024
('INV-240216-003', 6, 4, '2024-02-16 12:30:00', 'CREDIT_CARD', 'Thanh toán thẻ'),
('INV-240715-004', 7, 4, '2024-07-15 11:45:00', 'TRANSFER', 'Chuyển khoản, khách lẻ đoàn gia đình'),

-- Hóa đơn 2025
('INV-250131-005', 9, 4, '2025-01-31 12:15:00', 'CASH', 'Tiền mặt'),
('INV-250503-006', 10, 4, '2025-05-03 12:00:00', 'CREDIT_CARD', 'Thanh toán phòng VIP dịp lễ'),
('INV-251112-007', 11, 4, '2025-11-12 11:30:00', 'TRANSFER', 'Công tác phí chuyển khoản');
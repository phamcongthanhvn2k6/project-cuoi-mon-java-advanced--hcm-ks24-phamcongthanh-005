-- Xóa CSDL cũ nếu đã tồn tại để làm sạch môi trường trước khi chạy lại
DROP DATABASE IF EXISTS meeting_room_management;

-- Tạo lại Database mới tinh
CREATE DATABASE meeting_room_management;
USE meeting_room_management;

-- --------------------------------------------------------
-- 1. Bảng users
-- --------------------------------------------------------
CREATE TABLE users (
   user_id INT AUTO_INCREMENT PRIMARY KEY,
   username VARCHAR(50) NOT NULL UNIQUE,
   password VARCHAR(255) NOT NULL,
   full_name VARCHAR(100) NOT NULL,
   email VARCHAR(100) UNIQUE,
   phone VARCHAR(15),
   department VARCHAR(50),
   role ENUM('EMPLOYEE', 'SUPPORT', 'ADMIN') NOT NULL DEFAULT 'EMPLOYEE',
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


INSERT INTO users (username, password, full_name, email, phone, department, role) VALUES
      ('admin_thanh', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Phạm Công Thành', 'phamcongt56@gmail.com', '0123456789', 'Ban Quản Trị', 'ADMIN'), 
      ('admin_nam', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Nguyễn Văn Nam', 'admin@congty.com', '0901234567', 'Hành chính', 'ADMIN'),
      ('support_lan', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Trần Thị Lan', 'lan.tran@congty.com', '0912345678', 'Hành chính', 'SUPPORT'),
      ('emp_hung', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Lê Việt Hùng', 'hung.le@congty.com', '0923456789', 'IT', 'EMPLOYEE'),
      ('emp_mai', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Phạm Hoàng Mai', 'mai.pham@congty.com', '0934567890', 'Marketing', 'EMPLOYEE'),
      ('support_tuan', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Vũ Quốc Tuấn', 'tuan.vu@congty.com', '0945678901', 'Hành chính', 'SUPPORT');

-- --------------------------------------------------------
-- 2. Bảng rooms
-- --------------------------------------------------------
CREATE TABLE rooms (
   room_id INT AUTO_INCREMENT PRIMARY KEY,
   name VARCHAR(50) NOT NULL UNIQUE,
   capacity INT NOT NULL CHECK (capacity > 0),
   location VARCHAR(100) NOT NULL,
   fixed_equipment TEXT,
   status ENUM('AVAILABLE', 'MAINTENANCE') DEFAULT 'AVAILABLE'
);

INSERT INTO rooms (name, capacity, location, fixed_equipment, status) VALUES
  ('Phòng Hội đồng', 20, 'Tầng 5 - Toà A', 'Máy chiếu trần, Màn chiếu, Bảng trắng', 'AVAILABLE'),
  ('Phòng Sáng tạo', 8, 'Tầng 3 - Toà B', 'Tivi 65 inch, Bảng kính', 'AVAILABLE'),
  ('Phòng Họp Lớn', 50, 'Tầng 2 - Toà A', 'Hệ thống âm thanh, 2 Máy chiếu, Podium', 'AVAILABLE'),
  ('Phòng Đào tạo 1', 30, 'Tầng 4 - Toà B', 'Bảng trắng, Tivi', 'AVAILABLE'),
  ('Phòng Dự án VIP', 12, 'Tầng 6 - Toà A', 'Màn hình tương tác, Polycom', 'MAINTENANCE');

-- --------------------------------------------------------
-- 3. Bảng equipments
-- --------------------------------------------------------
CREATE TABLE equipments (
    equipment_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    total_quantity INT NOT NULL CHECK (total_quantity >= 0),
    available_quantity INT NOT NULL CHECK (available_quantity >= 0),
    status ENUM('GOOD', 'MAINTENANCE') DEFAULT 'GOOD',
    CONSTRAINT chk_available_qty CHECK (available_quantity <= total_quantity)
);

INSERT INTO equipments (name, total_quantity, available_quantity, status) VALUES
    ('Laptop trình chiếu', 5, 5, 'GOOD'),
    ('Micro không dây', 10, 8, 'GOOD'),
    ('Bút trình chiếu (Pointer)', 15, 15, 'GOOD'),
    ('Loa Bluetooth', 3, 2, 'GOOD'),
    ('Webcam góc rộng', 4, 4, 'GOOD');

-- --------------------------------------------------------
-- 4. Bảng services
-- --------------------------------------------------------
CREATE TABLE services (
      service_id INT AUTO_INCREMENT PRIMARY KEY,
      name VARCHAR(100) NOT NULL UNIQUE,
      description TEXT,
      unit_price DECIMAL(10, 2) NOT NULL CHECK (unit_price >= 0)
);

INSERT INTO services (name, description, unit_price) VALUES
     ('Nước suối', 'Nước đóng chai 500ml', 5000.00),
     ('Trà & Cafe', 'Gói trà túi lọc và cafe hòa tan dùng chung', 15000.00),
     ('Tea Break Cơ bản', 'Trái cây, Bánh ngọt, Nước trái cây', 50000.00),
     ('Tea Break VIP', 'Bánh ngọt cao cấp, Trái cây nhập, Cà phê pha máy', 100000.00),
     ('Hỗ trợ IT', 'Nhân viên IT trực xử lý kỹ thuật trong suốt buổi họp', 200000.00);

-- --------------------------------------------------------
-- 5. Bảng bookings
-- --------------------------------------------------------
CREATE TABLE bookings (
      booking_id INT AUTO_INCREMENT PRIMARY KEY,
      user_id INT NOT NULL,
      room_id INT NOT NULL,
      support_staff_id INT,
      start_time DATETIME NOT NULL,
      end_time DATETIME NOT NULL,
      expected_participants INT NOT NULL CHECK (expected_participants > 0),
      status ENUM('PENDING', 'APPROVED', 'REJECTED', 'CANCELLED') DEFAULT 'PENDING',
      preparation_status ENUM('PENDING', 'PREPARING', 'READY', 'MISSING_EQUIPMENT') DEFAULT 'PENDING',
      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
      CONSTRAINT fk_booking_user FOREIGN KEY (user_id) REFERENCES users(user_id),
      CONSTRAINT fk_booking_room FOREIGN KEY (room_id) REFERENCES rooms(room_id),
      CONSTRAINT fk_booking_support FOREIGN KEY (support_staff_id) REFERENCES users(user_id),
      CONSTRAINT chk_time CHECK (end_time > start_time)
);

INSERT INTO bookings (user_id, room_id, support_staff_id, start_time, end_time, expected_participants, status, preparation_status) VALUES
   (4, 1, 3, '2026-04-10 09:00:00', '2026-04-10 11:30:00', 15, 'APPROVED', 'PREPARING'),
   (5, 2, 6, '2026-04-10 14:00:00', '2026-04-10 15:00:00', 5, 'APPROVED', 'READY'),
   (4, 4, NULL, '2026-04-11 08:30:00', '2026-04-11 12:00:00', 25, 'PENDING', 'PENDING'),
   (5, 1, NULL, '2026-04-10 10:00:00', '2026-04-10 11:00:00', 10, 'REJECTED', 'PENDING'),
   (4, 3, NULL, '2026-04-15 09:00:00', '2026-04-15 11:00:00', 40, 'CANCELLED', 'PENDING');

-- --------------------------------------------------------
-- 6. Bảng booking_equipments
-- --------------------------------------------------------
CREATE TABLE booking_equipments (
    booking_id INT,
    equipment_id INT,
    quantity INT NOT NULL CHECK (quantity > 0),
    PRIMARY KEY (booking_id, equipment_id),
    CONSTRAINT fk_be_booking FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE CASCADE,
    CONSTRAINT fk_be_equipment FOREIGN KEY (equipment_id) REFERENCES equipments(equipment_id)
);

INSERT INTO booking_equipments (booking_id, equipment_id, quantity) VALUES
    (1, 1, 1),
    (1, 3, 1),
    (2, 4, 1),
    (3, 2, 2);

-- --------------------------------------------------------
-- 7. Bảng booking_services
-- --------------------------------------------------------
CREATE TABLE booking_services (
  booking_id INT,
  service_id INT,
  quantity INT NOT NULL CHECK (quantity > 0),
  unit_price DECIMAL(10, 2) NOT NULL,
  PRIMARY KEY (booking_id, service_id),
  CONSTRAINT fk_bs_booking FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE CASCADE,
  CONSTRAINT fk_bs_service FOREIGN KEY (service_id) REFERENCES services(service_id)
);

INSERT INTO booking_services (booking_id, service_id, quantity, unit_price) VALUES
    (1, 1, 15, 5000.00),
    (1, 2, 15, 15000.00),
    (2, 3, 5, 50000.00),
    (3, 1, 25, 5000.00),
    (3, 5, 1, 200000.00);

-- --------------------------------------------------------
-- 8. Bảng system_logs
-- --------------------------------------------------------
CREATE TABLE system_logs (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    action VARCHAR(255) NOT NULL,
    details TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_log_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL
);

INSERT INTO system_logs (user_id, action, details) VALUES
    (1, 'HỆ THỐNG', 'Khởi tạo cơ sở dữ liệu và bảng log thành công.');

-- --------------------------------------------------------
-- 9. Bảng feedbacks (Tính năng Nâng cao 3)
-- --------------------------------------------------------
CREATE TABLE feedbacks (
    feedback_id INT AUTO_INCREMENT PRIMARY KEY,
    booking_id INT NOT NULL,
    rating INT NOT NULL CHECK (rating >= 1 AND rating <= 5),
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_feedback_booking FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE CASCADE
);

-- --------------------------------------------------------
-- 10. Bảng notifications (Tính năng Nâng cao 1)
-- --------------------------------------------------------
CREATE TABLE notifications (
    notification_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    message TEXT NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_noti_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);
# HỆ THỐNG QUẢN LÝ ĐẶT PHÒNG HỌP & DỊCH VỤ VĂN PHÒNG (CONSOLE APP)

Dự án này là một ứng dụng quản lý tập trung quy trình đặt phòng họp, thiết bị di động và các dịch vụ đi kèm trong một văn phòng hiện đại. Hệ thống được xây dựng trên nền tảng **Java Core** kết hợp với cơ sở dữ liệu **MySQL**, áp dụng mô hình kiến trúc phần mềm 3 lớp giúp tách biệt rõ ràng giữa giao diện, nghiệp vụ và truy xuất dữ liệu.

---

## 1. KIẾN TRÚC HỆ THỐNG (3-TIER ARCHITECTURE)

Dự án được tổ chức theo mô hình 3 lớp (Presentation - Service - DAO) để đảm bảo tính module hóa và dễ bảo trì:

1.  **Presentation Layer (Tầng hiển thị - `presentation/`)**:
    *   Chịu trách nhiệm tương tác với người dùng thông qua Console.
    *   Sử dụng `ScannerUtil` để đọc dữ liệu và hiển thị kết quả.
    *   Không chứa logic nghiệp vụ, chỉ gọi xuống tầng Service.
2.  **Service Layer (Tầng nghiệp vụ - `service/`)**:
    *   Nơi xử lý các quy tắc nghiệp vụ (Business Logic).
    *   Ví dụ: Kiểm tra xem phòng có bị trùng lịch hay không, băm mật khẩu, tính toán tổng chi phí.
    *   Đóng vai trò là cầu nối giữa UI và Database.
3.  **Data Access Layer (Tầng truy cập dữ liệu - `dao/`)**:
    *   Chứa các câu lệnh SQL để thao tác trực tiếp với cơ sở dữ liệu.
    *   Sử dụng JDBC (`DBConnection`) để thực hiện các truy vấn CRUD (Create, Read, Update, Delete).

---

## 2. BẢN ĐỒ CÁC FILE VÀ CHỨC NĂNG CHI TIẾT

### 📂 `presentation` (Giao diện người dùng)
*   `AuthMenu.java`: Xử lý đăng nhập, đăng ký tài khoản (Employee).
*   `AdminMenu.java`: Dashboard trung tâm cho Quản trị viên.
*   `BookingMenu.java`: Quy trình đặt phòng cho Nhân viên và Duyệt/Phân công cho Admin.
*   `UserMenu.java`: Quản lý danh sách người dùng và phân quyền.
*   `RoomMenu.java`, `EquipmentMenu.java`, `ServiceMenu.java`: Quản lý Master Data (Thêm/Sửa/Xóa phòng, thiết bị, dịch vụ).
*   `StatisticsMenu.java`: Hiển thị báo cáo doanh thu và tần suất sử dụng.
*   `SupportUI.java`: Giao diện dành riêng cho nhân viên hỗ trợ cập nhật trạng thái chuẩn bị.

### 📂 `service` (Logic nghiệp vụ)
*   `AuthService.java`: Logic đăng nhập, xác thực và băm mật khẩu.
*   `BookingService.java`: **Quan trọng nhất.** Xử lý logic đặt phòng, kiểm tra trùng lịch, phê duyệt và điều phối nhân viên.
*   `UserService.java`: Các logic kiểm tra tồn tại username/email/phone và thay đổi vai trò.
*   `StatisticsService.java`: Tổng hợp dữ liệu từ DAO để phục vụ báo cáo.

### 📂 `dao` (Tương tác Cơ sở dữ liệu)
*   `UserDAO.java`: Thao tác với bảng `users`.
*   `BookingDAO.java`: Thao tác chính với bảng `bookings`, bao gồm các phép `JOIN` để lấy thông tin nhân viên hỗ trợ.
*   `RoomDAO.java`, `EquipmentDAO.java`, `ServiceDAO.java`: Các thao tác CRUD nền tảng cho hệ thống.

### 📂 `entity` (Đối tượng dữ liệu)
*   Chứa các Plain Old Java Objects (POJOs) đại diện cho các bảng trong database (`User`, `Booking`, `Room`, `Service`,...).
*   **Enums**: Chứa các trạng thái cố định (`Role`, `BookingStatus`, `PreparationStatus`, `EquipmentStatus`) để đảm bảo an toàn về mặt dữ liệu.

### 📂 `util` (Công cụ hỗ trợ)
*   `DBConnection.java`: Quản lý kết nối JDBC đến MySQL.
*   `ScannerUtil.java`: Đọc dữ liệu đầu vào an toàn (xử lý lỗi nhập chữ vào số).
*   `ValidationUtil.java`: Kiểm tra định dạng Email, Số điện thoại.

---

## 3. LUỒNG LOGIC VÀ XỬ LÝ DỮ LIỆU CỐT LÕI

### 🛡️ Luồng Bảo mật & Người dùng
1.  **Băm mật khẩu**: Hệ thống không lưu mật khẩu dạng văn bản thuần túy. Khi đăng ký, mật khẩu được xử lý qua lớp `service` để băm (hashing) trước khi lưu vào `UserDAO`.
2.  **Xác thực (Auth)**: Khi đăng nhập, hệ thống tìm user theo email, sau đó so sánh mật khẩu đã băm trong database với mật khẩu người dùng vừa nhập.
3.  **Validate duy nhất**: Trong lớp `UserMenu` và `AuthMenu`, hệ thống kiểm tra ngay lập tức xem Username/Email/Phone đã tồn tại chưa để ngăn chặn trùng lặp dữ liệu trước khi gửi xuống database.

### 📅 Luồng Nghiệp vụ Đặt phòng (Quy trình 3 bước)
1.  **Kiểm tra xung đột (Conflict Detection)**: 
    *   Trong `BookingDAO.isRoomBooked`, hệ thống sử dụng truy vấn SQL phức tạp để kiểm tra xem có đơn nào trước đó đã chiếm phòng trong khoảng thời gian người dùng yêu cầu hay không.
2.  **Tạo đơn đa thành phần**: Một đơn đặt phòng (`Booking`) bao gồm các liên kết đến thiết bị (`BookingEquipment`) và dịch vụ (`BookingService`). Các thông tin này được lưu vào 3 bảng khác nhau trong Database nhưng được `BookingService` quản lý như một giao dịch nghiệp vụ duy nhất.
3.  **Duyệt & Phân công**: Admin duyệt đơn -> Trạng thái chuyển thành `APPROVED`. Admin phân công nhân viên hỗ trợ -> Cập nhật `support_staff_id`.

### 📈 Luồng Báo cáo & Thống kê
*   Hệ thống sử dụng các hàm gom nhóm (`GROUP BY`, `COUNT`) và hàm tổng (`SUM`) của SQL để tính toán tần suất sử dụng phòng và tổng chi phí ngay trong database.
*   **Chi tiết hóa chi phí**: Sử dụng phép `JOIN` giữa bảng lịch sử (`booking_services`) và bảng danh mục (`services`) để hiển thị bảng kê chi tiết cho người dùng thấy rõ cách tính tiền (Số lượng * Đơn giá).

---

## 4. CÁCH CÀI ĐẶT (CHO HỘI ĐỒNG)
1.  **Database**: Chạy file `db.sql` (nếu có) vào MySQL Server. Cấu hình lại thông tin kết nối trong `DBConnection.java`.
2.  **Khởi chạy**: Chạy file `main.Main.java` để bắt đầu ứng dụng.
3.  **Tài khoản mặc định**: 
    *   Username: `admin_thanh`
    *   Password: `123456`

---
*Tài liệu này được soạn thảo để giúp sinh viên bảo vệ đồ án, tập trung vào kiến trúc phần mềm và logic xử lý dữ liệu thực tế.*

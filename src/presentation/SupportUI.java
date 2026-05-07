package presentation;

import entity.auth.User;
import entity.booking.Booking;
import entity.enums.PreparationStatus;
import service.auth.UserService;
import service.booking.BookingService;
import service.masterdata.NotificationService;
import util.ScannerUtil;
import java.util.List;

public class SupportUI {
    private final User staff;
    private final BookingService bookingService;
    private final UserService userService;
    private final NotificationService notificationService;

    public SupportUI(User staff) {
        this.staff = staff;
        this.bookingService = new BookingService();
        this.userService = new UserService();
        this.notificationService = new NotificationService();
    }

    public void showMenu() {
        // TỰ ĐỘNG HIỂN THỊ THÔNG BÁO CHO SUPPORT KHI ĐĂNG NHẬP
        checkNotifications();

        boolean isRunning = true;
        while (isRunning) {
            System.out.println("\n--- MENU NHÂN VIÊN HỖ TRỢ (SUPPORT) ---");
            System.out.println("1. Xem công việc chuẩn bị (Phân công)");
            System.out.println("2. Cập nhật trạng thái chuẩn bị");
            System.out.println("3. Xem/Cập nhật profile cá nhân");
            System.out.println("0. Đăng xuất");
            
            int choice = ScannerUtil.readInt("Lựa chọn: ", 0, 3);
            switch (choice) {
                case 1: showAssignedTasks(); break;
                case 2: updateTaskStatus(); break;
                case 3: handleProfile(); break;
                case 0: isRunning = false; break;
                default: System.out.println("❌ Lệnh không hợp lệ.");
            }
        }
    }

    private void checkNotifications() {
        List<String> notis = notificationService.getMyNotifications(staff.getUserId());
        if (!notis.isEmpty()) {
            System.out.println("\n🔔 THÔNG BÁO MỚI (LỊCH PHÂN CÔNG):");
            notis.forEach(m -> System.out.println(" -> " + m));
            System.out.println("-------------------------");
        }
    }

    private void showAssignedTasks() {
        List<Booking> list = bookingService.findBySupportId(staff.getUserId());
        if (list.isEmpty()) {
            System.out.println("📭 Hiện chưa có công việc được phân công.");
        } else {
            System.out.println("\n--- DANH SÁCH CÔNG VIỆC ---");
            for (Booking b : list) {
                System.out.printf("Đơn #%d | Phòng: %d | Bắt đầu: %s | Trạng thái CB: %s\n",
                    b.getBookingId(), b.getRoomId(), b.getStartTime(), b.getPreparationStatus());
            }
        }
    }

    private void updateTaskStatus() {
        int id;
        while (true) {
            id = ScannerUtil.readInt("Nhập ID Đơn cần cập nhật: ", 1);
            if (bookingService.findById(id) != null) break;
            System.out.println("❌ Lỗi: Không tìm thấy đơn đặt phòng với ID " + id + ". Vui lòng nhập lại!");
        }

        System.out.println("1. PREPARING | 2. READY | 3. MISSING_EQUIPMENT");
        int st = ScannerUtil.readInt("Chọn trạng thái mới: ", 1, 3);
        PreparationStatus ps = PreparationStatus.PENDING;
        if (st == 1) ps = PreparationStatus.PREPARING;
        else if (st == 2) ps = PreparationStatus.READY;
        else if (st == 3) ps = PreparationStatus.MISSING_EQUIPMENT;

        if (bookingService.updatePrepStatus(id, ps)) {
            System.out.println("✅ Đã cập nhật trạng thái chuẩn bị.");
        } else {
            System.out.println("❌ Cập nhật thất bại.");
        }
    }

    private void handleProfile() {
        System.out.println("\n--- HỒ SƠ & CẬP NHẬT ---");
        System.out.println("1. Xem hồ sơ");
        System.out.println("2. Cập nhật thông tin");
        int choice = ScannerUtil.readInt("Lựa chọn: ");
        if (choice == 1) {
            System.out.println("Tên: " + staff.getFullName() + " | Email: " + staff.getEmail());
            System.out.println("Phòng ban: " + staff.getDepartment() + " | Chức vụ: Support Staff");
        } else if (choice == 2) {
            String newFullName = ScannerUtil.readString("Họ tên mới: ");
            if (!newFullName.isEmpty()) staff.setFullName(newFullName);
            String newEmail = ScannerUtil.readString("Email mới: ");
            if (!newEmail.isEmpty() && util.ValidationUtil.isValidEmail(newEmail)) staff.setEmail(newEmail);
            
            if (userService.updateProfile(staff)) {
                System.out.println("✅ Cập nhật hồ sơ thành công!");
            } else {
                System.out.println("❌ Cập nhật thất bại.");
            }
        }
    }
}
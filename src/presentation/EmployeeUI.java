package presentation;

import entity.auth.User;
import service.auth.UserService;
import service.booking.FeedbackService;
import service.masterdata.NotificationService;
import util.ScannerUtil;
import util.ValidationUtil;
import java.util.List;

public class EmployeeUI {
    private final User employee;
    private final BookingMenu bookingMenu;
    private final UserService userService;
    private final NotificationService notificationService;
    private final FeedbackService feedbackService;

    public EmployeeUI(User employee) {
        this.employee = employee;
        this.bookingMenu = new BookingMenu();
        this.userService = new UserService();
        this.notificationService = new NotificationService();
        this.feedbackService = new FeedbackService();
    }

    public void showMenu() {
        // TỰ ĐỘNG HIỂN THỊ THÔNG BÁO KHI ĐĂNG NHẬP (Tính năng nâng cao 1)
        checkNotifications();

        boolean isRunning = true;
        while (isRunning) {
            System.out.println("\n==================================================");
            System.out.println("   MENU NHÂN VIÊN - Chào " + employee.getFullName());
            System.out.println("==================================================");
            System.out.println("1. Đặt phòng & Yêu cầu dịch vụ");
            System.out.println("2. Xem lịch họp & Trạng thái duyệt");
            System.out.println("3. Gửi đánh giá sau cuộc họp (Mới)");
            System.out.println("4. Xem/Cập nhật thông tin cá nhân");
            System.out.println("0. Đăng xuất");
            System.out.println("==================================================");

            int choice = ScannerUtil.readInt("Chọn chức năng: ");
            switch (choice) {
                case 1: 
                case 2:
                    bookingMenu.showMenu(employee);
                    break;
                case 3:
                    handleSubmitFeedback();
                    break;
                case 4:
                    handleProfile();
                    break;
                case 0:
                    isRunning = false;
                    break;
                default:
                    System.out.println("❌ Lựa chọn không hợp lệ!");
            }
        }
    }

    private void checkNotifications() {
        List<String> notis = notificationService.getMyNotifications(employee.getUserId());
        if (!notis.isEmpty()) {
            System.out.println("\n🔔 BẠN CÓ THÔNG BÁO MỚI:");
            notis.forEach(m -> System.out.println(" -> " + m));
            System.out.println("-------------------------");
        }
    }

    private void handleSubmitFeedback() {
        System.out.println("\n--- GỬI ĐÁNH GIÁ CHẤT LƯỢNG (Rating 1-5) ---");
        int bookingId = ScannerUtil.readInt("Nhập ID cuộc họp: ", 1);
        int rating = ScannerUtil.readInt("Điểm đánh giá (1-5 sao): ", 1, 5);
        String comment = ScannerUtil.readString("Ý kiến phản hồi: ");

        if (feedbackService.submit(bookingId, rating, comment)) {
            System.out.println("✅ Cảm ơn bạn đã đánh giá!");
        } else {
            System.out.println("❌ Lỗi: Điểm rating không hợp lệ (1-5).");
        }
    }

    private void handleProfile() {
        System.out.println("\n--- HỒ SƠ & CẬP NHẬT ---");
        System.out.println("1. Xem hồ sơ");
        System.out.println("2. Cập nhật thông tin");
        int choice = ScannerUtil.readInt("Lựa chọn: ");
        if (choice == 1) {
            System.out.println("Tên: " + employee.getFullName() + " | Email: " + employee.getEmail());
        } else if (choice == 2) {
            String newFullName = ScannerUtil.readString("Họ tên mới: ");
            if (!newFullName.isEmpty()) employee.setFullName(newFullName);
            String newEmail = ScannerUtil.readString("Email mới: ");
            if (!newEmail.isEmpty() && ValidationUtil.isValidEmail(newEmail)) employee.setEmail(newEmail);
            if (userService.updateProfile(employee)) System.out.println("✅ Thành công!");
        }
    }
}
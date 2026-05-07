package presentation;

import entity.auth.User;
import util.ScannerUtil;

public class AdminMenu {
    private final User admin;

    public AdminMenu(User admin) {
        this.admin = admin;
    }

    /**
     * Menu điều khiển trung tâm dành cho Quản trị viên (ADMIN)
     * Toàn bộ logic được phân tách thành các Menu chuyên biệt để dễ quản lý.
     */
    public void showMenu() {
        boolean isRunning = true;
        while (isRunning) {
            System.out.println("\n" + "=".repeat(50));
            System.out.println("   HỆ THỐNG QUẢN TRỊ - Admin: " + admin.getFullName());
            System.out.println("".repeat(50));
            System.out.println("1. Quản lý Danh mục Phòng họp");
            System.out.println("2. Quản lý Thiết bị di động");
            System.out.println("3. Quản lý Dịch vụ văn phòng");
            System.out.println("4. Quản lý Người dùng & Phân quyền");
            System.out.println("5. Duyệt đơn & Điều phối công việc");
            System.out.println("6. Báo cáo thống kê & Doanh thu dịch vụ (Mới)");
            System.out.println("0. Đăng xuất");
            System.out.println("=".repeat(50));

            int choice = ScannerUtil.readInt("Lựa chọn của bạn: ");
            switch (choice) {
                case 1:
                    new RoomMenu().showMenu(); // Quản lý Master Data: Room
                    break;
                case 2:
                    new EquipmentMenu().showMenu(); // Quản lý Master Data: Equipment
                    break;
                case 3:
                    new ServiceMenu().showMenu(); // Quản lý Master Data: Service
                    break;
                case 4:
                    new UserMenu().showMenu(); // Quản lý Tài khoản: User
                    break;
                case 5:
                    new BookingMenu().showMenu(admin); // Nghiệp vụ Duyệt & Phân công
                    break;
                case 6:
                    new StatisticsMenu().showMenu(); // TÍNH NĂNG NÂNG CAO: Thống kê
                    break;
                case 0:
                    isRunning = false;
                    System.out.println("👋 Đang đăng xuất khỏi hệ thống Admin...");
                    break;
                default:
                    System.out.println("❌ Lựa chọn không hợp lệ. Vui lòng thử lại!");
            }
        }
    }
}
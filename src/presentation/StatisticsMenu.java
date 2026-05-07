package presentation;

import service.booking.BookingService;
import service.booking.StatisticsService;
import util.ScannerUtil;
import java.util.List;

public class StatisticsMenu {
    private final StatisticsService statsService;
    private final BookingService bookingService;

    public StatisticsMenu() {
        this.statsService = new StatisticsService();
        this.bookingService = new BookingService();
    }

    public void showMenu() {
        boolean isBack = false;
        while (!isBack) {
            System.out.println("\n--- 📊 BÁO CÁO & THỐNG KÊ ---");
            System.out.println("1. Tần suất sử dụng phòng họp");
            System.out.println("2. Tra cứu chi phí dịch vụ theo đơn");
            System.out.println("0. Quay lại");
            
            int choice = ScannerUtil.readInt("Lựa chọn: ");
            switch (choice) {
                case 1: showRoomStats(); break;
                case 2: showBookingCost(); break;
                case 0: isBack = true; break;
                default: System.out.println("❌ Lựa chọn không hợp lệ!");
            }
        }
    }

    private void showRoomStats() {
        System.out.println("\n--- THỐNG KÊ TẦN SUẤT SỬ DỤNG PHÒNG ---");
        List<String> list = statsService.getRoomUsageStatistics();
        if (list.isEmpty()) {
            System.out.println("📭 Chưa có dữ liệu thống kê.");
        } else {
            System.out.println("-".repeat(40));
            list.forEach(System.out::println);
            System.out.println("-".repeat(40));
        }
    }

    private void showBookingCost() {
        int id;
        while (true) {
            id = ScannerUtil.readInt("Nhập ID Đơn đặt phòng (hoặc 0 để quay lại): ", 0);
            if (id == 0) return;
            if (bookingService.findById(id) != null) break;
            System.out.println("❌ Lỗi: Không tìm thấy đơn đặt phòng với ID " + id + ". Vui lòng nhập lại!");
        }

        List<String> details = statsService.getBookingServiceDetails(id);
        
        System.out.println("\n--- CHI TIẾT DỊCH VỤ ĐƠN HÀNG #" + id + " ---");
        if (details.isEmpty()) {
            System.out.println("📭 Đơn hàng này không sử dụng dịch vụ trả phí.");
        } else {
            System.out.println("-".repeat(70));
            System.out.printf("%-25s | %-5s | %-12s | %-15s\n", 
                "Tên dịch vụ", "SL", "Đơn giá", "Thành tiền");
            System.out.println("-".repeat(70));
            details.forEach(System.out::println);
            System.out.println("-".repeat(70));
        }

        double total = statsService.getBookingRevenue(id);
        System.out.println("💰 CÁCH TÍNH: Tổng cộng (Số lượng * Đơn giá) các dịch vụ trên.");
        System.out.printf("💰 TỔNG CHI PHÍ DỊCH VỤ: %,.2f VNĐ\n", total);
    }
}

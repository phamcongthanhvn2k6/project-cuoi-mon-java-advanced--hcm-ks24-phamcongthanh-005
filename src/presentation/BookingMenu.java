package presentation;

import entity.auth.User;
import entity.booking.Booking;
import entity.booking.BookingEquipment;
import entity.enums.Role;
import service.auth.UserService;
import service.booking.BookingService;
import util.ScannerUtil;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class BookingMenu {
    private final BookingService bookingService;
    private final UserService userService;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public BookingMenu() {
        this.bookingService = new BookingService();
        this.userService = new UserService();
    }

    /**
     * Menu điều hướng chính cho nghiệp vụ Đặt phòng dựa trên Vai trò.
     */
    public void showMenu(User currentUser) {
        if (currentUser.getRole() == Role.ADMIN) {
            showAdminBookingMenu();
        } else {
            showEmployeeBookingMenu(currentUser);
        }
    }

    /**
     * Logic Menu dành cho Admin: Duyệt bài và Điều phối
     */
    private void showAdminBookingMenu() {
        boolean isBack = false;
        while (!isBack) {
            System.out.println("\n--- DUYỆT & PHÂN CÔNG ĐẶT PHÒNG (ADMIN) ---");
            System.out.println("1. Xem toàn bộ danh sách đặt phòng");
            System.out.println("2. Duyệt / Từ chối yêu cầu (PENDING)");
            System.out.println("3. Phân công nhân viên hỗ trợ chuẩn bị");
            System.out.println("0. Quay lại");
            
            int choice = ScannerUtil.readInt("Lựa chọn: ");
            switch (choice) {
                case 1: showAllBookings(); break;
                case 2: handleApproval(); break;
                case 3: handleAssignment(); break;
                case 0: isBack = true; break;
                default: System.out.println("❌ Lựa chọn không hợp lệ!");
            }
        }
    }

    /**
     * Logic Menu dành cho Nhân viên: Đặt phòng và xem lịch sử
     */
    private void showEmployeeBookingMenu(User employee) {
        boolean isBack = false;
        while (!isBack) {
            System.out.println("\n--- ĐẶT PHÒNG & DỊCH VỤ (NHÂN VIÊN) ---");
            System.out.println("1. Hiển thị danh sách phòng họp");
            System.out.println("2. Tạo yêu cầu đặt phòng mới (Kèm thiết bị & dịch vụ)");
            System.out.println("3. Xem lịch sử đặt phòng cá nhân & trạng thái");
            System.out.println("0. Quay lại");
            
            int choice = ScannerUtil.readInt("Lựa chọn: ");
            switch (choice) {
                case 1: new RoomMenu().showMenu(); break;
                case 2: createNewBooking(employee); break;
                case 3: showMyBookings(employee); break;
                case 0: isBack = true; break;
                default: System.out.println("❌ Lựa chọn không hợp lệ!");
            }
        }
    }

    /**
     * Chức năng cốt lõi: Quy trình đặt phòng 3 bước
     */
    private void createNewBooking(User employee) {
        System.out.println("\n--- BƯỚC 1: THÔNG TIN PHÒNG & THỜI GIAN ---");
        int roomId = ScannerUtil.readInt("Nhập ID phòng muốn đặt: ", 1);
        String startStr = ScannerUtil.readString("Thời gian bắt đầu (dd/MM/yyyy HH:mm): ");
        String endStr = ScannerUtil.readString("Thời gian kết thúc (dd/MM/yyyy HH:mm): ");
        int participants = ScannerUtil.readInt("Số người tham gia dự kiến: ", 1);

        try {
            LocalDateTime start = LocalDateTime.parse(startStr, formatter);
            LocalDateTime end = LocalDateTime.parse(endStr, formatter);

            // Khởi tạo đối tượng Booking
            Booking booking = new Booking();
            booking.setUserId(employee.getUserId());
            booking.setRoomId(roomId);
            booking.setStartTime(start);
            booking.setEndTime(end);
            booking.setExpectedParticipants(participants);

            // --- BƯỚC 2: CHỌN THIẾT BỊ DI ĐỘNG ---
            List<BookingEquipment> selectedEquipments = new ArrayList<>();
            System.out.println("\n--- BƯỚC 2: CHỌN THIẾT BỊ DI ĐỘNG ---");
            System.out.println("0. Bỏ qua thiết bị");
            System.out.println("Nhập ID thiết bị để chọn (Nhập -1 để kết thúc chọn):");
            while (true) {
                int eqId = ScannerUtil.readInt("ID thiết bị: ", -1);
                if (eqId == -1) break;
                if (eqId == 0) continue;
                
                int qty = ScannerUtil.readInt("Số lượng mượn: ", 1);
                BookingEquipment be = new BookingEquipment();
                be.setEquipmentId(eqId);
                be.setQuantity(qty);
                selectedEquipments.add(be);
            }

            // --- BƯỚC 3: CHỌN DỊCH VỤ VĂN PHÒNG ---
            List<entity.booking.BookingService> selectedServices = new ArrayList<>();
            System.out.println("\n--- BƯỚC 3: CHỌN DỊCH VỤ VĂN PHÒNG (NƯỚC, ĂN NHẸ...) ---");
            System.out.println("Nhập ID dịch vụ để chọn (Nhập -1 để kết thúc chọn):");
            while (true) {
                int svId = ScannerUtil.readInt("ID dịch vụ: ", -1);
                if (svId == -1) break;
                
                int qty = ScannerUtil.readInt("Số lượng suất: ", 1);
                entity.booking.BookingService bs = new entity.booking.BookingService();
                bs.setServiceId(svId);
                bs.setQuantity(qty);
                selectedServices.add(bs);
            }

            // Gửi toàn bộ dữ liệu xuống tầng Service để xử lý Validation và lưu CSDL
            String result = bookingService.processBooking(booking, selectedEquipments, selectedServices);
            
            if (result.equals("SUCCESS")) {
                System.out.println("✅ CHÚC MỪNG: Yêu cầu đặt phòng đã được hệ thống ghi nhận thành công!");
                System.out.println("Vui lòng chờ Admin phê duyệt.");
            } else {
                System.out.println("❌ THẤT BẠI: " + result);
            }
        } catch (Exception e) {
            System.out.println("❌ Lỗi định dạng: Vui lòng nhập đúng định dạng ngày giờ (dd/MM/yyyy HH:mm)!");
        }
    }

    private void showAllBookings() {
        List<Booking> list = bookingService.findAll();
        displayBookings(list);
    }

    private void showMyBookings(User employee) {
        List<Booking> list = bookingService.findByUserId(employee.getUserId());
        displayBookings(list);
    }

    private void displayBookings(List<Booking> list) {
        if (list.isEmpty()) {
            System.out.println("📭 Không có dữ liệu đặt phòng.");
            return;
        }
        System.out.println("\n" + "=".repeat(140));
        System.out.printf("| %-3s | %-5s | %-5s | %-20s | %-20s | %-10s | %-12s | %-20s |\n", 
            "ID", "User", "Room", "Bắt đầu", "Kết thúc", "Trạng thái", "Chuẩn bị", "Nhân viên hỗ trợ");
        System.out.println("-".repeat(140));
        for (Booking b : list) {
            System.out.printf("| %-3d | %-5d | %-5d | %-20s | %-20s | %-10s | %-12s | %-20s |\n",
                b.getBookingId(), b.getUserId(), b.getRoomId(), 
                b.getStartTime().format(formatter), b.getEndTime().format(formatter),
                b.getStatus(), b.getPreparationStatus(), 
                b.getSupportStaffName() != null ? b.getSupportStaffName() : "Chưa phân công");
        }
        System.out.println("=".repeat(140));
    }

    private void handleApproval() {
        System.out.println("\n--- DUYỆT / TỪ CHỐI YÊU CẦU ---");
        List<Booking> pendingList = bookingService.findPendingBookings();
        if (pendingList.isEmpty()) {
            System.out.println("📭 Hiện không có yêu cầu nào đang chờ duyệt.");
            return;
        }
        
        System.out.println("Danh sách các đơn đang chờ (PENDING):");
        displayBookings(pendingList);

        int id;
        Booking booking;
        while (true) {
            id = ScannerUtil.readInt("Nhập ID Đơn cần duyệt (hoặc 0 để quay lại): ", 0);
            if (id == 0) return;
            booking = bookingService.findById(id);
            if (booking != null && booking.getStatus() == entity.enums.BookingStatus.PENDING) break;
            System.out.println("❌ Lỗi: Không tìm thấy đơn PENDING với ID " + id + ". Vui lòng nhập lại!");
        }

        System.out.println("\nThông tin đơn đặt phòng:");
        System.out.println("-------------------------");
        System.out.println("ID: " + booking.getBookingId());
        System.out.println("Phòng ID: " + booking.getRoomId());
        System.out.println("Thời gian: " + booking.getStartTime().format(formatter) + " - " + booking.getEndTime().format(formatter));
        System.out.println("-------------------------");

        System.out.println("Quyết định của Admin:");
        System.out.println("1. CHẤP NHẬN (APPROVED)");
        System.out.println("2. TỪ CHỐI (REJECTED)");
        System.out.println("0. Hủy bỏ thao tác");
        int choice = ScannerUtil.readInt("Lựa chọn: ", 0, 2);
        
        if (choice == 0) return;

        String confirm = ScannerUtil.readString("Bạn có chắc chắn muốn thực hiện thay đổi này? (y/n): ");
        if (!confirm.equalsIgnoreCase("y")) {
            System.out.println("⚠ Đã hủy thao tác.");
            return;
        }

        if (choice == 1) {
            if (bookingService.approve(id)) System.out.println("✅ Đã phê duyệt yêu cầu.");
        } else if (choice == 2) {
            if (bookingService.reject(id)) System.out.println("✅ Đã từ chối yêu cầu.");
        }
    }

    private void handleAssignment() {
        System.out.println("\n--- PHÂN CÔNG NHÂN VIÊN HỖ TRỢ ---");
        
        int bookingId;
        Booking booking;
        while (true) {
            bookingId = ScannerUtil.readInt("Nhập ID Đơn cần phân công (hoặc 0 để quay lại): ", 0);
            if (bookingId == 0) return;
            booking = bookingService.findById(bookingId);
            if (booking != null) break;
            System.out.println("❌ Lỗi: Không tìm thấy đơn đặt phòng với ID " + bookingId + ". Vui lòng nhập lại!");
        }

        System.out.println("\nThông tin đơn đặt phòng:");
        System.out.println("- ID: " + booking.getBookingId());
        System.out.println("- Phòng ID: " + booking.getRoomId());
        System.out.println("- Trạng thái hiện tại: " + booking.getStatus());
        System.out.println("- Chuẩn bị hiện tại: " + booking.getPreparationStatus());

        int supportId;
        User staff;
        while (true) {
            supportId = ScannerUtil.readInt("Nhập ID Nhân viên hỗ trợ (hoặc 0 để quay lại): ", 0);
            if (supportId == 0) return;
            staff = userService.findById(supportId);
            if (staff != null && staff.getRole() == Role.SUPPORT) break;
            System.out.println("❌ Lỗi: ID " + supportId + " không tồn tại hoặc không phải là nhân viên SUPPORT. Vui lòng nhập lại!");
        }

        System.out.println("\nThông tin nhân viên hỗ trợ:");
        System.out.println("- Họ tên: " + staff.getFullName());
        System.out.println("- Phòng ban: " + staff.getDepartment());

        String confirm = ScannerUtil.readString("Xác nhận phân công " + staff.getFullName() + " cho đơn #" + bookingId + "? (y/n): ");
        if (!confirm.equalsIgnoreCase("y")) {
            System.out.println("⚠ Đã hủy thao tác.");
            return;
        }

        if (bookingService.assign(bookingId, supportId)) {
            System.out.println("✅ Đã phân công thành công!");
        } else {
            System.out.println("❌ Lỗi hệ thống: Không thể hoàn tất phân công.");
        }
    }
}

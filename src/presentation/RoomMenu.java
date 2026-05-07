package presentation;

import entity.enums.RoomStatus;
import entity.masterdata.Room;
import service.masterdata.RoomService;
import util.ScannerUtil;
import java.util.List;

public class RoomMenu {
    private final RoomService roomService;

    public RoomMenu() {
        this.roomService = new RoomService();
    }

    public void showMenu() {
        boolean isBack = false;
        while (!isBack) {
            System.out.println("\n--- 1. QUẢN LÝ PHÒNG HỌP ---");
            System.out.println("1. Hiển thị danh sách phòng");
            System.out.println("2. Thêm phòng mới");
            System.out.println("3. Sửa thông tin phòng");
            System.out.println("4. Xóa phòng");
            System.out.println("5. Tìm kiếm phòng theo tên");
            System.out.println("0. Quay lại menu chính");
            System.out.println("-----------------------------");
            
            int choice = ScannerUtil.readInt("Lựa chọn của bạn: ");
            switch (choice) {
                case 1: showAllRooms(); break;
                case 2: addNewRoom(); break;
                case 3: updateRoom(); break;
                case 4: deleteRoom(); break;
                case 5: findRoomByName(); break;
                case 0: isBack = true; break;
                default: System.out.println("❌ Lựa chọn không hợp lệ!");
            }
        }
    }

    private void showAllRooms() {
        List<Room> rooms = roomService.findAll();
        displayRoomTable(rooms);
    }

    /**
     * Helper method để hiển thị bảng phòng họp đầy đủ thông tin
     */
    private void displayRoomTable(List<Room> list) {
        if (list.isEmpty()) {
            System.out.println("📭 Không có dữ liệu phòng họp.");
            return;
        }
        System.out.println("\n" + "=".repeat(125));
        System.out.printf("| %-3s | %-18s | %-8s | %-20s | %-12s | %-30s |\n", 
            "ID", "Tên phòng", "Sức chứa", "Vị trí", "Trạng thái", "Thiết bị cố định");
        System.out.println("-".repeat(125));
        for (Room r : list) {
            System.out.printf("| %-3d | %-18s | %-8d | %-20s | %-12s | %-30s |\n", 
                r.getRoomId(), r.getName(), r.getCapacity(), r.getLocation(), r.getStatus(), 
                (r.getFixedEquipment() == null ? "" : r.getFixedEquipment()));
        }
        System.out.println("=".repeat(125));
    }

    private void addNewRoom() {
        System.out.println("\n--- THÊM PHÒNG MỚI ---");
        String name = ScannerUtil.readString("Tên phòng: ");
        int capacity = ScannerUtil.readInt("Sức chứa: ", 1);
        String location = ScannerUtil.readString("Vị trí: ");
        String fixedEq = ScannerUtil.readString("Thiết bị cố định (cách nhau bởi dấu phẩy): ");

        Room room = new Room();
        room.setName(name);
        room.setCapacity(capacity);
        room.setLocation(location);
        room.setFixedEquipment(fixedEq);
        room.setStatus(RoomStatus.AVAILABLE);

        if (roomService.create(room)) {
            System.out.println("✅ Thêm phòng mới thành công!");
        } else {
            System.out.println("❌ Thêm phòng thất bại. Vui lòng kiểm tra lại!");
        }
    }

    private void updateRoom() {
        int id = ScannerUtil.readInt("Nhập ID phòng cần sửa: ");
        Room target = roomService.findById(id);
        if (target == null) {
            System.out.println("❌ Không tìm thấy phòng với ID " + id);
            return;
        }

        System.out.println(">> Đang sửa phòng: " + target.getName());
        String newName = ScannerUtil.readOptionalString("Tên mới (Enter để giữ nguyên [" + target.getName() + "]): ");
        if (!newName.isEmpty()) target.setName(newName);

        while (true) {
            String capStr = ScannerUtil.readOptionalString("Sức chứa mới (Enter để giữ nguyên [" + target.getCapacity() + "]): ");
            if (capStr.isEmpty()) break;
            try {
                int newCap = Integer.parseInt(capStr);
                if (newCap < 1) {
                    System.out.println("❌ Lỗi: Sức chứa phải ít nhất là 1!");
                    continue;
                }
                target.setCapacity(newCap);
                break;
            } catch (NumberFormatException e) {
                System.out.println("❌ Lỗi: Vui lòng nhập số nguyên cho sức chứa!");
            }
        }

        String loc = ScannerUtil.readOptionalString("Vị trí mới (Enter để giữ nguyên [" + target.getLocation() + "]): ");
        if (!loc.isEmpty()) target.setLocation(loc);

        String fixedEq = ScannerUtil.readOptionalString("Thiết bị cố định mới (Enter để giữ nguyên [" + target.getFixedEquipment() + "]): ");
        if (!fixedEq.isEmpty()) target.setFixedEquipment(fixedEq);

        System.out.println("Trạng thái hiện tại: " + target.getStatus());
        System.out.println("1. AVAILABLE | 2. MAINTENANCE");
        
        while (true) {
            int stChoice = ScannerUtil.readInt("Chọn trạng thái mới (0 để giữ nguyên): ", 0, 2);
            if (stChoice == 0) break;
            if (stChoice == 1) {
                target.setStatus(RoomStatus.AVAILABLE);
                break;
            } else if (stChoice == 2) {
                target.setStatus(RoomStatus.MAINTENANCE);
                break;
            } else {
                System.out.println("❌ Lựa chọn không hợp lệ! Vui lòng chọn 1, 2 hoặc 0.");
            }
        }

        if (roomService.update(target)) {
            System.out.println("✅ Cập nhật phòng thành công!");
        } else {
            System.out.println("❌ Cập nhật thất bại!");
        }
    }

    private void deleteRoom() {
        int id = ScannerUtil.readInt("Nhập ID phòng cần xóa: ");
        Room target = roomService.findById(id);
        if (target == null) {
            System.out.println("❌ Không tìm thấy phòng với ID " + id);
            return;
        }

        System.out.println("\n>> THÔNG TIN PHÒNG SẮP XÓA:");
        displayRoomTable(List.of(target));

        String confirm;
        while (true) {
            confirm = ScannerUtil.readString("⚠️ Bạn có chắc chắn muốn xóa phòng này? (Y/N): ");
            if (confirm.equalsIgnoreCase("Y") || confirm.equalsIgnoreCase("N")) {
                break;
            }
            System.out.println("❌ Lỗi: Vui lòng chỉ nhập 'Y' (Đồng ý) hoặc 'N' (Hủy bỏ)!");
        }

        if (confirm.equalsIgnoreCase("Y")) {
            if (roomService.delete(id)) {
                System.out.println("✅ Đã xóa phòng thành công!");
            } else {
                System.out.println("❌ Không thể xóa phòng này (có thể do đã có đơn đặt phòng liên quan).");
            }
        } else {
            System.out.println("ℹ️ Đã hủy lệnh xóa.");
        }
    }

    private void findRoomByName() {
        String name = ScannerUtil.readString("Nhập tên phòng cần tìm: ");
        List<Room> result = roomService.findByName(name);
        if (result.isEmpty()) {
            System.out.println("❌ Không tìm thấy phòng nào chứa tên: " + name);
        } else {
            System.out.println("\n>> KẾT QUẢ TÌM KIẾM:");
            displayRoomTable(result);
        }
    }
}

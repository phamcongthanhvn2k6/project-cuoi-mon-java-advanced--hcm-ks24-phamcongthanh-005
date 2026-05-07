package presentation;

import entity.enums.EquipmentStatus;
import entity.masterdata.Equipment;
import service.masterdata.EquipmentService;
import util.ScannerUtil;
import java.util.List;

public class EquipmentMenu {
    private final EquipmentService equipmentService;

    public EquipmentMenu() {
        this.equipmentService = new EquipmentService();
    }

    public void showMenu() {
        boolean isBack = false;
        while (!isBack) {
            System.out.println("\n--- 2. QUẢN LÝ THIẾT BỊ DI ĐỘNG ---");
            System.out.println("1. Hiển thị danh sách thiết bị");
            System.out.println("2. Thêm thiết bị mới");
            System.out.println("3. Sửa thông tin thiết bị");
            System.out.println("4. Xóa thiết bị");
            System.out.println("0. Quay lại menu chính");
            System.out.println("----------------------------------");
            
            int choice = ScannerUtil.readInt("Lựa chọn của bạn: ");
            switch (choice) {
                case 1: showAllEquipments(); break;
                case 2: addNewEquipment(); break;
                case 3: updateEquipment(); break;
                case 4: deleteEquipment(); break;
                case 0: isBack = true; break;
                default: System.out.println("❌ Lừa chọn không hợp lệ!");
            }
        }
    }

    private void showAllEquipments() {
        List<Equipment> list = equipmentService.findAll();
        System.out.println("\n" + "=".repeat(70));
        System.out.printf("| %-3s | %-20s | %-5s | %-5s | %-12s |\n", "ID", "Tên thiết bị", "Tổng", "Sẵn", "Trạng thái");
        System.out.println("-".repeat(70));
        for (Equipment e : list) {
            System.out.printf("| %-3d | %-20s | %-5d | %-5d | %-12s |\n", 
                e.getEquipmentId(), e.getName(), e.getTotalQuantity(), e.getAvailableQuantity(), e.getStatus());
        }
        System.out.println("=".repeat(70));
    }

    private void addNewEquipment() {
        System.out.println("\n--- THÊM THIẾT BỊ MỚI ---");
        String name = ScannerUtil.readString("Tên thiết bị: ");
        int total = ScannerUtil.readInt("Số lượng tổng: ", 0);
        
        Equipment eq = new Equipment();
        eq.setName(name);
        eq.setTotalQuantity(total);
        eq.setAvailableQuantity(total);
        eq.setStatus(EquipmentStatus.GOOD);

        if (equipmentService.create(eq)) {
            System.out.println("✅ Thêm thiết bị thành công!");
        } else {
            System.out.println("❌ Thất bại!");
        }
    }

    private void updateEquipment() {
        int id = ScannerUtil.readInt("Nhập ID thiết bị cần sửa: ");
        Equipment target = equipmentService.findById(id);
        if (target == null) {
            System.out.println("❌ Không tìm thấy thiết bị!");
            return;
        }

        System.out.println(">> Đang sửa: " + target.getName());
        String name = ScannerUtil.readOptionalString("Tên mới (Enter để giữ nguyên): ");
        if (!name.isEmpty()) target.setName(name);

        while (true) {
            String total = ScannerUtil.readOptionalString("Tổng số lượng mới (Enter để giữ nguyên): ");
            if (total.isEmpty()) break;
            try {
                int newTotal = Integer.parseInt(total);
                if (newTotal < 0) {
                    System.out.println("❌ Lỗi: Số lượng không được âm!");
                    continue;
                }
                target.setTotalQuantity(newTotal);
                target.setAvailableQuantity(newTotal); 
                break;
            } catch (NumberFormatException e) {
                System.out.println("❌ Lỗi: Vui lòng nhập số nguyên cho số lượng!");
            }
        }

        if (equipmentService.update(target)) {
            System.out.println("✅ Cập nhật thành công!");
        } else {
            System.out.println("❌ Thất bại!");
        }
    }

    private void deleteEquipment() {
        int id = ScannerUtil.readInt("Nhập ID cần xóa: ");
        if (equipmentService.delete(id)) {
            System.out.println("✅ Đã xóa!");
        } else {
            System.out.println("❌ Thất bại!");
        }
    }
}

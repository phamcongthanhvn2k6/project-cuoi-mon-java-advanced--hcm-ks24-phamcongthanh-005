package presentation;

import entity.masterdata.Service;
import service.masterdata.ServiceService;
import util.ScannerUtil;
import java.math.BigDecimal;
import java.util.List;

public class ServiceMenu {
    private final ServiceService serviceService;

    public ServiceMenu() {
        this.serviceService = new ServiceService();
    }

    public void showMenu() {
        boolean isBack = false;
        while (!isBack) {
            System.out.println("\n--- 3. QUẢN LÝ DỊCH VỤ VĂN PHÒNG ---");
            System.out.println("1. Hiển thị danh sách dịch vụ");
            System.out.println("2. Thêm dịch vụ mới");
            System.out.println("3. Sửa thông tin dịch vụ");
            System.out.println("4. Xóa dịch vụ");
            System.out.println("0. Quay lại menu chính");
            System.out.println("-----------------------------------");
            
            int choice = ScannerUtil.readInt("Lựa chọn của bạn: ");
            switch (choice) {
                case 1: showAllServices(); break;
                case 2: addNewService(); break;
                case 3: updateService(); break;
                case 4: deleteService(); break;
                case 0: isBack = true; break;
                default: System.out.println("❌ Lựa chọn không hợp lệ!");
            }
        }
    }

    private void showAllServices() {
        List<Service> list = serviceService.findAll();
        displayServiceTable(list);
    }

    private void displayServiceTable(List<Service> list) {
        if (list.isEmpty()) {
            System.out.println("📭 Không có dữ liệu dịch vụ.");
            return;
        }
        System.out.println("\n" + "=".repeat(75));
        System.out.printf("| %-3s | %-25s | %-12s | %-25s |\n", "ID", "Tên dịch vụ", "Đơn giá", "Mô tả");
        System.out.println("-".repeat(75));
        for (Service s : list) {
            System.out.printf("| %-3d | %-25s | %-12.2f | %-25s |\n", 
                s.getServiceId(), s.getName(), s.getUnitPrice(), s.getDescription());
        }
        System.out.println("=".repeat(75));
    }

    private void addNewService() {
        System.out.println("\n--- THÊM DỊCH VỤ MỚI ---");
        String name = ScannerUtil.readString("Tên dịch vụ: ");
        String desc = ScannerUtil.readString("Mô tả: ");
        double price = ScannerUtil.readDouble("Đơn giá: ", 0.0);

        Service s = new Service();
        s.setName(name);
        s.setDescription(desc);
        s.setUnitPrice(BigDecimal.valueOf(price));

        if (serviceService.create(s)) {
            System.out.println("✅ Thêm dịch vụ thành công!");
        } else {
            System.out.println("❌ Thất bại!");
        }
    }

    private void updateService() {
        int id = ScannerUtil.readInt("Nhập ID cần sửa: ");
        Service target = serviceService.findById(id);
        if (target == null) {
            System.out.println("❌ Không tìm thấy dịch vụ!");
            return;
        }

        System.out.println("\n>> ĐANG SỬA DỊCH VỤ: " + target.getName());
        
        String name = ScannerUtil.readOptionalString("Tên mới (Enter để giữ nguyên [" + target.getName() + "]): ");
        if (!name.isEmpty()) target.setName(name);

        String desc = ScannerUtil.readOptionalString("Mô tả mới (Enter để giữ nguyên [" + target.getDescription() + "]): ");
        if (!desc.isEmpty()) target.setDescription(desc);

        while (true) {
            String priceStr = ScannerUtil.readOptionalString("Giá mới (Enter để giữ nguyên [" + target.getUnitPrice() + "]): ");
            if (priceStr.isEmpty()) break;
            try {
                BigDecimal newPrice = new BigDecimal(priceStr);
                if (newPrice.compareTo(BigDecimal.ZERO) < 0) {
                    System.out.println("❌ Lỗi: Đơn giá không được âm!");
                    continue;
                }
                target.setUnitPrice(newPrice);
                break;
            } catch (NumberFormatException e) {
                System.out.println("❌ Lỗi: Vui lòng nhập số hợp lệ cho đơn giá!");
            }
        }

        if (serviceService.update(target)) {
            System.out.println("✅ Cập nhật thành công!");
        } else {
            System.out.println("❌ Thất bại!");
        }
    }

    private void deleteService() {
        int id = ScannerUtil.readInt("Nhập ID cần xóa: ");
        Service target = serviceService.findById(id);
        if (target == null) {
            System.out.println("❌ Không tìm thấy dịch vụ với ID " + id);
            return;
        }

        System.out.println("\n>> THÔNG TIN DỊCH VỤ SẮP XÓA:");
        displayServiceTable(List.of(target));

        String confirm;
        while (true) {
            confirm = ScannerUtil.readString("⚠️ Bạn có chắc chắn muốn xóa dịch vụ này? (Y/N): ");
            if (confirm.equalsIgnoreCase("Y") || confirm.equalsIgnoreCase("N")) {
                break;
            }
            System.out.println("❌ Lỗi: Vui lòng chỉ nhập 'Y' (Đồng ý) hoặc 'N' (Hủy bỏ)!");
        }

        if (confirm.equalsIgnoreCase("Y")) {
            if (serviceService.delete(id)) {
                System.out.println("✅ Đã xóa dịch vụ thành công!");
            } else {
                System.out.println("❌ Thất bại! Có thể dịch vụ này đang được sử dụng trong một đơn đặt.");
            }
        } else {
            System.out.println("ℹ️ Đã hủy lệnh xóa.");
        }
    }
}

package presentation;

import entity.auth.User;
import entity.enums.Role;
import service.auth.UserService;
import util.ScannerUtil;
import util.ValidationUtil;
import java.util.List;

public class UserMenu {
    private final UserService userService;

    public UserMenu() {
        this.userService = new UserService();
    }

    public void showMenu() {
        boolean isBack = false;
        while (!isBack) {
            System.out.println("\n--- 4. QUẢN LÝ NGƯỜI DÙNG ---");
            System.out.println("1. Hiển thị danh sách người dùng");
            System.out.println("2. Thay đổi vai trò người dùng (Cấp quyền)");
            System.out.println("3. Thêm tài khoản Quản trị / Hỗ trợ mới");
            System.out.println("0. Quay lại menu chính");
            System.out.println("-----------------------------");
            
            int choice = ScannerUtil.readInt("Lựa chọn của bạn: ");
            switch (choice) {
                case 1: showAllUsers(); break;
                case 2: changeUserRole(); break;
                case 3: addNewUser(); break;
                case 0: isBack = true; break;
                default: System.out.println("❌ Lựa chọn không hợp lệ!");
            }
        }
    }

    private void showAllUsers() {
        List<User> list = userService.findAll();
        System.out.println("\n" + "=".repeat(100));
        System.out.printf("| %-3s | %-15s | %-20s | %-15s | %-12s |\n", "ID", "Username", "Họ tên", "Phòng ban", "Vai trò");
        System.out.println("-".repeat(100));
        for (User u : list) {
            System.out.printf("| %-3d | %-15s | %-20s | %-15s | %-12s |\n", 
                u.getUserId(), u.getUsername(), u.getFullName(), u.getDepartment(), u.getRole());
        }
        System.out.println("=".repeat(100));
    }

    private void changeUserRole() {
        int id = ScannerUtil.readInt("Nhập ID người dùng cần cấp quyền: ", 1);
        User target = userService.findById(id);
        if (target == null) {
            System.out.println("❌ Không tìm thấy người dùng!");
            return;
        }

        System.out.println(">> Người dùng: " + target.getFullName() + " | Quyền hiện tại: " + target.getRole());
        System.out.println("Chọn quyền mới:");
        System.out.println("1. ADMIN");
        System.out.println("2. EMPLOYEE");
        System.out.println("3. SUPPORT");
        
        int choice = ScannerUtil.readInt("Lựa chọn: ", 1, 3);
        Role newRole = null;
        if (choice == 1) newRole = Role.ADMIN;
        else if (choice == 2) newRole = Role.EMPLOYEE;
        else if (choice == 3) newRole = Role.SUPPORT;

        if (newRole != null) {
            if (userService.changeRole(id, newRole)) {
                System.out.println("✅ Cập nhật quyền thành công!");
            } else {
                System.out.println("❌ Thất bại!");
            }
        } else {
            System.out.println("❌ Lựa chọn không hợp lệ!");
        }
    }

    /**
     * Chức năng tạo trực tiếp tài khoản Admin hoặc Support
     */
    private void addNewUser() {
        System.out.println("\n--- THÊM NGƯỜI DÙNG MỚI ---");
        
        String username;
        while (true) {
            username = ScannerUtil.readString("Tên đăng nhập: ");
            if (!userService.isUsernameExists(username)) break;
            System.out.println("❌ Lỗi: Tên đăng nhập đã tồn tại! Vui lòng chọn tên khác.");
        }
        
        String password;
        while (true) {
            password = ScannerUtil.readString("Mật khẩu (ít nhất 6 ký tự): ");
            if (password.length() >= 6) break;
            System.out.println("❌ Lỗi: Mật khẩu phải có ít nhất 6 ký tự!");
        }
        
        String fullName = ScannerUtil.readString("Họ tên: ");

        String email;
        while (true) {
            email = ScannerUtil.readString("Email: ");
            if (!ValidationUtil.isValidEmail(email)) {
                System.out.println("❌ Lỗi: Định dạng email không hợp lệ!");
                continue;
            }
            if (!userService.isEmailExists(email)) break;
            System.out.println("❌ Lỗi: Email đã tồn tại trong hệ thống!");
        }

        String phone;
        while (true) {
            phone = ScannerUtil.readString("Số điện thoại: ");
            if (!ValidationUtil.isValidPhone(phone)) {
                System.out.println("❌ Lỗi: Số điện thoại phải là 10-11 chữ số!");
                continue;
            }
            if (!userService.isPhoneExists(phone)) break;
            System.out.println("❌ Lỗi: Số điện thoại đã tồn tại trong hệ thống!");
        }

        String department = ScannerUtil.readString("Phòng ban: ");
        
        System.out.println("Chọn vai trò:");
        System.out.println("1. ADMIN | 2. SUPPORT");
        int roleChoice = ScannerUtil.readInt("Lựa chọn: ", 1, 2);
        Role role = (roleChoice == 1) ? Role.ADMIN : Role.SUPPORT;
        
        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(password); // Sẽ được AuthService băm mật khẩu
        newUser.setFullName(fullName);
        newUser.setEmail(email);
        newUser.setPhone(phone);
        newUser.setDepartment(department);
        newUser.setRole(role);
        
        // Tái sử dụng nghiệp vụ đăng ký sẵn có trong AuthService
        if (new service.auth.AuthService().register(newUser)) {
            System.out.println("✅ Đã tạo tài khoản thành công!");
        } else {
            System.out.println("❌ Thất bại: Không thể tạo tài khoản.");
        }
    }
}

package presentation;

import entity.auth.User;
import entity.enums.Role;
import service.auth.AuthService;
import service.auth.UserService;
import util.ScannerUtil;
import util.ValidationUtil;

public class AuthMenu {
    private final AuthService authService;
    private final UserService userService;

    public AuthMenu() {
        this.authService = new AuthService();
        this.userService = new UserService();
    }

    public User showMenuAuth() {
        while (true) {
            System.out.println("\n**************************************************");
            System.out.println("*   HỆ THỐNG QUẢN LÝ ĐẶT PHÒNG HỌP & DỊCH VỤ     *");
            System.out.println("**************************************************");
            System.out.println("1. Đăng nhập");
            System.out.println("2. Đăng ký tài khoản (Dành cho Nhân viên)");
            System.out.println("0. Thoát chương trình");
            System.out.println("**************************************************");
            
            int choice = ScannerUtil.readInt("Chọn chức năng: ");
            
            switch (choice) {
                case 1:
                    User user = handleLogin();
                    if (user != null) return user;
                    break;
                case 2:
                    handleRegister();
                    break;
                case 0:
                    System.out.println("👋 Tạm biệt!");
                    System.exit(0);
                default:
                    System.out.println("❌ Lựa chọn không hợp lệ!");
            }
        }
    }

    private User handleLogin() {
        System.out.println("\n--- ĐĂNG NHẬP ---");
        String username = ScannerUtil.readString("Tên đăng nhập: ");
        String password = ScannerUtil.readString("Mật khẩu: ");
        
        User user = authService.login(username, password);
        if (user != null) {
            System.out.println("✅ Đăng nhập thành công! Chào mừng " + user.getFullName());
            return user;
        } else {
            System.out.println("❌ Sai tên đăng nhập hoặc mật khẩu!");
            return null;
        }
    }

    private void handleRegister() {
        System.out.println("\n--- ĐĂNG KÝ TÀI KHOẢN NHÂN VIÊN ---");
        
        String username;
        while (true) {
            username = ScannerUtil.readString("Tên đăng nhập mới: ");
            if (!userService.isUsernameExists(username)) break;
            System.out.println("❌ Lỗi: Tên đăng nhập đã tồn tại! Vui lòng chọn tên khác.");
        }
        
        String password;
        while (true) {
            password = ScannerUtil.readString("Mật khẩu (ít nhất 6 ký tự): ");
            if (password.length() >= 6) break;
            System.out.println("❌ Lỗi: Mật khẩu phải có ít nhất 6 ký tự!");
        }

        String fullName = ScannerUtil.readString("Họ và tên: ");
        
        String email;
        while (true) {
            email = ScannerUtil.readString("Email: ");
            if (!ValidationUtil.isValidEmail(email)) {
                System.out.println("❌ Lỗi: Email không đúng định dạng (ví dụ: abc@gmail.com)!");
                continue;
            }
            if (!userService.isEmailExists(email)) {
                break;
            }
            System.out.println("❌ Lỗi: Email này đã được sử dụng! Vui lòng dùng Email khác.");
        }

        String phone;
        while (true) {
            phone = ScannerUtil.readString("Số điện thoại: ");
            if (!ValidationUtil.isValidPhone(phone)) {
                System.out.println("❌ Lỗi: Số điện thoại phải bắt đầu bằng 0 và có 10-11 chữ số!");
                continue;
            }
            if (!userService.isPhoneExists(phone)) {
                break;
            }
            System.out.println("❌ Lỗi: Số điện thoại này đã được sử dụng!");
        }
        
        String department = ScannerUtil.readString("Phòng ban: ");

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(password);
        newUser.setFullName(fullName);
        newUser.setEmail(email);
        newUser.setPhone(phone);
        newUser.setDepartment(department);
        newUser.setRole(Role.EMPLOYEE); // Mặc định tự đăng ký là EMPLOYEE

        if (authService.register(newUser)) {
            System.out.println("✅ Đăng ký thành công! Bây giờ bạn có thể đăng nhập.");
        } else {
            System.out.println("❌ Đăng ký thất bại. Vui lòng thử lại!");
        }
    }
}

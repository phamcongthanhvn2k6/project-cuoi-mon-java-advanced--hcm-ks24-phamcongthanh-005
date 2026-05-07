package main;

import entity.auth.User;
import entity.enums.Role;
import presentation.AdminMenu;
import presentation.AuthMenu;
import presentation.EmployeeUI;
import presentation.SupportUI;

public class Main {
    public static void main(String[] args) {
        AuthMenu authMenu = new AuthMenu();

        while (true) {
            // 1. Điều hướng Đăng nhập/Đăng ký
            User currentUser = authMenu.showMenuAuth();

            if (currentUser != null) {
                // 2. Điều hướng Dashboard dựa trên Role sau khi đăng nhập thành công
                routeUserToDashboard(currentUser);
            }
        }
    }

    /**
     * Hàm điều hướng chính của chương trình
     */
    private static void routeUserToDashboard(User user) {
        Role role = user.getRole();
        
        switch (role) {
            case ADMIN:
                new AdminMenu(user).showMenu();
                break;
            case SUPPORT:
                new SupportUI(user).showMenu();
                break;
            case EMPLOYEE:
                new EmployeeUI(user).showMenu();
                break;
            default:
                System.out.println("❌ Lỗi: Vai trò người dùng không hợp lệ!");
        }
        
        System.out.println("\n🔒 Phiên làm việc đã kết thúc.");
    }
}

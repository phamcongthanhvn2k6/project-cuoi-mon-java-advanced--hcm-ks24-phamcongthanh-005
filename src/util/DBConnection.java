package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // Cấu hình kết nối MySQL (Laragon mặc định dùng cổng 3307)
    private static final String URL = "jdbc:mysql://localhost:3307/meeting_room_management";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Mật khẩu để trống theo yêu cầu của bạn

    /**
     * Phương thức lấy kết nối tới CSDL
     * @return Connection对象
     */
    public static Connection getConnection() {
        try {
            // Load driver (không bắt buộc với các phiên bản JDBC mới nhưng nên có để đảm bảo)
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("❌ Lỗi kết nối CSDL: " + e.getMessage());
            return null;
        }
    }

    /**
     * Phương thức kiểm tra kết nối nhanh
     */
    public static void main(String[] args) {
        if (getConnection() != null) {
            System.out.println("✅ Kết nối CSDL thành công!");
        } else {
            System.out.println("❌ Kết nối CSDL thất bại!");
        }
    }
}
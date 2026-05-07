package dao.masterdata;

import util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class SystemLogDAO {

    /**
     * Ghi nhật ký vào CSDL
     * @param userId ID người thực hiện (có thể null nếu là hệ thống)
     * @param action Hành động chính (Login, Create Booking, v.v.)
     * @param details Chi tiết hành động
     */
    public void log(Integer userId, String action, String details) {
        String sql = "INSERT INTO system_logs (user_id, action, details) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            if (userId != null) ps.setInt(1, userId);
            else ps.setNull(1, java.sql.Types.INTEGER);
            
            ps.setString(2, action);
            ps.setString(3, details);
            
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("❌ Lỗi ghi log: " + e.getMessage());
        }
    }
}

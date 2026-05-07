package dao.masterdata;

import util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {

    /**
     * Lưu thông báo cho người dùng
     */
    public boolean send(int userId, String message) {
        String sql = "INSERT INTO notifications (user_id, message) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, message);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi gửi thông báo: " + e.getMessage());
            return false;
        }
    }

    /**
     * Lấy danh sách thông báo chưa đọc của người dùng
     */
    public List<String> getUnreadNotifications(int userId) {
        List<String> list = new ArrayList<>();
        String sql = "SELECT message FROM notifications WHERE user_id = ? AND is_read = FALSE ORDER BY created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getString("message"));
                }
            }
            // Đánh dấu là đã đọc sau khi lấy
            markAsRead(userId);
        } catch (SQLException e) {
            System.err.println("❌ Lỗi truy vấn thông báo: " + e.getMessage());
        }
        return list;
    }

    private void markAsRead(int userId) {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (SQLException ignored) {}
    }
}

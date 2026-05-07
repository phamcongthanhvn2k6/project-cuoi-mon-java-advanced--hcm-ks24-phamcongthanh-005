package dao.booking;

import util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FeedbackDAO {

    /**
     * Lưu đánh giá cuộc họp vào CSDL
     */
    public boolean save(int bookingId, int rating, String comment) {
        String sql = "INSERT INTO feedbacks (booking_id, rating, comment) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, bookingId);
            ps.setInt(2, rating);
            ps.setString(3, comment);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi lưu Đánh giá: " + e.getMessage());
            return false;
        }
    }

    /**
     * Lấy điểm đánh giá trung bình của một phòng họp
     */
    public double getAverageRatingByRoom(int roomId) {
        String sql = "SELECT AVG(f.rating) as avg_rating " +
                     "FROM feedbacks f JOIN bookings b ON f.booking_id = b.booking_id " +
                     "WHERE b.room_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("avg_rating");
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi tính rating trung bình: " + e.getMessage());
        }
        return 0.0;
    }
}

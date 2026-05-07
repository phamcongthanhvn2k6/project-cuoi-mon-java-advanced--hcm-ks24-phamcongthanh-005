package dao.booking;

import entity.booking.Booking;
import entity.enums.BookingStatus;
import entity.enums.PreparationStatus;
import util.DBConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    /**
     * Tạo một đơn đặt phòng mới trong CSDL
     * @return ID của booking vừa tạo, -1 nếu thất bại
     */
    public int createBooking(Booking booking) {
        String sql = "INSERT INTO bookings (user_id, room_id, start_time, end_time, expected_participants, status, preparation_status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, booking.getUserId());
            ps.setInt(2, booking.getRoomId());
            ps.setTimestamp(3, Timestamp.valueOf(booking.getStartTime()));
            ps.setTimestamp(4, Timestamp.valueOf(booking.getEndTime()));
            ps.setInt(5, booking.getExpectedParticipants());
            ps.setString(6, booking.getStatus().name());
            ps.setString(7, booking.getPreparationStatus().name());

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi tạo Booking: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Kiểm tra xem phòng họp có bị trùng lịch trong khoảng thời gian xác định không
     */
    public boolean isRoomBooked(int roomId, LocalDateTime start, LocalDateTime end) {
        String sql = "SELECT COUNT(*) FROM bookings WHERE room_id = ? AND status = 'APPROVED' " +
                     "AND ((start_time < ? AND end_time > ?) OR (start_time < ? AND end_time > ?) OR (start_time >= ? AND end_time <= ?))";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, roomId);
            ps.setTimestamp(2, Timestamp.valueOf(end));
            ps.setTimestamp(3, Timestamp.valueOf(start));
            ps.setTimestamp(4, Timestamp.valueOf(end));
            ps.setTimestamp(5, Timestamp.valueOf(start));
            ps.setTimestamp(6, Timestamp.valueOf(start));
            ps.setTimestamp(7, Timestamp.valueOf(end));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi kiểm tra trùng lịch: " + e.getMessage());
        }
        return false;
    }

    public List<Booking> getAllBookings() {
        String sql = "SELECT b.*, u.full_name AS support_staff_name " +
                     "FROM bookings b LEFT JOIN users u ON b.support_staff_id = u.user_id";
        return findBySql(sql, null);
    }

    public List<Booking> getBookingsByUserId(int userId) {
        String sql = "SELECT b.*, u.full_name AS support_staff_name " +
                     "FROM bookings b LEFT JOIN users u ON b.support_staff_id = u.user_id " +
                     "WHERE b.user_id = ?";
        return findBySql(sql, userId);
    }

    public List<Booking> getBookingsBySupportId(int supportId) {
        String sql = "SELECT b.*, u.full_name AS support_staff_name " +
                     "FROM bookings b LEFT JOIN users u ON b.support_staff_id = u.user_id " +
                     "WHERE b.support_staff_id = ?";
        return findBySql(sql, supportId);
    }

    public Booking getBookingById(int id) {
        String sql = "SELECT b.*, u.full_name AS support_staff_name " +
                     "FROM bookings b LEFT JOIN users u ON b.support_staff_id = u.user_id " +
                     "WHERE b.booking_id = ?";
        List<Booking> list = findBySql(sql, id);
        return list.isEmpty() ? null : list.get(0);
    }

    public List<Booking> getBookingsByStatus(BookingStatus status) {
        String sql = "SELECT b.*, u.full_name AS support_staff_name " +
                     "FROM bookings b LEFT JOIN users u ON b.support_staff_id = u.user_id " +
                     "WHERE b.status = ?";
        return findBySql(sql, status.name());
    }

    public boolean updateStatus(int bookingId, BookingStatus status) {
        String sql = "UPDATE bookings SET status = ? WHERE booking_id = ?";
        return executeUpdate(sql, status.name(), bookingId);
    }

    public boolean assignSupport(int bookingId, int supportId) {
        String sql = "UPDATE bookings SET support_staff_id = ?, preparation_status = 'PREPARING' WHERE booking_id = ?";
        return executeUpdate(sql, supportId, bookingId);
    }

    public boolean updatePreparationStatus(int bookingId, PreparationStatus status) {
        String sql = "UPDATE bookings SET preparation_status = ? WHERE booking_id = ?";
        return executeUpdate(sql, status.name(), bookingId);
    }

    /**
     * TÍNH NĂNG NÂNG CAO: Tính tổng chi phí dịch vụ cho cuộc họp
     */
    public double calculateTotalCost(int bookingId) {
        String sql = "SELECT SUM(quantity * unit_price) as total FROM booking_services WHERE booking_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi tính toán chi phí: " + e.getMessage());
        }
        return 0.0;
    }

    /**
     * Lấy chi tiết các dịch vụ trong một đơn đặt phòng
     */
    public List<String> getBookingServiceDetails(int bookingId) {
        List<String> details = new ArrayList<>();
        String sql = "SELECT s.name, bs.quantity, bs.unit_price, (bs.quantity * bs.unit_price) as subtotal " +
                     "FROM booking_services bs JOIN services s ON bs.service_id = s.service_id " +
                     "WHERE bs.booking_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    details.add(String.format("%-25s | %-5d | %,12.2f | %,15.2f",
                            rs.getString("name"),
                            rs.getInt("quantity"),
                            rs.getDouble("unit_price"),
                            rs.getDouble("subtotal")));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi truy vấn chi tiết dịch vụ: " + e.getMessage());
        }
        return details;
    }

    /**
     * TÍNH NĂNG NÂNG CAO: Thống kê tần suất sử dụng các phòng họp
     */
    public List<String> getRoomUsageStats() {
        List<String> stats = new ArrayList<>();
        String sql = "SELECT r.name, COUNT(b.booking_id) as usage_count " +
                     "FROM rooms r LEFT JOIN bookings b ON r.room_id = b.room_id " +
                     "GROUP BY r.room_id ORDER BY usage_count DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                stats.add(String.format("%-25s | %d lần", rs.getString("name"), rs.getInt("usage_count")));
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi lấy thống kê: " + e.getMessage());
        }
        return stats;
    }

    private List<Booking> findBySql(String sql, Object param) {
        List<Booking> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) {
                if (param instanceof Integer) ps.setInt(1, (Integer) param);
                else ps.setString(1, (String) param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToBooking(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi truy vấn Booking: " + e.getMessage());
        }
        return list;
    }

    private boolean executeUpdate(String sql, Object... params) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi cập nhật Booking: " + e.getMessage());
            return false;
        }
    }

    private Booking mapResultSetToBooking(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setBookingId(rs.getInt("booking_id"));
        b.setUserId(rs.getInt("user_id"));
        b.setRoomId(rs.getInt("room_id"));
        b.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());
        b.setEndTime(rs.getTimestamp("end_time").toLocalDateTime());
        b.setExpectedParticipants(rs.getInt("expected_participants"));
        b.setStatus(BookingStatus.valueOf(rs.getString("status")));
        b.setPreparationStatus(PreparationStatus.valueOf(rs.getString("preparation_status")));
        
        int supportStaffId = rs.getInt("support_staff_id");
        if (!rs.wasNull()) {
            b.setSupportStaffId(supportStaffId);
        }
        
        // Lấy tên nhân viên hỗ trợ từ cột JOIN (nếu có)
        try {
            String staffName = rs.getString("support_staff_name");
            b.setSupportStaffName(staffName != null ? staffName : "Chưa phân công");
        } catch (SQLException e) {
            // Trường hợp SQL không có JOIN (ví dụ trong các query cũ hoặc query đặc thù)
            b.setSupportStaffName("Lỗi dữ liệu");
        }
        
        return b;
    }
}
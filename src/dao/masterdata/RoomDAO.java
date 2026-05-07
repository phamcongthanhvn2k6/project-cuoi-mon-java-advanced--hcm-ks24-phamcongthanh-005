package dao.masterdata;

import util.DBConnection;
import entity.masterdata.Room;
import entity.enums.RoomStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {

    /**
     * Lấy danh sách toàn bộ phòng họp
     */
    public List<Room> getAllRooms() {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM rooms";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                rooms.add(mapResultSetToRoom(rs));
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi lấy danh sách phòng: " + e.getMessage());
        }
        return rooms;
    }

    /**
     * Lấy danh sách các phòng đang rảnh (AVAILABLE)
     */
    public List<Room> getAvailableRooms() {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM rooms WHERE status = 'AVAILABLE'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                rooms.add(mapResultSetToRoom(rs));
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi lấy danh sách phòng trống: " + e.getMessage());
        }
        return rooms;
    }

    /**
     * Lấy thông tin 1 phòng theo ID
     */
    public Room getRoomById(int roomId) {
        String sql = "SELECT * FROM rooms WHERE room_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToRoom(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi lấy thông tin phòng: " + e.getMessage());
        }
        return null;
    }

    /**
     * Thêm phòng họp mới (Dành cho Admin)
     */
    public boolean addRoom(Room room) {
        String sql = "INSERT INTO rooms (name, capacity, location, fixed_equipment, status) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, room.getName());
            ps.setInt(2, room.getCapacity());
            ps.setString(3, room.getLocation());
            ps.setString(4, room.getFixedEquipment());
            ps.setString(5, room.getStatus().name());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi thêm phòng mới: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cập nhật thông tin phòng họp (Dành cho Admin)
     */
    public boolean updateRoom(Room room) {
        String sql = "UPDATE rooms SET name = ?, capacity = ?, location = ?, fixed_equipment = ?, status = ? WHERE room_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, room.getName());
            ps.setInt(2, room.getCapacity());
            ps.setString(3, room.getLocation());
            ps.setString(4, room.getFixedEquipment());
            ps.setString(5, room.getStatus().name());
            ps.setInt(6, room.getRoomId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi cập nhật thông tin phòng: " + e.getMessage());
            return false;
        }
    }

    /**
     * Xóa phòng họp (Dành cho Admin)
     */
    public boolean deleteRoom(int roomId) {
        String sql = "DELETE FROM rooms WHERE room_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, roomId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi xóa phòng (có thể đang có booking liên quan): " + e.getMessage());
            return false;
        }
    }

    /**
     * Tìm kiếm phòng theo tên (tìm kiếm tương đối)
     */
    public List<Room> searchByName(String keyword) {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM rooms WHERE name LIKE ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rooms.add(mapResultSetToRoom(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi tìm kiếm phòng: " + e.getMessage());
        }
        return rooms;
    }

    /**
     * Cập nhật trạng thái phòng (Ví dụ: Từ AVAILABLE sang MAINTENANCE)
     */
    public boolean updateRoomStatus(int roomId, RoomStatus newStatus) {
        String sql = "UPDATE rooms SET status = ? WHERE room_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newStatus.name());
            ps.setInt(2, roomId);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi cập nhật trạng thái phòng: " + e.getMessage());
            return false;
        }
    }

    /**
     * Hàm dùng chung để map ResultSet sang Entity Room
     */
    private Room mapResultSetToRoom(ResultSet rs) throws SQLException {
        Room room = new Room();
        room.setRoomId(rs.getInt("room_id"));
        room.setName(rs.getString("name"));
        room.setCapacity(rs.getInt("capacity"));
        room.setLocation(rs.getString("location"));
        room.setFixedEquipment(rs.getString("fixed_equipment"));
        room.setStatus(RoomStatus.valueOf(rs.getString("status")));
        return room;
    }
}
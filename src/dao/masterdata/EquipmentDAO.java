package dao.masterdata;

import util.DBConnection;
import entity.masterdata.Equipment;
import entity.enums.EquipmentStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EquipmentDAO {

    public List<Equipment> getAllEquipments() {
        List<Equipment> list = new ArrayList<>();
        String sql = "SELECT * FROM equipments";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToEquipment(rs));
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi lấy danh sách thiết bị: " + e.getMessage());
        }
        return list;
    }

    public Equipment getEquipmentById(int id) {
        String sql = "SELECT * FROM equipments WHERE equipment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToEquipment(rs);
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi tìm thiết bị: " + e.getMessage());
        }
        return null;
    }

    public boolean addEquipment(Equipment eq) {
        String sql = "INSERT INTO equipments (name, total_quantity, available_quantity, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, eq.getName());
            ps.setInt(2, eq.getTotalQuantity());
            ps.setInt(3, eq.getAvailableQuantity());
            ps.setString(4, eq.getStatus().name());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi thêm thiết bị: " + e.getMessage());
            return false;
        }
    }

    public boolean updateEquipment(Equipment eq) {
        String sql = "UPDATE equipments SET name = ?, total_quantity = ?, available_quantity = ?, status = ? WHERE equipment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, eq.getName());
            ps.setInt(2, eq.getTotalQuantity());
            ps.setInt(3, eq.getAvailableQuantity());
            ps.setString(4, eq.getStatus().name());
            ps.setInt(5, eq.getEquipmentId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi cập nhật thiết bị: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteEquipment(int id) {
        String sql = "DELETE FROM equipments WHERE equipment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi xóa thiết bị: " + e.getMessage());
            return false;
        }
    }

    // Hàm cập nhật số lượng thiết bị khả dụng (Dùng khi duyệt/hủy phòng)
    public boolean updateAvailableQuantity(int equipmentId, int newQuantity) {
        String sql = "UPDATE equipments SET available_quantity = ? WHERE equipment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newQuantity);
            ps.setInt(2, equipmentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi cập nhật số lượng thiết bị: " + e.getMessage());
            return false;
        }
    }

    private Equipment mapResultSetToEquipment(ResultSet rs) throws SQLException {
        Equipment eq = new Equipment();
        eq.setEquipmentId(rs.getInt("equipment_id"));
        eq.setName(rs.getString("name"));
        eq.setTotalQuantity(rs.getInt("total_quantity"));
        eq.setAvailableQuantity(rs.getInt("available_quantity"));
        eq.setStatus(EquipmentStatus.valueOf(rs.getString("status")));
        return eq;
    }
}
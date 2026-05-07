package dao.masterdata;

import util.DBConnection;
import entity.masterdata.Service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ServiceDAO {

    public List<Service> getAllServices() {
        List<Service> list = new ArrayList<>();
        String sql = "SELECT * FROM services";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToService(rs));
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi lấy danh sách dịch vụ: " + e.getMessage());
        }
        return list;
    }

    public Service getServiceById(int id) {
        String sql = "SELECT * FROM services WHERE service_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToService(rs);
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi tìm dịch vụ: " + e.getMessage());
        }
        return null;
    }

    public boolean addService(Service s) {
        String sql = "INSERT INTO services (name, description, unit_price) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getDescription());
            ps.setBigDecimal(3, s.getUnitPrice());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi thêm dịch vụ: " + e.getMessage());
            return false;
        }
    }

    public boolean updateService(Service s) {
        String sql = "UPDATE services SET name = ?, description = ?, unit_price = ? WHERE service_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getDescription());
            ps.setBigDecimal(3, s.getUnitPrice());
            ps.setInt(4, s.getServiceId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi cập nhật dịch vụ: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteService(int id) {
        String sql = "DELETE FROM services WHERE service_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi xóa dịch vụ: " + e.getMessage());
            return false;
        }
    }

    private Service mapResultSetToService(ResultSet rs) throws SQLException {
        Service s = new Service();
        s.setServiceId(rs.getInt("service_id"));
        s.setName(rs.getString("name"));
        s.setDescription(rs.getString("description"));
        s.setUnitPrice(rs.getBigDecimal("unit_price"));
        return s;
    }
}
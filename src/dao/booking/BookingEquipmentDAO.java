package dao.booking;

import util.DBConnection;
import entity.booking.BookingEquipment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class BookingEquipmentDAO {

    public boolean addBookingEquipment(BookingEquipment be) {
        String sql = "INSERT INTO booking_equipments (booking_id, equipment_id, quantity) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, be.getBookingId());
            ps.setInt(2, be.getEquipmentId());
            ps.setInt(3, be.getQuantity());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi thêm thiết bị cho booking: " + e.getMessage());
            return false;
        }
    }
}
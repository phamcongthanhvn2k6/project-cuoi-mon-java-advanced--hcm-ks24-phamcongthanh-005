package dao.booking;

import util.DBConnection;
import entity.booking.BookingService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class BookingServiceDAO {

    public boolean addBookingService(BookingService bs) {
        String sql = "INSERT INTO booking_services (booking_id, service_id, quantity, unit_price) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bs.getBookingId());
            ps.setInt(2, bs.getServiceId());
            ps.setInt(3, bs.getQuantity());
            ps.setBigDecimal(4, bs.getUnitPrice());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi thêm dịch vụ cho booking: " + e.getMessage());
            return false;
        }
    }
}
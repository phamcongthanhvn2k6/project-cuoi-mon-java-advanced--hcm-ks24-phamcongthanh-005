package service.booking;

import dao.booking.BookingDAO;
import java.util.List;

public class StatisticsService {
    private final BookingDAO bookingDAO;

    public StatisticsService() {
        this.bookingDAO = new BookingDAO();
    }

    /**
     * Lấy thống kê tần suất sử dụng các phòng họp
     */
    public List<String> getRoomUsageStatistics() {
        return bookingDAO.getRoomUsageStats();
    }

    /**
     * Tính tổng chi phí dịch vụ của một đơn đặt phòng cụ thể
     */
    public double getBookingRevenue(int bookingId) {
        return bookingDAO.calculateTotalCost(bookingId);
    }

    public List<String> getBookingServiceDetails(int bookingId) {
        return bookingDAO.getBookingServiceDetails(bookingId);
    }
}

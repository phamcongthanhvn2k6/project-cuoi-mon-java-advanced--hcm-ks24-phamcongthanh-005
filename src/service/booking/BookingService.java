package service.booking;

import dao.booking.BookingDAO;
import dao.booking.BookingEquipmentDAO;
import dao.booking.BookingServiceDAO;
import dao.masterdata.RoomDAO;
import entity.booking.Booking;
import entity.booking.BookingEquipment;
import entity.masterdata.Room;
import service.masterdata.NotificationService;
import service.masterdata.SystemLogService;

import java.time.LocalDateTime;
import java.util.List;

public class BookingService {
    private final BookingDAO bookingDAO;
    private final BookingEquipmentDAO bookingEqDAO;
    private final BookingServiceDAO bookingServDAO;
    private final RoomDAO roomDAO;
    private final NotificationService notificationService;

    public BookingService() {
        this.bookingDAO = new BookingDAO();
        this.bookingEqDAO = new BookingEquipmentDAO();
        this.bookingServDAO = new BookingServiceDAO();
        this.roomDAO = new RoomDAO();
        this.notificationService = new NotificationService();
    }

    /**
     * Quy trình xử lý đặt phòng (Phòng -> Thiết bị -> Dịch vụ)
     */
    public String processBooking(Booking booking, List<BookingEquipment> equipments, List<entity.booking.BookingService> services) {
        // Validation logic
        if (booking.getStartTime().isBefore(LocalDateTime.now())) return "Thời gian bắt đầu không được ở quá khứ.";
        if (!booking.getStartTime().isBefore(booking.getEndTime())) return "Thời gian kết thúc phải sau thời gian bắt đầu.";

        Room room = roomDAO.getRoomById(booking.getRoomId());
        if (room == null) return "Phòng không tồn tại.";
        if (booking.getExpectedParticipants() > room.getCapacity()) return "Số lượng người vượt quá sức chứa.";

        if (bookingDAO.isRoomBooked(booking.getRoomId(), booking.getStartTime(), booking.getEndTime())) {
            return "Phòng đã có người đặt trong thời gian này.";
        }

        int bookingId = bookingDAO.createBooking(booking);
        if (bookingId == -1) return "Lỗi lưu dữ liệu.";

        equipments.forEach(e -> { e.setBookingId(bookingId); bookingEqDAO.addBookingEquipment(e); });
        services.forEach(s -> { s.setBookingId(bookingId); bookingServDAO.addBookingService(s); });

        SystemLogService.log(booking.getUserId(), "CREATE_BOOKING", "Đặt phòng ID: " + booking.getRoomId());
        return "SUCCESS";
    }

    public List<Booking> findAll() { return bookingDAO.getAllBookings(); }
    public List<Booking> findByUserId(int userId) { return bookingDAO.getBookingsByUserId(userId); }
    public List<Booking> findBySupportId(int supportId) { return bookingDAO.getBookingsBySupportId(supportId); }
    
    public List<Booking> findPendingBookings() {
        return bookingDAO.getBookingsByStatus(entity.enums.BookingStatus.PENDING);
    }
    
    /**
     * Tìm đơn đặt phòng theo ID
     */
    public Booking findById(int id) {
        return bookingDAO.getBookingById(id);
    }
    
    /**
     * Phê duyệt đơn đặt phòng và tự động gửi thông báo cho nhân viên
     */
    public boolean approve(int id) { 
        boolean success = bookingDAO.updateStatus(id, entity.enums.BookingStatus.APPROVED);
        if (success) {
            Booking b = bookingDAO.getBookingById(id);
            notificationService.notifyUser(b.getUserId(), "✅ Yêu cầu đặt phòng ID " + id + " của bạn đã được PHÊ DUYỆT.");
            SystemLogService.logSystem("APPROVE_BOOKING", "Duyệt đơn ID: " + id);
        }
        return success;
    }
    
    /**
     * Từ chối đơn đặt phòng và gửi thông báo
     */
    public boolean reject(int id) { 
        boolean success = bookingDAO.updateStatus(id, entity.enums.BookingStatus.REJECTED);
        if (success) {
            Booking b = bookingDAO.getBookingById(id);
            notificationService.notifyUser(b.getUserId(), "❌ Yêu cầu đặt phòng ID " + id + " của bạn đã bị TỪ CHỐI.");
            SystemLogService.logSystem("REJECT_BOOKING", "Từ chối đơn ID: " + id);
        }
        return success;
    }
    
    public boolean assign(int bId, int sId) { 
        boolean success = bookingDAO.assignSupport(bId, sId); 
        if (success) {
            notificationService.notifyUser(sId, "🔔 Bạn được phân công hỗ trợ cho cuộc họp ID " + bId);
        }
        return success;
    }

    public boolean updatePrepStatus(int id, entity.enums.PreparationStatus s) { 
        return bookingDAO.updatePreparationStatus(id, s); 
    }
}
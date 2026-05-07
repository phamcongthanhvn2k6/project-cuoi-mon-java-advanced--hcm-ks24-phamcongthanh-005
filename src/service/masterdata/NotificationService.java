package service.masterdata;

import dao.masterdata.NotificationDAO;
import java.util.List;

public class NotificationService {
    private final NotificationDAO notificationDAO;

    public NotificationService() {
        this.notificationDAO = new NotificationDAO();
    }

    /**
     * Gửi thông báo tới một người dùng cụ thể
     */
    public void notifyUser(int userId, String message) {
        notificationDAO.send(userId, message);
    }

    /**
     * Lấy toàn bộ thông báo chưa đọc của người dùng
     */
    public List<String> getMyNotifications(int userId) {
        return notificationDAO.getUnreadNotifications(userId);
    }
}

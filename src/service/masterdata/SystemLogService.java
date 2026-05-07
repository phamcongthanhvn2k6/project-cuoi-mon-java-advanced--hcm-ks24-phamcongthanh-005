package service.masterdata;

import dao.masterdata.SystemLogDAO;

public class SystemLogService {
    private static final SystemLogDAO logDAO = new SystemLogDAO();

    /**
     * Ghi log hành động người dùng
     */
    public static void log(int userId, String action, String details) {
        logDAO.log(userId, action, details);
    }

    /**
     * Ghi log hệ thống (không có user cụ thể)
     */
    public static void logSystem(String action, String details) {
        logDAO.log(null, action, details);
    }
}

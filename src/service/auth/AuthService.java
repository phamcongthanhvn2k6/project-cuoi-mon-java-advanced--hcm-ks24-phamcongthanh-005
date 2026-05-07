package service.auth;

import dao.auth.UserDAO;
import entity.auth.User;
import service.masterdata.SystemLogService;
import util.HashUtil;

public class AuthService {
    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Xử lý logic đăng nhập
     * @return Đối tượng User nếu thành công, null nếu thất bại
     */
    public User login(String username, String rawPassword) {
        // 1. Kiểm tra đầu vào rỗng (có thể bỏ qua nếu ScannerUtil đã chặn)
        if (username == null || rawPassword == null) {
            return null;
        }

        // 2. Băm mật khẩu người dùng vừa nhập
        String hashedPassword = HashUtil.hashPassword(rawPassword);

        // 3. Gọi DAO để kiểm tra trong CSDL
        User user = userDAO.login(username, hashedPassword);
        
        // 4. Ghi log lịch sử đăng nhập
        if (user != null) {
            SystemLogService.log(user.getUserId(), "LOGIN", "Người dùng đăng nhập thành công vào hệ thống.");
        }
        
        return user;
    }

    /**
     * Xử lý logic đăng ký tài khoản mới cho Employee
     */
    public boolean register(User user) {
        // 1. Kiểm tra username đã tồn tại chưa
        if (userDAO.findByUsername(user.getUsername()) != null) {
            System.out.println("❌ Lỗi: Tên đăng nhập đã tồn tại!");
            return false;
        }

        // 2. Băm mật khẩu trước khi lưu
        String hashedPassword = HashUtil.hashPassword(user.getPassword());
        user.setPassword(hashedPassword);

        // 3. Lưu vào CSDL
        boolean isSuccess = userDAO.save(user);
        
        // 4. Ghi log nếu đăng ký thành công
        if (isSuccess) {
            SystemLogService.logSystem("REGISTER", "Tài khoản mới được đăng ký: " + user.getUsername());
        }
        
        return isSuccess;
    }
}
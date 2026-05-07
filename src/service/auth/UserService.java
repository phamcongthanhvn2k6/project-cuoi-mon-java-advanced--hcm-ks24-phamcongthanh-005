package service.auth;

import dao.auth.UserDAO;
import entity.auth.User;
import entity.enums.Role;
import java.util.List;

public class UserService {
    private final UserDAO userDAO = new UserDAO();

    public List<User> findAll() {
        return userDAO.getAllUsers();
    }

    public User findById(int id) {
        return userDAO.getUserById(id);
    }

    public boolean changeRole(int userId, Role newRole) {
        return userDAO.updateUserRole(userId, newRole);
    }

    public boolean isUsernameExists(String username) {
        return userDAO.findByUsername(username) != null;
    }

    public boolean isEmailExists(String email) {
        return userDAO.findByEmail(email) != null;
    }

    public boolean isPhoneExists(String phone) {
        return userDAO.findByPhone(phone) != null;
    }

    /**
     * Cập nhật hồ sơ cá nhân cho người dùng hiện tại.
     * @param user Đối tượng user chứa thông tin mới
     * @return true nếu cập nhật thành công
     */
    public boolean updateProfile(User user) {
        // Có thể thêm logic kiểm tra email chính quy ở đây nếu chưa kiểm tra ở View
        return userDAO.updateUser(user);
    }
}

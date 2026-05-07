package dao.auth;

import entity.auth.User;
import entity.enums.Role;
import util.DBConnection; // Import đúng đường dẫn class DBConnection của bạn

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    /**
     * Hàm dùng cho chức năng Đăng nhập.
     * Cần gọi HashUtil.hashPassword() ở tầng Service hoặc View trước khi truyền password vào đây.
     */
    public User login(String identifier, String password) {
        String sql = "SELECT * FROM users WHERE (username = ? OR email = ?) AND password = ?";

        // Sử dụng try-with-resources để tự động đóng Connection, PreparedStatement và ResultSet
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, identifier);
            ps.setString(2, identifier);
            ps.setString(3, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi thực thi đăng nhập: " + e.getMessage());
        }
        return null; // Trả về null nếu sai tài khoản hoặc mật khẩu
    }

    public User findByUsername(String username) {
        return findByUniqueField("username", username);
    }

    /**
     * Hàm tìm User theo Email.
     */
    public User findByEmail(String email) {
        return findByUniqueField("email", email);
    }

    /**
     * Hàm tìm User theo Số điện thoại.
     */
    public User findByPhone(String phone) {
        return findByUniqueField("phone", phone);
    }

    /**
     * Hàm dùng chung để tìm kiếm theo một trường duy nhất (username, email, phone).
     */
    private User findByUniqueField(String fieldName, String value) {
        String sql = "SELECT * FROM users WHERE " + fieldName + " = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi tìm kiếm User theo " + fieldName + ": " + e.getMessage());
        }
        return null;
    }

    /**
     * Hàm thêm mới User (Đăng ký).
     */
    public boolean save(User user) {
        String sql = "INSERT INTO users (username, password, full_name, email, phone, department, role) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getEmail());
            ps.setString(5, user.getPhone());
            ps.setString(6, user.getDepartment());
            ps.setString(7, user.getRole().name());

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi đăng ký User: " + e.getMessage());
            return false;
        }
    }

    public java.util.List<User> getAllUsers() {
        java.util.List<User> list = new java.util.ArrayList<>();
        String sql = "SELECT * FROM users";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi lấy danh sách User: " + e.getMessage());
        }
        return list;
    }

    public User getUserById(int id) {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToUser(rs);
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi tìm User theo ID: " + e.getMessage());
        }
        return null;
    }

    public boolean updateUserRole(int userId, Role newRole) {
        String sql = "UPDATE users SET role = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newRole.name());
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi cập nhật quyền hạn: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cập nhật thông tin chi tiết của người dùng.
     * Thường dùng cho chức năng "Cập nhật hồ sơ cá nhân".
     */
    public boolean updateUser(User user) {
        String sql = "UPDATE users SET full_name = ?, email = ?, phone = ?, department = ? WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getDepartment());
            ps.setInt(5, user.getUserId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi cập nhật thông tin User: " + e.getMessage());
            return false;
        }
    }

    /**
     * Hàm dùng chung để ánh xạ dữ liệu từ MySQL ResultSet sang đối tượng User (Java).
     * Giúp tránh lặp lại code ở các hàm trên.
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setDepartment(rs.getString("department"));

        // Chuyển đổi String từ DB sang kiểu Enum
        user.setRole(Role.valueOf(rs.getString("role")));

        // Chuyển đổi Timestamp sang LocalDateTime
        if (rs.getTimestamp("created_at") != null) {
            user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }

        return user;
    }
}
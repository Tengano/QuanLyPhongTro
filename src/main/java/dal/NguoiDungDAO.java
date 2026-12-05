package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.NguoiDung;

/** Truy vấn bảng nguoi_dung. */
public class NguoiDungDAO extends KetNoiCSDL {

    private static final String BASE_SELECT =
            "SELECT id, ten_dang_nhap, mat_khau, ho_ten, so_dien_thoai, email, dia_chi, vai_tro, trang_thai, ngay_tao FROM nguoi_dung";

    public NguoiDung findByUsername(String username) {
        String sql = BASE_SELECT + " WHERE ten_dang_nhap = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public NguoiDung findById(int id) {
        String sql = BASE_SELECT + " WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Danh sách người thuê, tìm theo họ tên / tên đăng nhập / số điện thoại. */
    public List<NguoiDung> findTenants(String keyword) {
        List<NguoiDung> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE vai_tro = 'NGUOI_THUE'");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (ho_ten LIKE ? OR ten_dang_nhap LIKE ? OR so_dien_thoai LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY id DESC");
        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int countTenants() {
        String sql = "SELECT COUNT(*) FROM nguoi_dung WHERE vai_tro = 'NGUOI_THUE'";
        try (PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public boolean insert(NguoiDung user) {
        String sql = "INSERT INTO nguoi_dung(ten_dang_nhap, mat_khau, ho_ten, so_dien_thoai, email, dia_chi, vai_tro, trang_thai) "
                + "VALUES(?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getEmail());
            ps.setString(6, user.getAddress());
            ps.setString(7, user.getRole() == null ? "NGUOI_THUE" : user.getRole());
            ps.setBoolean(8, user.isStatus());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Người dùng tự cập nhật hồ sơ cá nhân. */
    public boolean updateProfile(NguoiDung user) {
        String sql = "UPDATE nguoi_dung SET ho_ten = ?, so_dien_thoai = ?, email = ?, dia_chi = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getPhone());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getAddress());
            ps.setInt(5, user.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Quản lý cập nhật thông tin người thuê (kèm trạng thái khóa/mở khóa). */
    public boolean updateTenant(NguoiDung user) {
        String sql = "UPDATE nguoi_dung SET ho_ten = ?, so_dien_thoai = ?, email = ?, dia_chi = ?, trang_thai = ? "
                + "WHERE id = ? AND vai_tro = 'NGUOI_THUE'";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getPhone());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getAddress());
            ps.setBoolean(5, user.isStatus());
            ps.setInt(6, user.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updatePassword(int id, String hashedPassword) {
        String sql = "UPDATE nguoi_dung SET mat_khau = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, hashedPassword);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateStatus(int id, boolean status) {
        String sql = "UPDATE nguoi_dung SET trang_thai = ? WHERE id = ? AND vai_tro = 'NGUOI_THUE'";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setBoolean(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM nguoi_dung WHERE id = ? AND vai_tro = 'NGUOI_THUE'";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            // Thường gặp: người thuê đã có hợp đồng / yêu cầu (ràng buộc khóa ngoại)
            e.printStackTrace();
            return false;
        }
    }

    public boolean usernameExists(String username) {
        String sql = "SELECT 1 FROM nguoi_dung WHERE ten_dang_nhap = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean emailExists(String email, int excludeId) {
        if (email == null || email.isBlank()) {
            return false;
        }
        String sql = "SELECT 1 FROM nguoi_dung WHERE email = ? AND id <> ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void bind(PreparedStatement ps, List<Object> params) throws SQLException {
        int index = 1;
        for (Object value : params) {
            ps.setObject(index++, value);
        }
    }

    private NguoiDung map(ResultSet rs) throws SQLException {
        NguoiDung user = new NguoiDung();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("ten_dang_nhap"));
        user.setPassword(rs.getString("mat_khau"));
        user.setFullName(rs.getString("ho_ten"));
        user.setPhone(rs.getString("so_dien_thoai"));
        user.setEmail(rs.getString("email"));
        user.setAddress(rs.getString("dia_chi"));
        user.setRole(rs.getString("vai_tro"));
        user.setStatus(rs.getBoolean("trang_thai"));
        user.setCreatedAt(rs.getTimestamp("ngay_tao"));
        return user;
    }
}

package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.HopDong;

/** Truy vấn bảng hop_dong, kèm thông tin phòng và người thuê. */
public class HopDongDAO extends KetNoiCSDL {

    private static final String BASE_SELECT =
            "SELECT c.id, c.phong_id, c.nguoi_thue_id, c.ngay_bat_dau, c.ngay_ket_thuc, c.tien_coc, c.tien_thue_thang, "
            + "c.trang_thai, c.ghi_chu, c.ngay_tao, r.so_phong, u.ho_ten AS tenant_name, u.so_dien_thoai AS tenant_phone "
            + "FROM hop_dong c "
            + "JOIN phong r ON c.phong_id = r.id "
            + "JOIN nguoi_dung u ON c.nguoi_thue_id = u.id";

    /** Danh sách hợp đồng, lọc theo trạng thái và từ khóa (số phòng / tên người thuê). */
    public List<HopDong> findAll(String status, String keyword) {
        List<HopDong> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        if (status != null && !status.isBlank()) {
            sql.append(" AND c.trang_thai = ?");
            params.add(status);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (r.so_phong LIKE ? OR u.ho_ten LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY c.id DESC");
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

    public HopDong getById(int id) {
        String sql = BASE_SELECT + " WHERE c.id = ?";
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

    public HopDong findActiveByTenant(int tenantId) {
        String sql = BASE_SELECT + " WHERE c.nguoi_thue_id = ? AND c.trang_thai = 'HIEU_LUC' ORDER BY c.id DESC LIMIT 1";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, tenantId);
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

    public List<HopDong> findByTenant(int tenantId) {
        List<HopDong> list = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE c.nguoi_thue_id = ? ORDER BY c.id DESC";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, tenantId);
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

    public HopDong findActiveByRoom(int roomId) {
        String sql = BASE_SELECT + " WHERE c.phong_id = ? AND c.trang_thai = 'HIEU_LUC' ORDER BY c.id DESC LIMIT 1";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, roomId);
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


    /**
     * Tạo hợp đồng mới trong một transaction: thêm hợp đồng + chuyển phòng sang DA_THUE.
     * Trả về false nếu phòng không còn trống.
     */
    public boolean insert(HopDong contract) {
        String lockSql = "SELECT trang_thai FROM phong WHERE id = ? FOR UPDATE";
        String insertSql = "INSERT INTO hop_dong(phong_id, nguoi_thue_id, ngay_bat_dau, ngay_ket_thuc, tien_coc, "
                + "tien_thue_thang, trang_thai, ghi_chu) VALUES(?, ?, ?, ?, ?, ?, 'HIEU_LUC', ?)";
        String roomSql = "UPDATE phong SET trang_thai = 'DA_THUE' WHERE id = ?";
        try {
            connection.setAutoCommit(false);
            try (PreparedStatement lock = connection.prepareStatement(lockSql)) {
                lock.setInt(1, contract.getRoomId());
                try (ResultSet rs = lock.executeQuery()) {
                    if (!rs.next() || !"CON_TRONG".equalsIgnoreCase(rs.getString(1))) {
                        connection.rollback();
                        return false;
                    }
                }
            }
            try (PreparedStatement ps = connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, contract.getRoomId());
                ps.setInt(2, contract.getTenantId());
                ps.setDate(3, contract.getStartDate());
                ps.setDate(4, contract.getEndDate());
                ps.setDouble(5, contract.getDeposit());
                ps.setDouble(6, contract.getMonthlyRent());
                ps.setString(7, contract.getNote());
                if (ps.executeUpdate() != 1) {
                    connection.rollback();
                    return false;
                }
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        contract.setId(keys.getInt(1));
                    }
                }
            }
            try (PreparedStatement ps = connection.prepareStatement(roomSql)) {
                ps.setInt(1, contract.getRoomId());
                ps.executeUpdate();
            }
            connection.commit();
            return true;
        } catch (SQLException e) {
            rollbackQuietly();
            e.printStackTrace();
            return false;
        } finally {
            resetAutoCommit();
        }
    }

    /** Cập nhật điều khoản của hợp đồng đang hiệu lực (không đổi phòng / người thuê). */
    public boolean update(HopDong contract) {
        String sql = "UPDATE hop_dong SET ngay_ket_thuc = ?, tien_coc = ?, tien_thue_thang = ?, ghi_chu = ? "
                + "WHERE id = ? AND trang_thai = 'HIEU_LUC'";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDate(1, contract.getEndDate());
            ps.setDouble(2, contract.getDeposit());
            ps.setDouble(3, contract.getMonthlyRent());
            ps.setString(4, contract.getNote());
            ps.setInt(5, contract.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Kết thúc hợp đồng trong một transaction: chuyển hợp đồng sang DA_KET_THUC
     * và trả phòng về trạng thái CON_TRONG.
     */
    public boolean end(int id) {
        String lockSql = "SELECT phong_id, trang_thai FROM hop_dong WHERE id = ? FOR UPDATE";
        String contractSql = "UPDATE hop_dong SET trang_thai = 'DA_KET_THUC', ngay_ket_thuc = CURDATE() WHERE id = ?";
        String roomSql = "UPDATE phong SET trang_thai = 'CON_TRONG' WHERE id = ?";
        try {
            connection.setAutoCommit(false);
            int roomId = 0;
            String status = null;
            try (PreparedStatement lock = connection.prepareStatement(lockSql)) {
                lock.setInt(1, id);
                try (ResultSet rs = lock.executeQuery()) {
                    if (rs.next()) {
                        roomId = rs.getInt("phong_id");
                        status = rs.getString("trang_thai");
                    }
                }
            }
            if (roomId == 0 || !"HIEU_LUC".equalsIgnoreCase(status)) {
                connection.rollback();
                return false;
            }
            try (PreparedStatement ps = connection.prepareStatement(contractSql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = connection.prepareStatement(roomSql)) {
                ps.setInt(1, roomId);
                ps.executeUpdate();
            }
            connection.commit();
            return true;
        } catch (SQLException e) {
            rollbackQuietly();
            e.printStackTrace();
            return false;
        } finally {
            resetAutoCommit();
        }
    }
    public boolean hasContractForRoom(int roomId) {
        return exists("SELECT 1 FROM hop_dong WHERE phong_id = ?", roomId);
    }

    public boolean hasContractForTenant(int tenantId) {
        return exists("SELECT 1 FROM hop_dong WHERE nguoi_thue_id = ?", tenantId);
    }

    public int countActive() {
        return countBySql("SELECT COUNT(*) FROM hop_dong WHERE trang_thai = 'HIEU_LUC'");
    }

    public int countAll() {
        return countBySql("SELECT COUNT(*) FROM hop_dong");
    }

    private boolean exists(String sql, int parameter) {
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, parameter);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private int countBySql(String sql) {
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

    private void bind(PreparedStatement ps, List<Object> params) throws SQLException {
        int index = 1;
        for (Object value : params) {
            ps.setObject(index++, value);
        }
    }

    private void rollbackQuietly() {
        try {
            connection.rollback();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void resetAutoCommit() {
        try {
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private HopDong map(ResultSet rs) throws SQLException {
        HopDong contract = new HopDong();
        contract.setId(rs.getInt("id"));
        contract.setRoomId(rs.getInt("phong_id"));
        contract.setTenantId(rs.getInt("nguoi_thue_id"));
        contract.setStartDate(rs.getDate("ngay_bat_dau"));
        contract.setEndDate(rs.getDate("ngay_ket_thuc"));
        contract.setDeposit(rs.getDouble("tien_coc"));
        contract.setMonthlyRent(rs.getDouble("tien_thue_thang"));
        contract.setStatus(rs.getString("trang_thai"));
        contract.setNote(rs.getString("ghi_chu"));
        contract.setCreatedAt(rs.getTimestamp("ngay_tao"));
        contract.setRoomNumber(rs.getString("so_phong"));
        contract.setTenantName(rs.getString("tenant_name"));
        contract.setTenantPhone(rs.getString("tenant_phone"));
        return contract;
    }
}



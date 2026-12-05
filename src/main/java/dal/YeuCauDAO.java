package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.YeuCau;

/** Truy vấn bảng yeu_cau (yêu cầu / phản ánh của người thuê). */
public class YeuCauDAO extends KetNoiCSDL {

    private static final String BASE_SELECT =
            "SELECT rq.id, rq.nguoi_dung_id, rq.phong_id, rq.tieu_de, rq.noi_dung, rq.trang_thai, rq.phan_hoi, "
            + "rq.ngay_tao, rq.ngay_phan_hoi, u.ho_ten AS tenant_name, rm.so_phong "
            + "FROM yeu_cau rq "
            + "JOIN nguoi_dung u ON rq.nguoi_dung_id = u.id "
            + "LEFT JOIN phong rm ON rq.phong_id = rm.id";

    public List<YeuCau> findByUser(int userId) {
        List<YeuCau> list = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE rq.nguoi_dung_id = ? ORDER BY rq.ngay_tao DESC, rq.id DESC";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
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

    public List<YeuCau> findAll(String status, String keyword) {
        List<YeuCau> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        if (status != null && !status.isBlank()) {
            sql.append(" AND rq.trang_thai = ?");
            params.add(status);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (rq.tieu_de LIKE ? OR u.ho_ten LIKE ? OR rm.so_phong LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY rq.ngay_tao DESC, rq.id DESC");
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

    public YeuCau getById(int id) {
        String sql = BASE_SELECT + " WHERE rq.id = ?";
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

    public boolean insert(YeuCau request) {
        String sql = "INSERT INTO yeu_cau(nguoi_dung_id, phong_id, tieu_de, noi_dung, trang_thai) VALUES(?, ?, ?, ?, 'CHO_XU_LY')";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, request.getUserId());
            if (request.getRoomId() > 0) {
                ps.setInt(2, request.getRoomId());
            } else {
                ps.setNull(2, java.sql.Types.INTEGER);
            }
            ps.setString(3, request.getTitle());
            ps.setString(4, request.getContent());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Quản lý phản hồi và cập nhật trạng thái xử lý. */
    public boolean updateStatusAndResponse(int id, String status, String response) {
        String sql = "UPDATE yeu_cau SET trang_thai = ?, phan_hoi = ?, ngay_phan_hoi = NOW() WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, response);
            ps.setInt(3, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM yeu_cau WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int countPending() {
        String sql = "SELECT COUNT(*) FROM yeu_cau WHERE trang_thai = 'CHO_XU_LY'";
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

    private YeuCau map(ResultSet rs) throws SQLException {
        YeuCau request = new YeuCau();
        request.setId(rs.getInt("id"));
        request.setUserId(rs.getInt("nguoi_dung_id"));
        request.setRoomId(rs.getInt("phong_id"));
        request.setTitle(rs.getString("tieu_de"));
        request.setContent(rs.getString("noi_dung"));
        request.setStatus(rs.getString("trang_thai"));
        request.setResponse(rs.getString("phan_hoi"));
        request.setCreatedAt(rs.getTimestamp("ngay_tao"));
        request.setRespondedAt(rs.getTimestamp("ngay_phan_hoi"));
        request.setTenantName(rs.getString("tenant_name"));
        request.setRoomNumber(rs.getString("so_phong"));
        return request;
    }
}

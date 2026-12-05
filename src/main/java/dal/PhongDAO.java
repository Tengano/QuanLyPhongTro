package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Phong;

/** Truy vấn bảng phong, kèm thông tin người thuê của hợp đồng đang hiệu lực. */
public class PhongDAO extends KetNoiCSDL {

    private static final String BASE_SELECT =
            "SELECT r.id, r.so_phong, r.tang, r.dien_tich, r.gia, r.trang_thai, r.mo_ta, r.hinh_anh, r.ngay_tao, "
            + "(SELECT u.ho_ten FROM hop_dong c JOIN nguoi_dung u ON c.nguoi_thue_id = u.id "
            + " WHERE c.phong_id = r.id AND c.trang_thai = 'HIEU_LUC' ORDER BY c.id DESC LIMIT 1) AS tenant_name, "
            + "(SELECT c.id FROM hop_dong c WHERE c.phong_id = r.id AND c.trang_thai = 'HIEU_LUC' "
            + " ORDER BY c.id DESC LIMIT 1) AS hop_dong_id "
            + "FROM phong r";

    /** Tìm kiếm + lọc trạng thái + khoảng giá + sắp xếp + phân trang. */
    public List<Phong> find(String keyword, String status, double minPrice, double maxPrice,
            String sort, int offset, int limit) {
        List<Phong> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        appendFilters(sql, params, keyword, status, minPrice, maxPrice);
        sql.append(orderBy(sort)).append(" LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);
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

    public int count(String keyword, String status, double minPrice, double maxPrice) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM phong r WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        appendFilters(sql, params, keyword, status, minPrice, maxPrice);
        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public Phong getById(int id) {
        String sql = BASE_SELECT + " WHERE r.id = ?";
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

    public List<Phong> getAvailable(int limit) {
        List<Phong> list = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE r.trang_thai = 'CON_TRONG' ORDER BY r.gia ASC, r.so_phong ASC LIMIT ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, limit);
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

    public boolean insert(Phong room) {
        String sql = "INSERT INTO phong(so_phong, tang, dien_tich, gia, trang_thai, mo_ta, hinh_anh) "
                + "VALUES(?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            bindRoom(ps, room);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(Phong room) {
        String sql = "UPDATE phong SET so_phong = ?, tang = ?, dien_tich = ?, gia = ?, trang_thai = ?, "
                + "mo_ta = ?, hinh_anh = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            bindRoom(ps, room);
            ps.setInt(8, room.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateStatus(int id, String status) {
        String sql = "UPDATE phong SET trang_thai = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM phong WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            // Thường gặp: phòng đã có hợp đồng (ràng buộc khóa ngoại)
            e.printStackTrace();
            return false;
        }
    }

    public boolean roomNumberExists(String roomNumber, int excludeId) {
        String sql = "SELECT 1 FROM phong WHERE so_phong = ? AND id <> ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, roomNumber);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int countAll() {
        return countBySql("SELECT COUNT(*) FROM phong");
    }

    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM phong WHERE trang_thai = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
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

    private void appendFilters(StringBuilder sql, List<Object> params, String keyword, String status,
            double minPrice, double maxPrice) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (r.so_phong LIKE ? OR r.mo_ta LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
        }
        if (status != null && !status.isBlank()) {
            sql.append(" AND r.trang_thai = ?");
            params.add(status);
        }
        if (minPrice > 0) {
            sql.append(" AND r.gia >= ?");
            params.add(minPrice);
        }
        if (maxPrice > 0) {
            sql.append(" AND r.gia <= ?");
            params.add(maxPrice);
        }
    }

    private String orderBy(String sort) {
        if (sort == null) {
            return " ORDER BY r.so_phong ASC";
        }
        switch (sort) {
            case "price_asc":
                return " ORDER BY r.gia ASC";
            case "price_desc":
                return " ORDER BY r.gia DESC";
            case "area_desc":
                return " ORDER BY r.dien_tich DESC";
            case "newest":
                return " ORDER BY r.ngay_tao DESC, r.id DESC";
            default:
                return " ORDER BY r.so_phong ASC";
        }
    }

    private void bind(PreparedStatement ps, List<Object> params) throws SQLException {
        int index = 1;
        for (Object value : params) {
            ps.setObject(index++, value);
        }
    }

    private void bindRoom(PreparedStatement ps, Phong room) throws SQLException {
        ps.setString(1, room.getRoomNumber());
        ps.setInt(2, room.getFloor());
        ps.setDouble(3, room.getArea());
        ps.setDouble(4, room.getPrice());
        ps.setString(5, room.getStatus());
        ps.setString(6, room.getDescription());
        ps.setString(7, room.getImage());
    }

    private Phong map(ResultSet rs) throws SQLException {
        Phong room = new Phong();
        room.setId(rs.getInt("id"));
        room.setRoomNumber(rs.getString("so_phong"));
        room.setFloor(rs.getInt("tang"));
        room.setArea(rs.getDouble("dien_tich"));
        room.setPrice(rs.getDouble("gia"));
        room.setStatus(rs.getString("trang_thai"));
        room.setDescription(rs.getString("mo_ta"));
        room.setImage(rs.getString("hinh_anh"));
        room.setCreatedAt(rs.getTimestamp("ngay_tao"));
        room.setTenantName(rs.getString("tenant_name"));
        room.setContractId(rs.getInt("hop_dong_id"));
        return room;
    }
}

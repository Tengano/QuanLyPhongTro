package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.DichVu;

/** Truy vấn bảng giá dịch vụ. */
public class DichVuDAO extends KetNoiCSDL {

    private static final String BASE_SELECT =
            "SELECT id, ten, don_vi, don_gia, mo_ta, dang_ap_dung FROM dich_vu";

    public List<DichVu> getAll() {
        List<DichVu> list = new ArrayList<>();
        String sql = BASE_SELECT + " ORDER BY id ASC";
        try (PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<DichVu> getActive() {
        List<DichVu> list = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE dang_ap_dung = 1 ORDER BY id ASC";
        try (PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public DichVu getById(int id) {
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

    public boolean insert(DichVu service) {
        String sql = "INSERT INTO dich_vu(ten, don_vi, don_gia, mo_ta, dang_ap_dung) VALUES(?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            bind(ps, service);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(DichVu service) {
        String sql = "UPDATE dich_vu SET ten = ?, don_vi = ?, don_gia = ?, mo_ta = ?, dang_ap_dung = ? "
                + "WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            bind(ps, service);
            ps.setInt(6, service.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateActive(int id, boolean active) {
        String sql = "UPDATE dich_vu SET dang_ap_dung = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM dich_vu WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void bind(PreparedStatement ps, DichVu service) throws SQLException {
        ps.setString(1, service.getName());
        ps.setString(2, service.getUnit());
        ps.setDouble(3, service.getUnitPrice());
        ps.setString(4, service.getDescription());
        ps.setBoolean(5, service.isActive());
    }

    private DichVu map(ResultSet rs) throws SQLException {
        DichVu service = new DichVu();
        service.setId(rs.getInt("id"));
        service.setName(rs.getString("ten"));
        service.setUnit(rs.getString("don_vi"));
        service.setUnitPrice(rs.getDouble("don_gia"));
        service.setDescription(rs.getString("mo_ta"));
        service.setActive(rs.getBoolean("dang_ap_dung"));
        return service;
    }
}

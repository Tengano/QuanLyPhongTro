package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import model.HoaDon;
import model.DoanhThuThang;

/** Truy vấn bảng hoa_don, kèm thông tin hợp đồng / phòng / người thuê. */
public class HoaDonDAO extends KetNoiCSDL {

    private static final String BASE_SELECT =
            "SELECT i.id, i.hop_dong_id, i.`thang`, i.tien_phong, i.chi_so_dien_cu, i.chi_so_dien_moi, i.don_gia_dien, "
            + "i.chi_so_nuoc_cu, i.chi_so_nuoc_moi, i.don_gia_nuoc, i.phi_khac, i.ghi_chu_khac, i.tong_tien, "
            + "i.trang_thai, i.ngay_tao, i.ngay_thanh_toan, c.nguoi_thue_id, r.so_phong, u.ho_ten AS tenant_name "
            + "FROM hoa_don i "
            + "JOIN hop_dong c ON i.hop_dong_id = c.id "
            + "JOIN phong r ON c.phong_id = r.id "
            + "JOIN nguoi_dung u ON c.nguoi_thue_id = u.id";

    /** Danh sách hóa đơn cho trang quản lý: lọc theo tháng, trạng thái, số phòng / tên người thuê. */
    public List<HoaDon> findAll(String month, String status, String keyword, int offset, int limit) {
        List<HoaDon> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        appendFilters(sql, params, month, status, keyword);
        sql.append(" ORDER BY i.`thang` DESC, i.id DESC LIMIT ? OFFSET ?");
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

    public int count(String month, String status, String keyword) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM hoa_don i "
                + "JOIN hop_dong c ON i.hop_dong_id = c.id "
                + "JOIN phong r ON c.phong_id = r.id "
                + "JOIN nguoi_dung u ON c.nguoi_thue_id = u.id WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        appendFilters(sql, params, month, status, keyword);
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

    public HoaDon getById(int id) {
        String sql = BASE_SELECT + " WHERE i.id = ?";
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

    public List<HoaDon> findByTenant(int tenantId) {
        List<HoaDon> list = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE c.nguoi_thue_id = ? ORDER BY i.`thang` DESC, i.id DESC";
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

    public List<HoaDon> findByContract(int contractId) {
        List<HoaDon> list = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE i.hop_dong_id = ? ORDER BY i.`thang` DESC, i.id DESC";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, contractId);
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

    /** Hóa đơn gần nhất của hợp đồng, dùng để lấy chỉ số điện/nước cũ. */
    public HoaDon findLatestByContract(int contractId) {
        String sql = BASE_SELECT + " WHERE i.hop_dong_id = ? ORDER BY i.`thang` DESC, i.id DESC LIMIT 1";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, contractId);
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

    public boolean exists(int contractId, String month) {
        String sql = "SELECT 1 FROM hoa_don WHERE hop_dong_id = ? AND `thang` = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, contractId);
            ps.setString(2, month);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean insert(HoaDon invoice) {
        String sql = "INSERT INTO hoa_don(hop_dong_id, `thang`, tien_phong, chi_so_dien_cu, chi_so_dien_moi, "
                + "don_gia_dien, chi_so_nuoc_cu, chi_so_nuoc_moi, don_gia_nuoc, phi_khac, ghi_chu_khac, tong_tien, trang_thai) "
                + "VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'CHUA_THANH_TOAN')";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, invoice.getContractId());
            ps.setString(2, invoice.getMonth());
            ps.setDouble(3, invoice.getRoomFee());
            ps.setInt(4, invoice.getElectricOld());
            ps.setInt(5, invoice.getElectricNew());
            ps.setDouble(6, invoice.getElectricPrice());
            ps.setInt(7, invoice.getWaterOld());
            ps.setInt(8, invoice.getWaterNew());
            ps.setDouble(9, invoice.getWaterPrice());
            ps.setDouble(10, invoice.getOtherFee());
            ps.setString(11, invoice.getOtherNote());
            ps.setDouble(12, invoice.getTotalAmount());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Chỉ cho sửa hóa đơn chưa thanh toán. */
    public boolean update(HoaDon invoice) {
        String sql = "UPDATE hoa_don SET `thang` = ?, tien_phong = ?, chi_so_dien_cu = ?, chi_so_dien_moi = ?, "
                + "don_gia_dien = ?, chi_so_nuoc_cu = ?, chi_so_nuoc_moi = ?, don_gia_nuoc = ?, phi_khac = ?, "
                + "ghi_chu_khac = ?, tong_tien = ? WHERE id = ? AND trang_thai = 'CHUA_THANH_TOAN'";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, invoice.getMonth());
            ps.setDouble(2, invoice.getRoomFee());
            ps.setInt(3, invoice.getElectricOld());
            ps.setInt(4, invoice.getElectricNew());
            ps.setDouble(5, invoice.getElectricPrice());
            ps.setInt(6, invoice.getWaterOld());
            ps.setInt(7, invoice.getWaterNew());
            ps.setDouble(8, invoice.getWaterPrice());
            ps.setDouble(9, invoice.getOtherFee());
            ps.setString(10, invoice.getOtherNote());
            ps.setDouble(11, invoice.getTotalAmount());
            ps.setInt(12, invoice.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean markPaid(int id) {
        String sql = "UPDATE hoa_don SET trang_thai = 'DA_THANH_TOAN', ngay_thanh_toan = NOW() "
                + "WHERE id = ? AND trang_thai = 'CHUA_THANH_TOAN'";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean markUnpaid(int id) {
        String sql = "UPDATE hoa_don SET trang_thai = 'CHUA_THANH_TOAN', ngay_thanh_toan = NULL "
                + "WHERE id = ? AND trang_thai = 'DA_THANH_TOAN'";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM hoa_don WHERE id = ? AND trang_thai = 'CHUA_THANH_TOAN'";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public int countUnpaid() {
        String sql = "SELECT COUNT(*) FROM hoa_don WHERE trang_thai = 'CHUA_THANH_TOAN'";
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

    /** Doanh thu đã thu của một tháng (yyyy-MM). */
    public double sumRevenueByMonth(String month) {
        String sql = "SELECT COALESCE(SUM(tong_tien), 0) FROM hoa_don WHERE trang_thai = 'DA_THANH_TOAN' AND `thang` = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, month);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public double sumRevenueAll() {
        String sql = "SELECT COALESCE(SUM(tong_tien), 0) FROM hoa_don WHERE trang_thai = 'DA_THANH_TOAN'";
        try (PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /** Doanh thu các tháng gần nhất (trả về theo thứ tự tăng dần để vẽ biểu đồ). */
    public List<DoanhThuThang> revenueByMonth(int limit) {
        List<DoanhThuThang> list = new ArrayList<>();
        String sql = "SELECT `thang`, SUM(tong_tien) AS total FROM hoa_don "
                + "WHERE trang_thai = 'DA_THANH_TOAN' GROUP BY `thang` ORDER BY `thang` DESC LIMIT ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new DoanhThuThang(rs.getString("thang"), rs.getDouble("total")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        Collections.reverse(list);
        return list;
    }

    private void appendFilters(StringBuilder sql, List<Object> params, String month, String status,
            String keyword) {
        if (month != null && !month.isBlank()) {
            sql.append(" AND i.`thang` = ?");
            params.add(month);
        }
        if (status != null && !status.isBlank()) {
            sql.append(" AND i.trang_thai = ?");
            params.add(status);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (r.so_phong LIKE ? OR u.ho_ten LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
        }
    }

    private void bind(PreparedStatement ps, List<Object> params) throws SQLException {
        int index = 1;
        for (Object value : params) {
            ps.setObject(index++, value);
        }
    }

    private HoaDon map(ResultSet rs) throws SQLException {
        HoaDon invoice = new HoaDon();
        invoice.setId(rs.getInt("id"));
        invoice.setContractId(rs.getInt("hop_dong_id"));
        invoice.setTenantId(rs.getInt("nguoi_thue_id"));
        invoice.setRoomNumber(rs.getString("so_phong"));
        invoice.setTenantName(rs.getString("tenant_name"));
        invoice.setMonth(rs.getString("thang"));
        invoice.setRoomFee(rs.getDouble("tien_phong"));
        invoice.setElectricOld(rs.getInt("chi_so_dien_cu"));
        invoice.setElectricNew(rs.getInt("chi_so_dien_moi"));
        invoice.setElectricPrice(rs.getDouble("don_gia_dien"));
        invoice.setWaterOld(rs.getInt("chi_so_nuoc_cu"));
        invoice.setWaterNew(rs.getInt("chi_so_nuoc_moi"));
        invoice.setWaterPrice(rs.getDouble("don_gia_nuoc"));
        invoice.setOtherFee(rs.getDouble("phi_khac"));
        invoice.setOtherNote(rs.getString("ghi_chu_khac"));
        invoice.setTotalAmount(rs.getDouble("tong_tien"));
        invoice.setStatus(rs.getString("trang_thai"));
        invoice.setCreatedAt(rs.getTimestamp("ngay_tao"));
        invoice.setPaidAt(rs.getTimestamp("ngay_thanh_toan"));
        return invoice;
    }
}


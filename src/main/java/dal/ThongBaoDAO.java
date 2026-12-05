package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.ThongBao;

/** Truy vấn bảng thong_bao (thông báo / tin tức). */
public class ThongBaoDAO extends KetNoiCSDL {

    private static final String BASE_SELECT =
            "SELECT p.id, p.tieu_de, p.noi_dung, p.tac_gia_id, p.ngay_tao, u.ho_ten AS author_name "
            + "FROM thong_bao p LEFT JOIN nguoi_dung u ON p.tac_gia_id = u.id";

    public List<ThongBao> findAll(int offset, int limit) {
        List<ThongBao> list = new ArrayList<>();
        String sql = BASE_SELECT + " ORDER BY p.ngay_tao DESC, p.id DESC LIMIT ? OFFSET ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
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

    public List<ThongBao> getLatest(int limit) {
        return findAll(0, limit);
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM thong_bao";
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

    public ThongBao getById(int id) {
        String sql = BASE_SELECT + " WHERE p.id = ?";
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

    public boolean insert(ThongBao post) {
        String sql = "INSERT INTO thong_bao(tieu_de, noi_dung, tac_gia_id) VALUES(?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, post.getTitle());
            ps.setString(2, post.getContent());
            ps.setInt(3, post.getAuthorId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(ThongBao post) {
        String sql = "UPDATE thong_bao SET tieu_de = ?, noi_dung = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, post.getTitle());
            ps.setString(2, post.getContent());
            ps.setInt(3, post.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM thong_bao WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private ThongBao map(ResultSet rs) throws SQLException {
        ThongBao post = new ThongBao();
        post.setId(rs.getInt("id"));
        post.setTitle(rs.getString("tieu_de"));
        post.setContent(rs.getString("noi_dung"));
        post.setAuthorId(rs.getInt("tac_gia_id"));
        post.setAuthorName(rs.getString("author_name"));
        post.setCreatedAt(rs.getTimestamp("ngay_tao"));
        return post;
    }
}

package dal;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Lớp cơ sở của tầng DAL: mở kết nối MySQL.
 * Các DAO kế thừa lớp này và dùng thuộc tính {@code connection}.
 *
 * Cấu hình mặc định: Laragon / XAMPP (root, mật khẩu rỗng).
 * Có thể ghi đè bằng system property hoặc biến môi trường:
 *   -Ddb.url=... / DB_URL
 *   -Ddb.username=... / DB_USERNAME
 *   -Ddb.password=... / DB_PASSWORD
 */
public class KetNoiCSDL implements AutoCloseable {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/quanlyphongtro"
            + "?useUnicode=true&characterEncoding=UTF-8&useSSL=false"
            + "&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh";
    private static final String URL = resolve("db.url", "DB_URL", DEFAULT_URL);
    private static final String USERNAME = resolve("db.username", "DB_USERNAME", "root");
    private static final String PASSWORD = resolve("db.password", "DB_PASSWORD", "");

    protected Connection connection;

    public KetNoiCSDL() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
        } catch (ClassNotFoundException | SQLException e) {
            throw new IllegalStateException(
                    "Không thể kết nối CSDL quanlyphongtro. Kiểm tra MySQL và cấu hình trong dal/KetNoiCSDL.java", e);
        }
    }

    public Connection getConnection() {
        return connection;
    }

    private static String resolve(String propertyName, String envName, String fallback) {
        String value = System.getProperty(propertyName);
        if (value == null || value.isBlank()) {
            value = System.getenv(envName);
        }
        return (value == null || value.isBlank()) ? fallback : value;
    }

    @Override
    public void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}

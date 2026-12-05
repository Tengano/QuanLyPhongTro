package util;

import java.sql.Date;
import java.time.LocalDate;
import java.time.YearMonth;

import jakarta.servlet.http.HttpSession;

/** Các hàm hỗ trợ đọc tham số request, hiển thị thông báo flash. */
public final class TienIchWeb {

    private TienIchWeb() {
    }

    public static int parseInt(String value, int defaultValue) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static double parseDouble(String value, double defaultValue) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /** Đổi chuỗi yyyy-MM-dd thành java.sql.Date; trả về null nếu sai định dạng. */
    public static Date parseDate(String value) {
        if (isBlank(value)) {
            return null;
        }
        try {
            return Date.valueOf(LocalDate.parse(value.trim()));
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** Tháng hiện tại dạng yyyy-MM, dùng làm giá trị mặc định cho form hóa đơn. */
    public static String currentMonth() {
        return YearMonth.now().toString();
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    /** Lưu thông báo thành công vào session (hiển thị ở trang kế tiếp). */
    public static void flashSuccess(HttpSession session, String message) {
        session.setAttribute("flashSuccess", message);
    }

    /** Lưu thông báo lỗi vào session (hiển thị ở trang kế tiếp). */
    public static void flashError(HttpSession session, String message) {
        session.setAttribute("flashError", message);
    }
}

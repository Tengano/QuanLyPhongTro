package controller;

import java.io.IOException;

import dal.NguoiDungDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.NguoiDung;
import util.TienIchMatKhau;
import util.TienIchWeb;

/** Đăng ký tài khoản người thuê mới. */
@WebServlet("/register")
public class DangKyServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/dang-ky.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String fullName = TienIchWeb.trim(request.getParameter("fullName"));
        String username = TienIchWeb.trim(request.getParameter("username"));
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String phone = TienIchWeb.trim(request.getParameter("phone"));
        String email = TienIchWeb.trim(request.getParameter("email"));
        String address = TienIchWeb.trim(request.getParameter("address"));

        request.setAttribute("fullName", fullName);
        request.setAttribute("username", username);
        request.setAttribute("phone", phone);
        request.setAttribute("email", email);
        request.setAttribute("address", address);

        String error = validate(fullName, username, password, confirmPassword, email);
        if (error != null) {
            request.setAttribute("error", error);
            request.getRequestDispatcher("/WEB-INF/views/dang-ky.jsp").forward(request, response);
            return;
        }

        try (NguoiDungDAO userDAO = new NguoiDungDAO()) {
            if (userDAO.usernameExists(username)) {
                request.setAttribute("error", "Tên đăng nhập đã được sử dụng.");
            } else if (userDAO.emailExists(email, 0)) {
                request.setAttribute("error", "Địa chỉ email đã được sử dụng.");
            } else {
                NguoiDung user = new NguoiDung();
                user.setUsername(username);
                user.setPassword(TienIchMatKhau.hash(password));
                user.setFullName(fullName);
                user.setPhone(phone);
                user.setEmail(email);
                user.setAddress(address);
                user.setRole("NGUOI_THUE");
                user.setStatus(true);
                if (userDAO.insert(user)) {
                    TienIchWeb.flashSuccess(request.getSession(), "Đăng ký thành công! Vui lòng đăng nhập.");
                    response.sendRedirect(request.getContextPath() + "/login");
                    return;
                }
                request.setAttribute("error", "Không thể tạo tài khoản, vui lòng thử lại.");
            }
        }
        request.getRequestDispatcher("/WEB-INF/views/dang-ky.jsp").forward(request, response);
    }

    private String validate(String fullName, String username, String password,
            String confirmPassword, String email) {
        if (fullName.isEmpty()) {
            return "Vui lòng nhập họ và tên.";
        }
        if (!username.matches("[A-Za-z0-9_]{4,50}")) {
            return "Tên đăng nhập gồm 4 - 50 ký tự chữ, số hoặc dấu gạch dưới.";
        }
        if (password == null || password.length() < 6) {
            return "Mật khẩu phải có ít nhất 6 ký tự.";
        }
        if (!password.equals(confirmPassword)) {
            return "Mật khẩu nhập lại không khớp.";
        }
        if (!email.isEmpty() && !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            return "Địa chỉ email không hợp lệ.";
        }
        return null;
    }
}

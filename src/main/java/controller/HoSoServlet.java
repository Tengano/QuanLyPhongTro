package controller;

import java.io.IOException;

import dal.NguoiDungDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.NguoiDung;
import util.TienIchMatKhau;
import util.TienIchWeb;

/** Xem và cập nhật hồ sơ cá nhân, đổi mật khẩu. */
@WebServlet("/profile")
public class HoSoServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        NguoiDung current = currentUser(request);
        try (NguoiDungDAO userDAO = new NguoiDungDAO()) {
            NguoiDung fresh = userDAO.findById(current.getId());
            if (fresh == null) {
                request.getSession().invalidate();
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
            request.getSession().setAttribute("currentUser", fresh);
            request.setAttribute("user", fresh);
        }
        request.getRequestDispatcher("/WEB-INF/views/ho-so.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        NguoiDung current = currentUser(request);
        String action = TienIchWeb.trim(request.getParameter("action"));
        try (NguoiDungDAO userDAO = new NguoiDungDAO()) {
            if ("password".equals(action)) {
                changePassword(request, response, current, userDAO);
            } else {
                updateProfile(request, response, current, userDAO);
            }
        }
    }

    private void updateProfile(HttpServletRequest request, HttpServletResponse response, NguoiDung current,
            NguoiDungDAO userDAO) throws ServletException, IOException {
        String fullName = TienIchWeb.trim(request.getParameter("fullName"));
        String phone = TienIchWeb.trim(request.getParameter("phone"));
        String email = TienIchWeb.trim(request.getParameter("email"));
        String address = TienIchWeb.trim(request.getParameter("address"));

        if (fullName.isEmpty()) {
            forwardWithError(request, response, current, "Vui lòng nhập họ và tên.");
            return;
        }
        if (!email.isEmpty() && !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            forwardWithError(request, response, current, "Địa chỉ email không hợp lệ.");
            return;
        }
        if (userDAO.emailExists(email, current.getId())) {
            forwardWithError(request, response, current, "Địa chỉ email đã được sử dụng bởi tài khoản khác.");
            return;
        }

        current.setFullName(fullName);
        current.setPhone(phone);
        current.setEmail(email);
        current.setAddress(address);
        if (userDAO.updateProfile(current)) {
            request.getSession().setAttribute("currentUser", current);
            TienIchWeb.flashSuccess(request.getSession(), "Đã cập nhật hồ sơ cá nhân.");
            response.sendRedirect(request.getContextPath() + "/profile");
        } else {
            forwardWithError(request, response, current, "Không thể cập nhật hồ sơ, vui lòng thử lại.");
        }
    }

    private void changePassword(HttpServletRequest request, HttpServletResponse response, NguoiDung current,
            NguoiDungDAO userDAO) throws ServletException, IOException {
        String oldPassword = request.getParameter("oldPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (!TienIchMatKhau.verify(oldPassword, current.getPassword())) {
            forwardWithError(request, response, current, "Mật khẩu hiện tại không đúng.");
            return;
        }
        if (newPassword == null || newPassword.length() < 6) {
            forwardWithError(request, response, current, "Mật khẩu mới phải có ít nhất 6 ký tự.");
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            forwardWithError(request, response, current, "Mật khẩu nhập lại không khớp.");
            return;
        }
        String hashed = TienIchMatKhau.hash(newPassword);
        if (userDAO.updatePassword(current.getId(), hashed)) {
            current.setPassword(hashed);
            TienIchWeb.flashSuccess(request.getSession(), "Đã đổi mật khẩu thành công.");
            response.sendRedirect(request.getContextPath() + "/profile");
        } else {
            forwardWithError(request, response, current, "Không thể đổi mật khẩu, vui lòng thử lại.");
        }
    }

    private void forwardWithError(HttpServletRequest request, HttpServletResponse response, NguoiDung user,
            String error) throws ServletException, IOException {
        request.setAttribute("error", error);
        request.setAttribute("user", user);
        request.getRequestDispatcher("/WEB-INF/views/ho-so.jsp").forward(request, response);
    }

    private NguoiDung currentUser(HttpServletRequest request) {
        return (NguoiDung) request.getSession().getAttribute("currentUser");
    }
}

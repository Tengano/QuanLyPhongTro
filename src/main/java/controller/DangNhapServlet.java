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

/** Đăng nhập cho cả quản lý và người thuê. */
@WebServlet("/login")
public class DangNhapServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        NguoiDung current = session == null ? null : (NguoiDung) session.getAttribute("currentUser");
        if (current != null) {
            response.sendRedirect(request.getContextPath() + dashboardPath(current));
            return;
        }
        request.setAttribute("next", TienIchWeb.trim(request.getParameter("next")));
        request.getRequestDispatcher("/WEB-INF/views/dang-nhap.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = TienIchWeb.trim(request.getParameter("username"));
        String password = request.getParameter("password");
        String next = TienIchWeb.trim(request.getParameter("next"));
        request.setAttribute("username", username);
        request.setAttribute("next", next);

        if (username.isEmpty() || password == null || password.isEmpty()) {
            request.setAttribute("error", "Vui lòng nhập tên đăng nhập và mật khẩu.");
            request.getRequestDispatcher("/WEB-INF/views/dang-nhap.jsp").forward(request, response);
            return;
        }

        try (NguoiDungDAO userDAO = new NguoiDungDAO()) {
            NguoiDung user = userDAO.findByUsername(username);
            if (user == null || !TienIchMatKhau.verify(password, user.getPassword())) {
                request.setAttribute("error", "Tên đăng nhập hoặc mật khẩu không đúng.");
            } else if (!user.isStatus()) {
                request.setAttribute("error", "Tài khoản đã bị khóa. Vui lòng liên hệ ban quản lý.");
            } else {
                HttpSession oldSession = request.getSession(false);
                if (oldSession != null) {
                    oldSession.invalidate();
                }
                HttpSession session = request.getSession(true);
                session.setAttribute("currentUser", user);
                TienIchWeb.flashSuccess(session, "Xin chào " + user.getFullName() + "!");
                if (isAllowedNext(next, user)) {
                    response.sendRedirect(request.getContextPath() + next);
                } else {
                    response.sendRedirect(request.getContextPath() + dashboardPath(user));
                }
                return;
            }
        }
        request.getRequestDispatcher("/WEB-INF/views/dang-nhap.jsp").forward(request, response);
    }

    private String dashboardPath(NguoiDung user) {
        return user.isAdmin() ? "/admin/dashboard" : "/tenant/dashboard";
    }

    /** Chỉ cho phép chuyển tiếp đến trang nội bộ phù hợp với vai trò. */
    private boolean isAllowedNext(String next, NguoiDung user) {
        if (next == null || next.isEmpty() || !next.startsWith("/")
                || next.startsWith("//") || next.contains("..")) {
            return false;
        }
        if (next.startsWith("/admin")) {
            return user.isAdmin();
        }
        if (next.startsWith("/tenant")) {
            return user.isTenant();
        }
        return next.startsWith("/profile");
    }
}

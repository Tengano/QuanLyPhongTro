package controller;

import java.io.IOException;

import dal.ThongBaoDAO;
import dal.PhongDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Trang chủ: giới thiệu, phòng còn trống, thông báo mới. */
@WebServlet("/home")
public class TrangChuServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try (PhongDAO roomDAO = new PhongDAO();
                ThongBaoDAO postDAO = new ThongBaoDAO()) {
            request.setAttribute("rooms", roomDAO.getAvailable(6));
            request.setAttribute("posts", postDAO.getLatest(3));
            request.setAttribute("totalRooms", roomDAO.countAll());
            request.setAttribute("availableRooms", roomDAO.countByStatus("CON_TRONG"));
            request.setAttribute("occupiedRooms", roomDAO.countByStatus("DA_THUE"));
        }
        request.getRequestDispatcher("/WEB-INF/views/trang-chu.jsp").forward(request, response);
    }
}

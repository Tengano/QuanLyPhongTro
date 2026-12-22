package controller;

import java.io.IOException;

import dal.PhongDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Trang chủ: giới thiệu, số liệu phòng và danh sách phòng còn trống. */
@WebServlet("/home")
public class TrangChuServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try (PhongDAO roomDAO = new PhongDAO()) {
            request.setAttribute("rooms", roomDAO.getAvailable(6));
            request.setAttribute("totalRooms", roomDAO.countAll());
            request.setAttribute("availableRooms", roomDAO.countByStatus("CON_TRONG"));
            request.setAttribute("occupiedRooms", roomDAO.countByStatus("DA_THUE"));
        }
        request.getRequestDispatcher("/WEB-INF/views/trang-chu.jsp").forward(request, response);
    }
}

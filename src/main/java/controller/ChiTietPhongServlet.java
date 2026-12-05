package controller;

import java.io.IOException;

import dal.PhongDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Phong;
import util.TienIchWeb;

/** Chi tiết một phòng trọ. */
@WebServlet("/rooms/detail")
public class ChiTietPhongServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
        if (id <= 0) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy phòng trọ");
            return;
        }
        try (PhongDAO roomDAO = new PhongDAO()) {
            Phong room = roomDAO.getById(id);
            if (room == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy phòng trọ");
                return;
            }
            request.setAttribute("room", room);
            request.setAttribute("related", roomDAO.getAvailable(3));
        }
        request.getRequestDispatcher("/WEB-INF/views/chi-tiet-phong.jsp").forward(request, response);
    }
}

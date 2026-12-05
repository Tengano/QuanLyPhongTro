package controller;

import java.io.IOException;

import dal.ThongBaoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.ThongBao;
import util.TienIchWeb;

/** Danh sách thông báo và trang chi tiết thông báo. */
@WebServlet({ "/posts", "/posts/detail" })
public class ThongBaoServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final int PAGE_SIZE = 5;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getServletPath().endsWith("/detail")) {
            int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
            try (ThongBaoDAO postDAO = new ThongBaoDAO()) {
                ThongBao post = id > 0 ? postDAO.getById(id) : null;
                if (post == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy thông báo");
                    return;
                }
                request.setAttribute("post", post);
                request.setAttribute("posts", postDAO.getLatest(5));
            }
            request.getRequestDispatcher("/WEB-INF/views/chi-tiet-thong-bao.jsp").forward(request, response);
            return;
        }

        int page = Math.max(1, TienIchWeb.parseInt(request.getParameter("page"), 1));
        try (ThongBaoDAO postDAO = new ThongBaoDAO()) {
            int totalItems = postDAO.count();
            int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / PAGE_SIZE));
            if (page > totalPages) {
                page = totalPages;
            }
            request.setAttribute("posts", postDAO.findAll((page - 1) * PAGE_SIZE, PAGE_SIZE));
            request.setAttribute("totalItems", totalItems);
            request.setAttribute("totalPages", totalPages);
        }
        request.setAttribute("page", page);
        request.getRequestDispatcher("/WEB-INF/views/thong-bao.jsp").forward(request, response);
    }
}

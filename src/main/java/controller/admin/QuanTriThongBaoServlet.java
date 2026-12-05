package controller.admin;

import java.io.IOException;

import dal.ThongBaoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.ThongBao;
import model.NguoiDung;
import util.TienIchWeb;

/** Quản lý thông báo / tin tức. */
@WebServlet("/admin/posts")
public class QuanTriThongBaoServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final int PAGE_SIZE = 8;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = TienIchWeb.trim(request.getParameter("action"));
        try (ThongBaoDAO postDAO = new ThongBaoDAO()) {
            if ("form".equals(action)) {
                int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
                ThongBao post = id > 0 ? postDAO.getById(id) : new ThongBao();
                if (post == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy thông báo");
                    return;
                }
                request.setAttribute("post", post);
                request.getRequestDispatcher("/WEB-INF/views/admin/bieu-mau-thong-bao.jsp").forward(request, response);
                return;
            }
            if ("delete".equals(action)) {
                int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
                boolean ok = postDAO.delete(id);
                flash(request, ok, ok ? "Đã xóa thông báo." : "Không thể xóa thông báo.");
                response.sendRedirect(request.getContextPath() + "/admin/posts");
                return;
            }
            int page = Math.max(1, TienIchWeb.parseInt(request.getParameter("page"), 1));
            int totalItems = postDAO.count();
            int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / PAGE_SIZE));
            if (page > totalPages) {
                page = totalPages;
            }
            request.setAttribute("posts", postDAO.findAll((page - 1) * PAGE_SIZE, PAGE_SIZE));
            request.setAttribute("page", page);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("totalItems", totalItems);
        }
        request.getRequestDispatcher("/WEB-INF/views/admin/thong-bao.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
        String title = TienIchWeb.trim(request.getParameter("title"));
        String content = TienIchWeb.trim(request.getParameter("content"));

        ThongBao post = new ThongBao();
        post.setId(id);
        post.setTitle(title);
        post.setContent(content);

        if (title.isEmpty() || content.isEmpty()) {
            request.setAttribute("error", "Vui lòng nhập tiêu đề và nội dung thông báo.");
            request.setAttribute("post", post);
            request.getRequestDispatcher("/WEB-INF/views/admin/bieu-mau-thong-bao.jsp").forward(request, response);
            return;
        }
        if (title.length() > 200) {
            request.setAttribute("error", "Tiêu đề không được vượt quá 200 ký tự.");
            request.setAttribute("post", post);
            request.getRequestDispatcher("/WEB-INF/views/admin/bieu-mau-thong-bao.jsp").forward(request, response);
            return;
        }

        NguoiDung current = (NguoiDung) request.getSession().getAttribute("currentUser");
        post.setAuthorId(current.getId());
        try (ThongBaoDAO postDAO = new ThongBaoDAO()) {
            boolean ok = id > 0 ? postDAO.update(post) : postDAO.insert(post);
            flash(request, ok, ok ? "Đã lưu thông báo." : "Không thể lưu thông báo.");
        }
        response.sendRedirect(request.getContextPath() + "/admin/posts");
    }

    private void flash(HttpServletRequest request, boolean ok, String message) {
        if (ok) {
            TienIchWeb.flashSuccess(request.getSession(), message);
        } else {
            TienIchWeb.flashError(request.getSession(), message);
        }
    }
}

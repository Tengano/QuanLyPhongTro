package controller.admin;

import java.io.IOException;

import dal.YeuCauDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.YeuCau;
import util.TienIchWeb;

/** Quản lý yêu cầu / phản ánh của người thuê. */
@WebServlet("/admin/requests")
public class QuanTriYeuCauServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = TienIchWeb.trim(request.getParameter("action"));
        try (YeuCauDAO requestDAO = new YeuCauDAO()) {
            if ("detail".equals(action)) {
                int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
                YeuCau detail = id > 0 ? requestDAO.getById(id) : null;
                if (detail == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy yêu cầu");
                    return;
                }
                request.setAttribute("detail", detail);
                request.getRequestDispatcher("/WEB-INF/views/admin/chi-tiet-yeu-cau.jsp").forward(request, response);
                return;
            }
            if ("delete".equals(action)) {
                int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
                boolean ok = requestDAO.delete(id);
                flash(request, ok, ok ? "Đã xóa yêu cầu." : "Không thể xóa yêu cầu.");
                response.sendRedirect(request.getContextPath() + "/admin/requests");
                return;
            }
            String status = TienIchWeb.trim(request.getParameter("status"));
            if (!status.isEmpty() && !status.matches("CHO_XU_LY|DANG_XU_LY|DA_XU_LY")) {
                status = "";
            }
            String keyword = TienIchWeb.trim(request.getParameter("q"));
            request.setAttribute("requests", requestDAO.findAll(status, keyword));
            request.setAttribute("status", status);
            request.setAttribute("q", keyword);
        }
        request.getRequestDispatcher("/WEB-INF/views/admin/yeu-cau.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
        String status = TienIchWeb.trim(request.getParameter("status"));
        String reply = TienIchWeb.trim(request.getParameter("response"));

        if (!status.matches("CHO_XU_LY|DANG_XU_LY|DA_XU_LY")) {
            status = "CHO_XU_LY";
        }
        if (!"CHO_XU_LY".equals(status) && reply.isEmpty()) {
            TienIchWeb.flashError(request.getSession(), "Vui lòng nhập nội dung phản hồi.");
            response.sendRedirect(request.getContextPath() + "/admin/requests?action=detail&id=" + id);
            return;
        }

        try (YeuCauDAO requestDAO = new YeuCauDAO()) {
            boolean ok = requestDAO.updateStatusAndResponse(id, status, reply.isEmpty() ? null : reply);
            flash(request, ok, ok ? "Đã cập nhật yêu cầu." : "Không thể cập nhật yêu cầu.");
        }
        response.sendRedirect(request.getContextPath() + "/admin/requests");
    }

    private void flash(HttpServletRequest request, boolean ok, String message) {
        if (ok) {
            TienIchWeb.flashSuccess(request.getSession(), message);
        } else {
            TienIchWeb.flashError(request.getSession(), message);
        }
    }
}

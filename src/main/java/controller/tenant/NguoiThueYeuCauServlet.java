package controller.tenant;

import java.io.IOException;

import dal.HopDongDAO;
import dal.YeuCauDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.HopDong;
import model.YeuCau;
import model.NguoiDung;
import util.TienIchWeb;

/** Người thuê gửi yêu cầu / phản ánh và xem kết quả xử lý. */
@WebServlet("/tenant/requests")
public class NguoiThueYeuCauServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        NguoiDung user = (NguoiDung) request.getSession().getAttribute("currentUser");
        try (YeuCauDAO requestDAO = new YeuCauDAO();
                HopDongDAO contractDAO = new HopDongDAO()) {
            request.setAttribute("requests", requestDAO.findByUser(user.getId()));
            request.setAttribute("contract", contractDAO.findActiveByTenant(user.getId()));
        }
        request.getRequestDispatcher("/WEB-INF/views/tenant/yeu-cau.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        NguoiDung user = (NguoiDung) request.getSession().getAttribute("currentUser");
        String action = TienIchWeb.trim(request.getParameter("action"));

        try (YeuCauDAO requestDAO = new YeuCauDAO();
                HopDongDAO contractDAO = new HopDongDAO()) {
            if ("cancel".equals(action)) {
                int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
                YeuCau existing = id > 0 ? requestDAO.getById(id) : null;
                if (existing != null && existing.getUserId() == user.getId() && existing.isPending()
                        && requestDAO.delete(id)) {
                    TienIchWeb.flashSuccess(request.getSession(), "Đã hủy yêu cầu.");
                } else {
                    TienIchWeb.flashError(request.getSession(), "Không thể hủy yêu cầu này.");
                }
                response.sendRedirect(request.getContextPath() + "/tenant/requests");
                return;
            }

            String title = TienIchWeb.trim(request.getParameter("title"));
            String content = TienIchWeb.trim(request.getParameter("content"));
            if (title.isEmpty() || content.isEmpty()) {
                TienIchWeb.flashError(request.getSession(), "Vui lòng nhập tiêu đề và nội dung yêu cầu.");
                response.sendRedirect(request.getContextPath() + "/tenant/requests");
                return;
            }
            if (title.length() > 150) {
                TienIchWeb.flashError(request.getSession(), "Tiêu đề không được vượt quá 150 ký tự.");
                response.sendRedirect(request.getContextPath() + "/tenant/requests");
                return;
            }

            HopDong contract = contractDAO.findActiveByTenant(user.getId());
            YeuCau newRequest = new YeuCau();
            newRequest.setUserId(user.getId());
            newRequest.setRoomId(contract == null ? 0 : contract.getRoomId());
            newRequest.setTitle(title);
            newRequest.setContent(content);

            if (requestDAO.insert(newRequest)) {
                TienIchWeb.flashSuccess(request.getSession(), "Đã gửi yêu cầu đến ban quản lý.");
            } else {
                TienIchWeb.flashError(request.getSession(), "Không thể gửi yêu cầu, vui lòng thử lại.");
            }
        }
        response.sendRedirect(request.getContextPath() + "/tenant/requests");
    }
}

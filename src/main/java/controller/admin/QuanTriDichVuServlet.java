package controller.admin;

import java.io.IOException;

import dal.DichVuDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.DichVu;
import util.TienIchWeb;

/** Quản lý bảng giá dịch vụ (điện, nước, internet, rác, gửi xe...). */
@WebServlet("/admin/services")
public class QuanTriDichVuServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = TienIchWeb.trim(request.getParameter("action"));
        try (DichVuDAO serviceDAO = new DichVuDAO()) {
            if ("form".equals(action)) {
                int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
                DichVu service = id > 0 ? serviceDAO.getById(id) : new DichVu();
                if (service == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy dịch vụ");
                    return;
                }
                service.setActive(id == 0 || service.isActive());
                request.setAttribute("service", service);
                request.getRequestDispatcher("/WEB-INF/views/admin/bieu-mau-dich-vu.jsp").forward(request, response);
                return;
            }
            if ("delete".equals(action)) {
                int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
                boolean ok = serviceDAO.delete(id);
                flash(request, ok, ok ? "Đã xóa dịch vụ." : "Không thể xóa dịch vụ.");
                response.sendRedirect(request.getContextPath() + "/admin/services");
                return;
            }
            if ("toggle".equals(action)) {
                int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
                DichVu service = serviceDAO.getById(id);
                if (service != null && serviceDAO.updateActive(id, !service.isActive())) {
                    TienIchWeb.flashSuccess(request.getSession(), "Đã cập nhật trạng thái dịch vụ.");
                } else {
                    TienIchWeb.flashError(request.getSession(), "Không thể cập nhật dịch vụ.");
                }
                response.sendRedirect(request.getContextPath() + "/admin/services");
                return;
            }
            request.setAttribute("services", serviceDAO.getAll());
        }
        request.getRequestDispatcher("/WEB-INF/views/admin/dich-vu.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
        String name = TienIchWeb.trim(request.getParameter("name"));
        String unit = TienIchWeb.trim(request.getParameter("unit"));
        double unitPrice = TienIchWeb.parseDouble(request.getParameter("unitPrice"), -1);
        String description = TienIchWeb.trim(request.getParameter("description"));
        boolean active = "1".equals(request.getParameter("active"));

        String error = null;
        if (name.isEmpty()) {
            error = "Vui lòng nhập tên dịch vụ.";
        } else if (unit.isEmpty()) {
            error = "Vui lòng nhập đơn vị tính.";
        } else if (unitPrice < 0) {
            error = "Đơn giá không hợp lệ.";
        }

        DichVu service = new DichVu();
        service.setId(id);
        service.setName(name);
        service.setUnit(unit);
        service.setUnitPrice(Math.max(0, unitPrice));
        service.setDescription(description);
        service.setActive(active);

        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("service", service);
            request.getRequestDispatcher("/WEB-INF/views/admin/bieu-mau-dich-vu.jsp").forward(request, response);
            return;
        }

        try (DichVuDAO serviceDAO = new DichVuDAO()) {
            boolean ok = id > 0 ? serviceDAO.update(service) : serviceDAO.insert(service);
            flash(request, ok, ok ? "Đã lưu dịch vụ." : "Không thể lưu dịch vụ.");
        }
        response.sendRedirect(request.getContextPath() + "/admin/services");
    }

    private void flash(HttpServletRequest request, boolean ok, String message) {
        if (ok) {
            TienIchWeb.flashSuccess(request.getSession(), message);
        } else {
            TienIchWeb.flashError(request.getSession(), message);
        }
    }
}

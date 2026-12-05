package controller.admin;

import java.io.IOException;

import dal.HopDongDAO;
import dal.NguoiDungDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.NguoiDung;
import util.TienIchMatKhau;
import util.TienIchWeb;

/** Quản lý tài khoản người thuê. */
@WebServlet("/admin/tenants")
public class QuanTriNguoiThueServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = TienIchWeb.trim(request.getParameter("action"));
        try (NguoiDungDAO userDAO = new NguoiDungDAO();
                HopDongDAO contractDAO = new HopDongDAO()) {
            if ("form".equals(action)) {
                int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
                NguoiDung tenant = id > 0 ? userDAO.findById(id) : new NguoiDung();
                if (tenant == null || (id > 0 && !tenant.isTenant())) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy người thuê");
                    return;
                }
                if (id == 0) {
                    tenant.setStatus(true);
                }
                request.setAttribute("tenant", tenant);
                request.getRequestDispatcher("/WEB-INF/views/admin/bieu-mau-nguoi-thue.jsp").forward(request, response);
                return;
            }
            if ("delete".equals(action)) {
                int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
                if (id > 0 && contractDAO.hasContractForTenant(id)) {
                    TienIchWeb.flashError(request.getSession(),
                            "Người thuê đã có hợp đồng nên không thể xóa. Hãy khóa tài khoản thay vì xóa.");
                } else {
                    boolean ok = userDAO.delete(id);
                    flash(request, ok, ok ? "Đã xóa người thuê." : "Không thể xóa người thuê.");
                }
                response.sendRedirect(request.getContextPath() + "/admin/tenants");
                return;
            }
            if ("toggle".equals(action)) {
                toggleStatus(request, userDAO);
                response.sendRedirect(request.getContextPath() + "/admin/tenants");
                return;
            }
            String keyword = TienIchWeb.trim(request.getParameter("q"));
            request.setAttribute("tenants", userDAO.findTenants(keyword));
            request.setAttribute("q", keyword);
            request.setAttribute("totalTenants", userDAO.countTenants());
        }
        request.getRequestDispatcher("/WEB-INF/views/admin/nguoi-thue.jsp").forward(request, response);
    }

    private void toggleStatus(HttpServletRequest request, NguoiDungDAO userDAO) {
        int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
        NguoiDung tenant = id > 0 ? userDAO.findById(id) : null;
        if (tenant == null || !tenant.isTenant()) {
            TienIchWeb.flashError(request.getSession(), "Không tìm thấy người thuê.");
            return;
        }
        if (!userDAO.updateStatus(id, !tenant.isStatus())) {
            TienIchWeb.flashError(request.getSession(), "Không thể cập nhật trạng thái tài khoản.");
            return;
        }
        TienIchWeb.flashSuccess(request.getSession(), tenant.isStatus()
                ? "Đã khóa tài khoản " + tenant.getUsername() + "."
                : "Đã mở khóa tài khoản " + tenant.getUsername() + ".");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
        String username = TienIchWeb.trim(request.getParameter("username"));
        String fullName = TienIchWeb.trim(request.getParameter("fullName"));
        String phone = TienIchWeb.trim(request.getParameter("phone"));
        String email = TienIchWeb.trim(request.getParameter("email"));
        String address = TienIchWeb.trim(request.getParameter("address"));
        String password = request.getParameter("password");
        boolean status = "1".equals(request.getParameter("status"));

        NguoiDung tenant = new NguoiDung();
        tenant.setId(id);
        tenant.setUsername(username);
        tenant.setFullName(fullName);
        tenant.setPhone(phone);
        tenant.setEmail(email);
        tenant.setAddress(address);
        tenant.setRole("NGUOI_THUE");
        tenant.setStatus(status);

        try (NguoiDungDAO userDAO = new NguoiDungDAO()) {
            if (id > 0) {
                NguoiDung existing = userDAO.findById(id);
                if (existing == null || !existing.isTenant()) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy người thuê");
                    return;
                }
                tenant.setUsername(existing.getUsername());
                username = existing.getUsername();
            }

            String error = null;
            if (fullName.isEmpty()) {
                error = "Vui lòng nhập họ và tên.";
            } else if (id == 0 && !username.matches("[A-Za-z0-9_]{4,50}")) {
                error = "Tên đăng nhập gồm 4 - 50 ký tự chữ, số hoặc dấu gạch dưới.";
            } else if (id == 0 && (password == null || password.length() < 6)) {
                error = "Mật khẩu phải có ít nhất 6 ký tự.";
            } else if (id > 0 && password != null && !password.isBlank() && password.length() < 6) {
                error = "Mật khẩu mới phải có ít nhất 6 ký tự.";
            } else if (!email.isEmpty() && !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
                error = "Địa chỉ email không hợp lệ.";
            } else if (id == 0 && userDAO.usernameExists(username)) {
                error = "Tên đăng nhập đã được sử dụng.";
            } else if (userDAO.emailExists(email, id)) {
                error = "Địa chỉ email đã được sử dụng bởi tài khoản khác.";
            }

            if (error != null) {
                request.setAttribute("error", error);
                request.setAttribute("tenant", tenant);
                request.getRequestDispatcher("/WEB-INF/views/admin/bieu-mau-nguoi-thue.jsp").forward(request, response);
                return;
            }

            boolean ok;
            if (id == 0) {
                tenant.setPassword(TienIchMatKhau.hash(password));
                ok = userDAO.insert(tenant);
            } else {
                ok = userDAO.updateTenant(tenant);
                if (ok && password != null && !password.isBlank()) {
                    ok = userDAO.updatePassword(id, TienIchMatKhau.hash(password));
                }
            }
            flash(request, ok, ok ? "Đã lưu thông tin người thuê." : "Không thể lưu người thuê, vui lòng thử lại.");
        }
        response.sendRedirect(request.getContextPath() + "/admin/tenants");
    }

    private void flash(HttpServletRequest request, boolean ok, String message) {
        if (ok) {
            TienIchWeb.flashSuccess(request.getSession(), message);
        } else {
            TienIchWeb.flashError(request.getSession(), message);
        }
    }
}

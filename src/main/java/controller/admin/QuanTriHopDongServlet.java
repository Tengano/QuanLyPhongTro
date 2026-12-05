package controller.admin;

import java.io.IOException;

import dal.HopDongDAO;
import dal.PhongDAO;
import dal.NguoiDungDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.HopDong;
import model.Phong;
import util.TienIchWeb;

/** Quản lý hợp đồng thuê: tạo mới, cập nhật điều khoản, kết thúc hợp đồng. */
@WebServlet("/admin/contracts")
public class QuanTriHopDongServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = TienIchWeb.trim(request.getParameter("action"));
        try (HopDongDAO contractDAO = new HopDongDAO();
                PhongDAO roomDAO = new PhongDAO();
                NguoiDungDAO userDAO = new NguoiDungDAO()) {
            if ("form".equals(action)) {
                int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
                HopDong contract = id > 0 ? contractDAO.getById(id) : new HopDong();
                if (id > 0 && contract == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy hợp đồng");
                    return;
                }
                loadFormData(request, contract, roomDAO, userDAO);
                request.getRequestDispatcher("/WEB-INF/views/admin/bieu-mau-hop-dong.jsp").forward(request, response);
                return;
            }
            if ("end".equals(action)) {
                int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
                HopDong contract = id > 0 ? contractDAO.getById(id) : null;
                if (contract == null || !contract.isActive()) {
                    TienIchWeb.flashError(request.getSession(), "Hợp đồng không tồn tại hoặc đã kết thúc.");
                } else if (contractDAO.end(id)) {
                    TienIchWeb.flashSuccess(request.getSession(), "Đã kết thúc hợp đồng của phòng "
                            + contract.getRoomNumber() + ". Phòng đã trở về trạng thái còn trống.");
                } else {
                    TienIchWeb.flashError(request.getSession(), "Không thể kết thúc hợp đồng, vui lòng thử lại.");
                }
                response.sendRedirect(request.getContextPath() + "/admin/contracts");
                return;
            }

            String status = TienIchWeb.trim(request.getParameter("status"));
            if (!status.isEmpty() && !status.matches("HIEU_LUC|DA_KET_THUC")) {
                status = "";
            }
            String keyword = TienIchWeb.trim(request.getParameter("q"));
            request.setAttribute("contracts", contractDAO.findAll(status, keyword));
            request.setAttribute("status", status);
            request.setAttribute("q", keyword);
            request.setAttribute("activeCount", contractDAO.countActive());
            request.setAttribute("totalCount", contractDAO.countAll());
        }
        request.getRequestDispatcher("/WEB-INF/views/admin/hop-dong.jsp").forward(request, response);
    }

    private void loadFormData(HttpServletRequest request, HopDong contract, PhongDAO roomDAO, NguoiDungDAO userDAO) {
        request.setAttribute("contract", contract);
        request.setAttribute("tenants", userDAO.findTenants(""));
        request.setAttribute("rooms", roomDAO.find("", "CON_TRONG", 0, 0, "", 0, 500));
        Phong currentRoom = contract.getRoomId() > 0 ? roomDAO.getById(contract.getRoomId()) : null;
        request.setAttribute("currentRoom", currentRoom);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
        int roomId = TienIchWeb.parseInt(request.getParameter("roomId"), 0);
        int tenantId = TienIchWeb.parseInt(request.getParameter("tenantId"), 0);
        java.sql.Date startDate = TienIchWeb.parseDate(request.getParameter("startDate"));
        java.sql.Date endDate = TienIchWeb.parseDate(request.getParameter("endDate"));
        double deposit = TienIchWeb.parseDouble(request.getParameter("deposit"), 0);
        double monthlyRent = TienIchWeb.parseDouble(request.getParameter("monthlyRent"), 0);
        String note = TienIchWeb.trim(request.getParameter("note"));

        HopDong contract = new HopDong();
        contract.setId(id);
        contract.setRoomId(roomId);
        contract.setTenantId(tenantId);
        contract.setStartDate(startDate);
        contract.setEndDate(endDate);
        contract.setDeposit(deposit);
        contract.setMonthlyRent(monthlyRent);
        contract.setNote(note);

        try (HopDongDAO contractDAO = new HopDongDAO();
                PhongDAO roomDAO = new PhongDAO();
                NguoiDungDAO userDAO = new NguoiDungDAO()) {
            String error = null;
            if (id == 0 && startDate == null) {
                error = "Ngày bắt đầu không hợp lệ.";
            } else if (endDate != null && startDate != null && endDate.before(startDate)) {
                error = "Ngày kết thúc phải sau ngày bắt đầu.";
            } else if (deposit < 0) {
                error = "Tiền cọc không hợp lệ.";
            } else if (monthlyRent < 0) {
                error = "Tiền thuê hằng tháng không hợp lệ.";
            } else if (id == 0 && roomId <= 0) {
                error = "Vui lòng chọn phòng trọ.";
            } else if (id == 0 && tenantId <= 0) {
                error = "Vui lòng chọn người thuê.";
            }

            if (error == null && id == 0) {
                Phong room = roomDAO.getById(roomId);
                if (room == null || !room.isAvailable()) {
                    error = "Phòng đã được thuê hoặc không tồn tại.";
                } else {
                    if (contract.getMonthlyRent() <= 0) {
                        contract.setMonthlyRent(room.getPrice());
                    }
                    contract.setRoomNumber(room.getRoomNumber());
                    HopDong activeContract = contractDAO.findActiveByTenant(tenantId);
                    if (activeContract != null) {
                        error = "Người thuê đang có hợp đồng hiệu lực ở phòng "
                                + activeContract.getRoomNumber() + ".";
                    }
                }
            }

            HopDong existing = null;
            if (id > 0) {
                existing = contractDAO.getById(id);
                if (existing == null || !existing.isActive()) {
                    TienIchWeb.flashError(request.getSession(), "Hợp đồng không tồn tại hoặc đã kết thúc.");
                    response.sendRedirect(request.getContextPath() + "/admin/contracts");
                    return;
                }
                contract.setStartDate(existing.getStartDate());
                contract.setRoomId(existing.getRoomId());
                contract.setTenantId(existing.getTenantId());
                if (contract.getMonthlyRent() <= 0) {
                    contract.setMonthlyRent(existing.getMonthlyRent());
                }
                if (endDate != null && endDate.before(existing.getStartDate())) {
                    error = "Ngày kết thúc phải sau ngày bắt đầu (" + existing.getStartDate() + ").";
                }
            }

            if (error != null) {
                request.setAttribute("error", error);
                loadFormData(request, contract, roomDAO, userDAO);
                request.getRequestDispatcher("/WEB-INF/views/admin/bieu-mau-hop-dong.jsp").forward(request, response);
                return;
            }

            boolean ok;
            if (id == 0) {
                ok = contractDAO.insert(contract);
                if (!ok) {
                    TienIchWeb.flashError(request.getSession(),
                            "Không thể tạo hợp đồng: phòng vừa được thuê hoặc dữ liệu không hợp lệ.");
                } else {
                    TienIchWeb.flashSuccess(request.getSession(), "Đã tạo hợp đồng cho phòng "
                            + contract.getRoomNumber() + ".");
                }
            } else {
                existing.setEndDate(endDate);
                existing.setDeposit(deposit);
                existing.setMonthlyRent(contract.getMonthlyRent());
                existing.setNote(note);
                ok = contractDAO.update(existing);
                if (ok) {
                    TienIchWeb.flashSuccess(request.getSession(), "Đã cập nhật hợp đồng.");
                } else {
                    TienIchWeb.flashError(request.getSession(), "Không thể cập nhật hợp đồng.");
                }
            }
        }
        response.sendRedirect(request.getContextPath() + "/admin/contracts");
    }
}

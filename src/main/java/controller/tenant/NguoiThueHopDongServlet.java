package controller.tenant;

import java.io.IOException;

import dal.HopDongDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.NguoiDung;

/** Danh sách hợp đồng (đang hiệu lực và đã kết thúc) của người thuê. */
@WebServlet("/tenant/contracts")
public class NguoiThueHopDongServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        NguoiDung user = (NguoiDung) request.getSession().getAttribute("currentUser");
        try (HopDongDAO contractDAO = new HopDongDAO()) {
            request.setAttribute("contracts", contractDAO.findByTenant(user.getId()));
            request.setAttribute("activeContract", contractDAO.findActiveByTenant(user.getId()));
        }
        request.getRequestDispatcher("/WEB-INF/views/tenant/hop-dong.jsp").forward(request, response);
    }
}

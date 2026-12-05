package controller.tenant;

import java.io.IOException;
import java.util.List;

import dal.HoaDonDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.HoaDon;
import model.NguoiDung;
import util.TienIchWeb;

/** Người thuê xem hóa đơn của mình. */
@WebServlet("/tenant/invoices")
public class NguoiThueHoaDonServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        NguoiDung user = (NguoiDung) request.getSession().getAttribute("currentUser");
        int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
        try (HoaDonDAO invoiceDAO = new HoaDonDAO()) {
            if (id > 0) {
                HoaDon selected = invoiceDAO.getById(id);
                if (selected == null || selected.getTenantId() != user.getId()) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy hóa đơn");
                    return;
                }
                request.setAttribute("selectedInvoice", selected);
            }
            List<HoaDon> invoices = invoiceDAO.findByTenant(user.getId());
            request.setAttribute("invoices", invoices);
            request.setAttribute("unpaidCount", invoices.stream().filter(invoice -> !invoice.isPaid()).count());
        }
        request.getRequestDispatcher("/WEB-INF/views/tenant/hoa-don.jsp").forward(request, response);
    }
}

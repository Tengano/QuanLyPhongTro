package controller.tenant;

import java.io.IOException;
import java.util.List;

import dal.HopDongDAO;
import dal.HoaDonDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.HopDong;
import model.HoaDon;
import model.NguoiDung;

/** Trang tổng quan của người thuê: hợp đồng đang hiệu lực và hóa đơn mới nhất. */
@WebServlet("/tenant/dashboard")
public class NguoiThueTongQuanServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        NguoiDung user = (NguoiDung) request.getSession().getAttribute("currentUser");
        try (HopDongDAO contractDAO = new HopDongDAO();
                HoaDonDAO invoiceDAO = new HoaDonDAO()) {
            HopDong contract = contractDAO.findActiveByTenant(user.getId());
            List<HoaDon> invoices = invoiceDAO.findByTenant(user.getId());
            long unpaidCount = invoices.stream().filter(invoice -> !invoice.isPaid()).count();

            request.setAttribute("contract", contract);
            request.setAttribute("latestInvoice", invoices.isEmpty() ? null : invoices.get(0));
            request.setAttribute("unpaidCount", unpaidCount);
        }
        request.getRequestDispatcher("/WEB-INF/views/tenant/tong-quan.jsp").forward(request, response);
    }
}

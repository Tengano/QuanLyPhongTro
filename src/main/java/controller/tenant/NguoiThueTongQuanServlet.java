package controller.tenant;

import java.io.IOException;
import java.util.List;

import dal.HopDongDAO;
import dal.HoaDonDAO;
import dal.YeuCauDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.HopDong;
import model.HoaDon;
import model.YeuCau;
import model.NguoiDung;

/** Trang tổng quan của người thuê: hợp đồng, hóa đơn mới, yêu cầu. */
@WebServlet("/tenant/dashboard")
public class NguoiThueTongQuanServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        NguoiDung user = (NguoiDung) request.getSession().getAttribute("currentUser");
        try (HopDongDAO contractDAO = new HopDongDAO();
                HoaDonDAO invoiceDAO = new HoaDonDAO();
                YeuCauDAO requestDAO = new YeuCauDAO()) {
            HopDong contract = contractDAO.findActiveByTenant(user.getId());
            List<HoaDon> invoices = invoiceDAO.findByTenant(user.getId());
            List<YeuCau> requests = requestDAO.findByUser(user.getId());
            long unpaidCount = invoices.stream().filter(invoice -> !invoice.isPaid()).count();
            long pendingCount = requests.stream().filter(YeuCau::isPending).count();

            request.setAttribute("contract", contract);
            request.setAttribute("latestInvoice", invoices.isEmpty() ? null : invoices.get(0));
            request.setAttribute("unpaidCount", unpaidCount);
            request.setAttribute("requestCount", requests.size());
            request.setAttribute("pendingRequestCount", pendingCount);
            request.setAttribute("recentRequests", requests.stream().limit(3).toList());
        }
        request.getRequestDispatcher("/WEB-INF/views/tenant/tong-quan.jsp").forward(request, response);
    }
}

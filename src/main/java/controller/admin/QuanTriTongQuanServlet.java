package controller.admin;

import java.io.IOException;
import java.util.List;

import dal.HopDongDAO;
import dal.HoaDonDAO;
import dal.YeuCauDAO;
import dal.PhongDAO;
import dal.NguoiDungDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.ThongKeTongQuan;
import model.DoanhThuThang;
import util.TienIchWeb;

/** Bảng điều khiển quản trị: thống kê phòng, khách thuê, doanh thu, hóa đơn, yêu cầu. */
@WebServlet("/admin/dashboard")
public class QuanTriTongQuanServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ThongKeTongQuan stats = new ThongKeTongQuan();
        try (PhongDAO roomDAO = new PhongDAO();
                NguoiDungDAO userDAO = new NguoiDungDAO();
                HopDongDAO contractDAO = new HopDongDAO();
                HoaDonDAO invoiceDAO = new HoaDonDAO();
                YeuCauDAO requestDAO = new YeuCauDAO()) {
            stats.setTotalRooms(roomDAO.countAll());
            stats.setAvailableRooms(roomDAO.countByStatus("CON_TRONG"));
            stats.setOccupiedRooms(roomDAO.countByStatus("DA_THUE"));
            stats.setMaintenanceRooms(roomDAO.countByStatus("BAO_TRI"));
            stats.setTotalTenants(userDAO.countTenants());
            stats.setActiveContracts(contractDAO.countActive());
            stats.setUnpaidInvoices(invoiceDAO.countUnpaid());
            stats.setPendingRequests(requestDAO.countPending());
            stats.setMonthRevenue(invoiceDAO.sumRevenueByMonth(TienIchWeb.currentMonth()));
            stats.setTotalRevenue(invoiceDAO.sumRevenueAll());

            List<DoanhThuThang> revenue = invoiceDAO.revenueByMonth(6);
            double max = revenue.stream().mapToDouble(DoanhThuThang::getAmount).max().orElse(0);
            for (DoanhThuThang item : revenue) {
                item.setPercent(max > 0 ? item.getAmount() * 100.0 / max : 0);
            }
            stats.setRevenueByMonth(revenue);

            request.setAttribute("unpaidInvoices", invoiceDAO.findAll("", "CHUA_THANH_TOAN", "", 0, 5));
            request.setAttribute("pendingRequests", requestDAO.findAll("CHO_XU_LY", ""));
        }
        request.setAttribute("stats", stats);
        request.getRequestDispatcher("/WEB-INF/views/admin/tong-quan.jsp").forward(request, response);
    }
}

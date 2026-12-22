package controller.admin;

import java.io.IOException;

import dal.HopDongDAO;
import dal.HoaDonDAO;
import dal.NguoiDungDAO;
import dal.PhongDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.ThongKeTongQuan;
import util.TienIchWeb;

/** Bảng điều khiển quản trị: thống kê phòng, người thuê, hợp đồng, hóa đơn, doanh thu tháng. */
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
                HoaDonDAO invoiceDAO = new HoaDonDAO()) {
            stats.setTotalRooms(roomDAO.countAll());
            stats.setAvailableRooms(roomDAO.countByStatus("CON_TRONG"));
            stats.setOccupiedRooms(roomDAO.countByStatus("DA_THUE"));
            stats.setMaintenanceRooms(roomDAO.countByStatus("BAO_TRI"));
            stats.setTotalTenants(userDAO.countTenants());
            stats.setActiveContracts(contractDAO.countActive());
            stats.setUnpaidInvoices(invoiceDAO.countUnpaid());
            stats.setMonthRevenue(invoiceDAO.sumRevenueByMonth(TienIchWeb.currentMonth()));

            request.setAttribute("unpaidInvoices", invoiceDAO.findAll("", "CHUA_THANH_TOAN", "", 0, 5));
        }
        request.setAttribute("stats", stats);
        request.getRequestDispatcher("/WEB-INF/views/admin/tong-quan.jsp").forward(request, response);
    }
}

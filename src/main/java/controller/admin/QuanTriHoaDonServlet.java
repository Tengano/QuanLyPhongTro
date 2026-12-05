package controller.admin;

import java.io.IOException;
import java.util.List;

import dal.HopDongDAO;
import dal.HoaDonDAO;
import dal.DichVuDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.HopDong;
import model.HoaDon;
import model.DichVu;
import util.TienIchWeb;

/** Quản lý hóa đơn: tạo từ hợp đồng, nhập chỉ số điện/nước, ghi nhận thanh toán. */
@WebServlet("/admin/invoices")
public class QuanTriHoaDonServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final int PAGE_SIZE = 10;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = TienIchWeb.trim(request.getParameter("action"));
        try (HoaDonDAO invoiceDAO = new HoaDonDAO();
                HopDongDAO contractDAO = new HopDongDAO();
                DichVuDAO serviceDAO = new DichVuDAO()) {
            if ("form".equals(action)) {
                int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
                int contractId = TienIchWeb.parseInt(request.getParameter("contractId"), 0);
                HoaDon invoice;
                HopDong contract = null;
                if (id > 0) {
                    invoice = invoiceDAO.getById(id);
                    if (invoice == null) {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy hóa đơn");
                        return;
                    }
                    contract = contractDAO.getById(invoice.getContractId());
                } else {
                    contract = contractId > 0 ? contractDAO.getById(contractId) : null;
                    invoice = buildSuggestion(contract, invoiceDAO, serviceDAO);
                }
                request.setAttribute("invoice", invoice);
                request.setAttribute("contract", contract);
                request.setAttribute("contracts", contractDAO.findAll("HIEU_LUC", ""));
                request.getRequestDispatcher("/WEB-INF/views/admin/bieu-mau-hoa-don.jsp").forward(request, response);
                return;
            }
            if ("paid".equals(action) || "unpaid".equals(action) || "delete".equals(action)) {
                int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
                if ("delete".equals(action)) {
                    boolean ok = invoiceDAO.delete(id);
                    flash(request, ok, ok ? "Đã xóa hóa đơn."
                            : "Chỉ có thể xóa hóa đơn chưa thanh toán.");
                } else if ("paid".equals(action)) {
                    boolean ok = invoiceDAO.markPaid(id);
                    flash(request, ok, ok ? "Đã ghi nhận thanh toán."
                            : "Không thể cập nhật hóa đơn (có thể đã thanh toán).");
                } else {
                    boolean ok = invoiceDAO.markUnpaid(id);
                    flash(request, ok, ok ? "Đã chuyển hóa đơn về chưa thanh toán."
                            : "Không thể cập nhật hóa đơn.");
                }
                response.sendRedirect(request.getContextPath() + "/admin/invoices");
                return;
            }
            if ("detail".equals(action)) {
                int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
                HoaDon selected = id > 0 ? invoiceDAO.getById(id) : null;
                if (selected == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy hóa đơn");
                    return;
                }
                request.setAttribute("selectedInvoice", selected);
            }

            String month = TienIchWeb.trim(request.getParameter("month"));
            if (!month.isEmpty() && !month.matches("\\d{4}-(0[1-9]|1[0-2])")) {
                month = "";
            }
            String status = TienIchWeb.trim(request.getParameter("status"));
            if (!status.isEmpty() && !status.matches("CHUA_THANH_TOAN|DA_THANH_TOAN")) {
                status = "";
            }
            String keyword = TienIchWeb.trim(request.getParameter("q"));
            int page = Math.max(1, TienIchWeb.parseInt(request.getParameter("page"), 1));
            int totalItems = invoiceDAO.count(month, status, keyword);
            int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / PAGE_SIZE));
            if (page > totalPages) {
                page = totalPages;
            }
            request.setAttribute("invoices", invoiceDAO.findAll(month, status, keyword,
                    (page - 1) * PAGE_SIZE, PAGE_SIZE));
            request.setAttribute("month", month);
            request.setAttribute("status", status);
            request.setAttribute("q", keyword);
            request.setAttribute("page", page);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("totalItems", totalItems);
            request.setAttribute("unpaidCount", invoiceDAO.countUnpaid());
            request.setAttribute("currentMonthRevenue", invoiceDAO.sumRevenueByMonth(TienIchWeb.currentMonth()));
            request.setAttribute("contracts", contractDAO.findAll("HIEU_LUC", ""));
        }
        request.getRequestDispatcher("/WEB-INF/views/admin/hoa-don.jsp").forward(request, response);
    }

    /** Tạo hóa đơn nháp sẵn từ hợp đồng: tiền phòng + chỉ số cũ + đơn giá dịch vụ. */
    private HoaDon buildSuggestion(HopDong contract, HoaDonDAO invoiceDAO, DichVuDAO serviceDAO) {
        HoaDon invoice = new HoaDon();
        invoice.setMonth(TienIchWeb.currentMonth());
        List<DichVu> services = serviceDAO.getActive();
        invoice.setElectricPrice(servicePrice(services, "điện", 3500));
        invoice.setWaterPrice(servicePrice(services, "nước", 15000));
        invoice.setOtherFee(defaultOtherFee(services));
        if (invoice.getOtherFee() > 0) {
            invoice.setOtherNote("Internet + Rác + Gửi xe");
        }
        if (contract == null) {
            return invoice;
        }
        invoice.setContractId(contract.getId());
        invoice.setRoomFee(contract.getMonthlyRent());
        HoaDon latest = invoiceDAO.findLatestByContract(contract.getId());
        if (latest != null) {
            invoice.setElectricOld(latest.getElectricNew());
            invoice.setElectricNew(latest.getElectricNew());
            invoice.setWaterOld(latest.getWaterNew());
            invoice.setWaterNew(latest.getWaterNew());
        }
        return invoice;
    }

    private double servicePrice(List<DichVu> services, String keyword, double fallback) {
        return services.stream()
                .filter(service -> service.getName().toLowerCase().contains(keyword))
                .mapToDouble(DichVu::getUnitPrice)
                .findFirst()
                .orElse(fallback);
    }

    private double defaultOtherFee(List<DichVu> services) {
        return services.stream()
                .filter(service -> {
                    String name = service.getName().toLowerCase();
                    return name.contains("internet") || name.contains("rác") || name.contains("xe");
                })
                .mapToDouble(DichVu::getUnitPrice)
                .sum();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
        int contractId = TienIchWeb.parseInt(request.getParameter("contractId"), 0);
        String month = TienIchWeb.trim(request.getParameter("month"));
        double roomFee = TienIchWeb.parseDouble(request.getParameter("roomFee"), 0);
        int electricOld = TienIchWeb.parseInt(request.getParameter("electricOld"), 0);
        int electricNew = TienIchWeb.parseInt(request.getParameter("electricNew"), 0);
        double electricPrice = TienIchWeb.parseDouble(request.getParameter("electricPrice"), 0);
        int waterOld = TienIchWeb.parseInt(request.getParameter("waterOld"), 0);
        int waterNew = TienIchWeb.parseInt(request.getParameter("waterNew"), 0);
        double waterPrice = TienIchWeb.parseDouble(request.getParameter("waterPrice"), 0);
        double otherFee = TienIchWeb.parseDouble(request.getParameter("otherFee"), 0);
        String otherNote = TienIchWeb.trim(request.getParameter("otherNote"));

        HoaDon invoice = new HoaDon();
        invoice.setId(id);
        invoice.setContractId(contractId);
        invoice.setMonth(month);
        invoice.setRoomFee(roomFee);
        invoice.setElectricOld(electricOld);
        invoice.setElectricNew(electricNew);
        invoice.setElectricPrice(electricPrice);
        invoice.setWaterOld(waterOld);
        invoice.setWaterNew(waterNew);
        invoice.setWaterPrice(waterPrice);
        invoice.setOtherFee(otherFee);
        invoice.setOtherNote(otherNote);

        try (HoaDonDAO invoiceDAO = new HoaDonDAO();
                HopDongDAO contractDAO = new HopDongDAO()) {
            HoaDon existing = id > 0 ? invoiceDAO.getById(id) : null;
            if (id > 0 && existing == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy hóa đơn");
                return;
            }
            if (existing != null && existing.isPaid()) {
                flash(request, false, "Hóa đơn đã thanh toán nên không thể sửa.");
                response.sendRedirect(request.getContextPath() + "/admin/invoices");
                return;
            }
            if (existing != null) {
                contractId = existing.getContractId();
                invoice.setContractId(contractId);
            }
            HopDong contract = contractId > 0 ? contractDAO.getById(contractId) : null;

            String error = null;
            if (!month.matches("\\d{4}-(0[1-9]|1[0-2])")) {
                error = "Tháng không hợp lệ (định dạng yyyy-MM).";
            } else if (contract == null) {
                error = "Vui lòng chọn hợp đồng hợp lệ.";
            } else if (existing == null && !contract.isActive()) {
                error = "Hợp đồng đã kết thúc nên không thể lập hóa đơn mới.";
            } else if (roomFee < 0 || otherFee < 0) {
                error = "Tiền phòng và phí khác không được âm.";
            } else if (electricPrice < 0 || waterPrice < 0) {
                error = "Đơn giá điện/nước không hợp lệ.";
            } else if (electricOld < 0 || waterOld < 0) {
                error = "Chỉ số cũ không hợp lệ.";
            } else if (electricNew < electricOld) {
                error = "Chỉ số điện mới phải lớn hơn hoặc bằng chỉ số cũ.";
            } else if (waterNew < waterOld) {
                error = "Chỉ số nước mới phải lớn hơn hoặc bằng chỉ số cũ.";
            }

            if (error == null && existing == null) {
                if (invoice.getRoomFee() <= 0) {
                    invoice.setRoomFee(contract.getMonthlyRent());
                }
                HoaDon latest = invoiceDAO.findLatestByContract(contractId);
                if (latest != null) {
                    if (invoice.getElectricOld() == 0 && invoice.getElectricNew() == 0) {
                        invoice.setElectricOld(latest.getElectricNew());
                        invoice.setElectricNew(latest.getElectricNew());
                    }
                    if (invoice.getWaterOld() == 0 && invoice.getWaterNew() == 0) {
                        invoice.setWaterOld(latest.getWaterNew());
                        invoice.setWaterNew(latest.getWaterNew());
                    }
                }
                if (invoiceDAO.exists(contractId, month)) {
                    error = "Hóa đơn tháng " + month + " của hợp đồng này đã tồn tại.";
                }
            }
            if (error == null && existing != null && !month.equals(existing.getMonth())
                    && invoiceDAO.exists(contractId, month)) {
                error = "Hợp đồng đã có hóa đơn tháng " + month + ".";
            }

            if (error != null) {
                request.setAttribute("error", error);
                request.setAttribute("invoice", invoice);
                request.setAttribute("contract", contract);
                request.setAttribute("contracts", contractDAO.findAll("HIEU_LUC", ""));
                request.getRequestDispatcher("/WEB-INF/views/admin/bieu-mau-hoa-don.jsp").forward(request, response);
                return;
            }

            invoice.recalculateTotal();
            boolean ok = existing == null ? invoiceDAO.insert(invoice) : invoiceDAO.update(invoice);
            flash(request, ok, ok ? "Đã lưu hóa đơn." : "Không thể lưu hóa đơn, vui lòng thử lại.");
        }
        response.sendRedirect(request.getContextPath() + "/admin/invoices");
    }


    private void flash(HttpServletRequest request, boolean ok, String message) {
        if (ok) {
            TienIchWeb.flashSuccess(request.getSession(), message);
        } else {
            TienIchWeb.flashError(request.getSession(), message);
        }
    }
}

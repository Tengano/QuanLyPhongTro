package controller.admin;

import java.io.IOException;

import dal.PhongDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Phong;
import util.TienIchWeb;

/** Quản lý phòng trọ: danh sách, thêm, sửa, xóa, đổi trạng thái. */
@WebServlet("/admin/rooms")
public class QuanTriPhongServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final int PAGE_SIZE = 8;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = TienIchWeb.trim(request.getParameter("action"));
        try (PhongDAO roomDAO = new PhongDAO()) {
            if ("form".equals(action)) {
                int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
                Phong room = id > 0 ? roomDAO.getById(id) : new Phong();
                if (room == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy phòng trọ");
                    return;
                }
                if (id == 0) {
                    room.setStatus("CON_TRONG");
                    room.setFloor(1);
                    room.setImage("assets/images/phong-1.svg");
                }
                request.setAttribute("room", room);
                request.getRequestDispatcher("/WEB-INF/views/admin/bieu-mau-phong.jsp").forward(request, response);
                return;
            }
            if ("delete".equals(action)) {
                int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
                boolean ok = roomDAO.delete(id);
                flash(request, ok, ok ? "Đã xóa phòng."
                        : "Không thể xóa phòng đã có hợp đồng. Hãy chuyển sang trạng thái bảo trì.");
                response.sendRedirect(request.getContextPath() + "/admin/rooms");
                return;
            }
            if ("status".equals(action)) {
                updateStatus(request, roomDAO);
                response.sendRedirect(request.getContextPath() + "/admin/rooms");
                return;
            }

            String keyword = TienIchWeb.trim(request.getParameter("q"));
            String status = TienIchWeb.trim(request.getParameter("status"));
            if (!status.isEmpty() && !status.matches("CON_TRONG|DA_THUE|BAO_TRI")) {
                status = "";
            }
            String sort = TienIchWeb.trim(request.getParameter("sort"));
            int page = Math.max(1, TienIchWeb.parseInt(request.getParameter("page"), 1));
            int totalItems = roomDAO.count(keyword, status, 0, 0);
            int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / PAGE_SIZE));
            if (page > totalPages) {
                page = totalPages;
            }

            request.setAttribute("rooms", roomDAO.find(keyword, status, 0, 0, sort, (page - 1) * PAGE_SIZE, PAGE_SIZE));
            request.setAttribute("q", keyword);
            request.setAttribute("status", status);
            request.setAttribute("sort", sort);
            request.setAttribute("page", page);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("totalItems", totalItems);
            request.setAttribute("availableCount", roomDAO.countByStatus("CON_TRONG"));
            request.setAttribute("occupiedCount", roomDAO.countByStatus("DA_THUE"));
            request.setAttribute("maintenanceCount", roomDAO.countByStatus("BAO_TRI"));
        }
        request.getRequestDispatcher("/WEB-INF/views/admin/phong.jsp").forward(request, response);
    }

    private void updateStatus(HttpServletRequest request, PhongDAO roomDAO) {
        int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
        String status = TienIchWeb.trim(request.getParameter("value"));
        Phong room = id > 0 ? roomDAO.getById(id) : null;
        if (room == null) {
            TienIchWeb.flashError(request.getSession(), "Không tìm thấy phòng trọ.");
            return;
        }
        if (room.isOccupied()) {
            TienIchWeb.flashError(request.getSession(),
                    "Phòng " + room.getRoomNumber() + " đang có hợp đồng hiệu lực, hãy kết thúc hợp đồng trước.");
            return;
        }
        if (!status.matches("CON_TRONG|BAO_TRI")) {
            TienIchWeb.flashError(request.getSession(), "Trạng thái không hợp lệ.");
            return;
        }
        if (roomDAO.updateStatus(id, status)) {
            TienIchWeb.flashSuccess(request.getSession(), "Đã cập nhật trạng thái phòng " + room.getRoomNumber() + ".");
        } else {
            TienIchWeb.flashError(request.getSession(), "Không thể cập nhật trạng thái phòng.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = TienIchWeb.parseInt(request.getParameter("id"), 0);
        String roomNumber = TienIchWeb.trim(request.getParameter("roomNumber"));
        int floor = TienIchWeb.parseInt(request.getParameter("floor"), 1);
        double area = TienIchWeb.parseDouble(request.getParameter("area"), 0);
        double price = TienIchWeb.parseDouble(request.getParameter("price"), -1);
        String status = TienIchWeb.trim(request.getParameter("status"));
        String description = TienIchWeb.trim(request.getParameter("description"));
        String image = TienIchWeb.trim(request.getParameter("image"));

        Phong room = new Phong();
        room.setId(id);
        room.setRoomNumber(roomNumber);
        room.setFloor(floor);
        room.setArea(area);
        room.setPrice(price);
        room.setStatus(status);
        room.setDescription(description);
        room.setImage(image.isEmpty() ? "assets/images/phong-1.svg" : image);

        try (PhongDAO roomDAO = new PhongDAO()) {
            String error = null;
            if (roomNumber.isEmpty()) {
                error = "Vui lòng nhập số phòng.";
            } else if (!roomNumber.matches("[A-Za-z0-9-]{1,20}")) {
                error = "Số phòng chỉ gồm chữ, số, dấu gạch ngang (tối đa 20 ký tự).";
            } else if (floor < 1) {
                error = "Tầng phải lớn hơn 0.";
            } else if (area <= 0) {
                error = "Diện tích phải lớn hơn 0.";
            } else if (price < 0) {
                error = "Giá thuê không hợp lệ.";
            } else if (roomDAO.roomNumberExists(roomNumber, id)) {
                error = "Số phòng " + roomNumber + " đã tồn tại.";
            }

            boolean occupied = false;
            if (id > 0) {
                Phong existing = roomDAO.getById(id);
                if (existing == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy phòng trọ");
                    return;
                }
                occupied = existing.isOccupied();
            }
            if (occupied) {
                room.setStatus("DA_THUE");
            } else if (!"BAO_TRI".equals(room.getStatus())) {
                room.setStatus("CON_TRONG");
            }

            if (error != null) {
                request.setAttribute("error", error);
                request.setAttribute("room", room);
                request.getRequestDispatcher("/WEB-INF/views/admin/bieu-mau-phong.jsp").forward(request, response);
                return;
            }

            boolean ok = id > 0 ? roomDAO.update(room) : roomDAO.insert(room);
            flash(request, ok, ok ? "Đã lưu phòng " + roomNumber + "." : "Không thể lưu phòng, vui lòng thử lại.");
        }
        response.sendRedirect(request.getContextPath() + "/admin/rooms");
    }

    private void flash(HttpServletRequest request, boolean ok, String message) {
        if (ok) {
            TienIchWeb.flashSuccess(request.getSession(), message);
        } else {
            TienIchWeb.flashError(request.getSession(), message);
        }
    }
}

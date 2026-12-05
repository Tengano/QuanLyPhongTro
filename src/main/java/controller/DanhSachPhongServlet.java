package controller;

import java.io.IOException;

import dal.PhongDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import util.TienIchWeb;

/** Danh sách phòng trọ công khai: tìm kiếm, lọc trạng thái, khoảng giá, sắp xếp, phân trang. */
@WebServlet("/rooms")
public class DanhSachPhongServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final int PAGE_SIZE = 6;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = TienIchWeb.trim(request.getParameter("q"));
        String status = TienIchWeb.trim(request.getParameter("status"));
        if (!status.isEmpty() && !status.matches("CON_TRONG|DA_THUE|BAO_TRI")) {
            status = "";
        }
        double minPrice = TienIchWeb.parseDouble(request.getParameter("minPrice"), 0);
        double maxPrice = TienIchWeb.parseDouble(request.getParameter("maxPrice"), 0);
        if (minPrice > 0 && maxPrice > 0 && minPrice > maxPrice) {
            double temp = minPrice;
            minPrice = maxPrice;
            maxPrice = temp;
        }
        String sort = TienIchWeb.trim(request.getParameter("sort"));
        int page = Math.max(1, TienIchWeb.parseInt(request.getParameter("page"), 1));

        try (PhongDAO roomDAO = new PhongDAO()) {
            int totalItems = roomDAO.count(keyword, status, minPrice, maxPrice);
            int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / PAGE_SIZE));
            if (page > totalPages) {
                page = totalPages;
            }
            request.setAttribute("rooms", roomDAO.find(keyword, status, minPrice, maxPrice, sort,
                    (page - 1) * PAGE_SIZE, PAGE_SIZE));
            request.setAttribute("totalItems", totalItems);
            request.setAttribute("totalPages", totalPages);
        }
        request.setAttribute("q", keyword);
        request.setAttribute("status", status);
        request.setAttribute("minPrice", minPrice);
        request.setAttribute("maxPrice", maxPrice);
        request.setAttribute("sort", sort);
        request.setAttribute("page", page);
        request.getRequestDispatcher("/WEB-INF/views/danh-sach-phong.jsp").forward(request, response);
    }
}

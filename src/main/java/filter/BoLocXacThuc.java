package filter;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.NguoiDung;

/**
 * Chặn truy cập khu vực quản trị / người thuê khi chưa đăng nhập
 * hoặc không đúng vai trò.
 */
@WebFilter(filterName = "authFilter", urlPatterns = { "/admin/*", "/tenant/*", "/profile" })
public class BoLocXacThuc implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);
        NguoiDung user = session == null ? null : (NguoiDung) session.getAttribute("currentUser");

        String path = req.getRequestURI().substring(req.getContextPath().length());
        if (path.isEmpty()) {
            path = "/";
        }

        if (user == null) {
            String next = path;
            if (req.getQueryString() != null && !req.getQueryString().isBlank()) {
                next = next + "?" + req.getQueryString();
            }
            String encoded = URLEncoder.encode(next, StandardCharsets.UTF_8);
            resp.sendRedirect(req.getContextPath() + "/login?next=" + encoded);
            return;
        }

        if (path.startsWith("/admin") && !user.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if (path.startsWith("/tenant") && !user.isTenant()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(request, response);
    }
}

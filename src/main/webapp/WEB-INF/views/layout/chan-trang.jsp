<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
</main>
<footer class="site-footer">
    <div class="container">
        <div class="footer-grid">
            <div>
                <div class="footer-brand"><span class="brand-icon">🏠</span> KN</div>
                <p>Hệ thống quản lý phòng trọ dành cho chủ nhà và người thuê: phòng, hợp đồng,
                    hóa đơn điện nước, yêu cầu sửa chữa và thông báo.</p>
                <p class="small">Đồ án Java Web — Servlet/JSP + JDBC + MySQL.</p>
            </div>
            <div>
                <h4>Liên hệ</h4>
                <ul>
                    <li>📍 12 Nguyễn Trãi, Quận 5, TP. Hồ Chí Minh</li>
                    <li>📞 0901 234 567</li>
                    <li>✉️ hotro@nhatro.vn</li>
                </ul>
            </div>
            <div>
                <h4>Liên kết nhanh</h4>
                <ul>
                    <li><a href="${ctx}/rooms">Danh sách phòng</a></li>
                    <li><a href="${ctx}/posts">Thông báo mới</a></li>
                    <li><a href="${ctx}/login">Đăng nhập</a></li>
                    <li><a href="${ctx}/register">Đăng ký thuê phòng</a></li>
                </ul>
            </div>
        </div>
    </div>
    <div class="footer-bottom">© 2026 KN — Website quản lý phòng trọ.</div>
</footer>
<script src="${ctx}/assets/js/chinh.js"></script>
</body>
</html>

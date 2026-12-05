<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="Đăng nhập - KN" scope="request" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="auth-page">
    <div class="container">
        <div class="auth-wrap">
            <div class="auth-side">
                <h2>Chào mừng trở lại!</h2>
                <p>Đăng nhập để theo dõi phòng đang thuê, hóa đơn điện nước và gửi yêu cầu đến ban quản lý.</p>
                <ul>
                    <li>✅ Xem hóa đơn và chỉ số điện, nước hằng tháng</li>
                    <li>✅ Theo dõi hợp đồng và tiền cọc</li>
                    <li>✅ Gửi phản ánh, yêu cầu sửa chữa</li>
                    <li>✅ Quản lý thông tin cá nhân</li>
                </ul>
            </div>
            <div class="auth-card">
                <h1>Đăng nhập</h1>
                <p class="muted">Sử dụng tài khoản được cấp hoặc tài khoản bạn đã đăng ký.</p>

                <c:if test="${not empty error}">
                    <div class="alert alert-error">
                        <span>!</span>
                        <span><c:out value="${error}" /></span>
                    </div>
                </c:if>

                <form method="post" action="${ctx}/login">
                    <input type="hidden" name="next" value="<c:out value='${next}' />">
                    <div class="mb-2">
                        <label for="username">Tên đăng nhập</label>
                        <input type="text" id="username" name="username" required autofocus
                               value="<c:out value='${username}' />" placeholder="admin hoặc tenant1">
                    </div>
                    <div class="mb-2">
                        <label for="password">Mật khẩu</label>
                        <input type="password" id="password" name="password" required placeholder="••••••">
                    </div>
                    <button class="btn btn-primary btn-block" type="submit">Đăng nhập</button>
                </form>

                <div class="auth-foot">Chưa có tài khoản?
                    <a href="${ctx}/register">Đăng ký ngay</a>
                </div>
                <div class="auth-demo">
                    Tài khoản demo: <b>admin / 123456</b> (quản lý) ·
                    <b>tenant1 / 123456</b> (người thuê)
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />

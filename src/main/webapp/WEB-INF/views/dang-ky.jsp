<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="Đăng ký thuê phòng - KN" scope="request" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="auth-page">
    <div class="container">
        <div class="auth-wrap">
            <div class="auth-side">
                <h2>Bắt đầu thuê phòng</h2>
                <p>Tạo tài khoản miễn phí để nhận thông báo, xem hợp đồng và thanh toán hóa đơn trực tuyến.</p>
                <ul>
                    <li>✅ Hồ sơ thuê được quản lý tập trung</li>
                    <li>✅ Không bỏ lỡ thông báo thu tiền</li>
                    <li>✅ Gửi yêu cầu sửa chữa mọi lúc</li>
                </ul>
            </div>
            <div class="auth-card">
                <h1>Đăng ký tài khoản</h1>
                <p class="muted">Các trường có dấu * là bắt buộc.</p>

                <c:if test="${not empty error}">
                    <div class="alert alert-error">
                        <span>!</span>
                        <span><c:out value="${error}" /></span>
                    </div>
                </c:if>

                <form method="post" action="${ctx}/register">
                    <div class="form-grid">
                        <div class="full">
                            <label for="fullName">Họ và tên *</label>
                            <input type="text" id="fullName" name="fullName" required
                                   value="<c:out value='${fullName}' />" placeholder="Nguyễn Văn A">
                        </div>
                        <div>
                            <label for="username">Tên đăng nhập *</label>
                            <input type="text" id="username" name="username" required
                                   value="<c:out value='${username}' />" placeholder="4-50 ký tự">
                        </div>
                        <div>
                            <label for="phone">Số điện thoại</label>
                            <input type="text" id="phone" name="phone"
                                   value="<c:out value='${phone}' />" placeholder="09xx xxx xxx">
                        </div>
                        <div>
                            <label for="password">Mật khẩu *</label>
                            <input type="password" id="password" name="password" required
                                   placeholder="Ít nhất 6 ký tự">
                        </div>
                        <div>
                            <label for="confirmPassword">Nhập lại mật khẩu *</label>
                            <input type="password" id="confirmPassword" name="confirmPassword" required>
                        </div>
                        <div class="full">
                            <label for="email">Địa chỉ email</label>
                            <input type="email" id="email" name="email"
                                   value="<c:out value='${email}' />" placeholder="email@example.com">
                        </div>
                        <div class="full">
                            <label for="address">Địa chỉ hiện tại</label>
                            <input type="text" id="address" name="address"
                                   value="<c:out value='${address}' />" placeholder="Quận, thành phố">
                        </div>
                    </div>
                    <div class="form-actions">
                        <a class="btn btn-outline" href="${ctx}/login">Đã có tài khoản</a>
                        <button class="btn btn-primary" type="submit">Tạo tài khoản</button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />

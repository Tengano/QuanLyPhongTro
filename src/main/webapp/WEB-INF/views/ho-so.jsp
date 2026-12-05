<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="Hồ sơ cá nhân - KN" scope="request" />
<fmt:setLocale value="vi_VN" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="container">
    <div class="page-head">
        <h1>Hồ sơ cá nhân</h1>
        <p>Cập nhật thông tin liên hệ và mật khẩu đăng nhập.</p>
    </div>

    <c:if test="${not empty error}">
        <div class="alert alert-error">
            <span>!</span>
            <span><c:out value="${error}" /></span>
        </div>
    </c:if>

    <div class="profile-grid">
        <div class="card profile-card">
            <div class="avatar lg">${fn:substring(user.fullName, 0, 1)}</div>
            <h2><c:out value="${user.fullName}" /></h2>
            <div class="muted">@${user.username}</div>
            <span class="badge ${user.admin ? 'info' : 'available'}">
                ${user.admin ? 'Quản trị viên' : 'Người thuê'}
            </span>
            <ul class="profile-meta">
                <li><span>Mã tài khoản</span><b>#${user.id}</b></li>
                <li><span>Điện thoại</span><b><c:out value="${empty user.phone ? 'Chưa cập nhật' : user.phone}" /></b></li>
                <li><span>Địa chỉ email</span><b><c:out value="${empty user.email ? 'Chưa cập nhật' : user.email}" /></b></li>
                <li><span>Địa chỉ</span><b><c:out value="${empty user.address ? 'Chưa cập nhật' : user.address}" /></b></li>
                <li><span>Trạng thái</span>
                    <b>${user.status ? 'Đang hoạt động' : 'Đã bị khóa'}</b></li>
                <li><span>Ngày tạo</span>
                    <b><fmt:formatDate value="${user.createdAt}" pattern="dd/MM/yyyy" /></b></li>
            </ul>
        </div>

        <div>
            <div class="card">
                <div class="card-head"><h2>Thông tin liên hệ</h2></div>
                <div class="card-body">
                    <form method="post" action="${ctx}/profile">
                        <input type="hidden" name="action" value="update">
                        <div class="form-grid">
                            <div class="full">
                                <label for="fullName">Họ và tên *</label>
                                <input type="text" id="fullName" name="fullName" required
                                       value="<c:out value='${user.fullName}' />">
                            </div>
                            <div>
                                <label for="phone">Số điện thoại</label>
                                <input type="text" id="phone" name="phone"
                                       value="<c:out value='${user.phone}' />">
                            </div>
                            <div>
                                <label for="email">Địa chỉ email</label>
                                <input type="email" id="email" name="email"
                                       value="<c:out value='${user.email}' />">
                            </div>
                            <div class="full">
                                <label for="address">Địa chỉ</label>
                                <input type="text" id="address" name="address"
                                       value="<c:out value='${user.address}' />">
                            </div>
                        </div>
                        <div class="form-actions">
                            <button class="btn btn-primary" type="submit">Lưu thay đổi</button>
                        </div>
                    </form>
                </div>
            </div>

            <div class="card">
                <div class="card-head"><h2>Đổi mật khẩu</h2></div>
                <div class="card-body">
                    <form method="post" action="${ctx}/profile">
                        <input type="hidden" name="action" value="password">
                        <div class="form-grid">
                            <div class="full">
                                <label for="oldPassword">Mật khẩu hiện tại *</label>
                                <input type="password" id="oldPassword" name="oldPassword" required>
                            </div>
                            <div>
                                <label for="newPassword">Mật khẩu mới *</label>
                                <input type="password" id="newPassword" name="newPassword" required
                                       placeholder="Ít nhất 6 ký tự">
                            </div>
                            <div>
                                <label for="confirmPassword">Nhập lại mật khẩu mới *</label>
                                <input type="password" id="confirmPassword" name="confirmPassword" required>
                            </div>
                        </div>
                        <div class="form-actions">
                            <button class="btn btn-outline" type="submit">Đổi mật khẩu</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />

<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="statusCode" value="${requestScope['jakarta.servlet.error.status_code']}" />
<c:set var="pageTitle" value="Lỗi ${statusCode} - KN" scope="request" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="container">
    <div class="empty-state" style="padding-top: 70px;">
        <div class="error-code">${empty statusCode ? '!' : statusCode}</div>
        <c:choose>
            <c:when test="${statusCode == 403}">
                <h1>Không có quyền truy cập</h1>
                <p>Tài khoản hiện tại không được phép truy cập trang này.
                    Vui lòng đăng nhập bằng tài khoản phù hợp.</p>
            </c:when>
            <c:when test="${statusCode == 404}">
                <h1>Không tìm thấy trang</h1>
                <p>Đường dẫn bạn truy cập không tồn tại hoặc nội dung đã bị xóa.</p>
            </c:when>
            <c:when test="${statusCode == 500}">
                <h1>Đã xảy ra lỗi hệ thống</h1>
                <p>Rất tiếc, yêu cầu của bạn chưa thể xử lý. Vui lòng thử lại sau ít phút.</p>
            </c:when>
            <c:otherwise>
                <h1>Đã xảy ra lỗi</h1>
                <p>Yêu cầu của bạn chưa thể xử lý. Vui lòng thử lại sau.</p>
            </c:otherwise>
        </c:choose>

        <div class="btn-row" style="justify-content: center;">
            <a class="btn btn-primary" href="${ctx}/home">Về trang chủ</a>
            <c:choose>
                <c:when test="${not empty sessionScope.currentUser and sessionScope.currentUser.admin}">
                    <a class="btn btn-outline" href="${ctx}/admin/dashboard">Vào trang quản trị</a>
                </c:when>
                <c:when test="${not empty sessionScope.currentUser}">
                    <a class="btn btn-outline" href="${ctx}/tenant/dashboard">Vào khu người thuê</a>
                </c:when>
                <c:otherwise>
                    <a class="btn btn-outline" href="${ctx}/login">Đăng nhập</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />

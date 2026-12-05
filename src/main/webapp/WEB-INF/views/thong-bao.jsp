<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="Thông báo - KN" scope="request" />
<fmt:setLocale value="vi_VN" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="container">
    <div class="page-head">
        <h1>Thông báo &amp; tin tức</h1>
        <p>Cập nhật lịch thu tiền, quy định và kế hoạch bảo trì khu trọ.</p>
    </div>

    <div class="post-list">
        <c:forEach var="post" items="${posts}">
            <article class="card post-card">
                <div class="post-meta">
                    <span>📢 Ban quản lý</span>
                    <span>🗓 <fmt:formatDate value="${post.createdAt}" pattern="dd/MM/yyyy HH:mm" /></span>
                    <c:if test="${not empty post.authorName}">
                        <span>✍️ <c:out value="${post.authorName}" /></span>
                    </c:if>
                </div>
                <h2><a href="${ctx}/posts/detail?id=${post.id}"><c:out value="${post.title}" /></a></h2>
                <p><c:out value="${post.summary}" /></p>
                <a class="btn btn-sm btn-outline mt-2" href="${ctx}/posts/detail?id=${post.id}">Đọc tiếp →</a>
            </article>
        </c:forEach>
        <c:if test="${empty posts}">
            <div class="empty-state">
                <div class="icon">📭</div>
                <h3>Chưa có thông báo nào</h3>
                <p>Ban quản lý sẽ đăng thông tin mới tại đây.</p>
            </div>
        </c:if>
    </div>

    <c:if test="${totalPages > 1}">
        <div class="pagination">
            <c:url var="prevUrl" value="/posts"><c:param name="page" value="${page - 1}" /></c:url>
            <a class="${page <= 1 ? 'disabled' : ''}" href="${prevUrl}">‹</a>
            <c:forEach begin="1" end="${totalPages}" var="i">
                <c:url var="pageUrl" value="/posts"><c:param name="page" value="${i}" /></c:url>
                <c:choose>
                    <c:when test="${i == page}"><span class="current">${i}</span></c:when>
                    <c:otherwise><a href="${pageUrl}">${i}</a></c:otherwise>
                </c:choose>
            </c:forEach>
            <c:url var="nextUrl" value="/posts"><c:param name="page" value="${page + 1}" /></c:url>
            <a class="${page >= totalPages ? 'disabled' : ''}" href="${nextUrl}">›</a>
        </div>
    </c:if>
</div>

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />

<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="${post.title} - KN" scope="request" />
<fmt:setLocale value="vi_VN" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="container">
    <div class="page-head">
        <p class="muted"><a href="${ctx}/posts">← Tất cả thông báo</a></p>
    </div>

    <div class="detail-grid">
        <article class="card post-detail">
            <div class="post-meta">
                <span>📢 Ban quản lý</span>
                <span>🗓 <fmt:formatDate value="${post.createdAt}" pattern="dd/MM/yyyy HH:mm" /></span>
                <c:if test="${not empty post.authorName}">
                    <span>✍️ <c:out value="${post.authorName}" /></span>
                </c:if>
            </div>
            <h1><c:out value="${post.title}" /></h1>
            <div class="post-content"><c:out value="${post.content}" /></div>
        </article>

        <aside class="card">
            <div class="card-head"><h3>Thông báo khác</h3></div>
            <div class="card-body">
                <ul class="side-list">
                    <c:forEach var="item" items="${posts}">
                        <c:if test="${item.id != post.id}">
                            <li>
                                <a href="${ctx}/posts/detail?id=${item.id}"><c:out value="${item.title}" /></a>
                                <div class="small muted">
                                    <fmt:formatDate value="${item.createdAt}" pattern="dd/MM/yyyy" />
                                </div>
                            </li>
                        </c:if>
                    </c:forEach>
                </ul>
                <a class="btn btn-outline btn-block mt-2" href="${ctx}/posts">Xem tất cả</a>
            </div>
        </aside>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />

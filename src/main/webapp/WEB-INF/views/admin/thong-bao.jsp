<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="Quản lý thông báo - KN" scope="request" />
<fmt:setLocale value="vi_VN" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="admin-layout container">
    <jsp:include page="/WEB-INF/views/layout/thanh-ben-quan-tri.jsp" />

    <section class="admin-main">
        <div class="admin-head">
            <div>
                <h1>Quản lý thông báo</h1>
                <p>Tổng <b>${totalItems}</b> thông báo đã đăng.</p>
            </div>
            <a class="btn btn-primary no-print" href="${ctx}/admin/posts?action=form">+ Đăng thông báo</a>
        </div>

        <div class="card">
            <div class="table-wrap">
                <table class="table">
                    <thead>
                        <tr>
                            <th>#</th>
                            <th>Tiêu đề</th>
                            <th>Người đăng</th>
                            <th>Thời gian</th>
                            <th>Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="item" items="${posts}">
                            <tr>
                                <td>#${item.id}</td>
                                <td>
                                    <b><c:out value="${item.title}" /></b>
                                    <div class="small muted"><c:out value="${item.summary}" /></div>
                                </td>
                                <td><c:out value="${item.authorName}" /></td>
                                <td class="small"><fmt:formatDate value="${item.createdAt}"
                                        pattern="dd/MM/yyyy HH:mm" /></td>
                                <td>
                                    <div class="actions">
                                        <a class="btn btn-sm btn-outline"
                                           href="${ctx}/admin/posts?action=form&id=${item.id}">Sửa</a>
                                        <a class="btn btn-sm btn-danger"
                                           data-confirm="Xóa thông báo này?"
                                           href="${ctx}/admin/posts?action=delete&id=${item.id}">Xóa</a>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty posts}">
                            <tr>
                                <td colspan="5">
                                    <div class="empty-state">
                                        <div class="icon">📢</div>
                                        <h3>Chưa có thông báo</h3>
                                        <p>Đăng thông báo để người thuê nhận được thông tin mới.</p>
                                    </div>
                                </td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>

        <c:if test="${totalPages > 1}">
            <div class="pagination">
                <c:forEach begin="1" end="${totalPages}" var="i">
                    <c:url var="pageUrl" value="/admin/posts"><c:param name="page" value="${i}" /></c:url>
                    <c:choose>
                        <c:when test="${i == page}"><span class="current">${i}</span></c:when>
                        <c:otherwise><a href="${pageUrl}">${i}</a></c:otherwise>
                    </c:choose>
                </c:forEach>
            </div>
        </c:if>
    </section>
</div>

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />

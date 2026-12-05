<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="Quản lý người thuê - KN" scope="request" />
<fmt:setLocale value="vi_VN" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="admin-layout container">
    <jsp:include page="/WEB-INF/views/layout/thanh-ben-quan-tri.jsp" />

    <section class="admin-main">
        <div class="admin-head">
            <div>
                <h1>Quản lý người thuê</h1>
                <p>Tổng <b>${totalTenants}</b> tài khoản người thuê.</p>
            </div>
            <a class="btn btn-primary no-print" href="${ctx}/admin/tenants?action=form">+ Thêm người thuê</a>
        </div>

        <form class="filters" method="get" action="${ctx}/admin/tenants">
            <div class="filter-grid compact">
                <div>
                    <label for="q">Tìm kiếm</label>
                    <input type="search" id="q" name="q" value="<c:out value='${q}' />"
                           placeholder="Họ tên, tên đăng nhập hoặc số điện thoại">
                </div>
                <div class="filter-actions">
                    <button class="btn btn-primary" type="submit">Tìm</button>
                    <a class="btn btn-outline" href="${ctx}/admin/tenants">Xóa lọc</a>
                </div>
            </div>
        </form>

        <div class="card">
            <div class="table-wrap">
                <table class="table">
                    <thead>
                        <tr>
                            <th>Tài khoản</th>
                            <th>Họ tên</th>
                            <th>Liên hệ</th>
                            <th>Trạng thái</th>
                            <th>Ngày tạo</th>
                            <th>Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="item" items="${tenants}">
                            <tr>
                                <td>
                                    <b>${item.username}</b>
                                    <div class="small muted">#${item.id}</div>
                                </td>
                                <td><c:out value="${item.fullName}" /></td>
                                <td>
                                    <div>📞 <c:out value="${empty item.phone ? '—' : item.phone}" /></div>
                                    <div class="small muted"><c:out value="${empty item.email ? '' : item.email}" /></div>
                                </td>
                                <td>
                                    <span class="badge ${item.status ? 'available' : 'ended'}">
                                        ${item.status ? 'Hoạt động' : 'Đã khóa'}
                                    </span>
                                </td>
                                <td><fmt:formatDate value="${item.createdAt}" pattern="dd/MM/yyyy" /></td>
                                <td>
                                    <div class="actions">
                                        <a class="btn btn-sm btn-outline"
                                           href="${ctx}/admin/tenants?action=form&id=${item.id}">Sửa</a>
                                        <a class="btn btn-sm btn-outline"
                                           data-confirm="${item.status ? 'Khóa' : 'Mở khóa'} tài khoản ${item.username}?"
                                           href="${ctx}/admin/tenants?action=toggle&id=${item.id}">
                                            ${item.status ? 'Khóa' : 'Mở khóa'}
                                        </a>
                                        <a class="btn btn-sm btn-danger"
                                           data-confirm="Bạn có chắc muốn xóa ${item.username}?"
                                           href="${ctx}/admin/tenants?action=delete&id=${item.id}">Xóa</a>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty tenants}">
                            <tr>
                                <td colspan="6">
                                    <div class="empty-state">
                                        <div class="icon">👥</div>
                                        <h3>Chưa có người thuê phù hợp</h3>
                                        <p>Thêm người thuê mới hoặc thử từ khóa khác.</p>
                                    </div>
                                </td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </section>
</div>

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />

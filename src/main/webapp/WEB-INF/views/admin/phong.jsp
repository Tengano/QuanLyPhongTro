<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="Quản lý phòng trọ - KN" scope="request" />
<fmt:setLocale value="vi_VN" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="admin-layout container">
    <jsp:include page="/WEB-INF/views/layout/thanh-ben-quan-tri.jsp" />

    <section class="admin-main">
        <div class="admin-head">
            <div>
                <h1>Quản lý phòng trọ</h1>
                <p>Tổng <b>${totalItems}</b> phòng trong hệ thống.</p>
            </div>
            <div class="btn-row no-print">
                <a class="btn btn-primary" href="${ctx}/admin/rooms?action=form">+ Thêm phòng</a>
            </div>
        </div>

        <div class="stats-grid cols-3">
            <div class="stat-card">
                <div class="stat-icon green">✅</div>
                <div><b>${availableCount}</b><span>Còn trống</span></div>
            </div>
            <div class="stat-card">
                <div class="stat-icon red">🏠</div>
                <div><b>${occupiedCount}</b><span>Đang thuê</span></div>
            </div>
            <div class="stat-card">
                <div class="stat-icon amber">🛠️</div>
                <div><b>${maintenanceCount}</b><span>Đang bảo trì</span></div>
            </div>
        </div>

        <form class="filters mt-2" method="get" action="${ctx}/admin/rooms">
            <div class="filter-grid compact">
                <div>
                    <label for="q">Tìm kiếm</label>
                    <input type="search" id="q" name="q" value="<c:out value='${q}' />"
                           placeholder="Số phòng hoặc mô tả">
                </div>
                <div>
                    <label for="status">Trạng thái</label>
                    <select id="status" name="status">
                        <option value="">Tất cả</option>
                        <option value="CON_TRONG" ${status == 'CON_TRONG' ? 'selected' : ''}>Còn trống</option>
                        <option value="DA_THUE" ${status == 'DA_THUE' ? 'selected' : ''}>Đã thuê</option>
                        <option value="BAO_TRI" ${status == 'BAO_TRI' ? 'selected' : ''}>Bảo trì</option>
                    </select>
                </div>
                <div>
                    <label for="sort">Sắp xếp</label>
                    <select id="sort" name="sort">
                        <option value="">Số phòng</option>
                        <option value="price_asc" ${sort == 'price_asc' ? 'selected' : ''}>Giá tăng dần</option>
                        <option value="price_desc" ${sort == 'price_desc' ? 'selected' : ''}>Giá giảm dần</option>
                        <option value="area_desc" ${sort == 'area_desc' ? 'selected' : ''}>Diện tích lớn</option>
                        <option value="newest" ${sort == 'newest' ? 'selected' : ''}>Mới nhất</option>
                    </select>
                </div>
                <div class="filter-actions">
                    <button class="btn btn-primary" type="submit">Lọc</button>
                    <a class="btn btn-outline" href="${ctx}/admin/rooms">Xóa lọc</a>
                </div>
            </div>
        </form>

        <div class="card mt-2">
            <div class="table-wrap">
                <table class="table">
                    <thead>
                        <tr>
                            <th>Phòng</th>
                            <th>Tầng</th>
                            <th class="num">Diện tích</th>
                            <th class="num">Giá thuê</th>
                            <th>Trạng thái</th>
                            <th>Người thuê</th>
                            <th>Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="room" items="${rooms}">
                            <tr>
                                <td><b>${room.roomNumber}</b>
                                    <div class="small muted">#${room.id}</div></td>
                                <td>${room.floor}</td>
                                <td class="num"><fmt:formatNumber value="${room.area}"
                                        maxFractionDigits="1" /> m²</td>
                                <td class="num money"><fmt:formatNumber value="${room.price}"
                                        type="number" maxFractionDigits="0" /> đ</td>
                                <td><span class="badge ${room.statusCss}">${room.statusLabel}</span></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty room.tenantName}">
                                            <c:out value="${room.tenantName}" />
                                        </c:when>
                                        <c:otherwise><span class="muted">—</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <div class="actions">
                                        <a class="btn btn-sm btn-outline"
                                           href="${ctx}/admin/rooms?action=form&id=${room.id}">Sửa</a>
                                        <c:if test="${room.available}">
                                            <a class="btn btn-sm btn-outline"
                                               data-confirm="Chuyển phòng ${room.roomNumber} sang bảo trì?"
                                               href="${ctx}/admin/rooms?action=status&value=BAO_TRI&id=${room.id}">Bảo trì</a>
                                        </c:if>
                                        <c:if test="${room.maintenance}">
                                            <a class="btn btn-sm btn-outline"
                                               href="${ctx}/admin/rooms?action=status&value=CON_TRONG&id=${room.id}">Mở cho thuê</a>
                                        </c:if>
                                        <a class="btn btn-sm btn-danger"
                                           data-confirm="Bạn có chắc muốn xóa phòng ${room.roomNumber}?"
                                           href="${ctx}/admin/rooms?action=delete&id=${room.id}">Xóa</a>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty rooms}">
                            <tr>
                                <td colspan="7">
                                    <div class="empty-state">
                                        <div class="icon">🏠</div>
                                        <h3>Không có phòng phù hợp</h3>
                                        <p>Hãy thử bộ lọc khác hoặc thêm phòng mới.</p>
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
                    <c:url var="pageUrl" value="/admin/rooms">
                        <c:param name="q" value="${q}" />
                        <c:param name="status" value="${status}" />
                        <c:param name="sort" value="${sort}" />
                        <c:param name="page" value="${i}" />
                    </c:url>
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


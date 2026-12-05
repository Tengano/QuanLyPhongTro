<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="Quản lý yêu cầu - KN" scope="request" />
<fmt:setLocale value="vi_VN" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="admin-layout container">
    <jsp:include page="/WEB-INF/views/layout/thanh-ben-quan-tri.jsp" />

    <section class="admin-main">
        <div class="admin-head">
            <div>
                <h1>Yêu cầu của người thuê</h1>
                <p>Tiếp nhận và phản hồi các yêu cầu sửa chữa, phản ánh.</p>
            </div>
        </div>

        <form class="filters" method="get" action="${ctx}/admin/requests">
            <div class="filter-grid compact">
                <div>
                    <label for="q">Tìm kiếm</label>
                    <input type="search" id="q" name="q" value="<c:out value='${q}' />"
                           placeholder="Tiêu đề, người thuê hoặc số phòng">
                </div>
                <div>
                    <label for="status">Trạng thái</label>
                    <select id="status" name="status">
                        <option value="">Tất cả</option>
                        <option value="CHO_XU_LY" ${status == 'CHO_XU_LY' ? 'selected' : ''}>Chờ xử lý</option>
                        <option value="DANG_XU_LY" ${status == 'DANG_XU_LY' ? 'selected' : ''}>Đang xử lý</option>
                        <option value="DA_XU_LY" ${status == 'DA_XU_LY' ? 'selected' : ''}>Đã xử lý</option>
                    </select>
                </div>
                <div class="filter-actions">
                    <button class="btn btn-primary" type="submit">Lọc</button>
                    <a class="btn btn-outline" href="${ctx}/admin/requests">Xóa lọc</a>
                </div>
            </div>
        </form>

        <div class="card">
            <div class="table-wrap">
                <table class="table">
                    <thead>
                        <tr>
                            <th>#</th>
                            <th>Người gửi</th>
                            <th>Phòng</th>
                            <th>Tiêu đề</th>
                            <th>Trạng thái</th>
                            <th>Thời gian</th>
                            <th>Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="item" items="${requests}">
                            <tr>
                                <td>#${item.id}</td>
                                <td><c:out value="${item.tenantName}" /></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty item.roomNumber}">${item.roomNumber}</c:when>
                                        <c:otherwise><span class="muted">—</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td><b><c:out value="${item.title}" /></b></td>
                                <td><span class="badge ${item.statusCss}">${item.statusLabel}</span></td>
                                <td class="small"><fmt:formatDate value="${item.createdAt}"
                                        pattern="dd/MM/yyyy HH:mm" /></td>
                                <td>
                                    <div class="actions">
                                        <a class="btn btn-sm btn-outline"
                                           href="${ctx}/admin/requests?action=detail&id=${item.id}">Chi tiết</a>
                                        <a class="btn btn-sm btn-danger"
                                           data-confirm="Xóa yêu cầu này?"
                                           href="${ctx}/admin/requests?action=delete&id=${item.id}">Xóa</a>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty requests}">
                            <tr>
                                <td colspan="7">
                                    <div class="empty-state">
                                        <div class="icon">💬</div>
                                        <h3>Không có yêu cầu phù hợp</h3>
                                        <p>Hiện chưa có phản ánh nào từ người thuê.</p>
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

<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="Quản lý hợp đồng - KN" scope="request" />
<fmt:setLocale value="vi_VN" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="admin-layout container">
    <jsp:include page="/WEB-INF/views/layout/thanh-ben-quan-tri.jsp" />

    <section class="admin-main">
        <div class="admin-head">
            <div>
                <h1>Quản lý hợp đồng</h1>
                <p>${activeCount} hợp đồng đang hiệu lực trên tổng ${totalCount} hợp đồng.</p>
            </div>
            <a class="btn btn-primary no-print" href="${ctx}/admin/contracts?action=form">+ Tạo hợp đồng</a>
        </div>

        <form class="filters" method="get" action="${ctx}/admin/contracts">
            <div class="filter-grid compact">
                <div>
                    <label for="q">Tìm kiếm</label>
                    <input type="search" id="q" name="q" value="<c:out value='${q}' />"
                           placeholder="Số phòng hoặc tên người thuê">
                </div>
                <div>
                    <label for="status">Trạng thái</label>
                    <select id="status" name="status">
                        <option value="">Tất cả</option>
                        <option value="HIEU_LUC" ${status == 'HIEU_LUC' ? 'selected' : ''}>Đang hiệu lực</option>
                        <option value="DA_KET_THUC" ${status == 'DA_KET_THUC' ? 'selected' : ''}>Đã kết thúc</option>
                    </select>
                </div>
                <div class="filter-actions">
                    <button class="btn btn-primary" type="submit">Lọc</button>
                    <a class="btn btn-outline" href="${ctx}/admin/contracts">Xóa lọc</a>
                </div>
            </div>
        </form>

        <div class="card">
            <div class="table-wrap">
                <table class="table">
                    <thead>
                        <tr>
                            <th>Mã</th>
                            <th>Phòng</th>
                            <th>Người thuê</th>
                            <th>Thời hạn</th>
                            <th class="num">Tiền thuê</th>
                            <th class="num">Tiền cọc</th>
                            <th>Trạng thái</th>
                            <th>Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="item" items="${contracts}">
                            <tr>
                                <td>#${item.id}</td>
                                <td><b>${item.roomNumber}</b></td>
                                <td>
                                    <c:out value="${item.tenantName}" />
                                    <div class="small muted"><c:out value="${item.tenantPhone}" /></div>
                                </td>
                                <td>
                                    <fmt:formatDate value="${item.startDate}" pattern="dd/MM/yyyy" />
                                    <div class="small muted">đến
                                        <fmt:formatDate value="${item.endDate}" pattern="dd/MM/yyyy" /></div>
                                </td>
                                <td class="num"><fmt:formatNumber value="${item.monthlyRent}"
                                        type="number" maxFractionDigits="0" /> đ</td>
                                <td class="num"><fmt:formatNumber value="${item.deposit}"
                                        type="number" maxFractionDigits="0" /> đ</td>
                                <td><span class="badge ${item.statusCss}">${item.statusLabel}</span></td>
                                <td>
                                    <div class="actions">
                                        <c:if test="${item.active}">
                                            <a class="btn btn-sm btn-outline"
                                               href="${ctx}/admin/contracts?action=form&id=${item.id}">Sửa</a>
                                            <a class="btn btn-sm btn-danger"
                                               data-confirm="Kết thúc hợp đồng phòng ${item.roomNumber}? Phòng sẽ trở về trạng thái còn trống."
                                               href="${ctx}/admin/contracts?action=end&id=${item.id}">Kết thúc</a>
                                        </c:if>
                                        <c:if test="${not item.active}">
                                            <span class="muted small">Đã lưu trữ</span>
                                        </c:if>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
            <c:if test="${empty contracts}">
                <div class="empty-state">
                    <div class="icon">📄</div>
                    <h3>Chưa có hợp đồng phù hợp</h3>
                    <p>Tạo hợp đồng mới cho phòng đang trống.</p>
                </div>
            </c:if>
        </div>

        <div class="note-box mt-2">
            Lưu ý: khi tạo hợp đồng, phòng được chuyển sang <b>Đã thuê</b>; khi kết thúc hợp đồng,
            phòng trở về <b>Còn trống</b>. Mỗi phòng chỉ có tối đa một hợp đồng hiệu lực.
        </div>
    </section>
</div>

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />

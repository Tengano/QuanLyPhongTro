<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="Tổng quan quản trị - KN" scope="request" />
<fmt:setLocale value="vi_VN" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="admin-layout container">
    <jsp:include page="/WEB-INF/views/layout/thanh-ben-quan-tri.jsp" />

    <section class="admin-main">
        <div class="admin-head">
            <div>
                <h1>Tổng quan</h1>
                <p>Cập nhật tình hình phòng trọ, hợp đồng và doanh thu.</p>
            </div>
            <div class="btn-row no-print">
                <a class="btn btn-outline btn-sm" href="${ctx}/admin/invoices?action=form">+ Tạo hóa đơn</a>
                <a class="btn btn-primary btn-sm" href="${ctx}/admin/rooms?action=form">+ Thêm phòng</a>
            </div>
        </div>

        <div class="stats-grid">
            <div class="stat-card">
                <div class="stat-icon">🏠</div>
                <div><b>${stats.totalRooms}</b><span>Tổng số phòng</span></div>
            </div>
            <div class="stat-card">
                <div class="stat-icon green">✅</div>
                <div><b>${stats.availableRooms}</b><span>Phòng còn trống</span></div>
            </div>
            <div class="stat-card">
                <div class="stat-icon amber">👥</div>
                <div><b>${stats.totalTenants}</b><span>Người thuê</span></div>
            </div>
            <div class="stat-card">
                <div class="stat-icon red">🧾</div>
                <div><b>${stats.unpaidInvoices}</b><span>Hóa đơn chưa thu</span></div>
            </div>
        </div>

        <div class="stats-grid cols-3 mt-2">
            <div class="stat-card">
                <div class="stat-icon blue">💰</div>
                <div>
                    <b><fmt:formatNumber value="${stats.monthRevenue}" type="number" maxFractionDigits="0" /> đ</b>
                    <span>Doanh thu tháng này</span>
                </div>
            </div>
            <div class="stat-card">
                <div class="stat-icon green">📄</div>
                <div><b>${stats.activeContracts}</b><span>Hợp đồng hiệu lực</span></div>
            </div>
            <div class="stat-card">
                <div class="stat-icon amber">💬</div>
                <div><b>${stats.pendingRequests}</b><span>Yêu cầu chờ xử lý</span></div>
            </div>
        </div>

        <div class="dash-grid">
            <div class="card">
                <div class="card-head">
                    <h2>Doanh thu 6 tháng gần nhất</h2>
                    <span class="chip">Tổng đã thu:
                        <fmt:formatNumber value="${stats.totalRevenue}" type="number" maxFractionDigits="0" /> đ</span>
                </div>
                <div class="card-body">
                    <c:choose>
                        <c:when test="${empty stats.revenueByMonth}">
                            <p class="muted">Chưa có hóa đơn nào được thanh toán.</p>
                        </c:when>
                        <c:otherwise>
                            <div class="chart">
                                <c:forEach var="item" items="${stats.revenueByMonth}">
                                    <div class="chart-col" title="${item.monthLabel}">
                                        <div class="chart-value">
                                            <fmt:formatNumber value="${item.amount}" type="number"
                                                              maxFractionDigits="0" />
                                        </div>
                                        <div class="chart-bar" style="height: ${item.percent}%"></div>
                                        <div class="chart-label">${item.shortLabel}</div>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>

            <div class="card">
                <div class="card-head"><h2>Tình trạng phòng</h2></div>
                <div class="card-body">
                    <div class="kv"><span>Đang thuê</span>
                        <b>${stats.occupiedRooms}/${stats.totalRooms}</b></div>
                    <div class="progress">
                        <span style="width: ${stats.occupancyRate}%"></span>
                    </div>
                    <div class="small muted mt-1">Tỷ lệ lấp đầy ${stats.occupancyRate}%</div>

                    <div class="divider"></div>
                    <div class="kv"><span>Còn trống</span><b>${stats.availableRooms}</b></div>
                    <div class="progress">
                        <span style="width: ${stats.totalRooms > 0 ? stats.availableRooms * 100 / stats.totalRooms : 0}%"></span>
                    </div>

                    <div class="divider"></div>
                    <div class="kv"><span>Đang bảo trì</span><b>${stats.maintenanceRooms}</b></div>
                    <div class="progress amber">
                        <span style="width: ${stats.totalRooms > 0 ? stats.maintenanceRooms * 100 / stats.totalRooms : 0}%"></span>
                    </div>
                </div>
            </div>
        </div>

        <div class="dash-grid">
            <div class="card">
                <div class="card-head">
                    <h2>Hóa đơn chưa thu</h2>
                    <a href="${ctx}/admin/invoices?status=CHUA_THANH_TOAN">Xem tất cả →</a>
                </div>
                <div class="card-body">
                    <c:choose>
                        <c:when test="${empty unpaidInvoices}">
                            <p class="muted">Không còn hóa đơn chưa thu.</p>
                        </c:when>
                        <c:otherwise>
                            <ul class="dash-list">
                                <c:forEach var="invoice" items="${unpaidInvoices}">
                                    <li>
                                        <div>
                                            <b>Phòng ${invoice.roomNumber}</b> · ${invoice.monthLabel}
                                            <div class="small muted"><c:out value="${invoice.tenantName}" /></div>
                                        </div>
                                        <div class="text-right">
                                            <span class="money"><fmt:formatNumber value="${invoice.totalAmount}"
                                                    type="number" maxFractionDigits="0" /> đ</span>
                                            <div class="small">
                                                <a href="${ctx}/admin/invoices?action=detail&id=${invoice.id}">Chi tiết</a>
                                            </div>
                                        </div>
                                    </li>
                                </c:forEach>
                            </ul>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>

            <div class="card">
                <div class="card-head">
                    <h2>Yêu cầu chờ xử lý</h2>
                    <a href="${ctx}/admin/requests">Xem tất cả →</a>
                </div>
                <div class="card-body">
                    <c:choose>
                        <c:when test="${empty pendingRequests}">
                            <p class="muted">Không có yêu cầu nào đang chờ xử lý.</p>
                        </c:when>
                        <c:otherwise>
                            <ul class="dash-list">
                                <c:forEach var="item" items="${pendingRequests}">
                                    <li>
                                        <div>
                                            <a href="${ctx}/admin/requests?action=detail&id=${item.id}">
                                                <c:out value="${item.title}" /></a>
                                            <div class="small muted">
                                                <c:out value="${item.tenantName}" />
                                                <c:if test="${not empty item.roomNumber}"> · Phòng ${item.roomNumber}</c:if>
                                            </div>
                                        </div>
                                        <span class="badge ${item.statusCss}">${item.statusLabel}</span>
                                    </li>
                                </c:forEach>
                            </ul>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </section>
</div>

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />

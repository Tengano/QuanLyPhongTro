<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="Khu người thuê - KN" scope="request" />
<fmt:setLocale value="vi_VN" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="container">
    <div class="page-head">
        <h1>Xin chào, <c:out value="${sessionScope.currentUser.fullName}" /> 👋</h1>
        <p>Tổng quan hợp đồng, hóa đơn và yêu cầu của bạn tại KN.</p>
    </div>

    <div class="stats-grid cols-3">
        <div class="stat-card">
            <div class="stat-icon">🏠</div>
            <div>
                <b>${empty contract ? 'Chưa có' : contract.roomNumber}</b>
                <span>Phòng đang thuê</span>
            </div>
        </div>
        <div class="stat-card">
            <div class="stat-icon red">🧾</div>
            <div><b>${unpaidCount}</b><span>Hóa đơn chưa thanh toán</span></div>
        </div>
        <div class="stat-card">
            <div class="stat-icon amber">💬</div>
            <div><b>${pendingRequestCount}</b><span>Yêu cầu đang chờ xử lý</span></div>
        </div>
    </div>

    <div class="dash-grid">
        <div class="card">
            <div class="card-head">
                <h2>Hợp đồng hiện tại</h2>
                <a class="btn btn-sm btn-outline" href="${ctx}/tenant/contracts">Xem tất cả</a>
            </div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${empty contract}">
                        <p class="muted">Bạn chưa có hợp đồng thuê phòng hiệu lực.
                            Vui lòng liên hệ ban quản lý để được tư vấn và ký hợp đồng.</p>
                        <a class="btn btn-outline" href="${ctx}/rooms">Xem phòng còn trống</a>
                    </c:when>
                    <c:otherwise>
                        <div class="kv"><span>Số phòng</span><b>${contract.roomNumber}</b></div>
                        <div class="kv"><span>Thời hạn</span>
                            <b><fmt:formatDate value="${contract.startDate}" pattern="dd/MM/yyyy" />
                                – <fmt:formatDate value="${contract.endDate}" pattern="dd/MM/yyyy" /></b></div>
                        <div class="kv"><span>Tiền thuê</span>
                            <b class="money"><fmt:formatNumber value="${contract.monthlyRent}" type="number"
                                    maxFractionDigits="0" /> đ/tháng</b></div>
                        <div class="kv"><span>Tiền cọc</span>
                            <b><fmt:formatNumber value="${contract.deposit}" type="number"
                                    maxFractionDigits="0" /> đ</b></div>
                        <div class="kv"><span>Trạng thái</span>
                            <b><span class="badge ${contract.statusCss}">${contract.statusLabel}</span></b></div>
                        <c:if test="${not empty contract.note}">
                            <div class="note-box mt-2"><c:out value="${contract.note}" /></div>
                        </c:if>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <div class="card">
            <div class="card-head">
                <h2>Hóa đơn mới nhất</h2>
                <a class="btn btn-sm btn-outline" href="${ctx}/tenant/invoices">Tất cả</a>
            </div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${empty latestInvoice}">
                        <p class="muted">Chưa có hóa đơn nào được tạo cho bạn.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="kv"><span>Kỳ hóa đơn</span><b>${latestInvoice.monthLabel}</b></div>
                        <div class="kv"><span>Tổng tiền</span>
                            <b class="money"><fmt:formatNumber value="${latestInvoice.totalAmount}"
                                    type="number" maxFractionDigits="0" /> đ</b></div>
                        <div class="kv"><span>Trạng thái</span>
                            <b><span class="badge ${latestInvoice.statusCss}">${latestInvoice.statusLabel}</span></b></div>
                        <c:if test="${not empty latestInvoice.paidAt}">
                            <div class="kv"><span>Thanh toán lúc</span>
                                <b><fmt:formatDate value="${latestInvoice.paidAt}" pattern="dd/MM/yyyy HH:mm" /></b></div>
                        </c:if>
                        <a class="btn btn-outline btn-block mt-2"
                           href="${ctx}/tenant/invoices?id=${latestInvoice.id}">Xem chi tiết hóa đơn</a>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>

    <div class="card">
        <div class="card-head">
            <h2>Yêu cầu gần đây</h2>
            <a class="btn btn-sm btn-outline" href="${ctx}/tenant/requests">Gửi yêu cầu mới</a>
        </div>
        <div class="card-body">
            <c:choose>
                <c:when test="${empty recentRequests}">
                    <p class="muted">Bạn chưa gửi yêu cầu nào. Hãy dùng mục “Yêu cầu” để phản ánh sự cố.</p>
                </c:when>
                <c:otherwise>
                    <ul class="dash-list">
                        <c:forEach var="item" items="${recentRequests}">
                            <li>
                                <div>
                                    <b><c:out value="${item.title}" /></b>
                                    <div class="small muted">
                                        <fmt:formatDate value="${item.createdAt}" pattern="dd/MM/yyyy HH:mm" />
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

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />


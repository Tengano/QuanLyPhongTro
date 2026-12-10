<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="Phòng ${room.roomNumber} - KN" scope="request" />
<fmt:setLocale value="vi_VN" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="container">
    <div class="page-head">
        <p class="muted"><a href="${ctx}/rooms">← Danh sách phòng trọ</a></p>
    </div>

    <div class="detail-grid">
        <div>
            <div class="detail-media">
                <img src="${ctx}/${room.imagePath}" alt="Phòng ${room.roomNumber}">
            </div>
            <div class="card mt-2">
                <div class="card-head"><h2>Mô tả phòng</h2></div>
                <div class="card-body">
                    <p class="prose"><c:out value="${room.description}" /></p>
                    <div class="divider"></div>
                    <div class="room-meta">
                        <span class="chip">Diện tích: <fmt:formatNumber value="${room.area}" maxFractionDigits="1" /> m²</span>
                        <span class="chip">Tầng ${room.floor}</span>
                        <span class="chip">Nội thất cơ bản</span>
                        <span class="chip">Wifi miễn phí</span>
                        <span class="chip">Có chỗ để xe</span>
                    </div>
                </div>
            </div>
        </div>

        <div class="card">
            <div class="card-body">
                <span class="badge ${room.statusCss}">${room.statusLabel}</span>
                <h1 class="mt-1">Phòng ${room.roomNumber}</h1>
                <div class="price-box">
                    <strong><fmt:formatNumber value="${room.price}" type="number" maxFractionDigits="0" /> đ</strong>
                    <span class="muted">/tháng</span>
                </div>
                <ul class="spec-list">
                    <li><span>Mã phòng</span><b>#${room.id}</b></li>
                    <li><span>Diện tích</span>
                        <b><fmt:formatNumber value="${room.area}" maxFractionDigits="1" /> m²</b></li>
                    <li><span>Tầng</span><b>${room.floor}</b></li>
                    <li><span>Trạng thái</span><b>${room.statusLabel}</b></li>
                    <c:if test="${room.occupied}">
                        <li><span>Người thuê hiện tại</span><b><c:out value="${room.tenantName}" /></b></li>
                    </c:if>
                </ul>
                <div class="divider"></div>
                <c:choose>
                    <c:when test="${room.available}">
                        <p class="note-box">Phòng đang còn trống. Liên hệ ban quản lý để đặt lịch xem phòng
                            và làm hợp đồng thuê.</p>
                        <div class="btn-row mt-2">
                            <a class="btn btn-primary" href="tel:0337336">📞 0337336226</a>
                            <a class="btn btn-outline" href="${ctx}/register">Đăng ký thuê</a>
                        </div>
                    </c:when>
                    <c:when test="${room.occupied}">
                        <p class="note-box">Phòng hiện đã có người thuê. Vui lòng tham khảo các phòng còn trống khác.</p>
                        <a class="btn btn-outline mt-2" href="${ctx}/rooms?status=CON_TRONG">Xem phòng còn trống</a>
                    </c:when>
                    <c:otherwise>
                        <p class="note-box">Phòng đang bảo trì, dự kiến mở cho thuê trong thời gian tới.</p>
                        <a class="btn btn-outline mt-2" href="${ctx}/rooms?status=CON_TRONG">Xem phòng còn trống</a>
                    </c:otherwise>
                </c:choose>
                <c:if test="${not empty sessionScope.currentUser and sessionScope.currentUser.tenant}">
                    <div class="divider"></div>
                    <a class="btn btn-outline btn-block" href="${ctx}/tenant/requests">Gửi yêu cầu tư vấn</a>
                </c:if>
            </div>
        </div>
    </div>

    <section class="section">
        <div class="section-head">
            <div>
                <span class="eyebrow-line"></span>
                <h2>Các phòng còn trống khác</h2>
            </div>
            <a class="btn btn-outline" href="${ctx}/rooms?status=CON_TRONG">Xem tất cả →</a>
        </div>
        <div class="room-grid">
            <c:forEach var="item" items="${related}">
                <c:if test="${item.id != room.id}">
                    <article class="room-card">
                        <div class="room-thumb">
                            <img src="${ctx}/${item.imagePath}" alt="Phòng ${item.roomNumber}">
                            <span class="badge available">Còn trống</span>
                        </div>
                        <div class="room-body">
                            <h3><a href="${ctx}/rooms/detail?id=${item.id}">Phòng ${item.roomNumber}</a></h3>
                            <div class="room-meta">
                                <span>Diện tích: <fmt:formatNumber value="${item.area}" maxFractionDigits="1" /> m²</span>
                                <span>Tầng ${item.floor}</span>
                            </div>
                            <div class="room-foot">
                                <div class="room-price">
                                    <fmt:formatNumber value="${item.price}" type="number" maxFractionDigits="0" /> đ
                                    <small>/tháng</small>
                                </div>
                                <a class="btn btn-sm btn-outline" href="${ctx}/rooms/detail?id=${item.id}">Chi tiết</a>
                            </div>
                        </div>
                    </article>
                </c:if>
            </c:forEach>
        </div>
    </section>
</div>

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />

<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="KN - Website quản lý phòng trọ" scope="request" />
<fmt:setLocale value="vi_VN" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<section class="hero">
    <div class="container hero-grid">
        <div>
            <span class="eyebrow">Hệ thống quản lý phòng trọ hiện đại</span>
            <h1>Tìm phòng trọ phù hợp,<br>quản lý <span>dễ dàng</span>.</h1>
            <p class="lead">KN giúp người thuê xem phòng, hợp đồng và hóa đơn mọi lúc;
                giúp chủ nhà quản lý phòng, khách thuê và doanh thu trên một hệ thống duy nhất.</p>
            <div class="hero-actions">
                <a class="btn btn-accent" href="${ctx}/rooms">Xem phòng còn trống</a>
                <c:if test="${empty sessionScope.currentUser}">
                    <a class="btn btn-light" href="${ctx}/register">Đăng ký thuê phòng</a>
                </c:if>
            </div>
            <div class="hero-stats">
                <div class="hero-stat"><b>${totalRooms}</b><span>Tổng số phòng</span></div>
                <div class="hero-stat"><b>${availableRooms}</b><span>Phòng còn trống</span></div>
                <div class="hero-stat"><b>${occupiedRooms}</b><span>Phòng đang thuê</span></div>
            </div>
        </div>
        <div class="hero-card">
            <h3>Vì sao chọn KN?</h3>
            <ul>
                <li><i>✅</i><span>Thông tin phòng, giá thuê và tiện ích rõ ràng, cập nhật liên tục.</span></li>
                <li><i>🧾</i><span>Hóa đơn điện nước minh bạch theo chỉ số đồng hồ từng phòng.</span></li>
                <li><i>🛠️</i><span>Gửi yêu cầu sửa chữa trực tuyến và theo dõi tiến độ xử lý.</span></li>
                <li><i>📄</i><span>Quản lý hợp đồng, ngày hết hạn và tiền cọc tập trung.</span></li>
            </ul>
        </div>
    </div>
</section>

<section class="section">
    <div class="container">
        <div class="section-head">
            <div>
                <span class="eyebrow-line"></span>
                <h2>Phòng đang còn trống</h2>
                <p>Danh sách được cập nhật tự động từ hệ thống quản lý.</p>
            </div>
            <a class="btn btn-outline" href="${ctx}/rooms">Xem tất cả →</a>
        </div>
        <c:choose>
            <c:when test="${empty rooms}">
                <div class="empty-state">
                    <div class="icon">🏠</div>
                    <h3>Hiện chưa có phòng trống</h3>
                    <p>Vui lòng quay lại sau hoặc liên hệ ban quản lý để được tư vấn.</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="room-grid">
                    <c:forEach var="room" items="${rooms}">
                        <article class="room-card">
                            <div class="room-thumb">
                                <img src="${ctx}/${room.imagePath}" alt="Phòng ${room.roomNumber}">
                                <span class="badge available">Còn trống</span>
                            </div>
                            <div class="room-body">
                                <h3><a href="${ctx}/rooms/detail?id=${room.id}">Phòng ${room.roomNumber}</a></h3>
                                <div class="room-meta">
                                    <span>📐 <fmt:formatNumber value="${room.area}" maxFractionDigits="1" /> m²</span>
                                    <span>🏢 Tầng ${room.floor}</span>
                                </div>
                                <p class="room-desc"><c:out value="${room.description}" /></p>
                                <div class="room-foot">
                                    <div class="room-price">
                                        <fmt:formatNumber value="${room.price}" type="number" maxFractionDigits="0" /> đ
                                        <small>/tháng</small>
                                    </div>
                                    <a class="btn btn-sm btn-outline" href="${ctx}/rooms/detail?id=${room.id}">Chi tiết</a>
                                </div>
                            </div>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</section>

<section class="section alt">
    <div class="container">
        <div class="section-head">
            <div>
                <span class="eyebrow-line"></span>
                <h2>Thông báo mới nhất</h2>
                <p>Thông tin thu tiền, quy định và lịch bảo trì khu trọ.</p>
            </div>
            <a class="btn btn-outline" href="${ctx}/posts">Tất cả thông báo →</a>
        </div>
        <div class="post-list">
            <c:forEach var="post" items="${posts}">
                <article class="card post-card">
                    <div class="post-meta">
                        <span>📢 Ban quản lý</span>
                        <span>🗓 <fmt:formatDate value="${post.createdAt}" pattern="dd/MM/yyyy HH:mm" /></span>
                    </div>
                    <h2><a href="${ctx}/posts/detail?id=${post.id}"><c:out value="${post.title}" /></a></h2>
                    <p><c:out value="${post.summary}" /></p>
                </article>
            </c:forEach>
            <c:if test="${empty posts}">
                <p class="muted">Chưa có thông báo nào.</p>
            </c:if>
        </div>
    </div>
</section>

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />

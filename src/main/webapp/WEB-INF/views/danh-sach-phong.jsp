<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="Danh sách phòng trọ - KN" scope="request" />
<fmt:setLocale value="vi_VN" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="container">
    <div class="page-head">
        <h1>Danh sách phòng trọ</h1>
        <p>Tìm phòng theo khu vực, trạng thái và khoảng giá mong muốn.</p>
    </div>

    <form class="filters" method="get" action="${ctx}/rooms">
        <div class="filter-grid">
            <div>
                <label for="q">Từ khóa</label>
                <input type="search" id="q" name="q" value="<c:out value='${q}' />" placeholder="Số phòng, mô tả...">
            </div>
            <div>
                <label for="status">Trạng thái</label>
                <select id="status" name="status">
                    <option value="">Tất cả</option>
                    <option value="CON_TRONG" ${status == 'CON_TRONG' ? 'selected' : ''}>Còn trống</option>
                    <option value="DA_THUE" ${status == 'DA_THUE' ? 'selected' : ''}>Đã thuê</option>
                    <option value="BAO_TRI" ${status == 'BAO_TRI' ? 'selected' : ''}>Đang bảo trì</option>
                </select>
            </div>
            <div>
                <label for="minPrice">Giá từ (đ)</label>
                <input type="number" id="minPrice" name="minPrice" min="0" step="100000"
                       value="${minPrice > 0 ? minPrice : ''}" placeholder="0">
            </div>
            <div>
                <label for="maxPrice">Giá đến (đ)</label>
                <input type="number" id="maxPrice" name="maxPrice" min="0" step="100000"
                       value="${maxPrice > 0 ? maxPrice : ''}" placeholder="Không giới hạn">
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
                <button class="btn btn-primary" type="submit">Tìm kiếm</button>
                <a class="btn btn-outline" href="${ctx}/rooms">Xóa lọc</a>
            </div>
        </div>
    </form>

    <p class="muted">Tìm thấy <b>${totalItems}</b> phòng phù hợp.</p>

    <c:choose>
        <c:when test="${empty rooms}">
            <div class="empty-state">
                <div class="icon">🔍</div>
                <h3>Không có phòng phù hợp</h3>
                <p>Hãy thử thay đổi từ khóa, trạng thái hoặc khoảng giá.</p>
                <a class="btn btn-outline mt-2" href="${ctx}/rooms">Xem tất cả phòng</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="room-grid">
                <c:forEach var="room" items="${rooms}">
                    <article class="room-card">
                        <div class="room-thumb">
                            <img src="${ctx}/${room.imagePath}" alt="Phòng ${room.roomNumber}">
                            <span class="badge ${room.statusCss}">${room.statusLabel}</span>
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
                                <a class="btn btn-sm ${room.available ? 'btn-primary' : 'btn-outline'}"
                                   href="${ctx}/rooms/detail?id=${room.id}">Chi tiết</a>
                            </div>
                        </div>
                    </article>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>

    <c:if test="${totalPages > 1}">
        <div class="pagination">
            <c:url var="prevUrl" value="/rooms">
                <c:param name="q" value="${q}" />
                <c:param name="status" value="${status}" />
                <c:param name="sort" value="${sort}" />
                <c:if test="${minPrice > 0}"><c:param name="minPrice" value="${minPrice}" /></c:if>
                <c:if test="${maxPrice > 0}"><c:param name="maxPrice" value="${maxPrice}" /></c:if>
                <c:param name="page" value="${page - 1}" />
            </c:url>
            <a class="${page <= 1 ? 'disabled' : ''}" href="${prevUrl}">‹</a>
            <c:forEach begin="1" end="${totalPages}" var="i">
                <c:url var="pageUrl" value="/rooms">
                    <c:param name="q" value="${q}" />
                    <c:param name="status" value="${status}" />
                    <c:param name="sort" value="${sort}" />
                    <c:if test="${minPrice > 0}"><c:param name="minPrice" value="${minPrice}" /></c:if>
                    <c:if test="${maxPrice > 0}"><c:param name="maxPrice" value="${maxPrice}" /></c:if>
                    <c:param name="page" value="${i}" />
                </c:url>
                <c:choose>
                    <c:when test="${i == page}"><span class="current">${i}</span></c:when>
                    <c:otherwise><a href="${pageUrl}">${i}</a></c:otherwise>
                </c:choose>
            </c:forEach>
            <c:url var="nextUrl" value="/rooms">
                <c:param name="q" value="${q}" />
                <c:param name="status" value="${status}" />
                <c:param name="sort" value="${sort}" />
                <c:if test="${minPrice > 0}"><c:param name="minPrice" value="${minPrice}" /></c:if>
                <c:if test="${maxPrice > 0}"><c:param name="maxPrice" value="${maxPrice}" /></c:if>
                <c:param name="page" value="${page + 1}" />
            </c:url>
            <a class="${page >= totalPages ? 'disabled' : ''}" href="${nextUrl}">›</a>
        </div>
    </c:if>
</div>

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />

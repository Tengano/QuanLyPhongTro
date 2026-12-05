<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="Yêu cầu của tôi - KN" scope="request" />
<fmt:setLocale value="vi_VN" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="container">
    <div class="page-head">
        <h1>Yêu cầu &amp; phản ánh</h1>
        <p>Gửi sự cố cần sửa chữa hoặc câu hỏi đến ban quản lý.</p>
    </div>

    <div class="card">
        <div class="card-head">
            <h2>Gửi yêu cầu mới</h2>
            <c:if test="${not empty contract}">
                <span class="chip">Phòng ${contract.roomNumber}</span>
            </c:if>
        </div>
        <div class="card-body">
            <c:if test="${empty contract}">
                <div class="note-box mb-2">Bạn chưa có hợp đồng hiệu lực nên yêu cầu sẽ không gắn với phòng nào.
                    Ban quản lý vẫn có thể phản hồi qua tài khoản của bạn.</div>
            </c:if>
            <form method="post" action="${ctx}/tenant/requests">
                <input type="hidden" name="action" value="create">
                <div class="form-grid">
                    <div class="full">
                        <label for="title">Tiêu đề *</label>
                        <input type="text" id="title" name="title" maxlength="150" required
                               placeholder="Ví dụ: Máy lạnh không mát">
                    </div>
                    <div class="full">
                        <label for="content">Nội dung chi tiết *</label>
                        <textarea id="content" name="content" required
                                  placeholder="Mô tả tình trạng, thời điểm xảy ra và thông tin liên hệ..."></textarea>
                    </div>
                </div>
                <div class="form-actions">
                    <button class="btn btn-primary" type="submit">Gửi yêu cầu</button>
                </div>
            </form>
        </div>
    </div>

    <div class="card">
        <div class="card-head"><h2>Danh sách yêu cầu</h2></div>
        <div class="card-body">
            <c:choose>
                <c:when test="${empty requests}">
                    <div class="empty-state">
                        <div class="icon">💬</div>
                        <h3>Chưa có yêu cầu nào</h3>
                        <p>Mọi phản ánh của bạn sẽ được ban quản lý phản hồi tại đây.</p>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="request-list">
                        <c:forEach var="item" items="${requests}">
                            <article class="card request-card">
                                <div class="request-head">
                                    <div>
                                        <h3><c:out value="${item.title}" /></h3>
                                        <div class="small muted">
                                            <fmt:formatDate value="${item.createdAt}" pattern="dd/MM/yyyy HH:mm" />
                                            <c:if test="${not empty item.roomNumber}"> · Phòng ${item.roomNumber}</c:if>
                                        </div>
                                    </div>
                                    <span class="badge ${item.statusCss}">${item.statusLabel}</span>
                                </div>
                                <p class="content"><c:out value="${item.content}" /></p>
                                <c:if test="${not empty item.response}">
                                    <div class="response-box">
                                        <b>Phản hồi từ ban quản lý</b>
                                        <span><c:out value="${item.response}" /></span>
                                        <c:if test="${not empty item.respondedAt}">
                                            <div class="small muted mt-1">
                                                <fmt:formatDate value="${item.respondedAt}" pattern="dd/MM/yyyy HH:mm" />
                                            </div>
                                        </c:if>
                                    </div>
                                </c:if>
                                <c:if test="${item.pending}">
                                    <form class="mt-2" method="post" action="${ctx}/tenant/requests">
                                        <input type="hidden" name="action" value="cancel">
                                        <input type="hidden" name="id" value="${item.id}">
                                        <button class="btn btn-sm btn-outline" type="submit"
                                                data-confirm="Bạn có chắc muốn hủy yêu cầu này?">Hủy yêu cầu</button>
                                    </form>
                                </c:if>
                            </article>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />

<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="Chi tiết yêu cầu - KN" scope="request" />
<fmt:setLocale value="vi_VN" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="admin-layout container">
    <jsp:include page="/WEB-INF/views/layout/thanh-ben-quan-tri.jsp" />

    <section class="admin-main">
        <div class="admin-head">
            <div>
                <h1>Yêu cầu #${detail.id}</h1>
                <p>Chi tiết phản ánh và phản hồi của ban quản lý.</p>
            </div>
            <a class="btn btn-outline" href="${ctx}/admin/requests">← Danh sách yêu cầu</a>
        </div>

        <div class="card">
            <div class="card-head">
                <h2><c:out value="${detail.title}" /></h2>
                <span class="badge ${detail.statusCss}">${detail.statusLabel}</span>
            </div>
            <div class="card-body">
                <div class="form-grid">
                    <div>
                        <div class="kv"><span>Người gửi</span>
                            <b><c:out value="${detail.tenantName}" /></b></div>
                        <div class="kv"><span>Phòng</span>
                            <b><c:choose><c:when test="${not empty detail.roomNumber}">
                                ${detail.roomNumber}
                            </c:when><c:otherwise>—</c:otherwise></c:choose></b></div>
                    </div>
                    <div>
                        <div class="kv"><span>Gửi lúc</span>
                            <b><fmt:formatDate value="${detail.createdAt}" pattern="dd/MM/yyyy HH:mm" /></b></div>
                        <div class="kv"><span>Phản hồi lúc</span>
                            <b><c:choose><c:when test="${not empty detail.respondedAt}">
                                <fmt:formatDate value="${detail.respondedAt}" pattern="dd/MM/yyyy HH:mm" />
                            </c:when><c:otherwise>—</c:otherwise></c:choose></b></div>
                    </div>
                </div>
                <div class="divider"></div>
                <p class="content prose"><c:out value="${detail.content}" /></p>
                <c:if test="${not empty detail.response}">
                    <div class="response-box">
                        <b>Phản hồi đã gửi</b>
                        <span><c:out value="${detail.response}" /></span>
                    </div>
                </c:if>
            </div>
        </div>

        <div class="card">
            <div class="card-head"><h2>Phản hồi người thuê</h2></div>
            <div class="card-body">
                <form method="post" action="${ctx}/admin/requests">
                    <input type="hidden" name="id" value="${detail.id}">
                    <div class="form-grid">
                        <div>
                            <label for="status">Trạng thái xử lý</label>
                            <select id="status" name="status">
                                <option value="CHO_XU_LY" ${detail.status == 'CHO_XU_LY' ? 'selected' : ''}>Chờ xử lý</option>
                                <option value="DANG_XU_LY" ${detail.status == 'DANG_XU_LY' ? 'selected' : ''}>Đang xử lý</option>
                                <option value="DA_XU_LY" ${detail.status == 'DA_XU_LY' ? 'selected' : ''}>Đã xử lý</option>
                            </select>
                        </div>
                        <div class="full">
                            <label for="response">Nội dung phản hồi</label>
                            <textarea id="response" name="response"
                                      placeholder="Thông báo cho người thuê về tiến độ xử lý..."><c:out value="${detail.response}" /></textarea>
                            <div class="form-hint">Bắt buộc khi chuyển sang “Đang xử lý” hoặc “Đã xử lý”.</div>
                        </div>
                    </div>
                    <div class="form-actions">
                        <a class="btn btn-danger"
                           data-confirm="Xóa yêu cầu này?"
                           href="${ctx}/admin/requests?action=delete&id=${detail.id}">Xóa yêu cầu</a>
                        <button class="btn btn-primary" type="submit">Gửi phản hồi</button>
                    </div>
                </form>
            </div>
        </div>
    </section>
</div>

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />

<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="editing" value="${contract.id > 0}" />
<c:set var="pageTitle" value="${editing ? 'Sửa hợp đồng' : 'Tạo hợp đồng'} - KN"
       scope="request" />
<fmt:setLocale value="vi_VN" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="admin-layout container">
    <jsp:include page="/WEB-INF/views/layout/thanh-ben-quan-tri.jsp" />

    <section class="admin-main">
        <div class="admin-head">
            <div>
                <h1>${editing ? 'Sửa hợp đồng #' : 'Tạo hợp đồng mới'}${editing ? contract.id : ''}</h1>
                <p>${editing ? 'Cập nhật ngày kết thúc, tiền cọc và ghi chú.'
                        : 'Chọn phòng còn trống và người thuê để lập hợp đồng.'}</p>
            </div>
            <a class="btn btn-outline" href="${ctx}/admin/contracts">← Danh sách hợp đồng</a>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error">
                <span>!</span><span><c:out value="${error}" /></span>
            </div>
        </c:if>

        <c:if test="${not editing and empty rooms}">
            <div class="alert alert-warning">
                <span>!</span>
                <span>Hiện không có phòng còn trống. Hãy thêm phòng hoặc kết thúc hợp đồng cũ trước.</span>
            </div>
        </c:if>

        <div class="card">
            <div class="card-head"><h2>Thông tin hợp đồng</h2></div>
            <div class="card-body">
                <form method="post" action="${ctx}/admin/contracts">
                    <input type="hidden" name="action" value="save">
                    <input type="hidden" name="id" value="${contract.id}">
                    <div class="form-grid">
                        <c:choose>
                            <c:when test="${editing}">
                                <input type="hidden" name="roomId" value="${contract.roomId}">
                                <input type="hidden" name="tenantId" value="${contract.tenantId}">
                                <div>
                                    <label>Phòng</label>
                                    <input type="text" readonly
                                           value="${contract.roomNumber} - ${currentRoom.price} đ/tháng">
                                </div>
                                <div>
                                    <label>Người thuê</label>
                                    <input type="text" readonly value="${contract.tenantName}">
                                </div>
                                <div>
                                    <label>Ngày bắt đầu</label>
                                    <input type="text" readonly
                                           value="<fmt:formatDate value='${contract.startDate}' pattern='dd/MM/yyyy' />">
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div>
                                    <label for="roomSelect">Phòng trọ *</label>
                                    <select id="roomSelect" name="roomId" required>
                                        <option value="">-- Chọn phòng còn trống --</option>
                                        <c:forEach var="room" items="${rooms}">
                                            <option value="${room.id}" data-price="${room.price}"
                                                ${contract.roomId == room.id ? 'selected' : ''}>
                                                ${room.roomNumber} · Tầng ${room.floor} ·
                                                <fmt:formatNumber value="${room.price}" type="number"
                                                                  maxFractionDigits="0" /> đ
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div>
                                    <label for="tenantId">Người thuê *</label>
                                    <select id="tenantId" name="tenantId" required>
                                        <option value="">-- Chọn người thuê --</option>
                                        <c:forEach var="tenant" items="${tenants}">
                                            <option value="${tenant.id}"
                                                ${contract.tenantId == tenant.id ? 'selected' : ''}>
                                                <c:out value="${tenant.fullName}" /> (@${tenant.username})
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div>
                                    <label for="startDate">Ngày bắt đầu *</label>
                                    <input type="date" id="startDate" name="startDate" required
                                           value="${contract.startDate}">
                                </div>
                            </c:otherwise>
                        </c:choose>

                        <div>
                            <label for="endDate">Ngày kết thúc</label>
                            <input type="date" id="endDate" name="endDate" value="${contract.endDate}">
                            <div class="form-hint">Có thể để trống nếu chưa xác định.</div>
                        </div>
                        <div>
                            <label for="deposit">Tiền cọc (đ)</label>
                            <input type="number" id="deposit" name="deposit" min="0" step="100000"
                                   value="${contract.deposit}">
                        </div>
                        <div>
                            <label for="monthlyRent">Tiền thuê hằng tháng (đ) *</label>
                            <input type="number" id="monthlyRent" name="monthlyRent" min="0" step="50000"
                                   value="${contract.monthlyRent}" placeholder="Chọn phòng để tự điền">
                        </div>
                        <div class="full">
                            <label for="note">Ghi chú</label>
                            <textarea id="note" name="note"
                                      placeholder="Điều khoản, thời hạn thanh toán..."><c:out value="${contract.note}" /></textarea>
                        </div>
                    </div>
                    <div class="form-actions">
                        <a class="btn btn-outline" href="${ctx}/admin/contracts">Hủy</a>
                        <button class="btn btn-primary" type="submit">Lưu hợp đồng</button>
                    </div>
                </form>
            </div>
        </div>
    </section>
</div>

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />

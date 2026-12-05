<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="editing" value="${invoice.id > 0}" />
<c:set var="pageTitle" value="${editing ? 'Sửa hóa đơn' : 'Tạo hóa đơn'} - KN" scope="request" />
<fmt:setLocale value="vi_VN" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="admin-layout container">
    <jsp:include page="/WEB-INF/views/layout/thanh-ben-quan-tri.jsp" />

    <section class="admin-main">
        <div class="admin-head">
            <div>
                <h1>${editing ? 'Sửa hóa đơn #' : 'Tạo hóa đơn mới'}${editing ? invoice.id : ''}</h1>
                <p>Nhập chỉ số điện, nước và các khoản phí của kỳ hóa đơn.</p>
            </div>
            <a class="btn btn-outline" href="${ctx}/admin/invoices">← Danh sách hóa đơn</a>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error">
                <span>!</span><span><c:out value="${error}" /></span>
            </div>
        </c:if>

        <div class="card">
            <div class="card-head"><h2>Thông tin hóa đơn</h2></div>
            <div class="card-body">
                <form id="invoiceForm" method="post" action="${ctx}/admin/invoices">
                    <input type="hidden" name="id" value="${invoice.id}">
                    <div class="form-grid">
                        <c:choose>
                            <c:when test="${not empty contract}">
                                <input type="hidden" name="contractId" value="${contract.id}">
                                <div>
                                    <label>Hợp đồng</label>
                                    <input type="text" readonly
                                           value="#${contract.id} · Phòng ${contract.roomNumber} · ${contract.tenantName}">
                                </div>
                                <div>
                                    <label>Người thuê</label>
                                    <input type="text" readonly value="${contract.tenantName}">
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="full">
                                    <label for="contractId">Hợp đồng *</label>
                                    <select id="contractId" name="contractId" required>
                                        <option value="">-- Chọn hợp đồng đang hiệu lực --</option>
                                        <c:forEach var="item" items="${contracts}">
                                            <option value="${item.id}"
                                                ${invoice.contractId == item.id ? 'selected' : ''}>
                                                #${item.id} · Phòng ${item.roomNumber} ·
                                                <c:out value="${item.tenantName}" />
                                            </option>
                                        </c:forEach>
                                    </select>
                                    <c:if test="${empty contracts}">
                                        <div class="form-hint">Chưa có hợp đồng hiệu lực nào.</div>
                                    </c:if>
                                </div>
                            </c:otherwise>
                        </c:choose>

                        <div>
                            <label for="month">Kỳ hóa đơn *</label>
                            <input type="month" id="month" name="month" required value="${invoice.month}">
                        </div>
                        <div>
                            <label for="roomFee">Tiền phòng (đ) *</label>
                            <input type="number" id="roomFee" name="roomFee" min="0" step="50000" required
                                   value="${invoice.roomFee}">
                        </div>

                        <div>
                            <label for="electricOld">Chỉ số điện cũ (kWh)</label>
                            <input type="number" id="electricOld" name="electricOld" min="0"
                                   value="${invoice.electricOld}">
                        </div>
                        <div>
                            <label for="electricNew">Chỉ số điện mới (kWh)</label>
                            <input type="number" id="electricNew" name="electricNew" min="0"
                                   value="${invoice.electricNew}">
                        </div>
                        <div>
                            <label for="electricPrice">Đơn giá điện (đ/kWh)</label>
                            <input type="number" id="electricPrice" name="electricPrice" min="0" step="100"
                                   value="${invoice.electricPrice}">
                        </div>
                        <div>
                            <label for="waterOld">Chỉ số nước cũ (m³)</label>
                            <input type="number" id="waterOld" name="waterOld" min="0"
                                   value="${invoice.waterOld}">
                        </div>
                        <div>
                            <label for="waterNew">Chỉ số nước mới (m³)</label>
                            <input type="number" id="waterNew" name="waterNew" min="0"
                                   value="${invoice.waterNew}">
                        </div>
                        <div>
                            <label for="waterPrice">Đơn giá nước (đ/m³)</label>
                            <input type="number" id="waterPrice" name="waterPrice" min="0" step="1000"
                                   value="${invoice.waterPrice}">
                        </div>
                        <div>
                            <label for="otherFee">Phí khác (đ)</label>
                            <input type="number" id="otherFee" name="otherFee" min="0" step="10000"
                                   value="${invoice.otherFee}">
                        </div>
                        <div class="full">
                            <label for="otherNote">Ghi chú phí khác</label>
                            <input type="text" id="otherNote" name="otherNote"
                                   value="<c:out value='${invoice.otherNote}' />"
                                   placeholder="Internet + Rác + Gửi xe">
                        </div>
                    </div>

                    <div class="invoice-total mt-2">
                        <span>Tạm tính</span>
                        <strong id="invoiceTotalPreview">0 đ</strong>
                    </div>
                    <div class="note-box mt-2">
                        Tổng tiền = tiền phòng + (chỉ số điện mới − cũ) × đơn giá điện
                        + (chỉ số nước mới − cũ) × đơn giá nước + phí khác.
                        Chỉ số cũ được gợi ý theo hóa đơn gần nhất của hợp đồng.
                    </div>

                    <div class="form-actions">
                        <a class="btn btn-outline" href="${ctx}/admin/invoices">Hủy</a>
                        <button class="btn btn-primary" type="submit">Lưu hóa đơn</button>
                    </div>
                </form>
            </div>
        </div>
    </section>
</div>

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />

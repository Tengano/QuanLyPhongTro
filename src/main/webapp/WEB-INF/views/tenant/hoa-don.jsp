<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="Hóa đơn của tôi - KN" scope="request" />
<fmt:setLocale value="vi_VN" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="container">
    <div class="page-head">
        <h1>Hóa đơn của tôi</h1>
        <p>Bạn có <b>${unpaidCount}</b> hóa đơn chưa thanh toán.</p>
    </div>

    <c:if test="${not empty selectedInvoice}">
        <div class="card mb-2">
            <div class="card-head">
                <h2>Hóa đơn ${selectedInvoice.monthLabel}</h2>
                <div class="btn-row no-print">
                    <span class="badge ${selectedInvoice.statusCss}">${selectedInvoice.statusLabel}</span>
                    <button class="btn btn-sm btn-outline" type="button" data-print>🖨 In hóa đơn</button>
                    <a class="btn btn-sm btn-outline" href="${ctx}/tenant/invoices">Đóng</a>
                </div>
            </div>
            <div class="card-body">
                <div class="form-grid">
                    <div>
                        <div class="kv"><span>Phòng</span><b>${selectedInvoice.roomNumber}</b></div>
                        <div class="kv"><span>Người thuê</span>
                            <b><c:out value="${selectedInvoice.tenantName}" /></b></div>
                        <div class="kv"><span>Kỳ hóa đơn</span><b>${selectedInvoice.monthLabel}</b></div>
                    </div>
                    <div>
                        <div class="kv"><span>Ngày lập</span>
                            <b><fmt:formatDate value="${selectedInvoice.createdAt}" pattern="dd/MM/yyyy HH:mm" /></b></div>
                        <div class="kv"><span>Trạng thái</span><b>${selectedInvoice.statusLabel}</b></div>
                        <div class="kv"><span>Mã hóa đơn</span><b>#${selectedInvoice.id}</b></div>
                    </div>
                </div>
                <div class="divider"></div>
                <table class="invoice-lines">
                    <thead>
                        <tr>
                            <th>Khoản mục</th>
                            <th>Chỉ số / Số lượng</th>
                            <th class="num">Đơn giá</th>
                            <th class="num">Thành tiền</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr>
                            <td>Tiền phòng</td>
                            <td>1 tháng</td>
                            <td class="num">—</td>
                            <td class="num"><fmt:formatNumber value="${selectedInvoice.roomFee}"
                                    type="number" maxFractionDigits="0" /> đ</td>
                        </tr>
                        <tr>
                            <td>Điện sinh hoạt</td>
                            <td>${selectedInvoice.electricOld} → ${selectedInvoice.electricNew}
                                (${selectedInvoice.electricUsage} kWh)</td>
                            <td class="num"><fmt:formatNumber value="${selectedInvoice.electricPrice}"
                                    type="number" maxFractionDigits="0" /> đ/kWh</td>
                            <td class="num"><fmt:formatNumber value="${selectedInvoice.electricAmount}"
                                    type="number" maxFractionDigits="0" /> đ</td>
                        </tr>
                        <tr>
                            <td>Nước sinh hoạt</td>
                            <td>${selectedInvoice.waterOld} → ${selectedInvoice.waterNew}
                                (${selectedInvoice.waterUsage} m³)</td>
                            <td class="num"><fmt:formatNumber value="${selectedInvoice.waterPrice}"
                                    type="number" maxFractionDigits="0" /> đ/m³</td>
                            <td class="num"><fmt:formatNumber value="${selectedInvoice.waterAmount}"
                                    type="number" maxFractionDigits="0" /> đ</td>
                        </tr>
                        <tr>
                            <td>Phí khác
                                <c:if test="${not empty selectedInvoice.otherNote}">
                                    <div class="small muted"><c:out value="${selectedInvoice.otherNote}" /></div>
                                </c:if>
                            </td>
                            <td>—</td>
                            <td class="num">—</td>
                            <td class="num"><fmt:formatNumber value="${selectedInvoice.otherFee}"
                                    type="number" maxFractionDigits="0" /> đ</td>
                        </tr>
                    </tbody>
                </table>
                <div class="invoice-total">
                    <span>Tổng cộng</span>
                    <strong><fmt:formatNumber value="${selectedInvoice.totalAmount}" type="number"
                            maxFractionDigits="0" /> đ</strong>
                </div>
                <c:choose>
                    <c:when test="${selectedInvoice.paid}">
                        <p class="invoice-note">Đã thanh toán lúc
                            <fmt:formatDate value="${selectedInvoice.paidAt}" pattern="dd/MM/yyyy HH:mm" />.</p>
                    </c:when>
                    <c:otherwise>
                        <p class="invoice-note">Vui lòng thanh toán trước ngày 05 của tháng kế tiếp.
                            Liên hệ ban quản lý nếu cần hỗ trợ.</p>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </c:if>

    <div class="card">
        <div class="card-head"><h2>Danh sách hóa đơn</h2></div>
        <div class="card-body">
            <c:choose>
                <c:when test="${empty invoices}">
                    <div class="empty-state">
                        <div class="icon">🧾</div>
                        <h3>Chưa có hóa đơn</h3>
                        <p>Hóa đơn sẽ xuất hiện khi ban quản lý lập hóa đơn hằng tháng.</p>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="table">
                            <thead>
                                <tr>
                                    <th>Kỳ</th>
                                    <th>Phòng</th>
                                    <th class="num">Tiền phòng</th>
                                    <th class="num">Điện</th>
                                    <th class="num">Nước</th>
                                    <th class="num">Phí khác</th>
                                    <th class="num">Tổng cộng</th>
                                    <th>Trạng thái</th>
                                    <th></th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="item" items="${invoices}">
                                    <tr>
                                        <td><b>${item.monthLabel}</b></td>
                                        <td>${item.roomNumber}</td>
                                        <td class="num"><fmt:formatNumber value="${item.roomFee}"
                                                type="number" maxFractionDigits="0" /></td>
                                        <td class="num"><fmt:formatNumber value="${item.electricAmount}"
                                                type="number" maxFractionDigits="0" /></td>
                                        <td class="num"><fmt:formatNumber value="${item.waterAmount}"
                                                type="number" maxFractionDigits="0" /></td>
                                        <td class="num"><fmt:formatNumber value="${item.otherFee}"
                                                type="number" maxFractionDigits="0" /></td>
                                        <td class="num money"><fmt:formatNumber value="${item.totalAmount}"
                                                type="number" maxFractionDigits="0" /> đ</td>
                                        <td><span class="badge ${item.statusCss}">${item.statusLabel}</span></td>
                                        <td><a class="btn btn-sm btn-outline"
                                               href="${ctx}/tenant/invoices?id=${item.id}">Chi tiết</a></td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />


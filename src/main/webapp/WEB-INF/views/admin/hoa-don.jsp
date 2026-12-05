<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="Quản lý hóa đơn - KN" scope="request" />
<fmt:setLocale value="vi_VN" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="admin-layout container">
    <jsp:include page="/WEB-INF/views/layout/thanh-ben-quan-tri.jsp" />

    <section class="admin-main">
        <div class="admin-head">
            <div>
                <h1>Quản lý hóa đơn</h1>
                <p>Tổng <b>${totalItems}</b> hóa đơn · <b>${unpaidCount}</b> chưa thanh toán.</p>
            </div>
            <a class="btn btn-primary no-print" href="${ctx}/admin/invoices?action=form">+ Tạo hóa đơn</a>
        </div>

        <div class="stats-grid cols-3">
            <div class="stat-card">
                <div class="stat-icon red">🧾</div>
                <div><b>${unpaidCount}</b><span>Hóa đơn chưa thu</span></div>
            </div>
            <div class="stat-card">
                <div class="stat-icon green">💰</div>
                <div>
                    <b><fmt:formatNumber value="${currentMonthRevenue}" type="number"
                                         maxFractionDigits="0" /> đ</b>
                    <span>Đã thu tháng này</span>
                </div>
            </div>
            <div class="stat-card">
                <div class="stat-icon blue">📅</div>
                <div><b>${totalItems}</b><span>Hóa đơn trong bộ lọc</span></div>
            </div>
        </div>

        <form class="filters mt-2" method="get" action="${ctx}/admin/invoices">
            <div class="filter-grid compact">
                <div>
                    <label for="month">Kỳ hóa đơn</label>
                    <input type="month" id="month" name="month" value="${month}">
                </div>
                <div>
                    <label for="status">Trạng thái</label>
                    <select id="status" name="status">
                        <option value="">Tất cả</option>
                        <option value="CHUA_THANH_TOAN" ${status == 'CHUA_THANH_TOAN' ? 'selected' : ''}>Chưa thanh toán</option>
                        <option value="DA_THANH_TOAN" ${status == 'DA_THANH_TOAN' ? 'selected' : ''}>Đã thanh toán</option>
                    </select>
                </div>
                <div>
                    <label for="q">Tìm kiếm</label>
                    <input type="search" id="q" name="q" value="<c:out value='${q}' />"
                           placeholder="Số phòng hoặc tên người thuê">
                </div>
                <div class="filter-actions">
                    <button class="btn btn-primary" type="submit">Lọc</button>
                    <a class="btn btn-outline" href="${ctx}/admin/invoices">Xóa lọc</a>
                </div>
            </div>
        </form>

        <c:if test="${not empty selectedInvoice}">
            <div class="card mb-2">
                <div class="card-head">
                    <h2>Hóa đơn ${selectedInvoice.monthLabel} · Phòng ${selectedInvoice.roomNumber}</h2>
                    <div class="btn-row no-print">
                        <span class="badge ${selectedInvoice.statusCss}">${selectedInvoice.statusLabel}</span>
                        <c:if test="${not selectedInvoice.paid}">
                            <a class="btn btn-sm btn-primary"
                               data-confirm="Ghi nhận đã thanh toán hóa đơn này?"
                               href="${ctx}/admin/invoices?action=paid&id=${selectedInvoice.id}">Thu tiền</a>
                            <a class="btn btn-sm btn-outline"
                               href="${ctx}/admin/invoices?action=form&id=${selectedInvoice.id}">Sửa</a>
                            <a class="btn btn-sm btn-danger"
                               data-confirm="Bạn có chắc muốn xóa hóa đơn này?"
                               href="${ctx}/admin/invoices?action=delete&id=${selectedInvoice.id}">Xóa</a>
                        </c:if>
                        <c:if test="${selectedInvoice.paid}">
                            <a class="btn btn-sm btn-outline"
                               data-confirm="Chuyển hóa đơn về trạng thái chưa thanh toán?"
                               href="${ctx}/admin/invoices?action=unpaid&id=${selectedInvoice.id}">Hoàn tác</a>
                        </c:if>
                        <button class="btn btn-sm btn-outline" type="button" data-print>🖨 In</button>
                        <a class="btn btn-sm btn-outline" href="${ctx}/admin/invoices">Đóng</a>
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
                                <b><fmt:formatDate value="${selectedInvoice.createdAt}"
                                                   pattern="dd/MM/yyyy HH:mm" /></b></div>
                            <div class="kv"><span>Mã hóa đơn</span><b>#${selectedInvoice.id}</b></div>
                            <div class="kv"><span>Thanh toán lúc</span>
                                <b><c:choose><c:when test="${not empty selectedInvoice.paidAt}">
                                    <fmt:formatDate value="${selectedInvoice.paidAt}" pattern="dd/MM/yyyy HH:mm" />
                                </c:when><c:otherwise>—</c:otherwise></c:choose></b></div>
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
                    <c:if test="${not empty selectedInvoice.otherNote}">
                        <p class="invoice-note">Ghi chú: <c:out value="${selectedInvoice.otherNote}" /></p>
                    </c:if>
                </div>
            </div>
        </c:if>

        <div class="card">
            <div class="table-wrap">
                <table class="table">
                    <thead>
                        <tr>
                            <th>Kỳ</th>
                            <th>Phòng</th>
                            <th>Người thuê</th>
                            <th class="num">Tiền phòng</th>
                            <th class="num">Điện</th>
                            <th class="num">Nước</th>
                            <th class="num">Tổng cộng</th>
                            <th>Trạng thái</th>
                            <th>Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="item" items="${invoices}">
                            <tr>
                                <td><b>${item.monthLabel}</b></td>
                                <td>${item.roomNumber}</td>
                                <td><c:out value="${item.tenantName}" /></td>
                                <td class="num"><fmt:formatNumber value="${item.roomFee}"
                                        type="number" maxFractionDigits="0" /></td>
                                <td class="num"><fmt:formatNumber value="${item.electricAmount}"
                                        type="number" maxFractionDigits="0" /></td>
                                <td class="num"><fmt:formatNumber value="${item.waterAmount}"
                                        type="number" maxFractionDigits="0" /></td>
                                <td class="num money"><fmt:formatNumber value="${item.totalAmount}"
                                        type="number" maxFractionDigits="0" /> đ</td>
                                <td><span class="badge ${item.statusCss}">${item.statusLabel}</span></td>
                                <td>
                                    <div class="actions">
                                        <a class="btn btn-sm btn-outline"
                                           href="${ctx}/admin/invoices?action=detail&id=${item.id}">Chi tiết</a>
                                        <c:if test="${not item.paid}">
                                            <a class="btn btn-sm btn-outline"
                                               href="${ctx}/admin/invoices?action=form&id=${item.id}">Sửa</a>
                                            <a class="btn btn-sm btn-primary"
                                               data-confirm="Ghi nhận đã thanh toán hóa đơn ${item.monthLabel}?"
                                               href="${ctx}/admin/invoices?action=paid&id=${item.id}">Thu tiền</a>
                                        </c:if>
                                        <c:if test="${item.paid}">
                                            <a class="btn btn-sm btn-outline"
                                               data-confirm="Chuyển hóa đơn về chưa thanh toán?"
                                               href="${ctx}/admin/invoices?action=unpaid&id=${item.id}">Hoàn tác</a>
                                        </c:if>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
            <c:if test="${empty invoices}">
                <div class="empty-state">
                    <div class="icon">🧾</div>
                    <h3>Chưa có hóa đơn phù hợp</h3>
                    <p>Tạo hóa đơn mới cho hợp đồng đang hiệu lực.</p>
                </div>
            </c:if>
        </div>

        <c:if test="${totalPages > 1}">
            <div class="pagination">
                <c:forEach begin="1" end="${totalPages}" var="i">
                    <c:url var="pageUrl" value="/admin/invoices">
                        <c:param name="month" value="${month}" />
                        <c:param name="status" value="${status}" />
                        <c:param name="q" value="${q}" />
                        <c:param name="page" value="${i}" />
                    </c:url>
                    <c:choose>
                        <c:when test="${i == page}"><span class="current">${i}</span></c:when>
                        <c:otherwise><a href="${pageUrl}">${i}</a></c:otherwise>
                    </c:choose>
                </c:forEach>
            </div>
        </c:if>
    </section>
</div>

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />




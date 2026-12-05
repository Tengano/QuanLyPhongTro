<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="Hợp đồng của tôi - KN" scope="request" />
<fmt:setLocale value="vi_VN" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="container">
    <div class="page-head">
        <h1>Hợp đồng của tôi</h1>
        <p>Thông tin hợp đồng đang hiệu lực và lịch sử thuê phòng.</p>
    </div>

    <c:if test="${not empty activeContract}">
        <div class="card">
            <div class="card-head">
                <h2>Hợp đồng đang hiệu lực</h2>
                <span class="badge active">${activeContract.statusLabel}</span>
            </div>
            <div class="card-body">
                <div class="form-grid">
                    <div>
                        <div class="kv"><span>Số phòng</span><b>${activeContract.roomNumber}</b></div>
                        <div class="kv"><span>Ngày bắt đầu</span>
                            <b><fmt:formatDate value="${activeContract.startDate}" pattern="dd/MM/yyyy" /></b></div>
                        <div class="kv"><span>Ngày kết thúc</span>
                            <b><fmt:formatDate value="${activeContract.endDate}" pattern="dd/MM/yyyy" /></b></div>
                    </div>
                    <div>
                        <div class="kv"><span>Tiền thuê hằng tháng</span>
                            <b class="money"><fmt:formatNumber value="${activeContract.monthlyRent}"
                                    type="number" maxFractionDigits="0" /> đ</b></div>
                        <div class="kv"><span>Tiền cọc</span>
                            <b><fmt:formatNumber value="${activeContract.deposit}" type="number"
                                    maxFractionDigits="0" /> đ</b></div>
                        <div class="kv"><span>Mã hợp đồng</span><b>#${activeContract.id}</b></div>
                    </div>
                </div>
                <c:if test="${not empty activeContract.note}">
                    <div class="note-box mt-2"><c:out value="${activeContract.note}" /></div>
                </c:if>
            </div>
        </div>
    </c:if>

    <div class="card">
        <div class="card-head">
            <h2>Lịch sử hợp đồng</h2>
            <span class="chip">${fn:length(contracts)} hợp đồng</span>
        </div>
        <div class="card-body">
            <c:choose>
                <c:when test="${empty contracts}">
                    <div class="empty-state">
                        <div class="icon">📄</div>
                        <h3>Chưa có hợp đồng</h3>
                        <p>Bạn chưa có hợp đồng thuê phòng nào trong hệ thống.</p>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="table">
                            <thead>
                                <tr>
                                    <th>Mã</th>
                                    <th>Phòng</th>
                                    <th>Bắt đầu</th>
                                    <th>Kết thúc</th>
                                    <th class="num">Tiền thuê</th>
                                    <th class="num">Tiền cọc</th>
                                    <th>Trạng thái</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="item" items="${contracts}">
                                    <tr>
                                        <td>#${item.id}</td>
                                        <td><b>${item.roomNumber}</b></td>
                                        <td><fmt:formatDate value="${item.startDate}" pattern="dd/MM/yyyy" /></td>
                                        <td><fmt:formatDate value="${item.endDate}" pattern="dd/MM/yyyy" /></td>
                                        <td class="num"><fmt:formatNumber value="${item.monthlyRent}"
                                                type="number" maxFractionDigits="0" /> đ</td>
                                        <td class="num"><fmt:formatNumber value="${item.deposit}"
                                                type="number" maxFractionDigits="0" /> đ</td>
                                        <td><span class="badge ${item.statusCss}">${item.statusLabel}</span></td>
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

<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="Bảng giá dịch vụ - KN" scope="request" />
<fmt:setLocale value="vi_VN" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="admin-layout container">
    <jsp:include page="/WEB-INF/views/layout/thanh-ben-quan-tri.jsp" />

    <section class="admin-main">
        <div class="admin-head">
            <div>
                <h1>Bảng giá dịch vụ</h1>
                <p>Đơn giá điện, nước và các khoản phí áp dụng khi lập hóa đơn.</p>
            </div>
            <a class="btn btn-primary no-print" href="${ctx}/admin/services?action=form">+ Thêm dịch vụ</a>
        </div>

        <div class="card">
            <div class="table-wrap">
                <table class="table">
                    <thead>
                        <tr>
                            <th>Dịch vụ</th>
                            <th>Đơn vị</th>
                            <th class="num">Đơn giá</th>
                            <th>Mô tả</th>
                            <th>Trạng thái</th>
                            <th>Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="item" items="${services}">
                            <tr>
                                <td><b><c:out value="${item.name}" /></b>
                                    <div class="small muted">#${item.id}</div></td>
                                <td>${item.unit}</td>
                                <td class="num money"><fmt:formatNumber value="${item.unitPrice}"
                                        type="number" maxFractionDigits="0" /> đ</td>
                                <td class="small"><c:out value="${item.description}" /></td>
                                <td>
                                    <span class="badge ${item.active ? 'available' : 'ended'}">
                                        ${item.statusLabel}
                                    </span>
                                </td>
                                <td>
                                    <div class="actions">
                                        <a class="btn btn-sm btn-outline"
                                           href="${ctx}/admin/services?action=form&id=${item.id}">Sửa</a>
                                        <a class="btn btn-sm btn-outline"
                                           href="${ctx}/admin/services?action=toggle&id=${item.id}">
                                            ${item.active ? 'Ngừng áp dụng' : 'Áp dụng lại'}
                                        </a>
                                        <a class="btn btn-sm btn-danger"
                                           data-confirm="Xóa dịch vụ ${item.name}?"
                                           href="${ctx}/admin/services?action=delete&id=${item.id}">Xóa</a>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty services}">
                            <tr>
                                <td colspan="6">
                                    <div class="empty-state">
                                        <div class="icon">⚡</div>
                                        <h3>Chưa có dịch vụ</h3>
                                        <p>Thêm dịch vụ điện, nước để tính hóa đơn.</p>
                                    </div>
                                </td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>

        <div class="note-box mt-2">
            Đơn giá dịch vụ được dùng làm giá trị gợi ý khi tạo hóa đơn. Hóa đơn đã lập vẫn giữ
            đơn giá tại thời điểm lập nên việc điều chỉnh giá không làm thay đổi hóa đơn cũ.
        </div>
    </section>
</div>

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />

<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="editing" value="${service.id > 0}" />
<c:set var="pageTitle" value="${editing ? 'Sửa dịch vụ' : 'Thêm dịch vụ'} - KN"
       scope="request" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="admin-layout container">
    <jsp:include page="/WEB-INF/views/layout/thanh-ben-quan-tri.jsp" />

    <section class="admin-main">
        <div class="admin-head">
            <div>
                <h1>${editing ? 'Sửa dịch vụ' : 'Thêm dịch vụ'}</h1>
                <p>Cấu hình đơn giá dùng để tính hóa đơn hằng tháng.</p>
            </div>
            <a class="btn btn-outline" href="${ctx}/admin/services">← Bảng giá dịch vụ</a>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error">
                <span>!</span><span><c:out value="${error}" /></span>
            </div>
        </c:if>

        <div class="card">
            <div class="card-head"><h2>Thông tin dịch vụ</h2></div>
            <div class="card-body">
                <form method="post" action="${ctx}/admin/services">
                    <input type="hidden" name="id" value="${service.id}">
                    <div class="form-grid">
                        <div>
                            <label for="name">Tên dịch vụ *</label>
                            <input type="text" id="name" name="name" required
                                   value="<c:out value='${service.name}' />"
                                   placeholder="Ví dụ: Điện sinh hoạt">
                        </div>
                        <div>
                            <label for="unit">Đơn vị tính *</label>
                            <input type="text" id="unit" name="unit" required
                                   value="<c:out value='${service.unit}' />"
                                   placeholder="kWh, m³, tháng...">
                        </div>
                        <div>
                            <label for="unitPrice">Đơn giá (đ) *</label>
                            <input type="number" id="unitPrice" name="unitPrice" min="0" step="100" required
                                   value="${service.unitPrice}">
                        </div>
                        <div>
                            <label for="active">Trạng thái</label>
                            <select id="active" name="active">
                                <option value="1" ${service.active ? 'selected' : ''}>Đang áp dụng</option>
                                <option value="0" ${service.active ? '' : 'selected'}>Ngừng áp dụng</option>
                            </select>
                        </div>
                        <div class="full">
                            <label for="description">Mô tả</label>
                            <textarea id="description" name="description"
                                      placeholder="Cách tính, ghi chú..."><c:out value="${service.description}" /></textarea>
                        </div>
                    </div>
                    <div class="form-actions">
                        <a class="btn btn-outline" href="${ctx}/admin/services">Hủy</a>
                        <button class="btn btn-primary" type="submit">Lưu dịch vụ</button>
                    </div>
                </form>
            </div>
        </div>
    </section>
</div>

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />

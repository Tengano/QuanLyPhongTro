<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="editing" value="${room.id > 0}" />
<c:set var="pageTitle" value="${editing ? 'Sửa phòng trọ' : 'Thêm phòng trọ'} - KN"
       scope="request" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="admin-layout container">
    <jsp:include page="/WEB-INF/views/layout/thanh-ben-quan-tri.jsp" />

    <section class="admin-main">
        <div class="admin-head">
            <div>
                <h1>${editing ? 'Sửa phòng' : 'Thêm phòng mới'}</h1>
                <p>${editing ? 'Cập nhật thông tin phòng trọ.' : 'Nhập thông tin phòng trọ cần cho thuê.'}</p>
            </div>
            <a class="btn btn-outline" href="${ctx}/admin/rooms">← Danh sách phòng</a>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error">
                <span>!</span><span><c:out value="${error}" /></span>
            </div>
        </c:if>

        <div class="card">
            <div class="card-head"><h2>Thông tin phòng</h2></div>
            <div class="card-body">
                <form method="post" action="${ctx}/admin/rooms">
                    <input type="hidden" name="id" value="${room.id}">
                    <div class="form-grid">
                        <div>
                            <label for="roomNumber">Số phòng *</label>
                            <input type="text" id="roomNumber" name="roomNumber" required maxlength="20"
                                   value="<c:out value='${room.roomNumber}' />" placeholder="Ví dụ: P101">
                            <div class="form-hint">Chỉ gồm chữ, số và dấu gạch ngang.</div>
                        </div>
                        <div>
                            <label for="floor">Tầng *</label>
                            <input type="number" id="floor" name="floor" min="1" required
                                   value="${room.floor}">
                        </div>
                        <div>
                            <label for="area">Diện tích (m²) *</label>
                            <input type="number" id="area" name="area" min="1" step="0.5" required
                                   value="${room.area}">
                        </div>
                        <div>
                            <label for="price">Giá thuê (đ/tháng) *</label>
                            <input type="number" id="price" name="price" min="0" step="50000" required
                                   value="${room.price}">
                        </div>
                        <div>
                            <label for="status">Trạng thái</label>
                            <c:choose>
                                <c:when test="${room.occupied}">
                                    <input type="text" id="status" value="Đã thuê (theo hợp đồng)" readonly>
                                    <input type="hidden" name="status" value="DA_THUE">
                                    <div class="form-hint">Kết thúc hợp đồng để thay đổi trạng thái phòng.</div>
                                </c:when>
                                <c:otherwise>
                                    <select id="status" name="status">
                                        <option value="CON_TRONG" ${room.status == 'CON_TRONG' ? 'selected' : ''}>Còn trống</option>
                                        <option value="BAO_TRI" ${room.status == 'BAO_TRI' ? 'selected' : ''}>Đang bảo trì</option>
                                    </select>
                                </c:otherwise>
                            </c:choose>
                        </div>
                        <div>
                            <label for="image">Ảnh phòng</label>
                            <input type="text" id="image" name="image"
                                   value="<c:out value='${room.image}' />"
                                   placeholder="assets/images/phong-1.svg">
                            <div class="form-hint">Đường dẫn tương đối trong thư mục webapp.</div>
                        </div>
                        <div class="full">
                            <label for="description">Mô tả</label>
                            <textarea id="description" name="description"
                                      placeholder="Tiện ích, nội thất, quy định..."><c:out value="${room.description}" /></textarea>
                        </div>
                    </div>
                    <div class="form-actions">
                        <a class="btn btn-outline" href="${ctx}/admin/rooms">Hủy</a>
                        <button class="btn btn-primary" type="submit">Lưu phòng</button>
                    </div>
                </form>
            </div>
        </div>
    </section>
</div>

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />

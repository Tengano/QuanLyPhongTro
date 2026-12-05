<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="editing" value="${tenant.id > 0}" />
<c:set var="pageTitle" value="${editing ? 'Sửa người thuê' : 'Thêm người thuê'} - KN"
       scope="request" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="admin-layout container">
    <jsp:include page="/WEB-INF/views/layout/thanh-ben-quan-tri.jsp" />

    <section class="admin-main">
        <div class="admin-head">
            <div>
                <h1>${editing ? 'Sửa người thuê' : 'Thêm người thuê'}</h1>
                <p>${editing ? 'Cập nhật thông tin và trạng thái tài khoản.' : 'Tạo tài khoản cho khách thuê phòng.'}</p>
            </div>
            <a class="btn btn-outline" href="${ctx}/admin/tenants">← Danh sách người thuê</a>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error">
                <span>!</span><span><c:out value="${error}" /></span>
            </div>
        </c:if>

        <div class="card">
            <div class="card-head"><h2>Tài khoản người thuê</h2></div>
            <div class="card-body">
                <form method="post" action="${ctx}/admin/tenants">
                    <input type="hidden" name="id" value="${tenant.id}">
                    <div class="form-grid">
                        <div>
                            <label for="username">Tên đăng nhập ${editing ? '' : '*'}</label>
                            <input type="text" id="username" name="username" maxlength="50"
                                   value="<c:out value='${tenant.username}' />"
                                   ${editing ? 'readonly' : 'required'} placeholder="4-50 ký tự">
                            <c:if test="${not editing}">
                                <div class="form-hint">Chỉ gồm chữ, số và dấu gạch dưới.</div>
                            </c:if>
                        </div>
                        <div>
                            <label for="fullName">Họ và tên *</label>
                            <input type="text" id="fullName" name="fullName" required
                                   value="<c:out value='${tenant.fullName}' />">
                        </div>
                        <div>
                            <label for="phone">Số điện thoại</label>
                            <input type="text" id="phone" name="phone"
                                   value="<c:out value='${tenant.phone}' />">
                        </div>
                        <div>
                            <label for="email">Địa chỉ email</label>
                            <input type="email" id="email" name="email"
                                   value="<c:out value='${tenant.email}' />">
                        </div>
                        <div class="full">
                            <label for="address">Địa chỉ</label>
                            <input type="text" id="address" name="address"
                                   value="<c:out value='${tenant.address}' />">
                        </div>
                        <div>
                            <label for="password">Mật khẩu ${editing ? '(để trống nếu không đổi)' : '*'}</label>
                            <input type="password" id="password" name="password" minlength="6"
                                   ${editing ? '' : 'required'} placeholder="Ít nhất 6 ký tự">
                        </div>
                        <div>
                            <label for="status">Trạng thái tài khoản</label>
                            <select id="status" name="status">
                                <option value="1" ${tenant.status ? 'selected' : ''}>Hoạt động</option>
                                <option value="0" ${tenant.status ? '' : 'selected'}>Khóa tài khoản</option>
                            </select>
                        </div>
                    </div>
                    <div class="form-actions">
                        <a class="btn btn-outline" href="${ctx}/admin/tenants">Hủy</a>
                        <button class="btn btn-primary" type="submit">Lưu người thuê</button>
                    </div>
                </form>
            </div>
        </div>
    </section>
</div>

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />

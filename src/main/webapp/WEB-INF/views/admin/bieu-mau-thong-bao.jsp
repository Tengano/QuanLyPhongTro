<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="editing" value="${post.id > 0}" />
<c:set var="pageTitle" value="${editing ? 'Sửa thông báo' : 'Đăng thông báo'} - KN"
       scope="request" />
<jsp:include page="/WEB-INF/views/layout/dau-trang.jsp" />

<div class="admin-layout container">
    <jsp:include page="/WEB-INF/views/layout/thanh-ben-quan-tri.jsp" />

    <section class="admin-main">
        <div class="admin-head">
            <div>
                <h1>${editing ? 'Sửa thông báo' : 'Đăng thông báo mới'}</h1>
                <p>Thông báo hiển thị trên trang chủ và mục “Thông báo” của website.</p>
            </div>
            <a class="btn btn-outline" href="${ctx}/admin/posts">← Danh sách thông báo</a>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error">
                <span>!</span><span><c:out value="${error}" /></span>
            </div>
        </c:if>

        <div class="card">
            <div class="card-head"><h2>Nội dung thông báo</h2></div>
            <div class="card-body">
                <form method="post" action="${ctx}/admin/posts">
                    <input type="hidden" name="id" value="${post.id}">
                    <div class="mb-2">
                        <label for="title">Tiêu đề *</label>
                        <input type="text" id="title" name="title" required maxlength="200"
                               value="<c:out value='${post.title}' />"
                               placeholder="Ví dụ: Thông báo thu tiền phòng tháng 12">
                    </div>
                    <div>
                        <label for="content">Nội dung *</label>
                        <textarea id="content" name="content" required style="min-height: 240px;"
                                  placeholder="Nội dung chi tiết..."><c:out value="${post.content}" /></textarea>
                    </div>
                    <div class="form-actions">
                        <a class="btn btn-outline" href="${ctx}/admin/posts">Hủy</a>
                        <button class="btn btn-primary" type="submit">Lưu thông báo</button>
                    </div>
                </form>
            </div>
        </div>
    </section>
</div>

<jsp:include page="/WEB-INF/views/layout/chan-trang.jsp" />

<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="adminPath" value="${pageContext.request.servletPath}" />
<aside class="sidebar">
    <div class="sidebar-title">Quản trị hệ thống</div>
    <nav class="sidebar-nav">
        <a class="${adminPath == '/admin/dashboard' ? 'active' : ''}" href="${ctx}/admin/dashboard">📊 Tổng quan</a>
        <a class="${fn:startsWith(adminPath, '/admin/rooms') ? 'active' : ''}" href="${ctx}/admin/rooms">🏠 Phòng trọ</a>
        <a class="${fn:startsWith(adminPath, '/admin/tenants') ? 'active' : ''}" href="${ctx}/admin/tenants">👥 Người thuê</a>
        <a class="${fn:startsWith(adminPath, '/admin/contracts') ? 'active' : ''}" href="${ctx}/admin/contracts">📄 Hợp đồng</a>
        <a class="${fn:startsWith(adminPath, '/admin/invoices') ? 'active' : ''}" href="${ctx}/admin/invoices">🧾 Hóa đơn</a>
        <a class="${fn:startsWith(adminPath, '/admin/services') ? 'active' : ''}" href="${ctx}/admin/services">⚡ Bảng giá</a>
        <a class="${fn:startsWith(adminPath, '/admin/requests') ? 'active' : ''}" href="${ctx}/admin/requests">💬 Yêu cầu</a>
        <a class="${fn:startsWith(adminPath, '/admin/posts') ? 'active' : ''}" href="${ctx}/admin/posts">📢 Thông báo</a>
    </nav>
    <div class="sidebar-foot">
        <a href="${ctx}/home">← Về trang chủ</a>
    </div>
</aside>

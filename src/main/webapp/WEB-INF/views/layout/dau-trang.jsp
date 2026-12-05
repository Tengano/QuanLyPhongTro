<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="servletPath" value="${pageContext.request.servletPath}" />
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${empty pageTitle ? 'KN - Quản lý phòng trọ' : pageTitle}" /></title>
    <link rel="stylesheet" href="${ctx}/assets/css/giao-dien.css">
</head>
<body>
<header class="site-header">
    <div class="container header-inner">
        <a class="brand" href="${ctx}/home">
            <span class="brand-icon">🏠</span>
            <span><b>KN</b></span>
        </a>
        <nav class="main-nav">
            <a href="${ctx}/home" class="${servletPath == '/home' ? 'active' : ''}">Trang chủ</a>
            <a href="${ctx}/rooms" class="${fn:startsWith(servletPath, '/rooms') ? 'active' : ''}">Phòng trọ</a>
            <a href="${ctx}/posts" class="${fn:startsWith(servletPath, '/posts') ? 'active' : ''}">Thông báo</a>
            <c:if test="${not empty sessionScope.currentUser}">
                <c:choose>
                    <c:when test="${sessionScope.currentUser.admin}">
                        <a href="${ctx}/admin/dashboard"
                           class="${fn:startsWith(servletPath, '/admin') ? 'active' : ''}">Quản trị</a>
                    </c:when>
                    <c:otherwise>
                        <a href="${ctx}/tenant/dashboard"
                           class="${fn:startsWith(servletPath, '/tenant') ? 'active' : ''}">Khu người thuê</a>
                    </c:otherwise>
                </c:choose>
            </c:if>
        </nav>
        <div class="header-user">
            <c:choose>
                <c:when test="${not empty sessionScope.currentUser}">
                    <a class="user-chip" href="${ctx}/profile" title="Hồ sơ cá nhân">
                        <span class="avatar">${fn:substring(sessionScope.currentUser.fullName, 0, 1)}</span>
                        <span class="user-name"><c:out value="${sessionScope.currentUser.fullName}" /></span>
                    </a>
                    <a class="btn btn-outline btn-sm" href="${ctx}/logout">Đăng xuất</a>
                </c:when>
                <c:otherwise>
                    <a class="btn btn-ghost btn-sm" href="${ctx}/login">Đăng nhập</a>
                    <a class="btn btn-primary btn-sm" href="${ctx}/register">Đăng ký</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</header>
<main class="site-main">
    <c:if test="${not empty sessionScope.flashSuccess}">
        <div class="container">
            <div class="alert alert-success">
                <span>✓</span>
                <span><c:out value="${sessionScope.flashSuccess}" /></span>
                <button type="button" class="alert-close" aria-label="Đóng">&times;</button>
            </div>
        </div>
        <c:remove var="flashSuccess" scope="session" />
    </c:if>
    <c:if test="${not empty sessionScope.flashError}">
        <div class="container">
            <div class="alert alert-error">
                <span>!</span>
                <span><c:out value="${sessionScope.flashError}" /></span>
                <button type="button" class="alert-close" aria-label="Đóng">&times;</button>
            </div>
        </div>
        <c:remove var="flashError" scope="session" />
    </c:if>

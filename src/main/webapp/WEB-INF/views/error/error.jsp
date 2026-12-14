<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- Normalize error code to strictly 404 or 500 --%>
<c:set var="rawCode" value="${not empty errorCode ? errorCode : (not empty param.code ? param.code : requestScope['javax.servlet.error.status_code'])}" />
<c:set var="displayCode" value="${rawCode == 500 || rawCode == '500' ? '500' : '404'}" />
<c:set var="pageTitle" value="Error ${displayCode}" scope="request" />
<c:set var="activeNav" value="explore" scope="request" />
<!DOCTYPE html>
<html lang="en">
<head>
  <%@ include file="/WEB-INF/fragments/head.jsp" %>
</head>
<body>
  <%@ include file="/WEB-INF/fragments/sidebar.jsp" %>
  <div class="app-shell-body">
    <%@ include file="/WEB-INF/fragments/header.jsp" %>

    <main class="app-main" style="display: flex; align-items: center; justify-content: center;">
      <div class="page-container" style="max-width: 620px;">
        <section class="card card-accent-top stack-lg" style="text-align: center; padding: 48px 36px;">
          <!-- Status Badge & Icon -->
          <div class="stack-sm" style="align-items: center;">
            <c:choose>
              <c:when test="${displayCode == '500'}">
                <div class="icon-box icon-box-error">
                  <span class="material-symbols-outlined" style="font-size: 36px;">dns</span>
                </div>
                <span class="badge badge-error">HTTP STATUS 500 &bull; SERVER ERROR</span>
              </c:when>
              <c:otherwise>
                <div class="icon-box icon-box-primary">
                  <span class="material-symbols-outlined" style="font-size: 36px;">explore_off</span>
                </div>
                <span class="badge badge-primary">HTTP STATUS 404 &bull; NOT FOUND</span>
              </c:otherwise>
            </c:choose>

            <!-- Big Status Code Display -->
            <div class="display-lg" style="font-size: 72px; line-height: 80px; color: var(--color-primary); margin-top: 4px;">
              <c:out value="${displayCode}" />
            </div>

            <c:choose>
              <c:when test="${displayCode == '500'}">
                <h1 class="headline-md">Something Went Wrong on Our End</h1>
                <p class="body-lg text-muted" style="max-width: 460px;">
                  We encountered an unexpected internal server error while processing your request. Please try again or return to the dashboard.
                </p>
              </c:when>
              <c:otherwise>
                <h1 class="headline-md">Page Not Found or Unavailable</h1>
                <p class="body-lg text-muted" style="max-width: 460px;">
                  The route you entered does not exist, has been moved, or you do not have permission to view it.
                </p>
              </c:otherwise>
            </c:choose>
          </div>

          <!-- Helpful Request Path Pill -->
          <div class="card-soft row-between row-wrap" style="text-align: left;">
            <div class="row">
              <span class="material-symbols-outlined icon-sm text-primary">info</span>
              <span class="body-sm text-muted">
                Status Code: <strong class="mono text-primary"><c:out value="${displayCode}" /></strong>
                <c:if test="${not empty requestUri}">
                  &bull; Path: <code class="mono"><c:out value="${requestUri}" /></code>
                </c:if>
              </span>
            </div>
            <span class="badge badge-neutral">Global Classroom Guard</span>
          </div>

          <!-- Action Buttons -->
          <div class="row" style="justify-content: center; flex-wrap: wrap; gap: var(--space-md);">
            <a class="btn btn-secondary btn-lg" href="javascript:history.back()">
              <span class="material-symbols-outlined icon-sm">arrow_back</span>
              <span>Go Back</span>
            </a>
            <a class="btn btn-primary btn-lg" href="<c:url value='/explore' />">
              <span class="material-symbols-outlined icon-sm">explore</span>
              <span>Back to Explore</span>
            </a>
            <c:if test="${empty sessionScope.currentUser}">
              <a class="btn btn-tonal btn-lg" href="<c:url value='/auth/login' />">
                <span class="material-symbols-outlined icon-sm">login</span>
                <span>Log In</span>
              </a>
            </c:if>
          </div>
        </section>
      </div>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

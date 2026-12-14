<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Course Completion Certificate" scope="request" />
<c:set var="activeNav" value="profile" scope="request" />
<!DOCTYPE html>
<html lang="en">
<head>
  <%@ include file="/WEB-INF/fragments/head.jsp" %>
</head>
<body>
  <%@ include file="/WEB-INF/fragments/sidebar.jsp" %>
  <div class="app-shell-body">
    <%@ include file="/WEB-INF/fragments/header.jsp" %>

    <main class="app-main">
      <div class="page-container">
        <div class="row-between row-wrap">
          <nav class="breadcrumbs">
            <a href="<c:url value='/profile/${certificate.userId}' />" class="row">
              <span class="material-symbols-outlined icon-sm">arrow_back</span>
              <span><c:out value="${certificate.userName}" />'s Profile</span>
            </a>
            <span>/</span>
            <span class="breadcrumbs-current">Certificate <c:out value="${certificate.certificateCode}" /></span>
          </nav>
          <div class="row">
            <button class="btn btn-primary btn-sm" type="button" onclick="window.print()">
              <span class="material-symbols-outlined icon-sm">print</span>
              <span>Print / Save PDF</span>
            </button>
          </div>
        </div>

        <!-- Formal Verifiable Certificate Card -->
        <section class="card stack-lg" style="border: 3px double var(--color-primary-container); padding: 48px 40px; text-align: center; max-width: 880px; margin: 0 auto;">
          <div class="stack-xs" style="align-items: center;">
            <span class="material-symbols-outlined text-primary" style="font-size: 54px;">workspace_premium</span>
            <span class="eyebrow">GLOBAL CLASSROOM &bull; VERIFIED CREDENTIAL</span>
            <h1 class="display-lg" style="font-size: 32px;">Certificate of Course Completion</h1>
          </div>

          <p class="body-lg text-muted">This certifies that</p>

          <h2 class="headline-lg text-primary" style="font-size: 28px;"><c:out value="${certificate.userName}" /></h2>

          <p class="body-lg text-muted">
            has successfully completed all required coursework and assessments for
          </p>

          <div class="stack-xs" style="align-items: center;">
            <h3 class="headline-md"><c:out value="${certificate.classroomName}" /></h3>
            <div class="row" style="justify-content: center;">
              <span class="badge badge-primary" style="font-size: 13px;">
                <span class="material-symbols-outlined icon-xs">military_tech</span>
                <span>Earned Badge: <c:out value="${certificate.badgeTitle}" /></span>
              </span>
            </div>
          </div>

          <div class="grid-3 card-soft" style="text-align: center; max-width: 680px; margin: 0 auto; width: 100%;">
            <div class="stack-xs">
              <span class="label-sm text-muted">COMPETENCY LEVEL</span>
              <strong class="title-md"><c:out value="${empty certificate.classroomLevel ? 'BEGINNER' : certificate.classroomLevel}" /></strong>
            </div>
            <div class="stack-xs">
              <span class="label-sm text-muted">FINAL SCORE</span>
              <strong class="title-md text-secondary"><c:out value="${certificate.earnedMark}" /> / <c:out value="${certificate.totalMark}" /> pts</strong>
            </div>
            <div class="stack-xs">
              <span class="label-sm text-muted">CREDENTIAL ID</span>
              <strong class="title-md mono text-primary"><c:out value="${certificate.certificateCode}" /></strong>
            </div>
          </div>

          <div class="row-between row-wrap" style="padding-top: 24px; border-top: 1px solid var(--color-border-subtle); max-width: 680px; margin: 0 auto; width: 100%;">
            <div style="text-align: left;">
              <div class="label-sm text-muted">CERTIFIED BY OWNER TEACHER</div>
              <strong class="title-lg"><c:out value="${certificate.ownerName}" /></strong>
            </div>
            <div style="text-align: right;">
              <div class="label-sm text-muted">ISSUE DATE</div>
              <strong class="title-md"><c:out value="${certificate.completedAt}" /></strong>
            </div>
          </div>
        </section>
      </div>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

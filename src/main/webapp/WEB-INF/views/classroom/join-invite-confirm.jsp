<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Confirm Join Classroom" scope="request" />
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

    <main class="app-main">
      <!-- Dimmed Background Context -->
      <div class="page-container backdrop-preview" aria-hidden="true">
        <div class="card">
          <span class="eyebrow">Classroom Invitation</span>
          <h2 class="headline-lg">Explore Global Classrooms</h2>
        </div>
        <div class="grid-3">
          <div class="card"><div class="course-thumb course-thumb-indigo"></div></div>
          <div class="card"><div class="course-thumb course-thumb-emerald"></div></div>
          <div class="card"><div class="course-thumb course-thumb-amber"></div></div>
        </div>
      </div>

      <!-- Focused Join Confirmation Modal -->
      <div class="modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="joinConfirmTitle">
        <form class="modal-dialog card-accent-top" method="post" action="<c:url value='/classrooms/invite/${inviteHash}' />">
          <div class="modal-header">
            <div class="row-md" style="align-items: flex-start;">
              <div class="icon-box icon-box-primary">
                <span class="material-symbols-outlined icon-lg">group_add</span>
              </div>
              <div class="stack-xs">
                <div class="row row-wrap">
                  <h1 id="joinConfirmTitle" class="headline-md">Join Classroom</h1>
                  <span class="badge badge-secondary">Free Invite</span>
                </div>
                <p class="body-md text-muted">
                  You have been invited to join this classroom. Confirm below to enroll as a student.
                </p>
              </div>
            </div>
            <a class="btn-icon btn-icon-round" href="<c:url value='/explore' />" aria-label="Close dialog">
              <span class="material-symbols-outlined">close</span>
            </a>
          </div>

          <div class="modal-body stack-md">
            <c:if test="${not empty errorMessage}">
              <div class="alert-banner alert-error">
                <span class="row"><span class="material-symbols-outlined icon-sm">error</span> <c:out value="${errorMessage}" /></span>
              </div>
            </c:if>

            <div class="card-soft stack-sm">
              <div class="row-between row-wrap">
                <h2 class="title-lg"><c:out value="${targetClassroom.className}" /></h2>
                <span class="badge badge-secondary">Free</span>
              </div>

              <c:if test="${not empty targetClassroom.description}">
                <p class="body-sm text-muted"><c:out value="${targetClassroom.description}" /></p>
              </c:if>

              <div class="row row-wrap body-sm text-muted" style="gap: 12px; padding-top: 4px;">
                <span class="row">
                  <span class="material-symbols-outlined icon-xs">co_present</span>
                  <span>Instructor: <strong><c:out value="${targetClassroom.ownerName}" /></strong></span>
                </span>
                <span class="row">
                  <span class="material-symbols-outlined icon-xs">group</span>
                  <span><c:out value="${targetClassroom.studentCount}" /> Student(s)</span>
                </span>
                <c:if test="${not empty targetClassroom.category}">
                  <span class="badge badge-neutral"><c:out value="${targetClassroom.category}" /></span>
                </c:if>
                <c:if test="${not empty targetClassroom.level}">
                  <span class="badge badge-neutral"><c:out value="${targetClassroom.level}" /></span>
                </c:if>
              </div>
            </div>

            <c:if test="${targetClassroom.banned}">
              <div class="alert-banner alert-error">
                <span class="row"><span class="material-symbols-outlined icon-sm">block</span> This classroom is currently suspended and cannot accept new students.</span>
              </div>
            </c:if>
            <c:if test="${!targetClassroom.banned && targetClassroom.enrollmentFull}">
              <div class="alert-banner alert-error">
                <span class="row"><span class="material-symbols-outlined icon-sm">group_off</span> This classroom has reached its maximum student capacity.</span>
              </div>
            </c:if>
            <c:if test="${!targetClassroom.banned && !targetClassroom.enrollmentFull && targetClassroom.enrollmentClosed}">
              <div class="alert-banner alert-error">
                <span class="row"><span class="material-symbols-outlined icon-sm">event_busy</span> Enrollment for this classroom has closed.</span>
              </div>
            </c:if>
          </div>

          <div class="modal-footer">
            <a class="btn btn-ghost" href="<c:url value='/explore' />">Cancel</a>
            <button id="confirmJoinBtn" class="btn btn-primary btn-lg" type="submit"
                    <c:if test="${targetClassroom.banned || targetClassroom.enrollmentFull || targetClassroom.enrollmentClosed}">disabled</c:if>>
              <span>Confirm &amp; Join</span>
              <span class="material-symbols-outlined icon-sm">login</span>
            </button>
          </div>
        </form>
      </div>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

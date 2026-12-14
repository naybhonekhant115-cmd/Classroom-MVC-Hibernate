<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="To Review - Teacher Grading" scope="request" />
<c:set var="activeNav" value="to-review" scope="request" />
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
          <div class="stack-xs">
            <div class="row">
              <h1 class="headline-lg">To Review</h1>
              <span class="badge badge-primary">
                <span class="material-symbols-outlined icon-xs">rate_review</span>
                <span><c:out value="${totalReviewCount}" /> Classwork Item(s)</span>
              </span>
            </div>
            <p class="body-md text-muted">
              Review student submissions, grade open-ended questions, and reveal manual quizzes across classrooms you teach.
            </p>
          </div>
          <a class="btn btn-secondary btn-sm" href="<c:url value='/classrooms/my' />">
            <span class="material-symbols-outlined icon-sm">school</span>
            <span>My Classrooms</span>
          </a>
        </div>

        <!-- Status Tabs + Classroom Filter Bar -->
        <div class="card row-between row-wrap" style="padding: 12px 16px; gap: 12px;">
          <div class="pill-group row-wrap">
            <c:url var="toReviewUrl" value="/to-review">
              <c:param name="status" value="TO_REVIEW" />
              <c:if test="${not empty selectedClassroomId}"><c:param name="classroomId" value="${selectedClassroomId}" /></c:if>
            </c:url>
            <c:url var="reviewedUrl" value="/to-review">
              <c:param name="status" value="REVIEWED" />
              <c:if test="${not empty selectedClassroomId}"><c:param name="classroomId" value="${selectedClassroomId}" /></c:if>
            </c:url>
            <c:url var="allReviewUrl" value="/to-review">
              <c:param name="status" value="ALL" />
              <c:if test="${not empty selectedClassroomId}"><c:param name="classroomId" value="${selectedClassroomId}" /></c:if>
            </c:url>

            <a class="filter-pill ${activeStatus == 'TO_REVIEW' ? 'is-active' : ''}" href="${toReviewUrl}">
              To Review (<c:out value="${toReviewCount}" />)
            </a>
            <a class="filter-pill ${activeStatus == 'REVIEWED' ? 'is-active' : ''}" href="${reviewedUrl}">
              Reviewed (<c:out value="${reviewedCount}" />)
            </a>
            <a class="filter-pill ${activeStatus == 'ALL' ? 'is-active' : ''}" href="${allReviewUrl}">
              All (<c:out value="${totalReviewCount}" />)
            </a>
          </div>

          <form method="get" action="<c:url value='/to-review' />" class="row" style="margin: 0; gap: 8px;">
            <input type="hidden" name="status" value="<c:out value='${activeStatus}' />" />
            <select name="classroomId" class="form-select" style="min-width: 220px; padding-top: 6px; padding-bottom: 6px;" onchange="this.form.submit()">
              <option value="">All Teaching Classrooms</option>
              <c:forEach var="tc" items="${teachingClassrooms}">
                <option value="${tc.id}" ${selectedClassroomId == tc.id ? 'selected' : ''}>
                  <c:out value="${tc.className}" />
                </option>
              </c:forEach>
            </select>
          </form>
        </div>

        <!-- Review Items List -->
        <c:choose>
          <c:when test="${not empty reviewItems}">
            <div class="stack-sm">
              <c:forEach var="item" items="${reviewItems}">
                <article class="card row-between row-wrap" style="padding: 14px 18px; gap: 12px;">
                  <div class="row-md" style="align-items: flex-start; flex: 1; min-width: 240px;">
                    <span class="icon-box ${item.itemType == 'QUIZ' ? 'icon-box-primary' : 'icon-box-secondary'}">
                      <span class="material-symbols-outlined icon-sm">
                        <c:choose>
                          <c:when test="${item.itemType == 'QUIZ'}">quiz</c:when>
                          <c:when test="${item.itemType == 'QUESTION'}">help</c:when>
                          <c:otherwise>assignment</c:otherwise>
                        </c:choose>
                      </span>
                    </span>
                    <div class="stack-xs">
                      <div class="row row-wrap" style="gap: 8px;">
                        <span class="badge ${item.itemType == 'QUIZ' ? 'badge-primary' : (item.itemType == 'QUESTION' ? 'badge-tertiary' : 'badge-secondary')}">
                          <c:out value="${item.itemType}" />
                        </span>
                        <span class="badge ${item.status == 'REVIEWED' ? 'badge-secondary' : 'badge-tertiary'}">
                          <c:out value="${item.status == 'REVIEWED' ? 'REVIEWED' : 'TO REVIEW'}" />
                        </span>
                        <span class="badge badge-neutral"><c:out value="${item.classroomName}" /></span>
                        <span class="badge badge-neutral"><c:out value="${item.maxScore}" /> pts</span>
                      </div>
                      <h3 class="title-md"><c:out value="${item.title}" /></h3>
                      <div class="row row-wrap body-sm text-muted" style="gap: 14px;">
                        <span><strong><c:out value="${item.turnedInCount}" /></strong> turned in</span>
                        <span><strong><c:out value="${item.assignedCount}" /></strong> assigned</span>
                        <span><strong><c:out value="${item.gradedCount}" /></strong> graded</span>
                        <c:if test="${item.pendingCount > 0}">
                          <span class="text-error" style="font-weight: 600;">
                            <c:out value="${item.pendingCount}" /> waiting review
                          </span>
                        </c:if>
                        <c:if test="${not empty item.dueDate}">
                          <span>Due <c:out value="${item.dueDate}" /></span>
                        </c:if>
                      </div>
                    </div>
                  </div>
                  <a class="btn ${item.pendingCount > 0 ? 'btn-primary' : 'btn-tonal'} btn-sm" href="<c:url value='${item.linkUrl}' />">
                    <span><c:out value="${item.pendingCount > 0 ? 'Review & Grade' : 'Open'}" /></span>
                    <span class="material-symbols-outlined icon-xs">arrow_forward</span>
                  </a>
                </article>
              </c:forEach>
            </div>
          </c:when>
          <c:otherwise>
            <section class="card stack-sm" style="text-align: center; padding: 48px 24px;">
              <span class="material-symbols-outlined text-secondary" style="font-size: 46px;">task_alt</span>
              <h2 class="headline-sm">
                <c:out value="${activeStatus == 'REVIEWED' ? 'No reviewed classwork yet' : 'Nothing waiting to review'}" />
              </h2>
              <p class="body-md text-muted">
                <c:choose>
                  <c:when test="${activeStatus == 'REVIEWED'}">Items where all turned-in student work has been graded will appear here.</c:when>
                  <c:otherwise>Assignments, quizzes, and questions you create in teaching classrooms will appear here.</c:otherwise>
                </c:choose>
              </p>
            </section>
          </c:otherwise>
        </c:choose>
      </div>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

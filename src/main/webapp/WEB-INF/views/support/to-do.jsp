<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="To Do - Student Classwork" scope="request" />
<c:set var="activeNav" value="to-do" scope="request" />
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
              <h1 class="headline-lg">To Do</h1>
              <span class="badge badge-primary">
                <span class="material-symbols-outlined icon-xs">checklist</span>
                <span><c:out value="${totalTodoCount}" /> Classwork Item(s)</span>
              </span>
            </div>
            <p class="body-md text-muted">
              Track your assigned, missing, and completed assignments, quizzes, and questions across enrolled classrooms.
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
            <c:url var="assignedUrl" value="/to-do">
              <c:param name="status" value="ASSIGNED" />
              <c:if test="${not empty selectedClassroomId}"><c:param name="classroomId" value="${selectedClassroomId}" /></c:if>
            </c:url>
            <c:url var="missingUrl" value="/to-do">
              <c:param name="status" value="MISSING" />
              <c:if test="${not empty selectedClassroomId}"><c:param name="classroomId" value="${selectedClassroomId}" /></c:if>
            </c:url>
            <c:url var="doneUrl" value="/to-do">
              <c:param name="status" value="DONE" />
              <c:if test="${not empty selectedClassroomId}"><c:param name="classroomId" value="${selectedClassroomId}" /></c:if>
            </c:url>
            <c:url var="allUrl" value="/to-do">
              <c:param name="status" value="ALL" />
              <c:if test="${not empty selectedClassroomId}"><c:param name="classroomId" value="${selectedClassroomId}" /></c:if>
            </c:url>

            <a class="filter-pill ${activeStatus == 'ASSIGNED' ? 'is-active' : ''}" href="${assignedUrl}">
              Assigned (<c:out value="${assignedCount}" />)
            </a>
            <a class="filter-pill ${activeStatus == 'MISSING' ? 'is-active' : ''}" href="${missingUrl}">
              Missing (<c:out value="${missingCount}" />)
            </a>
            <a class="filter-pill ${activeStatus == 'DONE' ? 'is-active' : ''}" href="${doneUrl}">
              Done (<c:out value="${doneCount}" />)
            </a>
            <a class="filter-pill ${activeStatus == 'ALL' ? 'is-active' : ''}" href="${allUrl}">
              All (<c:out value="${totalTodoCount}" />)
            </a>
          </div>

          <form method="get" action="<c:url value='/to-do' />" class="row" style="margin: 0; gap: 8px;">
            <input type="hidden" name="status" value="<c:out value='${activeStatus}' />" />
            <select name="classroomId" class="form-select" style="min-width: 220px; padding-top: 6px; padding-bottom: 6px;" onchange="this.form.submit()">
              <option value="">All Enrolled Classrooms</option>
              <c:forEach var="ec" items="${enrolledClassrooms}">
                <option value="${ec.id}" ${selectedClassroomId == ec.id ? 'selected' : ''}>
                  <c:out value="${ec.className}" />
                </option>
              </c:forEach>
            </select>
          </form>
        </div>

        <!-- Items List -->
        <c:choose>
          <c:when test="${not empty todoItems}">
            <div class="stack-sm">
              <c:forEach var="item" items="${todoItems}">
                <article class="card row-between row-wrap" style="padding: 14px 18px; gap: 12px;">
                  <div class="row-md" style="align-items: flex-start; flex: 1; min-width: 240px;">
                    <span class="icon-box ${item.itemType == 'QUIZ' ? 'icon-box-primary' : (item.itemType == 'QUESTION' ? 'icon-box-secondary' : 'icon-box-primary')}">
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
                        <span class="badge ${item.status == 'DONE' ? 'badge-secondary' : (item.status == 'MISSING' ? 'badge-error' : 'badge-neutral')}">
                          <c:out value="${item.status}" />
                        </span>
                        <span class="badge badge-neutral"><c:out value="${item.classroomName}" /></span>
                        <span class="badge badge-neutral"><c:out value="${item.maxScore}" /> pts</span>
                      </div>
                      <h3 class="title-md"><c:out value="${item.title}" /></h3>
                      <div class="body-sm text-muted">
                        <c:if test="${not empty item.teacherName}">
                          <span>Teacher: <strong><c:out value="${item.teacherName}" /></strong></span> &bull;
                        </c:if>
                        <c:choose>
                          <c:when test="${item.status == 'DONE'}">
                            <span>Turned in <c:out value="${item.submittedAt}" /></span>
                            <c:if test="${item.graded && item.resultsVisible && item.score != null}">
                              &bull; <strong class="text-secondary">Score: <c:out value="${item.score}" /> / <c:out value="${item.maxScore}" /> pts</strong>
                            </c:if>
                          </c:when>
                          <c:when test="${not empty item.dueDate}">
                            <span class="${item.status == 'MISSING' ? 'text-error' : ''}" style="font-weight: 600;">
                              Due <c:out value="${item.dueDate}" />
                            </span>
                          </c:when>
                          <c:otherwise>
                            <span>No due date</span>
                          </c:otherwise>
                        </c:choose>
                      </div>
                    </div>
                  </div>
                  <a class="btn ${item.status == 'DONE' ? 'btn-tonal' : 'btn-primary'} btn-sm" href="<c:url value='${item.linkUrl}' />">
                    <span><c:out value="${item.status == 'DONE' ? 'View Work' : 'Open'}" /></span>
                    <span class="material-symbols-outlined icon-xs">arrow_forward</span>
                  </a>
                </article>
              </c:forEach>
            </div>
          </c:when>
          <c:otherwise>
            <section class="card stack-sm" style="text-align: center; padding: 48px 24px;">
              <span class="material-symbols-outlined text-secondary" style="font-size: 46px;">task_alt</span>
              <h2 class="headline-sm">No <c:out value="${activeStatus == 'ALL' ? '' : activeStatus.toLowerCase()}" /> work found</h2>
              <p class="body-md text-muted">
                <c:choose>
                  <c:when test="${activeStatus == 'MISSING'}">Great job! You have no missing assignments, quizzes, or questions.</c:when>
                  <c:when test="${activeStatus == 'DONE'}">Completed assignments, quizzes, and questions will appear here once submitted.</c:when>
                  <c:otherwise>You have no pending classwork assigned right now.</c:otherwise>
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

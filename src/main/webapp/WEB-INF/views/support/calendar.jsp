<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Calendar - Classwork Schedule" scope="request" />
<c:set var="activeNav" value="calendar" scope="request" />
<!DOCTYPE html>
<html lang="en">
<head>
  <%@ include file="/WEB-INF/fragments/head.jsp" %>
  <style>
    .calendar-week-grid {
      display: grid;
      grid-template-columns: repeat(7, minmax(0, 1fr));
      gap: 10px;
    }
    @media (max-width: 1180px) {
      .calendar-week-grid {
        grid-template-columns: repeat(4, minmax(0, 1fr));
      }
    }
    @media (max-width: 720px) {
      .calendar-week-grid {
        grid-template-columns: 1fr;
      }
    }
    .calendar-day-col {
      background: var(--color-surface);
      border: 1px solid var(--color-border-subtle);
      border-radius: var(--radius-lg, 14px);
      display: flex;
      flex-direction: column;
      min-height: 360px;
      overflow: hidden;
    }
    .calendar-day-col.is-today {
      border-color: var(--color-primary);
      box-shadow: 0 0 0 1px var(--color-primary-container);
    }
    .calendar-day-header {
      padding: 12px 10px;
      border-bottom: 1px solid var(--color-border-subtle);
      text-align: center;
      background: var(--color-surface-soft, #f8fafc);
    }
    .calendar-day-col.is-today .calendar-day-header {
      background: var(--color-primary-container);
    }
    .calendar-day-num {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      width: 32px;
      height: 32px;
      border-radius: 999px;
      font-weight: 700;
      font-size: 16px;
      margin-top: 4px;
    }
    .calendar-day-col.is-today .calendar-day-num {
      background: var(--color-primary);
      color: #fff;
    }
    .calendar-day-body {
      padding: 10px 8px;
      display: flex;
      flex-direction: column;
      gap: 8px;
      flex: 1;
    }
    .calendar-event-card {
      display: flex;
      flex-direction: column;
      gap: 4px;
      padding: 8px 10px;
      border-radius: 10px;
      border: 1px solid var(--color-border-subtle);
      border-left: 3px solid var(--color-primary);
      background: var(--color-surface-soft, #f8fafc);
      transition: transform 0.12s ease, box-shadow 0.12s ease;
    }
    .calendar-event-card:hover {
      transform: translateY(-1px);
      box-shadow: 0 4px 12px rgba(15, 23, 42, 0.08);
    }
    .calendar-event-card.is-missing {
      border-left-color: var(--color-error);
    }
    .calendar-event-card.is-done {
      border-left-color: var(--color-secondary);
    }
    .calendar-event-card.is-teacher {
      border-left-color: var(--color-tertiary, #7c3aed);
    }
  </style>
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
              <h1 class="headline-lg">Calendar</h1>
              <span class="badge badge-primary">
                <span class="material-symbols-outlined icon-xs">calendar_month</span>
                <span><c:out value="${weekEventCount}" /> Due This Week</span>
              </span>
            </div>
            <p class="body-md text-muted">
              Weekly schedule of assignments, quizzes, and questions across your teaching and enrolled classrooms.
            </p>
          </div>
          <a class="btn btn-secondary btn-sm" href="<c:url value='/to-do' />">
            <span class="material-symbols-outlined icon-sm">checklist</span>
            <span>Open To Do</span>
          </a>
        </div>

        <!-- Google Classroom Style Week Navigation + Class Filter -->
        <div class="card row-between row-wrap" style="padding: 12px 16px; gap: 12px;">
          <div class="row row-wrap" style="gap: 8px;">
            <c:url var="prevUrl" value="/calendar">
              <c:param name="week" value="${prevWeekIso}" />
              <c:if test="${not empty selectedClassroomId}"><c:param name="classroomId" value="${selectedClassroomId}" /></c:if>
            </c:url>
            <c:url var="todayUrl" value="/calendar">
              <c:param name="week" value="${todayIso}" />
              <c:if test="${not empty selectedClassroomId}"><c:param name="classroomId" value="${selectedClassroomId}" /></c:if>
            </c:url>
            <c:url var="nextUrl" value="/calendar">
              <c:param name="week" value="${nextWeekIso}" />
              <c:if test="${not empty selectedClassroomId}"><c:param name="classroomId" value="${selectedClassroomId}" /></c:if>
            </c:url>

            <a class="btn btn-tonal btn-sm" href="${prevUrl}" title="Previous week" aria-label="Previous week">
              <span class="material-symbols-outlined icon-sm">chevron_left</span>
            </a>
            <a class="btn btn-secondary btn-sm" href="${todayUrl}">Today</a>
            <a class="btn btn-tonal btn-sm" href="${nextUrl}" title="Next week" aria-label="Next week">
              <span class="material-symbols-outlined icon-sm">chevron_right</span>
            </a>
            <h2 class="title-lg" style="margin-left: 6px;"><c:out value="${weekRangeLabel}" /></h2>
          </div>

          <form method="get" action="<c:url value='/calendar' />" class="row" style="margin: 0; gap: 8px;">
            <input type="hidden" name="week" value="<c:out value='${currentWeekIso}' />" />
            <select name="classroomId" class="form-select" style="min-width: 220px; padding-top: 6px; padding-bottom: 6px;" onchange="this.form.submit()">
              <option value="">All Classes</option>
              <c:if test="${not empty teachingClassrooms}">
                <optgroup label="Teaching">
                  <c:forEach var="tc" items="${teachingClassrooms}">
                    <option value="${tc.id}" ${selectedClassroomId == tc.id ? 'selected' : ''}>
                      <c:out value="${tc.className}" />
                    </option>
                  </c:forEach>
                </optgroup>
              </c:if>
              <c:if test="${not empty enrolledClassrooms}">
                <optgroup label="Enrolled">
                  <c:forEach var="ec" items="${enrolledClassrooms}">
                    <option value="${ec.id}" ${selectedClassroomId == ec.id ? 'selected' : ''}>
                      <c:out value="${ec.className}" />
                    </option>
                  </c:forEach>
                </optgroup>
              </c:if>
            </select>
          </form>
        </div>

        <!-- 7-Day Weekly Grid -->
        <section class="calendar-week-grid" aria-label="Weekly schedule">
          <c:forEach var="day" items="${calendarDays}">
            <div class="calendar-day-col ${day.today ? 'is-today' : ''}">
              <div class="calendar-day-header">
                <div class="label-sm text-muted"><c:out value="${day.dayName}" /></div>
                <div class="calendar-day-num"><c:out value="${day.dayNumber}" /></div>
                <div class="label-sm text-subtle" style="font-size: 11px;"><c:out value="${day.monthShort}" /></div>
              </div>

              <div class="calendar-day-body">
                <c:choose>
                  <c:when test="${not empty day.events}">
                    <c:forEach var="ev" items="${day.events}">
                      <c:set var="evClass" value="" />
                      <c:choose>
                        <c:when test="${ev.role == 'TEACHER'}"><c:set var="evClass" value="is-teacher" /></c:when>
                        <c:when test="${ev.status == 'MISSING'}"><c:set var="evClass" value="is-missing" /></c:when>
                        <c:when test="${ev.status == 'DONE'}"><c:set var="evClass" value="is-done" /></c:when>
                      </c:choose>

                      <a class="calendar-event-card ${evClass}" href="<c:url value='${ev.linkUrl}' />">
                        <div class="row-between" style="gap: 4px;">
                          <span class="label-sm text-primary" style="font-size: 11px;"><c:out value="${ev.itemType}" /></span>
                          <span class="label-sm text-subtle" style="font-size: 11px;"><c:out value="${ev.dueTime}" /></span>
                        </div>
                        <strong class="label-md" style="line-height: 1.25;"><c:out value="${ev.title}" /></strong>
                        <span class="body-sm text-muted truncate" style="font-size: 12px;"><c:out value="${ev.classroomName}" /></span>
                        <div style="margin-top: 2px;">
                          <c:choose>
                            <c:when test="${ev.role == 'TEACHER'}">
                              <span class="badge badge-neutral" style="font-size: 10px; padding: 2px 6px;">
                                Teaching &bull; <c:out value="${ev.turnedInCount}" />/<c:out value="${ev.assignedCount}" />
                              </span>
                            </c:when>
                            <c:when test="${ev.status == 'DONE'}">
                              <span class="badge badge-secondary" style="font-size: 10px; padding: 2px 6px;">Done</span>
                            </c:when>
                            <c:when test="${ev.status == 'MISSING'}">
                              <span class="badge badge-error" style="font-size: 10px; padding: 2px 6px;">Missing</span>
                            </c:when>
                            <c:otherwise>
                              <span class="badge badge-primary" style="font-size: 10px; padding: 2px 6px;">Assigned</span>
                            </c:otherwise>
                          </c:choose>
                        </div>
                      </a>
                    </c:forEach>
                  </c:when>
                  <c:otherwise>
                    <div class="body-sm text-subtle" style="text-align: center; padding: 24px 6px; font-size: 12px;">
                      No due items
                    </div>
                  </c:otherwise>
                </c:choose>
              </div>
            </div>
          </c:forEach>
        </section>
      </div>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

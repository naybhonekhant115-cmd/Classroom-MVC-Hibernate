<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%-- Shared Classroom Workspace Hero & Sub-Navigation Tabs
     Expects: classroom (ClassroomModel), activeTab ('stream'|'materials'|'assignments'|'leaderboard'|'people') --%>
<c:set var="clsName" value="${not empty classroom.className ? classroom.className : 'Demo Classroom'}" />
<c:set var="clsDesc" value="${not empty classroom.description ? classroom.description : 'Classroom workspace for announcements, materials, assignments, and student standings.'}" />
<c:set var="clsCode" value="${not empty classroom.classCode ? classroom.classCode : 'DEMO01'}" />
<c:set var="clsId" value="${not empty classroom.id ? classroom.id : 'demo'}" />
<c:set var="isTeacher" value="${classroom.role == 'TEACHER' || (clsId == 'demo' && empty classroom.role)}" />
<c:set var="portPart" value="${(pageContext.request.serverPort == 80 || pageContext.request.serverPort == 443) ? '' : ':'.concat(pageContext.request.serverPort)}" />
<c:set var="inviteUrl" value="${pageContext.request.scheme}://${pageContext.request.serverName}${portPart}${pageContext.request.contextPath}/classrooms/invite/${classroom.inviteHash}" />

<div class="row-between row-wrap">
  <nav class="breadcrumbs" aria-label="Breadcrumb">
    <a href="<c:url value='/classrooms/my' />" class="row">
      <span class="material-symbols-outlined icon-sm">school</span>
      <span>My Classrooms</span>
    </a>
    <span class="material-symbols-outlined icon-xs">chevron_right</span>
    <span class="breadcrumbs-current"><c:out value="${clsName}" /></span>
    <c:choose>
      <c:when test="${isTeacher}">
        <span class="badge badge-primary">
          <span class="material-symbols-outlined icon-xs">shield_person</span>
          Teacher Mode
        </span>
      </c:when>
      <c:otherwise>
        <span class="badge badge-secondary">
          <span class="material-symbols-outlined icon-xs">person</span>
          Student Mode
        </span>
      </c:otherwise>
    </c:choose>
  </nav>

  <c:choose>
    <c:when test="${classroom.archived}">
      <span class="badge badge-tertiary">
        <span class="material-symbols-outlined icon-xs">archive</span>
        Archived Classroom
      </span>
    </c:when>
    <c:otherwise>
      <span class="badge badge-secondary">
        <span class="status-dot status-dot-secondary"></span>
        Active Classroom
      </span>
    </c:otherwise>
  </c:choose>
</div>

<section class="card ${not empty classroom.coverPhoto ? 'classroom-hero-cover' : 'card-accent-top'}"
         <c:if test="${not empty classroom.coverPhoto}">style="background-image: url('<c:url value='${classroom.coverPhoto}' />');"</c:if>>
  <div class="row-between row-wrap" style="align-items: flex-start;">
    <div class="stack-sm" style="flex: 1; min-width: 260px;">
      <c:set var="isClassroomOwner" value="${not empty sessionScope.currentUser && sessionScope.currentUser.id == classroom.ownerId}" />
      <div class="row">
        <h1 class="headline-lg"><c:out value="${clsName}" /></h1>
        <c:if test="${clsId != 'demo' && isClassroomOwner}">
          <a class="btn-icon" href="<c:url value='/classrooms/${clsId}/settings' />" title="Edit classroom details">
            <span class="material-symbols-outlined">edit</span>
          </a>
        </c:if>
      </div>
      <p class="body-lg text-muted"><c:out value="${clsDesc}" /></p>

      <div class="row row-wrap" style="padding-top: 4px;">
        <c:if test="${isTeacher}">
          <span class="badge badge-neutral">
            <span>Code:</span>
            <strong class="mono text-primary"><c:out value="${clsCode}" /></strong>
            <button type="button" data-copy="<c:out value='${clsCode}' />" title="Copy class code" style="display:inline-flex;">
              <span class="material-symbols-outlined icon-xs">content_copy</span>
            </button>
            <c:if test="${clsId != 'demo' && isClassroomOwner}">
              <form method="post" action="<c:url value='/classrooms/${clsId}/regenerate-code' />" style="display:inline-flex;margin:0;">
                <button type="submit" title="Reset / Regenerate Class Code (Invalidates old leaked code)" style="display:inline-flex;color:var(--color-primary);">
                  <span class="material-symbols-outlined icon-xs">sync</span>
                </button>
              </form>
            </c:if>
          </span>
        </c:if>
        <c:if test="${not empty classroom.ownerName}">
          <span class="badge badge-neutral">
            <span class="material-symbols-outlined icon-xs">co_present</span>
            <span>Instructor: <c:out value="${classroom.ownerName}" /></span>
          </span>
        </c:if>
        <span class="badge badge-neutral">
          <span class="material-symbols-outlined icon-xs">group</span>
          <span><c:out value="${not empty studentCount ? studentCount : 0}" /> Student(s)</span>
        </span>
        <c:choose>
          <c:when test="${classroom.pricingType == 'PAID' && classroom.tuitionFee > 0}">
            <span class="badge badge-primary">
              <span class="material-symbols-outlined icon-xs">payments</span>
              <span><fmt:formatNumber value="${classroom.tuitionFee}" type="number" groupingUsed="true" /> MMK</span>
            </span>
          </c:when>
          <c:otherwise>
            <span class="badge badge-secondary">
              <span>Free</span>
            </span>
          </c:otherwise>
        </c:choose>
        <c:if test="${classroom.archived}">
          <span class="badge badge-tertiary">
            <span class="material-symbols-outlined icon-xs">archive</span>
            <span>ARCHIVED</span>
          </span>
        </c:if>
        <c:if test="${classroom.ownerBanned}">
          <span class="badge badge-error">
            <span class="material-symbols-outlined icon-xs">gavel</span>
            <span>OWNER BANNED &bull; PRIVATE</span>
          </span>
        </c:if>
      </div>
    </div>

    <div class="row row-wrap">
      <c:if test="${clsId != 'demo' && isClassroomOwner && !classroom.archived}">
        <a class="btn btn-secondary" href="<c:url value='/classrooms/${clsId}/settings' />">
          <span class="material-symbols-outlined icon-sm">settings</span>
          <span>Settings</span>
        </a>
      </c:if>
      <c:if test="${isTeacher && !classroom.archived}">
        <c:if test="${clsId != 'demo' && not empty classroom.inviteHash}">
          <button class="btn btn-primary" type="button" data-copy="<c:out value='${inviteUrl}' />" title="Copy invite link for students">
            <span class="material-symbols-outlined icon-sm">link</span>
            <span>Invite with Link</span>
          </button>
        </c:if>
        <button class="btn btn-secondary" type="button" data-copy="<c:out value='${clsCode}' />" title="Copy class code">
          <span class="material-symbols-outlined icon-sm">content_copy</span>
          <span>Copy Code</span>
        </button>
      </c:if>
      <c:if test="${clsId != 'demo' && isClassroomOwner}">
        <c:choose>
          <c:when test="${classroom.archived}">
            <form method="post" action="<c:url value='/classrooms/${clsId}/restore' />" style="margin:0;">
              <button class="btn btn-primary" type="submit">
                <span class="material-symbols-outlined icon-sm">unarchive</span>
                <span>Restore Classroom</span>
              </button>
            </form>
          </c:when>
          <c:otherwise>
            <form method="post" action="<c:url value='/classrooms/${clsId}/archive' />" style="margin:0;" onsubmit="return confirm('Archive this classroom? It will be moved to Archive until restored.');">
              <button class="btn btn-tonal" type="submit" title="Archive classroom">
                <span class="material-symbols-outlined icon-sm">archive</span>
                <span>Archive</span>
              </button>
            </form>
          </c:otherwise>
        </c:choose>
      </c:if>
      <c:if test="${clsId != 'demo' && !isTeacher && !classroom.archived}">
        <form method="post" action="<c:url value='/classrooms/${clsId}/leave' />" style="margin:0;" onsubmit="return confirm('Are you sure you want to leave this classroom?');">
          <button class="btn btn-danger-soft" type="submit" title="Leave classroom">
            <span class="material-symbols-outlined icon-sm">logout</span>
            <span>Leave Classroom</span>
          </button>
        </form>
      </c:if>
    </div>
  </div>
</section>

<c:if test="${classroom.archived}">
  <div id="archivedReadOnlyBanner" data-classroom-archived="true" class="alert-banner" style="background: #fffbeb; border: 1px solid #fde68a; color: #92400e;">
    <span class="row body-sm">
      <span class="material-symbols-outlined icon-sm">archive</span>
      <span><strong>Archived Classroom (Read-Only):</strong> Members can view posts, materials, assignments, and grades, but creating, editing, commenting, and submitting are disabled.</span>
    </span>
  </div>
  <style>
    .app-main form[method="post"]:not([action$="/restore"]),
    .app-main form:not([method]):not([action$="/restore"]) {
      display: none !important;
    }
  </style>
  <script>
    (function () {
      var main = document.querySelector('main.app-main') || document.body;
      main.querySelectorAll('form').forEach(function (form) {
        var action = form.getAttribute('action') || '';
        var method = (form.getAttribute('method') || 'get').toLowerCase();
        if (method === 'get' || action.endsWith('/restore')) return;
        form.style.display = 'none';
        form.querySelectorAll('input, textarea, select, button').forEach(function (el) { el.disabled = true; });
      });
      main.querySelectorAll('[data-open-modal], [data-toggle-target], [onclick*="toggle("]').forEach(function (btn) {
        var txt = (btn.textContent || '').toLowerCase();
        if (txt.indexOf('comment') !== -1 || txt.indexOf('preview') !== -1) return;
        btn.style.display = 'none';
      });
    })();
  </script>
</c:if>

<c:if test="${classroom.ownerBanned}">
  <div class="alert-banner alert-error">
    <span class="row body-sm">
      <span class="material-symbols-outlined icon-sm">gavel</span>
      <span><strong>Owner Teacher Banned:</strong> The owner teacher of this classroom is currently banned, so this classroom is now set to <strong>Private</strong>.</span>
    </span>
  </div>
</c:if>

<nav class="nav-tabs" aria-label="Classroom sections">
  <a class="nav-tab ${activeTab == 'stream' ? 'is-active' : ''}" href="<c:url value='/classrooms/${clsId}/${isTeacher ? "stream" : "student"}' />">
    <span>Stream</span>
    <span class="badge ${activeTab == 'stream' ? 'badge-glass' : 'badge-neutral'}"><c:out value="${not empty streamTotalCount ? streamTotalCount : (not empty postsCount ? postsCount : 0)}" /></span>
  </a>
  <a class="nav-tab ${activeTab == 'materials' ? 'is-active' : ''}" href="<c:url value='/classrooms/${clsId}/materials' />">
    <span>Materials</span>
    <span class="badge ${activeTab == 'materials' ? 'badge-glass' : 'badge-neutral'}"><c:out value="${not empty materialsCount ? materialsCount : 0}" /></span>
  </a>
  <a class="nav-tab ${activeTab == 'assignments' ? 'is-active' : ''}" href="<c:url value='/classrooms/${clsId}/assignments' />">
    <span>Assignments</span>
    <span class="badge ${activeTab == 'assignments' ? 'badge-glass' : 'badge-neutral'}"><c:out value="${not empty assignmentsCount ? assignmentsCount : 0}" /></span>
  </a>
  <a class="nav-tab ${activeTab == 'quizzes' ? 'is-active' : ''}" href="<c:url value='/classrooms/${clsId}/quizzes' />">
    <span>Quizzes</span>
    <span class="badge ${activeTab == 'quizzes' ? 'badge-glass' : 'badge-neutral'}"><c:out value="${not empty quizzesCount ? quizzesCount : 0}" /></span>
  </a>
  <a class="nav-tab ${activeTab == 'questions' ? 'is-active' : ''}" href="<c:url value='/classrooms/${clsId}/questions' />">
    <span>Questions</span>
    <span class="badge ${activeTab == 'questions' ? 'badge-glass' : 'badge-neutral'}"><c:out value="${not empty questionsCount ? questionsCount : 0}" /></span>
  </a>
  <a class="nav-tab ${activeTab == 'leaderboard' ? 'is-active' : ''}" href="<c:url value='/classrooms/${clsId}/leaderboard' />">
    <span>Leaderboard</span>
  </a>
  <a class="nav-tab ${activeTab == 'people' ? 'is-active' : ''}" href="<c:url value='/classrooms/${clsId}/people' />">
    <span>People</span>
    <span class="badge ${activeTab == 'people' ? 'badge-glass' : 'badge-neutral'}"><c:out value="${not empty peopleCount ? peopleCount : 0}" /></span>
  </a>
</nav>

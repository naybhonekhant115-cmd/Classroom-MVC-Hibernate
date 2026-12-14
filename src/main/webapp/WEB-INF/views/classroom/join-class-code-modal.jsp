<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Join with Class Code" scope="request" />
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
          <span class="eyebrow">Cohort Directory</span>
          <h2 class="headline-lg">Explore Global Classrooms</h2>
        </div>
        <div class="grid-3">
          <div class="card"><div class="course-thumb course-thumb-indigo"></div></div>
          <div class="card"><div class="course-thumb course-thumb-emerald"></div></div>
          <div class="card"><div class="course-thumb course-thumb-amber"></div></div>
        </div>
      </div>

      <!-- Focused Join Modal -->
      <div class="modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="joinModalTitle">
        <form class="modal-dialog card-accent-top" method="post" action="<c:url value='/classrooms/join' />">
          <div class="modal-header">
            <div class="row-md" style="align-items: flex-start;">
              <div class="icon-box icon-box-primary">
                <span class="material-symbols-outlined icon-lg">vpn_key</span>
              </div>
              <div class="stack-xs">
                <div class="row">
                  <h1 id="joinModalTitle" class="headline-md">Join a Classroom</h1>
                  <span class="badge badge-primary">Invite Only</span>
                </div>
                <p class="body-md text-muted">
                  Enter the unique alphanumeric invite code provided by your instructor to unlock classroom access immediately.
                </p>
              </div>
            </div>
            <a class="btn-icon btn-icon-round" href="<c:url value='/explore' />" aria-label="Close dialog">
              <span class="material-symbols-outlined">close</span>
            </a>
          </div>

          <div class="modal-body">
            <c:if test="${not empty errorMessage}">
              <div class="alert-banner alert-error">
                <span class="row"><span class="material-symbols-outlined icon-sm">error</span> <c:out value="${errorMessage}" /></span>
              </div>
            </c:if>

            <div class="form-group">
              <div class="row-between">
                <label class="form-label" for="classCodeInput">Classroom Access Code <span class="text-error">*</span></label>
                <span id="charCounter" class="label-sm text-muted">0 / 12 CHARS</span>
              </div>
              <div class="code-input-wrap">
                <span class="material-symbols-outlined text-muted">tag</span>
                <input
                  id="classCodeInput"
                  name="classCode"
                  type="text"
                  maxlength="14"
                  autocomplete="off"
                  spellcheck="false"
                  required
                  class="code-input-field"
                  placeholder="e.g. X7K9P2"
                  value="<c:out value='${param.classCode}' />"
                />
                <button id="clearCodeBtn" class="btn-icon" type="button" title="Clear code">
                  <span class="material-symbols-outlined">cancel</span>
                </button>
              </div>
              <div class="row-between">
                <span class="body-sm text-muted row">
                  <span class="material-symbols-outlined icon-xs text-primary">info</span>
                  Codes are 6 to 12 characters and case-insensitive.
                </span>
                <span id="formatStatus" class="label-sm text-muted row">
                  <span class="material-symbols-outlined icon-xs">pending</span> Minimum 6 Characters
                </span>
              </div>
            </div>

            <div class="card-soft row" style="align-items: flex-start;">
              <span class="material-symbols-outlined text-muted">help_outline</span>
              <div class="stack-xs body-sm text-muted">
                <strong class="text-semibold" style="color: var(--color-on-surface);">Have an invite link instead?</strong>
                <span>You can open a teacher's invite link directly in your browser to join the classroom automatically.</span>
              </div>
            </div>
          </div>

          <div class="modal-footer">
            <a class="btn btn-ghost" href="<c:url value='/explore' />">Cancel</a>
            <button id="joinRoomBtn" class="btn btn-primary btn-lg" type="submit">
              <span>Join Now</span>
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

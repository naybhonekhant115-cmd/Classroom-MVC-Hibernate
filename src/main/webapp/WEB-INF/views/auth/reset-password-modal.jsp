<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Set New Password" scope="request" />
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
      <!-- Dimmed App Shell Backdrop -->
      <div class="page-container backdrop-preview" aria-hidden="true">
        <div class="card">
          <span class="eyebrow">Account Recovery</span>
          <h2 class="headline-lg">Global Classroom</h2>
        </div>
        <div class="grid-3">
          <div class="card"><div class="course-thumb course-thumb-indigo"></div></div>
          <div class="card"><div class="course-thumb course-thumb-emerald"></div></div>
          <div class="card"><div class="course-thumb course-thumb-violet"></div></div>
        </div>
      </div>

      <!-- Focused Reset Password Popup Modal -->
      <div class="modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="resetModalTitle">
        <form class="modal-dialog modal-dialog-auth card-accent-top" method="post" action="<c:url value='/auth/reset-password' />">
          <div class="modal-header">
            <div class="row-md" style="align-items: flex-start;">
              <div class="icon-box icon-box-primary">
                <span class="material-symbols-outlined icon-lg">key</span>
              </div>
              <div class="stack-xs">
                <span class="badge badge-secondary">
                  <span class="material-symbols-outlined icon-xs">verified</span>
                  OTP Verified
                </span>
                <h1 id="resetModalTitle" class="headline-md">Create New Password</h1>
                <p class="body-sm text-muted">
                  Choose a strong new password for <strong style="color: var(--color-on-surface);"><c:out value="${resetEmail}" /></strong>.
                </p>
              </div>
            </div>
            <a class="btn-icon btn-icon-round" href="<c:url value='/auth/login' />" aria-label="Close dialog">
              <span class="material-symbols-outlined">close</span>
            </a>
          </div>

          <div class="modal-body">
            <c:if test="${not empty errorMessage}">
              <div class="alert-banner alert-error">
                <span class="row body-sm">
                  <span class="material-symbols-outlined icon-sm">error</span>
                  <c:out value="${errorMessage}" />
                </span>
              </div>
            </c:if>

            <div class="form-group">
              <div class="row-between">
                <label class="form-label" for="resetNewPassword">New Password <span class="text-error">*</span></label>
                <span class="label-sm text-muted">8-25 characters</span>
              </div>
              <div style="position: relative;">
                <input
                  id="resetNewPassword"
                  name="newPassword"
                  type="password"
                  minlength="8"
                  maxlength="25"
                  required
                  autocomplete="new-password"
                  class="form-input"
                  style="padding-right: 40px;"
                  placeholder="Enter new password"
                />
                <button class="btn-icon input-action-right" type="button" data-toggle-password="resetNewPassword" aria-label="Toggle password visibility">
                  <span class="material-symbols-outlined icon-sm">visibility</span>
                </button>
              </div>
            </div>

            <div class="form-group">
              <label class="form-label" for="resetConfirmPassword">Confirm New Password <span class="text-error">*</span></label>
              <div style="position: relative;">
                <input
                  id="resetConfirmPassword"
                  name="confirmPassword"
                  type="password"
                  minlength="8"
                  maxlength="25"
                  required
                  autocomplete="new-password"
                  class="form-input"
                  style="padding-right: 40px;"
                  placeholder="Re-enter new password"
                />
                <button class="btn-icon input-action-right" type="button" data-toggle-password="resetConfirmPassword" aria-label="Toggle password visibility">
                  <span class="material-symbols-outlined icon-sm">visibility</span>
                </button>
              </div>
            </div>
          </div>

          <div class="modal-footer" style="flex-direction: column; align-items: stretch; gap: var(--space-md);">
            <button class="btn btn-primary btn-lg btn-block" type="submit" data-otp-loading="Saving Password...">
              <span>Save New Password</span>
              <span class="material-symbols-outlined icon-sm">check_circle</span>
            </button>
          </div>
        </form>
      </div>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

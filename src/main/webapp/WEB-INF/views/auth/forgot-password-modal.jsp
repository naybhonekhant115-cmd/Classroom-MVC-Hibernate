<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Forgot Password" scope="request" />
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

      <!-- Focused Forgot Password Popup Modal -->
      <div class="modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="forgotModalTitle">
        <form class="modal-dialog modal-dialog-auth card-accent-top" method="post" action="<c:url value='/auth/forgot-password' />">
          <div class="modal-header">
            <div class="row-md" style="align-items: flex-start;">
              <div class="icon-box icon-box-primary">
                <span class="material-symbols-outlined icon-lg">lock_reset</span>
              </div>
              <div class="stack-xs">
                <span class="auth-banner-chip">
                  <span class="material-symbols-outlined icon-xs">verified_user</span>
                  Email OTP Recovery
                </span>
                <h1 id="forgotModalTitle" class="headline-md">Forgot Password?</h1>
                <p class="body-sm text-muted">
                  Enter your registered email address and we'll send a 6-digit OTP code to reset your password.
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
              <label class="form-label" for="forgotEmail">Registered Email Address <span class="text-error">*</span></label>
              <div class="input-with-icon">
                <span class="material-symbols-outlined icon-sm">mail</span>
                <input
                  id="forgotEmail"
                  name="email"
                  type="email"
                  required
                  autocomplete="email"
                  class="form-input"
                  placeholder="you@example.com"
                  value="<c:out value='${enteredEmail}' />"
                />
              </div>
            </div>

            <div class="card-soft row" style="align-items: flex-start;">
              <span class="material-symbols-outlined icon-sm text-primary" style="margin-top: 2px;">mark_email_read</span>
              <div class="body-sm text-muted">
                After verifying the 6-digit OTP sent to your email, you will be able to create a new password.
              </div>
            </div>
          </div>

          <div class="modal-footer" style="flex-direction: column; align-items: stretch; gap: var(--space-md);">
            <button class="btn btn-primary btn-lg btn-block" type="submit" data-otp-loading="Sending Reset OTP...">
              <span>Send Reset OTP</span>
              <span class="material-symbols-outlined icon-sm">send</span>
            </button>

            <div class="row-between body-sm text-muted" style="justify-content: center; gap: 6px;">
              <span>Remembered your password?</span>
              <a class="label-md text-primary text-semibold" href="<c:url value='/auth/login' />">Back to Log In &rarr;</a>
            </div>
          </div>
        </form>
      </div>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

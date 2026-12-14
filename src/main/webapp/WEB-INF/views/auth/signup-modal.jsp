<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Sign Up" scope="request" />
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
          <span class="eyebrow">Global Directory</span>
          <h2 class="headline-lg">Explore Public Classrooms</h2>
        </div>
        <div class="grid-3">
          <div class="card"><div class="course-thumb course-thumb-indigo"></div></div>
          <div class="card"><div class="course-thumb course-thumb-emerald"></div></div>
          <div class="card"><div class="course-thumb course-thumb-amber"></div></div>
        </div>
      </div>

      <!-- Focused Sign Up Popup Modal (Maps to com.classroom.model.usermanagement.RegisterModel) -->
      <div class="modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="signupModalTitle">
        <form class="modal-dialog modal-dialog-auth card-accent-top" method="post" action="<c:url value='/auth/register' />">
          <div class="modal-header">
            <div class="row-md" style="align-items: flex-start;">
              <div class="icon-box icon-box-primary">
                <span class="material-symbols-outlined icon-lg">person_add</span>
              </div>
              <div class="stack-xs">
                <span class="auth-banner-chip">
                  <span class="material-symbols-outlined icon-xs">verified_user</span>
                  Email OTP Protected
                </span>
                <h1 id="signupModalTitle" class="headline-md">Create Your Account</h1>
                <p class="body-sm text-muted">
                  Join cohorts as a student or create your own classrooms as an instructor.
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
                <span class="row body-sm">
                  <span class="material-symbols-outlined icon-sm">error</span>
                  <c:out value="${errorMessage}" />
                </span>
              </div>
            </c:if>

            <!-- Full Name / Username (RegisterModel.userName: 4 to 25 chars) -->
            <div class="form-group">
              <div class="row-between">
                <label class="form-label" for="registerUserName">Full Name / Username <span class="text-error">*</span></label>
                <span class="label-sm text-muted">4-25 characters</span>
              </div>
              <div class="input-with-icon">
                <span class="material-symbols-outlined icon-sm">person</span>
                <input
                  id="registerUserName"
                  name="userName"
                  type="text"
                  minlength="4"
                  maxlength="25"
                  required
                  autocomplete="name"
                  class="form-input"
                  placeholder="e.g. Elena Rostova"
                  value="<c:out value='${registerModel.userName}' />"
                />
              </div>
            </div>

            <!-- Email Address (RegisterModel.email) -->
            <div class="form-group">
              <label class="form-label" for="registerEmail">Email Address <span class="text-error">*</span></label>
              <div class="input-with-icon">
                <span class="material-symbols-outlined icon-sm">mail</span>
                <input
                  id="registerEmail"
                  name="email"
                  type="email"
                  required
                  autocomplete="email"
                  class="form-input"
                  placeholder="you@example.com"
                  value="<c:out value='${registerModel.email}' />"
                />
              </div>
            </div>

            <!-- Password & Confirm Password (RegisterModel.password & confirmPassword: 8 to 25 chars) -->
            <div class="grid-2">
              <div class="form-group">
                <label class="form-label" for="registerPassword">Password <span class="text-error">*</span></label>
                <div style="position: relative;">
                  <input
                    id="registerPassword"
                    name="password"
                    type="password"
                    minlength="8"
                    maxlength="25"
                    required
                    autocomplete="new-password"
                    class="form-input"
                    style="padding-right: 38px;"
                    placeholder="8-25 chars"
                  />
                  <button class="btn-icon input-action-right" type="button" data-toggle-password="registerPassword" aria-label="Toggle password visibility">
                    <span class="material-symbols-outlined icon-sm">visibility</span>
                  </button>
                </div>
              </div>

              <div class="form-group">
                <label class="form-label" for="registerConfirmPassword">Confirm Password <span class="text-error">*</span></label>
                <div style="position: relative;">
                  <input
                    id="registerConfirmPassword"
                    name="confirmPassword"
                    type="password"
                    minlength="8"
                    maxlength="25"
                    required
                    autocomplete="new-password"
                    class="form-input"
                    style="padding-right: 38px;"
                    placeholder="Re-enter"
                  />
                  <button class="btn-icon input-action-right" type="button" data-toggle-password="registerConfirmPassword" aria-label="Toggle password visibility">
                    <span class="material-symbols-outlined icon-sm">visibility</span>
                  </button>
                </div>
              </div>
            </div>

            <!-- Email OTP Info Notice -->
            <div class="card-soft row" style="align-items: flex-start;">
              <span class="material-symbols-outlined icon-sm text-primary" style="margin-top: 2px;">mark_email_read</span>
              <div class="body-sm text-muted">
                <strong style="color: var(--color-on-surface);">Email OTP Verification Required:</strong>
                We will send a 6-digit one-time verification code to your email address before activating your account.
              </div>
            </div>
          </div>

          <div class="modal-footer" style="flex-direction: column; align-items: stretch; gap: var(--space-md);">
            <button class="btn btn-primary btn-lg btn-block" type="submit" data-otp-loading="Sending OTP...">
              <span>Continue &amp; Send Email OTP</span>
              <span class="material-symbols-outlined icon-sm">send</span>
            </button>

            <div class="row-between body-sm text-muted" style="justify-content: center; gap: 6px;">
              <span>Already have an account?</span>
              <a class="label-md text-primary text-semibold" href="<c:url value='/auth/login' />">Log In &rarr;</a>
            </div>
          </div>
        </form>
      </div>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

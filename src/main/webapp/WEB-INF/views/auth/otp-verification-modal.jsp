<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Verify Email OTP" scope="request" />
<c:set var="activeNav" value="explore" scope="request" />
<%-- Supports both SIGNUP and CHANGE_PASSWORD flows via ${otpPurpose} or ${param.purpose} --%>
<c:set var="purpose" value="${not empty otpPurpose ? otpPurpose : (not empty param.purpose ? param.purpose : 'SIGNUP')}" />
<c:set var="targetEmail" value="${not empty otpEmail ? otpEmail : (not empty sessionScope.pendingOtpEmail ? sessionScope.pendingOtpEmail : 'elena.rostova@designsystems.io')}" />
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
          <span class="eyebrow">Security Verification</span>
          <h2 class="headline-lg">Global Classroom</h2>
        </div>
        <div class="grid-3">
          <div class="card"><div class="course-thumb course-thumb-indigo"></div></div>
          <div class="card"><div class="course-thumb course-thumb-emerald"></div></div>
          <div class="card"><div class="course-thumb course-thumb-violet"></div></div>
        </div>
      </div>

      <!-- Focused Email OTP Verification Popup Modal -->
      <div class="modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="otpModalTitle">
        <div class="modal-dialog modal-dialog-auth card-accent-top">
          <div class="modal-header">
            <div class="row-md" style="align-items: flex-start;">
              <div class="icon-box icon-box-primary">
                <span class="material-symbols-outlined icon-lg">mark_email_read</span>
              </div>
              <div class="stack-xs">
                <c:choose>
                  <c:when test="${purpose == 'CHANGE_PASSWORD'}">
                    <span class="badge badge-tertiary">
                      <span class="material-symbols-outlined icon-xs">lock_reset</span>
                      Password Change Verification
                    </span>
                    <h1 id="otpModalTitle" class="headline-md">Confirm Password Change</h1>
                    <p class="body-sm text-muted">
                      Enter the 6-digit security code sent to your email to authorize updating your password.
                    </p>
                  </c:when>
                  <c:when test="${purpose == 'FORGOT_PASSWORD'}">
                    <span class="badge badge-tertiary">
                      <span class="material-symbols-outlined icon-xs">lock_reset</span>
                      Password Reset Verification
                    </span>
                    <h1 id="otpModalTitle" class="headline-md">Verify Reset Code</h1>
                    <p class="body-sm text-muted">
                      Enter the 6-digit security code sent to your email to set a new password.
                    </p>
                  </c:when>
                  <c:otherwise>
                    <span class="badge badge-secondary">
                      <span class="material-symbols-outlined icon-xs">verified_user</span>
                      Sign-Up Email Verification
                    </span>
                    <h1 id="otpModalTitle" class="headline-md">Verify Your Email Address</h1>
                    <p class="body-sm text-muted">
                      Enter the 6-digit verification code we sent to activate your new Global Classroom account.
                    </p>
                  </c:otherwise>
                </c:choose>
              </div>
            </div>

            <c:choose>
              <c:when test="${purpose == 'CHANGE_PASSWORD'}">
                <a class="btn-icon btn-icon-round" href="<c:url value='/profile/settings' />" aria-label="Close dialog">
                  <span class="material-symbols-outlined">close</span>
                </a>
              </c:when>
              <c:when test="${purpose == 'FORGOT_PASSWORD'}">
                <a class="btn-icon btn-icon-round" href="<c:url value='/auth/forgot-password' />" aria-label="Close dialog">
                  <span class="material-symbols-outlined">close</span>
                </a>
              </c:when>
              <c:otherwise>
                <a class="btn-icon btn-icon-round" href="<c:url value='/auth/register' />" aria-label="Close dialog">
                  <span class="material-symbols-outlined">close</span>
                </a>
              </c:otherwise>
            </c:choose>
          </div>

          <!-- OTP Verify Form -->
          <form method="post" action="<c:url value='/auth/verify-otp' />">
            <input type="hidden" name="purpose" value="<c:out value='${purpose}' />" />
            <input type="hidden" name="email" value="<c:out value='${targetEmail}' />" />
            <input type="hidden" id="otpCodeHidden" name="otpCode" value="" />

            <div class="modal-body">
              <c:if test="${not empty errorMessage}">
                <div class="alert-banner alert-error">
                  <span class="row body-sm">
                    <span class="material-symbols-outlined icon-sm">error</span>
                    <c:out value="${errorMessage}" />
                  </span>
                </div>
              </c:if>

              <c:if test="${not empty successMessage}">
                <div class="alert-banner alert-success">
                  <span class="row body-sm">
                    <span class="material-symbols-outlined icon-sm">check_circle</span>
                    <c:out value="${successMessage}" />
                  </span>
                </div>
              </c:if>

              <!-- Target Email Display Box -->
              <div class="card-soft row-between row-wrap">
                <div class="stack-xs">
                  <span class="label-sm text-muted">CODE SENT TO</span>
                  <span class="otp-email-pill">
                    <span class="material-symbols-outlined icon-xs text-primary">mail</span>
                    <c:out value="${targetEmail}" />
                  </span>
                </div>
                <span class="badge badge-neutral">
                  <span class="material-symbols-outlined icon-xs">schedule</span>
                  Expires in 10m
                </span>
              </div>

              <!-- 6-Digit OTP Input Grid -->
              <div class="form-group">
                <div class="row-between">
                  <label class="form-label" for="otpDigit1">6-Digit One-Time Password (OTP)</label>
                  <span class="label-sm text-muted">Paste or type digits</span>
                </div>

                <div class="otp-digit-grid" role="group" aria-label="6-digit OTP code">
                  <input id="otpDigit1" class="otp-digit-input" type="text" inputmode="numeric" maxlength="1" autocomplete="one-time-code" aria-label="Digit 1" required />
                  <input id="otpDigit2" class="otp-digit-input" type="text" inputmode="numeric" maxlength="1" aria-label="Digit 2" required />
                  <input id="otpDigit3" class="otp-digit-input" type="text" inputmode="numeric" maxlength="1" aria-label="Digit 3" required />
                  <input id="otpDigit4" class="otp-digit-input" type="text" inputmode="numeric" maxlength="1" aria-label="Digit 4" required />
                  <input id="otpDigit5" class="otp-digit-input" type="text" inputmode="numeric" maxlength="1" aria-label="Digit 5" required />
                  <input id="otpDigit6" class="otp-digit-input" type="text" inputmode="numeric" maxlength="1" aria-label="Digit 6" required />
                </div>
              </div>

              <!-- Resend & Countdown Row -->
              <div class="card-soft row-between row-wrap">
                <div class="row body-sm text-muted">
                  <span class="material-symbols-outlined icon-sm text-primary">timer</span>
                  <span>Didn't receive the email?</span>
                  <strong id="otpCountdown" class="mono text-primary" data-seconds="60">01:00</strong>
                </div>

                <button
                  id="resendOtpBtn"
                  class="btn btn-secondary btn-sm"
                  type="submit"
                  formaction="<c:url value='/auth/resend-otp' />"
                  formnovalidate
                  data-otp-loading="Resending OTP..."
                  disabled
                >
                  <span class="material-symbols-outlined icon-xs">refresh</span>
                  <span>Resend OTP</span>
                </button>
              </div>
            </div>

            <div class="modal-footer">
              <c:choose>
                <c:when test="${purpose == 'CHANGE_PASSWORD'}">
                  <a class="btn btn-ghost" href="<c:url value='/profile/settings' />">Cancel</a>
                  <button id="verifyOtpBtn" class="btn btn-primary btn-lg" type="submit" data-otp-loading="Verifying OTP..." disabled>
                    <span class="material-symbols-outlined icon-sm">verified</span>
                    <span>Verify OTP &amp; Update Password</span>
                  </button>
                </c:when>
                <c:when test="${purpose == 'FORGOT_PASSWORD'}">
                  <a class="btn btn-ghost" href="<c:url value='/auth/login' />">Back to Log In</a>
                  <button id="verifyOtpBtn" class="btn btn-primary btn-lg" type="submit" data-otp-loading="Verifying OTP..." disabled>
                    <span class="material-symbols-outlined icon-sm">verified</span>
                    <span>Verify OTP &amp; Continue</span>
                  </button>
                </c:when>
                <c:otherwise>
                  <a class="btn btn-ghost" href="<c:url value='/auth/register' />">Back to Sign Up</a>
                  <button id="verifyOtpBtn" class="btn btn-primary btn-lg" type="submit" data-otp-loading="Verifying OTP..." disabled>
                    <span class="material-symbols-outlined icon-sm">verified</span>
                    <span>Verify &amp; Activate Account</span>
                  </button>
                </c:otherwise>
              </c:choose>
            </div>
          </form>
        </div>
      </div>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

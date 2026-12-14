<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Log In" scope="request" />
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
          <div class="card"><div class="course-thumb course-thumb-violet"></div></div>
        </div>
      </div>

      <!-- Focused Login Popup Modal (Maps to com.classroom.model.usermanagement.LoginModel) -->
      <div class="modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="loginModalTitle">
        <form class="modal-dialog modal-dialog-auth card-accent-top" method="post" action="<c:url value='/auth/login' />">
          <div class="modal-header">
            <div class="row-md" style="align-items: flex-start;">
              <div class="icon-box icon-box-primary">
                <span class="material-symbols-outlined icon-lg">lock_open</span>
              </div>
              <div class="stack-xs">
                <span class="auth-banner-chip">Welcome Back</span>
                <h1 id="loginModalTitle" class="headline-md">Log In to Global Classroom</h1>
                <p class="body-sm text-muted">
                  Access your teaching workspaces, enrolled cohorts, and assignments.
                </p>
              </div>
            </div>
            <a class="btn-icon btn-icon-round" href="<c:url value='/explore' />" aria-label="Close dialog">
              <span class="material-symbols-outlined">close</span>
            </a>
          </div>

          <div class="modal-body">
            <c:if test="${not empty errorMessage}">
              <div class="alert-banner alert-error stack-sm">
                <span class="row body-sm">
                  <span class="material-symbols-outlined icon-sm">error</span>
                  <c:out value="${errorMessage}" />
                </span>
                <c:if test="${isBannedError || param.banned == '1'}">
                  <div class="stack-xs" style="padding-top: 6px; border-top: 1px solid rgba(220, 38, 38, 0.2);">
                    <div>
                      <button type="button" class="btn btn-tonal btn-sm" onclick="document.getElementById('loginAppealSupportBox').classList.toggle('is-hidden')">
                        <span class="material-symbols-outlined icon-xs">support_agent</span>
                        <span>Contact Support</span>
                      </button>
                    </div>
                    <div id="loginAppealSupportBox" class="is-hidden body-sm">
                      To appeal your ban, contact Admin at:
                      <a href="mailto:naybhonekhant115@gmail.com" style="font-weight: 700; text-decoration: underline; color: inherit;">naybhonekhant115@gmail.com</a>
                    </div>
                  </div>
                </c:if>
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

            <!-- Email Address (LoginModel.email) -->
            <div class="form-group">
              <label class="form-label" for="loginEmail">Email Address <span class="text-error">*</span></label>
              <div class="input-with-icon">
                <span class="material-symbols-outlined icon-sm">mail</span>
                <input
                  id="loginEmail"
                  name="email"
                  type="email"
                  required
                  autocomplete="email"
                  class="form-input"
                  placeholder="you@example.com"
                  value="<c:out value='${loginModel.email}' />"
                />
              </div>
            </div>

            <!-- Password (LoginModel.password) -->
            <div class="form-group">
              <div class="row-between">
                <label class="form-label" for="loginPassword">Password <span class="text-error">*</span></label>
                <a class="label-sm text-primary" href="<c:url value='/auth/forgot-password' />">Forgot password?</a>
              </div>
              <div class="input-with-icon" style="position: relative;">
                <span class="material-symbols-outlined icon-sm">key</span>
                <input
                  id="loginPassword"
                  name="password"
                  type="password"
                  required
                  autocomplete="current-password"
                  class="form-input"
                  style="padding-right: 40px;"
                  placeholder="Enter your password"
                />
                <button class="btn-icon input-action-right" type="button" data-toggle-password="loginPassword" aria-label="Toggle password visibility">
                  <span class="material-symbols-outlined icon-sm">visibility</span>
                </button>
              </div>
            </div>

            <div class="row-between">
              <label class="row body-sm" style="cursor: pointer;">
                <input type="checkbox" name="rememberMe" />
                <span>Keep me signed in on this device</span>
              </label>
            </div>
          </div>

          <div class="modal-footer" style="flex-direction: column; align-items: stretch; gap: var(--space-md);">
            <button class="btn btn-primary btn-lg btn-block" type="submit">
              <span>Log In</span>
              <span class="material-symbols-outlined icon-sm">arrow_forward</span>
            </button>

            <div class="row-between body-sm text-muted" style="justify-content: center; gap: 6px;">
              <span>Don't have an account yet?</span>
              <a class="label-md text-primary text-semibold" href="<c:url value='/auth/register' />">Create an account &rarr;</a>
            </div>
          </div>
        </form>
      </div>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="My Classrooms" scope="request" />
<c:set var="activeNav" value="my-classrooms" scope="request" />
<!DOCTYPE html>
<html lang="en">
<head>
  <%@ include file="/WEB-INF/fragments/head.jsp" %>
  <style>
    .course-card {
      overflow: visible;
    }
    .course-card .course-thumb {
      border-radius: var(--radius-lg, 14px) var(--radius-lg, 14px) 0 0;
    }
    .card-menu-wrap {
      position: relative;
      flex-shrink: 0;
    }
    .card-menu-dropdown {
      position: absolute;
      right: 0;
      bottom: calc(100% + 6px);
      min-width: 185px;
      padding: 6px;
      background: var(--color-surface, #ffffff);
      border: 1px solid var(--color-border-subtle);
      border-radius: 10px;
      box-shadow: 0 12px 28px rgba(15, 23, 42, 0.14);
      z-index: 40;
      display: flex;
      flex-direction: column;
      gap: 2px;
    }
    .card-menu-dropdown.is-hidden {
      display: none;
    }
    .card-menu-item {
      display: flex;
      align-items: center;
      gap: 10px;
      width: 100%;
      padding: 8px 12px;
      border: none;
      border-radius: 8px;
      background: transparent;
      color: var(--color-on-surface);
      font-size: 13px;
      font-weight: 500;
      text-align: left;
      cursor: pointer;
      text-decoration: none;
    }
    .card-menu-item:hover {
      background: var(--color-surface-soft, #f1f5f9);
    }
    .card-menu-item.text-error {
      color: var(--color-error);
    }
  </style>
</head>
<body>
  <%@ include file="/WEB-INF/fragments/sidebar.jsp" %>
  <div class="app-shell-body">
    <%@ include file="/WEB-INF/fragments/header.jsp" %>

    <main class="app-main">
      <div class="page-container">
        <!-- Breadcrumbs & Page Title -->
        <div class="stack-sm">
          <nav class="breadcrumbs" aria-label="Breadcrumb">
            <a href="<c:url value='/explore' />" class="row"><span class="material-symbols-outlined icon-sm">home</span> Home</a>
            <span class="material-symbols-outlined icon-xs">chevron_right</span>
            <span class="breadcrumbs-current">My Classrooms</span>
          </nav>

          <div class="row-between row-wrap">
            <div class="stack-xs">
              <div class="row row-wrap">
                <h1 class="headline-lg">My Classrooms</h1>
                <span class="badge badge-primary"><span class="status-dot status-dot-primary"></span> Workspace</span>
              </div>
              <p class="body-lg text-muted">Manage cohorts you instruct and stay on track with courses you are actively enrolled in.</p>
            </div>
            <div class="row">
              <a class="btn btn-secondary" href="<c:url value='/classrooms/join' />">
                <span class="material-symbols-outlined icon-sm">pin</span>
                <span>+ Join with Code</span>
              </a>
              <a class="btn btn-primary" href="<c:url value='/classrooms/create' />">
                <span class="material-symbols-outlined icon-sm">add_circle</span>
                <span>+ Create Classroom</span>
              </a>
            </div>
          </div>
        </div>

        <c:if test="${not empty successMessage}">
          <div class="alert-banner alert-success">
            <span class="row"><span class="material-symbols-outlined icon-sm">check_circle</span> <c:out value="${successMessage}" /></span>
          </div>
        </c:if>

        <!-- Summary Metric Strip -->
        <section class="grid-4">
          <div class="card card-hover stack-md">
            <div class="row-between">
              <span class="label-md text-muted">Teaching Cohorts</span>
              <span class="icon-box icon-box-primary" style="width:36px;height:36px;"><span class="material-symbols-outlined">co_present</span></span>
            </div>
            <div>
              <div class="row"><span class="headline-lg"><c:out value="${not empty teachingCount ? teachingCount : 0}" /></span><span class="label-lg text-primary text-semibold">Active</span></div>
              <p class="body-sm text-muted">Classrooms you instruct</p>
            </div>
            <div class="row-between label-sm">
              <a class="text-primary" href="<c:url value='/classrooms/create' />">+ Create Classroom &rarr;</a>
            </div>
          </div>

          <div class="card card-hover stack-md">
            <div class="row-between">
              <span class="label-md text-muted">Enrolled Classrooms</span>
              <span class="icon-box icon-box-primary" style="width:36px;height:36px;"><span class="material-symbols-outlined">local_library</span></span>
            </div>
            <div>
              <div class="row"><span class="headline-lg"><c:out value="${not empty enrolledCount ? enrolledCount : 0}" /></span><span class="label-lg text-muted">Enrolled</span></div>
              <p class="body-sm text-muted">Courses joined by class code</p>
            </div>
            <div class="row-between label-sm">
              <a class="text-secondary" href="<c:url value='/classrooms/join' />">+ Join with Code &rarr;</a>
            </div>
          </div>

          <div class="card card-hover stack-md">
            <div class="row-between">
              <span class="label-md text-muted">Pending Grading</span>
              <span class="icon-box icon-box-tertiary" style="width:36px;height:36px;"><span class="material-symbols-outlined">grading</span></span>
            </div>
            <div>
              <div class="row"><span class="headline-lg text-tertiary"><c:out value="${not empty pendingGradingCount ? pendingGradingCount : 0}" /></span><span class="label-md text-muted">submissions</span></div>
              <p class="body-sm text-muted">Waiting across your classes</p>
            </div>
            <div class="row-between label-sm">
              <span class="text-muted">Active Assignments: <c:out value="${not empty enrolledAssignmentsCount ? enrolledAssignmentsCount : 0}" /></span>
            </div>
          </div>

          <div class="card card-hover stack-md">
            <div class="row-between">
              <span class="label-md text-muted">Archived Items</span>
              <span class="icon-box icon-box-secondary" style="width:36px;height:36px;"><span class="material-symbols-outlined">archive</span></span>
            </div>
            <div>
              <div class="row"><span class="headline-lg text-secondary"><c:out value="${not empty archivedTotalCount ? archivedTotalCount : 0}" /></span><span class="label-md text-muted">stored</span></div>
              <p class="body-sm text-muted">Classrooms, posts &amp; tasks</p>
            </div>
            <div class="row-between label-sm">
              <a class="text-primary" href="<c:url value='/classrooms/archive' />">Open Archive &rarr;</a>
            </div>
          </div>
        </section>

        <!-- Active Teaching Workspaces -->
        <section class="stack-md">
          <div class="row-between">
            <div>
              <h2 class="headline-sm">Active Teaching Workspaces</h2>
              <p class="body-sm text-muted">Cohorts where you hold Instructor permissions</p>
            </div>
            <a class="label-md text-primary" href="<c:url value='/classrooms/archive' />">View Archive &rarr;</a>
          </div>

          <div class="grid-3">
            <c:choose>
              <c:when test="${not empty teachingClassrooms}">
                <c:forEach var="cls" items="${teachingClassrooms}">
                  <article class="course-card">
                    <div class="course-thumb course-thumb-indigo">
                        <c:choose>
                          <c:when test="${not empty cls.coverPhoto}">
                            <img src="<c:url value='${cls.coverPhoto}' />" alt="<c:out value='${cls.className}' />" />
                          </c:when>
                          <c:otherwise>
                            <span class="material-symbols-outlined course-thumb-icon" style="font-size: 32px;">school</span>
                          </c:otherwise>
                        </c:choose>
                      <span class="badge badge-primary-solid course-thumb-tl">TEACHER</span>
                      <c:choose>
                        <c:when test="${cls.pricingType == 'PAID' && cls.tuitionFee > 0}">
                          <span class="badge badge-glass course-thumb-tr"><fmt:formatNumber value="${cls.tuitionFee}" type="number" groupingUsed="true" /> MMK</span>
                        </c:when>
                        <c:otherwise>
                          <span class="badge badge-secondary-solid course-thumb-tr">Free</span>
                        </c:otherwise>
                      </c:choose>
                    </div>
                    <div class="course-card-body">
                      <div class="stack-xs">
                        <h3 class="title-lg truncate" title="<c:out value='${cls.className}' />"><c:out value="${cls.className}" /></h3>
                        <p class="body-sm text-muted line-clamp-2"><c:out value="${cls.description}" /></p>
                      </div>
                      <div class="row" style="gap: 8px; align-items: center;">
                        <a class="btn btn-primary btn-sm" style="flex:1;" href="<c:url value='/classrooms/${cls.id}/stream' />">Workspace</a>
                        <a class="btn btn-secondary btn-sm" style="flex:1;" href="<c:url value='/classrooms/${cls.id}/assignments' />">Assignments</a>
                        <div class="card-menu-wrap">
                          <button type="button" class="btn-icon btn-icon-round js-card-menu-btn" title="More options" aria-label="More options">
                            <span class="material-symbols-outlined icon-sm">more_vert</span>
                          </button>
                          <div class="card-menu-dropdown is-hidden" role="menu">
                            <c:if test="${not empty cls.inviteHash}">
                              <c:url var="tInviteUrl" value="/classrooms/invite/${cls.inviteHash}" />
                              <button type="button" class="card-menu-item js-copy-invite-btn" data-invite-path="${tInviteUrl}">
                                <span class="material-symbols-outlined icon-xs">link</span>
                                <span>Copy invite link</span>
                              </button>
                            </c:if>
                            <c:if test="${not empty sessionScope.currentUser && sessionScope.currentUser.id == cls.ownerId}">
                              <a class="card-menu-item" href="<c:url value='/classrooms/${cls.id}/settings' />">
                                <span class="material-symbols-outlined icon-xs">edit</span>
                                <span>Edit</span>
                              </a>
                              <form method="post" action="<c:url value='/classrooms/${cls.id}/archive' />" style="margin:0;" onsubmit="return confirm('Archive this classroom?');">
                                <button type="submit" class="card-menu-item">
                                  <span class="material-symbols-outlined icon-xs">archive</span>
                                  <span>Archive</span>
                                </button>
                              </form>
                            </c:if>
                          </div>
                        </div>
                      </div>
                    </div>
                  </article>
                </c:forEach>
              </c:when>
              <c:otherwise>
                <article class="card stack-md" style="grid-column: 1 / -1; text-align: center; padding: 32px;">
                  <span class="material-symbols-outlined text-muted" style="font-size: 36px;">co_present</span>
                  <div class="stack-xs">
                    <h3 class="title-lg">No teaching classrooms yet</h3>
                    <p class="body-sm text-muted">Create your first classroom to post announcements, upload materials, and grade assignments.</p>
                  </div>
                  <div class="row" style="justify-content: center;">
                    <a class="btn btn-primary" href="<c:url value='/classrooms/create' />">+ Create Classroom</a>
                  </div>
                </article>
              </c:otherwise>
            </c:choose>
          </div>
        </section>

        <!-- Enrolled Classrooms -->
        <section class="stack-md">
          <div>
            <h2 class="headline-sm">Enrolled Classrooms</h2>
            <p class="body-sm text-muted">Courses where you are participating as a Student</p>
          </div>

          <div class="grid-3">
            <c:choose>
              <c:when test="${not empty enrolledClassrooms}">
                <c:forEach var="cls" items="${enrolledClassrooms}">
                  <article class="course-card">
                    <div class="course-thumb course-thumb-emerald">
                      <c:choose>
                        <c:when test="${not empty cls.coverPhoto}">
                          <img src="<c:url value='${cls.coverPhoto}' />" alt="<c:out value='${cls.className}' />" />
                        </c:when>
                        <c:otherwise>
                          <span class="material-symbols-outlined course-thumb-icon">school</span>
                        </c:otherwise>
                      </c:choose>
                      <span class="badge badge-secondary-solid course-thumb-tl">STUDENT</span>
                    </div>
                    <div class="course-card-body">
                      <div class="stack-xs">
                        <h3 class="title-lg"><c:out value="${cls.className}" /></h3>
                        <p class="body-sm text-muted">Instructor: <a class="text-primary" href="<c:url value='/profile/${cls.ownerId}' />"><c:out value="${cls.ownerName}" /></a></p>
                      </div>
                      <div class="row" style="gap: 8px; align-items: center;">
                        <a class="btn btn-primary btn-sm" style="flex:1;" href="<c:url value='/classrooms/${cls.id}/student' />">Workspace</a>
                        <a class="btn btn-secondary btn-sm" style="flex:1;" href="<c:url value='/classrooms/${cls.id}/assignments' />">Assignments</a>
                        <div class="card-menu-wrap">
                          <button type="button" class="btn-icon btn-icon-round js-card-menu-btn" title="More options" aria-label="More options">
                            <span class="material-symbols-outlined icon-sm">more_vert</span>
                          </button>
                          <div class="card-menu-dropdown is-hidden" role="menu">
                            <c:if test="${not empty cls.inviteHash}">
                              <c:url var="eInviteUrl" value="/classrooms/invite/${cls.inviteHash}" />
                              <button type="button" class="card-menu-item js-copy-invite-btn" data-invite-path="${eInviteUrl}">
                                <span class="material-symbols-outlined icon-xs">link</span>
                                <span>Copy invite link</span>
                              </button>
                            </c:if>
                            <form method="post" action="<c:url value='/classrooms/${cls.id}/leave' />" style="margin:0;" onsubmit="return confirm('Leave this classroom? You will lose access unless you rejoin.');">
                              <button type="submit" class="card-menu-item text-error">
                                <span class="material-symbols-outlined icon-xs">logout</span>
                                <span>Leave class</span>
                              </button>
                            </form>
                          </div>
                        </div>
                      </div>
                    </div>
                  </article>
                </c:forEach>
              </c:when>
              <c:otherwise>
                <article class="card stack-md" style="grid-column: 1 / -1; text-align: center; padding: 32px;">
                  <span class="material-symbols-outlined text-muted" style="font-size: 36px;">menu_book</span>
                  <div class="stack-xs">
                    <h3 class="title-lg">No enrolled classrooms yet</h3>
                    <p class="body-sm text-muted">Ask your teacher for a class code to join an active classroom.</p>
                  </div>
                  <div class="row" style="justify-content: center;">
                    <a class="btn btn-secondary" href="<c:url value='/classrooms/join' />">+ Join with Class Code</a>
                  </div>
                </article>
              </c:otherwise>
            </c:choose>
          </div>
        </section>

        <!-- Pending Classroom Applications (Payment Status + Requirement Status + Refund Request on Rejection) -->
        <c:if test="${not empty myEnrollmentRequests}">
          <section class="stack-md">
            <div>
              <h2 class="headline-sm">Pending &amp; Recent Classroom Applications</h2>
              <p class="body-sm text-muted">Track both your prerequisite requirement status (reviewed by the Owner Teacher) and payment verification status (reviewed by Admin).</p>
            </div>

            <div class="grid-2">
              <c:forEach var="req" items="${myEnrollmentRequests}">
                <article class="card stack-md">
                  <div class="row-between row-wrap">
                    <strong class="title-lg"><c:out value="${req.classroomName}" /></strong>
                    <c:if test="${req.amount > 0}">
                      <span class="badge badge-primary"><fmt:formatNumber value="${req.amount}" type="number" groupingUsed="true" /> <c:out value="${req.currency}" /></span>
                    </c:if>
                  </div>

                  <div class="grid-2 card-soft">
                    <div class="stack-xs">
                      <span class="label-sm text-muted">REQUIREMENT STATUS</span>
                      <span class="badge ${req.requirementStatus == 'APPROVED' || req.requirementStatus == 'NOT_REQUIRED' ? 'badge-secondary' : (req.requirementStatus == 'REJECTED' ? 'badge-error' : 'badge-tertiary')}">
                        <c:out value="${req.requirementStatus}" />
                      </span>
                    </div>
                    <div class="stack-xs">
                      <span class="label-sm text-muted">PAYMENT STATUS</span>
                      <span class="badge ${req.status == 'CONFIRMED' || req.status == 'NOT_REQUIRED' || req.status == 'REFUNDED' ? 'badge-secondary' : (req.status == 'DECLINED' || req.status == 'REFUND_REQUESTED' ? 'badge-error' : 'badge-tertiary')}">
                        <c:out value="${req.status}" />
                      </span>
                    </div>
                  </div>

                  <c:if test="${req.requirementStatus == 'REJECTED'}">
                    <div class="alert-banner alert-error">
                      <div class="stack-xs" style="width:100%;">
                        <strong class="label-md">Requirement Rejected by Owner Teacher: <c:out value="${req.requirementRejectReason}" /></strong>
                        <c:if test="${req.amount > 0 && req.status != 'REFUNDED'}">
                          <span class="body-sm">Your payment has been queued for a full refund. Provide or confirm your wallet account details below so the Admin can refund your <fmt:formatNumber value="${req.amount}" type="number" groupingUsed="true" /> MMK:</span>
                          <form class="row" method="post" action="<c:url value='/classrooms/requests/${req.id}/refund-info' />" style="margin-top: 6px;">
                            <input class="form-input" name="refundAccountInfo" type="text" required
                                   placeholder="e.g. KBZPay - 09xxxxxxxxx (Account Name)"
                                   value="<c:out value='${not empty req.refundAccountInfo ? req.refundAccountInfo : req.paymentMethod.concat(" - ").concat(req.walletAccountName)}' />" />
                            <button class="btn btn-primary btn-sm" type="submit">Request Refund</button>
                          </form>
                        </c:if>
                      </div>
                    </div>
                  </c:if>

                  <c:if test="${req.status == 'DECLINED' && not empty req.declineReason}">
                    <div class="alert-banner alert-error">
                      <span class="body-sm">Payment Declined by Admin: <strong><c:out value="${req.declineReason}" /></strong></span>
                      <a class="btn btn-secondary btn-sm" href="<c:url value='/explore/classrooms/${req.classroomId}/checkout' />">Resubmit</a>
                    </div>
                  </c:if>
                </article>
              </c:forEach>
            </div>
          </section>
        </c:if>
      </div>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
  <script>
    (function () {
      function closeAllMenus(except) {
        document.querySelectorAll('.card-menu-dropdown').forEach(function (dd) {
          if (dd !== except) dd.classList.add('is-hidden');
        });
      }
      document.addEventListener('click', function (e) {
        var btn = e.target.closest('.js-card-menu-btn');
        if (btn) {
          e.preventDefault();
          e.stopPropagation();
          var dd = btn.parentElement.querySelector('.card-menu-dropdown');
          if (!dd) return;
          var willOpen = dd.classList.contains('is-hidden');
          closeAllMenus(dd);
          dd.classList.toggle('is-hidden', !willOpen);
          return;
        }
        var copyBtn = e.target.closest('.js-copy-invite-btn');
        if (copyBtn) {
          e.preventDefault();
          var path = copyBtn.getAttribute('data-invite-path');
          if (path && navigator.clipboard) {
            navigator.clipboard.writeText(window.location.origin + path).then(function () {
              var label = copyBtn.querySelector('span:last-child');
              if (label) {
                var orig = label.textContent;
                label.textContent = 'Copied!';
                setTimeout(function () {
                  label.textContent = orig;
                  closeAllMenus(null);
                }, 900);
              }
            });
          }
          return;
        }
        if (!e.target.closest('.card-menu-dropdown')) {
          closeAllMenus(null);
        }
      });
    })();
  </script>
</body>
</html>

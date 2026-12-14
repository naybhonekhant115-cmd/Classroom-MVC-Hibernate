<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<div id="sidebarScrim" class="sidebar-scrim"></div>
<aside id="appSidebar" class="app-sidebar">
  <div class="sidebar-top">
    <a class="sidebar-brand" href="<c:url value='/explore' />">
      <span class="brand-mark" aria-hidden="true">
        <span class="material-symbols-outlined icon-sm">school</span>
      </span>
      <span class="brand-title">Global Classroom</span>
    </a>

    <nav class="sidebar-nav" aria-label="Main navigation">
      <a class="sidebar-link ${activeNav == 'explore' ? 'is-active' : ''}" href="<c:url value='/explore' />">
        <span class="sidebar-link-main">
          <span class="material-symbols-outlined">explore</span>
          <span>Explore Classrooms</span>
        </span>
      </a>

      <a class="sidebar-link ${activeNav == 'feed' ? 'is-active' : ''}" href="<c:url value='/community' />">
        <span class="sidebar-link-main">
          <span class="material-symbols-outlined">forum</span>
          <span>Community Feed</span>
        </span>
      </a>

      <a class="sidebar-link ${activeNav == 'messages' ? 'is-active' : ''}" href="<c:url value='${not empty sessionScope.currentUser ? "/messages" : "/auth/login"}' />">
        <span class="sidebar-link-main">
          <span class="material-symbols-outlined">chat</span>
          <span>Messages</span>
        </span>
      </a>

      <a class="sidebar-link ${activeNav == 'to-check' ? 'is-active' : ''}" href="<c:url value='${not empty sessionScope.currentUser ? "/to-check" : "/auth/login"}' />">
        <span class="sidebar-link-main">
          <span class="material-symbols-outlined">fact_check</span>
          <span>To Check</span>
        </span>
        <c:if test="${not empty toCheckCount && toCheckCount > 0}">
          <span class="sidebar-count-pill sidebar-count-primary" style="background: var(--color-error); color: #fff;"><c:out value="${toCheckCount}" /></span>
        </c:if>
      </a>

      <a class="sidebar-link ${activeNav == 'to-do' ? 'is-active' : ''}" href="<c:url value='${not empty sessionScope.currentUser ? "/to-do" : "/auth/login"}' />">
        <span class="sidebar-link-main">
          <span class="material-symbols-outlined">checklist</span>
          <span>To Do</span>
        </span>
      </a>

      <a class="sidebar-link ${activeNav == 'to-review' ? 'is-active' : ''}" href="<c:url value='${not empty sessionScope.currentUser ? "/to-review" : "/auth/login"}' />">
        <span class="sidebar-link-main">
          <span class="material-symbols-outlined">rate_review</span>
          <span>To Review</span>
        </span>
      </a>

      <a class="sidebar-link ${activeNav == 'calendar' ? 'is-active' : ''}" href="<c:url value='${not empty sessionScope.currentUser ? "/calendar" : "/auth/login"}' />">
        <span class="sidebar-link-main">
          <span class="material-symbols-outlined">calendar_month</span>
          <span>Calendar</span>
        </span>
      </a>

      <!-- My Classrooms with Nested Teaching & Enrolled Subtree -->
      <div class="sidebar-group">
        <c:choose>
          <c:when test="${not empty sessionScope.currentUser}">
            <c:set var="tCount" value="${not empty teachingCount ? teachingCount : 0}" />
            <c:set var="eCount" value="${not empty enrolledCount ? enrolledCount : 0}" />

            <a class="sidebar-link ${activeNav == 'my-classrooms' ? 'is-active' : ''}" href="<c:url value='/classrooms/my' />">
              <span class="sidebar-link-main">
                <span class="material-symbols-outlined">school</span>
                <span>My Classrooms</span>
              </span>
              <span class="sidebar-role-pills">
                <span class="sidebar-count-pill sidebar-count-primary" title="${tCount} Teaching"><c:out value="${tCount}" />T</span>
                <span class="sidebar-count-pill sidebar-count-secondary" title="${eCount} Enrolled"><c:out value="${eCount}" />E</span>
              </span>
            </a>

            <div class="sidebar-subtree">
              <!-- Teaching Section -->
              <div class="sidebar-section-header">
                <span class="sidebar-section-label text-primary">
                  <span class="material-symbols-outlined icon-xs">co_present</span>
                  <span>Teaching</span>
                </span>
                <span class="sidebar-section-count sidebar-section-count-primary"><c:out value="${tCount}" /></span>
              </div>

              <div class="sidebar-sublist">
                <c:choose>
                  <c:when test="${not empty teachingClassrooms}">
                    <c:forEach var="tc" items="${teachingClassrooms}">
                      <a class="sidebar-sublink ${classroom.id == tc.id ? 'is-active' : ''}"
                         href="<c:url value='/classrooms/${tc.id}/materials' />"
                         title="<c:out value='${tc.className}' />">
                        <span class="sidebar-sublink-main">
                          <span class="sidebar-subdot status-dot-secondary"></span>
                          <span class="truncate"><c:out value="${tc.className}" /></span>
                        </span>
                        <c:choose>
                          <c:when test="${tc.archived}">
                            <span class="sidebar-subtag" style="background: #fffbeb; color: #92400e;">Archived</span>
                          </c:when>
                          <c:otherwise>
                            <span class="sidebar-subtag sidebar-subtag-lead">Lead</span>
                          </c:otherwise>
                        </c:choose>
                      </a>
                    </c:forEach>
                  </c:when>
                  <c:otherwise>
                    <span class="body-sm text-subtle" style="padding: 4px 8px;">No teaching classrooms yet</span>
                  </c:otherwise>
                </c:choose>
              </div>

              <div class="sidebar-divider"></div>

              <!-- Enrolled Section -->
              <div class="sidebar-section-header">
                <span class="sidebar-section-label text-secondary">
                  <span class="material-symbols-outlined icon-xs">menu_book</span>
                  <span>Enrolled</span>
                </span>
                <span class="sidebar-section-count sidebar-section-count-secondary"><c:out value="${eCount}" /></span>
              </div>

              <div class="sidebar-sublist">
                <c:choose>
                  <c:when test="${not empty enrolledClassrooms}">
                    <c:forEach var="ec" items="${enrolledClassrooms}">
                      <a class="sidebar-sublink ${classroom.id == ec.id ? 'is-active' : ''}"
                         href="<c:url value='/classrooms/${ec.id}/student' />"
                         title="<c:out value='${ec.className}' />">
                        <span class="sidebar-sublink-main">
                          <span class="sidebar-subdot status-dot-primary"></span>
                          <span class="truncate"><c:out value="${ec.className}" /></span>
                        </span>
                        <c:choose>
                          <c:when test="${ec.archived}">
                            <span class="sidebar-subtag" style="background: #fffbeb; color: #92400e;">Archived</span>
                          </c:when>
                          <c:otherwise>
                            <span class="sidebar-subpct text-primary">Active</span>
                          </c:otherwise>
                        </c:choose>
                      </a>
                    </c:forEach>
                  </c:when>
                  <c:otherwise>
                    <span class="body-sm text-subtle" style="padding: 4px 8px;">No enrolled classrooms yet</span>
                  </c:otherwise>
                </c:choose>
              </div>
            </div>
          </c:when>

          <c:otherwise>
            <a class="sidebar-link ${activeNav == 'my-classrooms' ? 'is-active' : ''}" href="<c:url value='/auth/login' />">
              <span class="sidebar-link-main">
                <span class="material-symbols-outlined">school</span>
                <span>My Classrooms</span>
              </span>
              <span class="material-symbols-outlined icon-xs text-muted">lock</span>
            </a>

            <div class="sidebar-subtree">
              <div class="card-soft stack-xs" style="padding: 10px;">
                <span class="body-sm text-muted">Log in or sign up to access your classrooms.</span>
                <div class="row" style="gap: 6px; margin-top: 4px;">
                  <a class="btn btn-secondary btn-sm" style="flex: 1; padding: 5px 8px; font-size: 12px;" href="<c:url value='/auth/login' />">Log In</a>
                  <a class="btn btn-primary btn-sm" style="flex: 1; padding: 5px 8px; font-size: 12px;" href="<c:url value='/auth/register' />">Sign Up</a>
                </div>
              </div>
            </div>
          </c:otherwise>
        </c:choose>
      </div>

      <a class="sidebar-link ${activeNav == 'drafts' ? 'is-active' : ''}" href="<c:url value='${not empty sessionScope.currentUser ? "/classrooms/drafts" : "/auth/login"}' />">
        <span class="sidebar-link-main">
          <span class="material-symbols-outlined">edit_calendar</span>
          <span>Drafts &amp; Scheduled</span>
        </span>
      </a>

      <a class="sidebar-link ${activeNav == 'archive' ? 'is-active' : ''}" href="<c:url value='${not empty sessionScope.currentUser ? "/classrooms/archive" : "/auth/login"}' />">
        <span class="sidebar-link-main">
          <span class="material-symbols-outlined">archive</span>
          <span>Archive</span>
        </span>
      </a>

      <a class="sidebar-link ${activeNav == 'wallet' ? 'is-active' : ''}" href="<c:url value='${not empty sessionScope.currentUser ? "/wallet" : "/auth/login"}' />">
        <span class="sidebar-link-main">
          <span class="material-symbols-outlined">account_balance_wallet</span>
          <span>Wallet &amp; Payouts</span>
        </span>
      </a>

      <a class="sidebar-link ${activeNav == 'profile' ? 'is-active' : ''}" href="<c:url value='${not empty sessionScope.currentUser ? "/profile/settings" : "/auth/login"}' />">
        <span class="sidebar-link-main">
          <span class="material-symbols-outlined">manage_accounts</span>
          <span>Profile &amp; Settings</span>
        </span>
      </a>
    </nav>
  </div>

  <div class="sidebar-footer stack-xs">
    <c:if test="${not empty sessionScope.currentUser && sessionScope.currentUser.role == 'ADMIN'}">
      <a class="sidebar-link ${activeNav == 'control-hub' ? 'is-active' : ''}" href="<c:url value='/control-hub' />">
        <span class="sidebar-link-main">
          <span class="material-symbols-outlined">admin_panel_settings</span>
          <span>Control Hub</span>
        </span>
      </a>
    </c:if>
    <a class="sidebar-link ${activeNav == 'support-center' ? 'is-active' : ''}" href="<c:url value='${not empty sessionScope.currentUser ? "/support-center" : "/auth/login"}' />">
      <span class="sidebar-link-main">
        <span class="material-symbols-outlined">support_agent</span>
        <span>Support Center</span>
      </span>
    </a>
  </div>
</aside>

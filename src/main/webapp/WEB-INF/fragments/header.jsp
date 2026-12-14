<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="isAutoHideHeader" value="${alwaysShowHeader != 'true'}" />
<c:if test="${isAutoHideHeader}">
  <div id="headerHoverZone" class="header-hover-zone" aria-hidden="true"></div>
</c:if>
<header id="appHeader" class="app-header ${isAutoHideHeader ? 'app-header-autohide' : ''}">
  <div class="header-left">
    <button id="mobileMenuBtn" class="header-menu-btn" type="button" aria-label="Toggle navigation">
      <span class="material-symbols-outlined">menu</span>
    </button>

    <form class="header-search" method="get" action="<c:url value='/explore' />">
      <span class="material-symbols-outlined">search</span>
      <input
        type="text"
        name="q"
        value="<c:out value='${param.q}' />"
        placeholder="Search public classes, posts, or teachers..."
        aria-label="Search public classes, posts, or teachers"
      />
    </form>
  </div>

  <div class="header-actions">
    <a class="btn btn-secondary header-hide-mobile" href="<c:url value='/classrooms/join' />">
      Join with Class Code
    </a>
    <a class="btn btn-primary header-hide-mobile" href="<c:url value='/classrooms/create' />">
      <span class="material-symbols-outlined icon-sm">add</span>
      <span>Create Classroom</span>
    </a>

    <c:choose>
      <%-- Authenticated User: Show Working Notifications Dropdown + Profile Avatar Trigger --%>
      <c:when test="${not empty sessionScope.currentUser}">
        <div class="notif-wrapper" style="position: relative; display: inline-flex; align-items: center;">
          <button id="notifBellBtn" class="notif-btn" type="button" aria-label="Notifications" aria-expanded="false"
                  onclick="(function(e){ e.stopPropagation(); var d=document.getElementById('notifDropdown'); if(d){ d.classList.toggle('is-hidden'); } })(event)">
            <span class="material-symbols-outlined">notifications</span>
            <c:if test="${(not empty unreadNotificationCount && unreadNotificationCount > 0) || (not empty toCheckCount && toCheckCount > 0)}">
              <span class="notif-dot"></span>
            </c:if>
          </button>

          <div id="notifDropdown" class="card is-hidden" style="position: absolute; top: calc(100% + 10px); right: 0; width: 350px; max-width: 90vw; padding: 14px; z-index: 1200; box-shadow: 0 16px 36px rgba(15, 23, 42, 0.16);" onclick="event.stopPropagation()">
            <div class="row-between" style="padding-bottom: 10px; border-bottom: 1px solid var(--color-border-subtle); margin-bottom: 10px;">
              <strong class="title-md row" style="gap: 6px;">
                <span class="material-symbols-outlined icon-sm text-primary">notifications</span>
                <span>Notifications</span>
                <c:if test="${not empty unreadNotificationCount && unreadNotificationCount > 0}">
                  <span class="badge badge-primary"><c:out value="${unreadNotificationCount}" /> new</span>
                </c:if>
              </strong>
              <div class="row" style="gap: 10px;">
                <c:if test="${not empty unreadNotificationCount && unreadNotificationCount > 0}">
                  <form method="post" action="<c:url value='/notifications/read-all' />" style="margin:0;">
                    <button class="label-sm text-primary" type="submit" style="background:none; border:none; cursor:pointer;">Mark all read</button>
                  </form>
                </c:if>
                <c:if test="${not empty headerNotifications}">
                  <form method="post" action="<c:url value='/notifications/clear' />" style="margin:0;">
                    <button class="label-sm text-error" type="submit" style="background:none; border:none; cursor:pointer;">Clear</button>
                  </form>
                </c:if>
              </div>
            </div>

            <c:if test="${not empty toCheckCount && toCheckCount > 0}">
              <a class="quick-item" href="<c:url value='/to-check' />" style="margin-bottom: 10px; background: var(--color-primary-fixed);">
                <span class="row" style="gap: 6px;">
                  <span class="material-symbols-outlined icon-sm text-primary">fact_check</span>
                  <strong class="label-md text-primary"><c:out value="${toCheckCount}" /> pending item<c:if test="${toCheckCount != 1}">s</c:if> in To Check</strong>
                </span>
                <span class="material-symbols-outlined icon-xs text-primary">arrow_forward</span>
              </a>
            </c:if>

            <div class="stack-xs" style="max-height: 320px; overflow-y: auto;">
              <c:choose>
                <c:when test="${not empty headerNotifications}">
                  <c:forEach var="n" items="${headerNotifications}">
                    <a class="card-soft stack-xs" href="<c:url value='/notifications/${n.id}/open' />"
                       style="padding: 10px 12px; text-decoration: none; ${!n.read ? 'border-color: var(--color-primary-fixed-dim); background: rgba(79,70,229,0.05);' : ''}">
                      <div class="row-between" style="gap: 6px;">
                        <strong class="label-md" style="color: var(--color-on-surface);"><c:out value="${n.title}" /></strong>
                        <c:if test="${!n.read}">
                          <span style="width: 8px; height: 8px; border-radius: 50%; background: var(--color-primary); flex-shrink: 0;"></span>
                        </c:if>
                      </div>
                      <span class="body-sm text-muted"><c:out value="${n.message}" /></span>
                      <span class="body-sm text-subtle" style="font-size: 11px;"><c:out value="${n.createdAt}" /></span>
                    </a>
                  </c:forEach>
                </c:when>
                <c:otherwise>
                  <div style="text-align: center; padding: 20px 8px;">
                    <span class="material-symbols-outlined text-muted" style="font-size: 28px;">notifications_none</span>
                    <p class="body-sm text-muted" style="margin-top: 4px;">No notifications yet.</p>
                  </div>
                </c:otherwise>
              </c:choose>
            </div>

            <div style="padding-top: 10px; margin-top: 10px; border-top: 1px solid var(--color-border-subtle); text-align: center;">
              <a class="label-sm text-primary" href="<c:url value='/to-check' />">Open To Check Action Center &rarr;</a>
            </div>
          </div>
        </div>
        <script>
          if (!window.__gcNotifOutsideBound) {
            window.__gcNotifOutsideBound = true;
            document.addEventListener('click', function () {
              var d = document.getElementById('notifDropdown');
              if (d && !d.classList.contains('is-hidden')) d.classList.add('is-hidden');
            });
          }
        </script>
        <c:set var="profileIconUrl" value="${sessionScope.currentUser.role == 'ADMIN' ? '/control-hub' : '/profile/settings'}" />
        <a class="profile-trigger" href="<c:url value='${profileIconUrl}' />" aria-label="Profile and dashboard">
          <span class="avatar avatar-indigo">
            <c:choose>
              <c:when test="${not empty sessionScope.currentUser.profilePhoto}">
                <img src="<c:url value='${sessionScope.currentUser.profilePhoto}' />" alt="Profile photo" />
              </c:when>
              <c:otherwise>
                <c:out value="${not empty sessionScope.currentUser.userName ? sessionScope.currentUser.userName.substring(0, 1).toUpperCase() : 'U'}" />
              </c:otherwise>
            </c:choose>
          </span>
          <span class="label-lg header-hide-mobile"><c:out value="${sessionScope.currentUser.userName}" /></span>
        </a>
      </c:when>

      <%-- Guest / Unauthenticated User: Replace Profile Icon with Log In & Sign Up Buttons --%>
      <c:otherwise>
        <a class="btn btn-secondary" href="<c:url value='/auth/login' />">
          <span class="material-symbols-outlined icon-sm">login</span>
          <span>Log In</span>
        </a>
        <a class="btn btn-primary" href="<c:url value='/auth/register' />">
          <span class="material-symbols-outlined icon-sm">person_add</span>
          <span>Sign Up</span>
        </a>
      </c:otherwise>
    </c:choose>
  </div>
</header>
<script>
  (function () {
    if (window.__gcCleanTimeBound) return;
    window.__gcCleanTimeBound = true;
    var months = ['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec'];
    var isoRe = /\b(\d{4})-(\d{2})-(\d{2})T(\d{2}):(\d{2})(?::\d{2}(?:\.\d+)?)?\b/g;
    function fmtIso(m, y, mo, d, h, mi) {
      var mon = months[parseInt(mo, 10) - 1] || mo;
      var day = parseInt(d, 10);
      var hr = parseInt(h, 10);
      var ampm = hr >= 12 ? 'PM' : 'AM';
      var hr12 = hr % 12;
      if (hr12 === 0) hr12 = 12;
      return mon + ' ' + day + ', ' + y + ', ' + hr12 + ':' + mi + ' ' + ampm;
    }
    function formatAllTimestamps() {
      if (!document.body) return;
      var walker = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT, null, false);
      var node;
      while ((node = walker.nextNode())) {
        var parent = node.parentNode;
        if (!parent) continue;
        var tag = parent.nodeName;
        if (tag === 'SCRIPT' || tag === 'STYLE' || tag === 'TEXTAREA' || tag === 'INPUT' || tag === 'CODE' || tag === 'OPTION') continue;
        if (node.nodeValue && node.nodeValue.indexOf('T') !== -1 && isoRe.test(node.nodeValue)) {
          isoRe.lastIndex = 0;
          node.nodeValue = node.nodeValue.replace(isoRe, fmtIso);
        }
      }
    }
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', formatAllTimestamps);
    } else {
      formatAllTimestamps();
    }
  })();
</script>

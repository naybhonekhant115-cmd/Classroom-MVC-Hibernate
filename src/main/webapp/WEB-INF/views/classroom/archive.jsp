<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Archive" scope="request" />
<c:set var="activeNav" value="archive" scope="request" />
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
      <div class="page-container">
        <!-- Header & Breadcrumbs -->
        <div class="stack-sm">
          <nav class="breadcrumbs" aria-label="Breadcrumb">
            <a href="<c:url value='/explore' />">Home</a>
            <span class="material-symbols-outlined icon-xs">chevron_right</span>
            <a href="<c:url value='/classrooms/my' />">My Classrooms</a>
            <span class="material-symbols-outlined icon-xs">chevron_right</span>
            <span class="breadcrumbs-current">Archive</span>
          </nav>

          <div class="row-between row-wrap">
            <div class="stack-xs">
              <h1 class="headline-lg">Archived Classrooms, Posts &amp; Assignments</h1>
              <p class="body-md text-muted">Restore archived classrooms, announcements, or assignments back into active workspaces, or delete posts and assignments permanently.</p>
            </div>
            <a class="btn btn-secondary" href="<c:url value='/classrooms/my' />">
              <span class="material-symbols-outlined icon-sm">school</span>
              <span>Back to My Classrooms</span>
            </a>
          </div>
        </div>

        <c:set var="clsCount" value="${not empty archivedClassrooms ? archivedClassrooms.size() : 0}" />
        <c:set var="postCount" value="${not empty archivedPosts ? archivedPosts.size() : 0}" />
        <c:set var="asgCount" value="${not empty archivedAssignments ? archivedAssignments.size() : 0}" />
        <c:set var="totalArchivedCount" value="${clsCount + postCount + asgCount}" />

        <!-- Summary Metrics -->
        <section class="grid-4">
          <div class="card row-between">
            <div class="stack-xs">
              <span class="label-sm text-muted">TOTAL ARCHIVED</span>
              <div class="row"><span class="headline-lg"><c:out value="${totalArchivedCount}" /></span><span class="label-md text-muted">Items</span></div>
            </div>
            <span class="icon-box icon-box-primary"><span class="material-symbols-outlined icon-lg">inventory_2</span></span>
          </div>
          <div class="card row-between">
            <div class="stack-xs">
              <span class="label-sm text-muted">CLASSROOMS</span>
              <div class="row"><span class="headline-lg"><c:out value="${clsCount}" /></span><span class="label-md text-tertiary">Cohorts</span></div>
            </div>
            <span class="icon-box icon-box-tertiary"><span class="material-symbols-outlined icon-lg">school</span></span>
          </div>
          <div class="card row-between">
            <div class="stack-xs">
              <span class="label-sm text-muted">ARCHIVED POSTS</span>
              <div class="row"><span class="headline-lg"><c:out value="${postCount}" /></span><span class="label-md text-primary">Posts</span></div>
            </div>
            <span class="icon-box icon-box-primary"><span class="material-symbols-outlined icon-lg">campaign</span></span>
          </div>
          <div class="card row-between">
            <div class="stack-xs">
              <span class="label-sm text-muted">ASSIGNMENTS</span>
              <div class="row"><span class="headline-lg"><c:out value="${asgCount}" /></span><span class="label-md text-secondary">Tasks</span></div>
            </div>
            <span class="icon-box icon-box-secondary"><span class="material-symbols-outlined icon-lg">assignment</span></span>
          </div>
        </section>

        <!-- Filter & Search Bar -->
        <div class="card row-between row-wrap" style="padding: 12px 16px;">
          <div class="pill-group" role="group" aria-label="Archive type filters">
            <button class="filter-pill is-active" type="button" data-archive-filter="all">All (<c:out value="${totalArchivedCount}" />)</button>
            <button class="filter-pill" type="button" data-archive-filter="CLASSROOM">Classrooms (<c:out value="${clsCount}" />)</button>
            <button class="filter-pill" type="button" data-archive-filter="POST">Posts (<c:out value="${postCount}" />)</button>
            <button class="filter-pill" type="button" data-archive-filter="ASSIGNMENT">Assignments (<c:out value="${asgCount}" />)</button>
          </div>
          <div class="input-with-icon" style="width: 260px;">
            <span class="material-symbols-outlined icon-sm">search</span>
            <input id="archiveSearchInput" class="form-input" style="padding-top: 7px; padding-bottom: 7px;" type="text" placeholder="Search archived items..." />
          </div>
        </div>

        <!-- Archived Items Grid -->
        <c:choose>
          <c:when test="${totalArchivedCount > 0}">
            <section id="archiveGrid" class="grid-2">
              <c:forEach var="cls" items="${archivedClassrooms}">
                <article class="card stack-md" data-archive-type="CLASSROOM" data-archive-title="<c:out value='${cls.className} ${cls.classCode}' />">
                  <div class="row-between row-wrap">
                    <span class="badge badge-tertiary">CLASSROOM &bull; ARCHIVED</span>
                    <span class="badge badge-neutral mono">Code: <c:out value="${cls.classCode}" /></span>
                  </div>

                  <div class="stack-xs">
                    <h2 class="title-lg"><c:out value="${cls.className}" /></h2>
                    <p class="body-md text-muted line-clamp-2"><c:out value="${cls.description}" /></p>
                  </div>

                  <div class="body-sm text-muted row">
                    <span class="material-symbols-outlined icon-xs">person</span>
                    <span>Owner: <c:out value="${cls.ownerName}" /></span>
                  </div>

                  <div class="row-between" style="margin-top: auto; padding-top: 6px; border-top: 1px solid var(--color-border-subtle);">
                    <c:if test="${not empty sessionScope.currentUser && sessionScope.currentUser.id == cls.ownerId}">
                      <form method="post" action="<c:url value='/classrooms/${cls.id}/restore' />" style="margin:0;">
                        <button class="btn btn-primary btn-sm" type="submit">
                          <span class="material-symbols-outlined icon-xs">unarchive</span>
                          <span>Restore Classroom</span>
                        </button>
                      </form>
                    </c:if>
                    <a class="btn btn-tonal btn-sm" href="<c:url value='/classrooms/${cls.id}/${cls.role == "TEACHER" ? "stream" : "student"}' />">
                      <span class="material-symbols-outlined icon-xs">open_in_new</span>
                      <span>View Workspace</span>
                    </a>
                  </div>
                </article>
              </c:forEach>
              <c:forEach var="post" items="${archivedPosts}">
                <c:set var="pClsId" value="${not empty post.classroomId ? post.classroomId : 'community'}" />
                <article class="card stack-md" data-archive-type="POST" data-archive-title="<c:out value='${post.title} ${post.classroomName}' />">
                  <div class="row-between row-wrap">
                    <div class="row">
                      <span class="badge badge-primary">POST &bull; ARCHIVED</span>
                      <c:if test="${not empty post.classroomName}">
                        <a class="label-sm text-muted" href="<c:url value='/classrooms/${pClsId}/stream' />"><c:out value="${post.classroomName}" /></a>
                      </c:if>
                    </div>
                    <span class="body-sm text-subtle"><c:out value="${post.createdAt}" /></span>
                  </div>

                  <div class="stack-xs">
                    <h2 class="title-lg"><c:out value="${post.title}" /></h2>
                    <p class="body-md text-muted line-clamp-2"><c:out value="${post.content}" /></p>
                  </div>

                  <c:if test="${not empty post.materials}">
                    <div class="body-sm text-muted row">
                      <span class="material-symbols-outlined icon-xs">attachment</span>
                      <span><c:out value="${post.materials.size()}" /> attached file(s)</span>
                    </div>
                  </c:if>

                  <div class="row-between" style="margin-top: auto; padding-top: 6px; border-top: 1px solid var(--color-border-subtle);">
                    <form method="post" action="<c:url value='/classrooms/${pClsId}/posts/${post.id}/restore' />" style="margin:0;">
                      <button class="btn btn-primary btn-sm" type="submit">
                        <span class="material-symbols-outlined icon-xs">unarchive</span>
                        <span>Restore Post</span>
                      </button>
                    </form>
                    <form method="post" action="<c:url value='/classrooms/${pClsId}/posts/${post.id}/delete' />" style="margin:0;" onsubmit="return confirm('Delete this archived post permanently?');">
                      <input type="hidden" name="redirect" value="archive" />
                      <button class="btn btn-tonal btn-sm text-error" type="submit">
                        <span class="material-symbols-outlined icon-xs">delete_forever</span>
                        <span>Delete Permanently</span>
                      </button>
                    </form>
                  </div>
                </article>
              </c:forEach>

              <c:forEach var="asg" items="${archivedAssignments}">
                <c:set var="aClsId" value="${not empty asg.classroomId ? asg.classroomId : 'demo'}" />
                <article class="card stack-md" data-archive-type="ASSIGNMENT" data-archive-title="<c:out value='${asg.title} ${asg.classroomName}' />">
                  <div class="row-between row-wrap">
                    <div class="row">
                      <span class="badge badge-secondary">ASSIGNMENT &bull; ARCHIVED</span>
                      <c:if test="${not empty asg.classroomName}">
                        <a class="label-sm text-muted" href="<c:url value='/classrooms/${aClsId}/assignments' />"><c:out value="${asg.classroomName}" /></a>
                      </c:if>
                    </div>
                    <span class="badge badge-neutral"><c:out value="${asg.maxScore}" /> pts</span>
                  </div>

                  <div class="stack-xs">
                    <h2 class="title-lg"><c:out value="${asg.title}" /></h2>
                    <p class="body-md text-muted line-clamp-2"><c:out value="${asg.description}" /></p>
                  </div>

                  <div class="body-sm text-muted row">
                    <span class="material-symbols-outlined icon-xs">schedule</span>
                    <span>Due: <c:out value="${not empty asg.dueDate ? asg.dueDate : 'No due date'}" /></span>
                  </div>

                  <div class="row-between" style="margin-top: auto; padding-top: 6px; border-top: 1px solid var(--color-border-subtle);">
                    <form method="post" action="<c:url value='/classrooms/${aClsId}/assignments/${asg.id}/restore' />" style="margin:0;">
                      <button class="btn btn-primary btn-sm" type="submit">
                        <span class="material-symbols-outlined icon-xs">unarchive</span>
                        <span>Restore Assignment</span>
                      </button>
                    </form>
                    <form method="post" action="<c:url value='/classrooms/${aClsId}/assignments/${asg.id}/delete' />" style="margin:0;" onsubmit="return confirm('Delete this assignment and all student submissions permanently?');">
                      <input type="hidden" name="redirect" value="archive" />
                      <button class="btn btn-tonal btn-sm text-error" type="submit">
                        <span class="material-symbols-outlined icon-xs">delete_forever</span>
                        <span>Delete Permanently</span>
                      </button>
                    </form>
                  </div>
                </article>
              </c:forEach>
            </section>
          </c:when>

          <c:otherwise>
            <section class="card stack-md" style="text-align: center; padding: 40px 24px;">
              <span class="material-symbols-outlined text-muted" style="font-size: 40px;">archive</span>
              <div class="stack-xs">
                <h2 class="title-lg">Your Archive is empty</h2>
                <p class="body-md text-muted">Archived classroom posts and assignments will appear here so you can restore or delete them anytime.</p>
              </div>
              <div class="row" style="justify-content: center;">
                <a class="btn btn-primary" href="<c:url value='/classrooms/my' />">Go to My Classrooms</a>
              </div>
            </section>
          </c:otherwise>
        </c:choose>
      </div>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

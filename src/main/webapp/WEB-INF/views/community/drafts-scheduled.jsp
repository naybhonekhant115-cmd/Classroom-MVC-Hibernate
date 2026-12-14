<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Drafts & Scheduled" scope="request" />
<c:set var="activeNav" value="drafts" scope="request" />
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
        <div class="stack-sm">
          <nav class="breadcrumbs" aria-label="Breadcrumb">
            <a href="<c:url value='/community' />">Community Feed</a>
            <span class="material-symbols-outlined icon-xs">chevron_right</span>
            <span class="breadcrumbs-current">Drafts &amp; Scheduled</span>
          </nav>

          <div class="row-between row-wrap">
            <div class="stack-xs">
              <h1 class="headline-lg">My Draft Posts (<c:out value="${not empty draftItems ? draftItems.size() : 0}" />)</h1>
              <p class="body-md text-muted">Review your saved draft posts and publish them to the Community Feed whenever you are ready.</p>
            </div>
            <div class="row">
              <a class="btn btn-secondary" href="<c:url value='/community' />">
                <span class="material-symbols-outlined icon-sm">forum</span>
                <span>Back to Community Feed</span>
              </a>
            </div>
          </div>
        </div>

        <c:choose>
          <c:when test="${not empty draftItems}">
            <section class="grid-2">
              <c:forEach var="item" items="${draftItems}">
                <article class="card stack-md">
                  <div class="row-between row-wrap">
                    <div class="row row-wrap">
                      <span class="badge badge-tertiary"><c:out value="${item.status}" /></span>
                      <c:if test="${not empty item.taggedClassroomId && not empty item.taggedClassroomName}">
                        <span class="badge badge-secondary">
                          <span class="material-symbols-outlined icon-xs">sell</span>
                          <span><c:out value="${item.taggedClassroomName}" /></span>
                          <span>&bull;</span>
                          <c:choose>
                            <c:when test="${item.taggedClassroomRole == 'TEACHER'}"><strong>Teacher</strong></c:when>
                            <c:when test="${item.taggedClassroomRole == 'STUDENT'}"><strong>Student</strong></c:when>
                            <c:otherwise><strong>Explorer (Not Joined)</strong></c:otherwise>
                          </c:choose>
                        </span>
                      </c:if>
                    </div>
                    <span class="body-sm text-subtle">Saved <c:out value="${item.updatedAt}" /></span>
                  </div>
                  <div class="stack-xs">
                    <h2 class="title-lg"><c:out value="${item.title}" /></h2>
                    <p class="body-md text-muted"><c:out value="${item.content}" /></p>
                  </div>
                  <div class="row-between" style="margin-top: auto; padding-top: 8px; border-top: 1px solid var(--color-border-subtle);">
                    <form method="post" action="<c:url value='/classrooms/drafts/${item.id}/publish' />" style="margin:0;">
                      <button class="btn btn-primary btn-sm" type="submit">
                        <span class="material-symbols-outlined icon-xs">publish</span>
                        <span>Publish Now</span>
                      </button>
                    </form>
                    <form method="post" action="<c:url value='/classrooms/drafts/${item.id}/delete' />" style="margin:0;" onsubmit="return confirm('Delete this draft permanently?');">
                      <button class="btn btn-tonal btn-sm text-error" type="submit">
                        <span class="material-symbols-outlined icon-xs">delete</span>
                        <span>Delete Draft</span>
                      </button>
                    </form>
                  </div>
                </article>
              </c:forEach>
            </section>
          </c:when>

          <c:otherwise>
            <section class="card stack-md" style="text-align: center; padding: 40px 24px;">
              <span class="material-symbols-outlined text-muted" style="font-size: 38px;">edit_note</span>
              <div class="stack-xs">
                <h2 class="title-lg">No saved drafts</h2>
                <p class="body-sm text-muted">When you click "Save Draft" in the Community Feed composer, your drafts will appear here.</p>
              </div>
              <div class="row" style="justify-content: center;">
                <a class="btn btn-primary" href="<c:url value='/community' />">Create a Community Post</a>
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

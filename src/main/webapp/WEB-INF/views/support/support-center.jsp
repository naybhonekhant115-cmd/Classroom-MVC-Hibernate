<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Support Center" scope="request" />
<c:set var="activeNav" value="support-center" scope="request" />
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
        <div class="row-between row-wrap">
          <div class="stack-xs">
            <div class="row">
              <h1 class="headline-lg">Support Center</h1>
              <span class="badge badge-secondary">Direct Admin Desk</span>
            </div>
            <p class="body-md text-muted">
              Request custom classroom categories or community tags, track approval status, and message the Admin team directly.
            </p>
          </div>
          <c:if test="${sessionScope.currentUser.role == 'ADMIN'}">
            <a class="btn btn-primary btn-sm" href="<c:url value='/control-hub?tab=requests' />">
              <span class="material-symbols-outlined icon-sm">admin_panel_settings</span>
              <span>Open Control Hub</span>
            </a>
          </c:if>
        </div>

        <c:if test="${not empty successMessage}">
          <div class="alert-banner alert-success">
            <span class="row"><span class="material-symbols-outlined icon-sm">check_circle</span> <c:out value="${successMessage}" /></span>
          </div>
        </c:if>

        <c:if test="${sessionScope.currentUser.banned || not empty bannedClassrooms || (sessionScope.currentUser.role == 'ADMIN' && not empty activeThreadUser && (activeThreadUser.banned || not empty threadUserBannedClassrooms))}">
          <section class="card stack-md" style="border-left: 4px solid var(--color-error);">
            <div class="row-between row-wrap">
              <div class="row">
                <span class="icon-box icon-box-error" style="width: 36px; height: 36px;">
                  <span class="material-symbols-outlined icon-sm">gavel</span>
                </span>
                <div>
                  <h2 class="title-lg text-error">Moderation &amp; Ban Details</h2>
                  <p class="body-sm text-muted">Review the ban reason and administrator details below, or send a message in the Support Chat to appeal.</p>
                </div>
              </div>
              <div class="stack-xs" style="align-items: flex-end;">
                <button type="button" class="btn btn-tonal btn-sm" onclick="document.getElementById('supportAppealEmailBox').classList.toggle('is-hidden')">
                  <span class="material-symbols-outlined icon-xs">mail</span>
                  <span>Contact Support</span>
                </button>
                <div id="supportAppealEmailBox" class="is-hidden body-sm">
                  Admin Email: <a href="mailto:naybhonekhant115@gmail.com" class="text-primary" style="font-weight: 700;">naybhonekhant115@gmail.com</a>
                </div>
              </div>
            </div>

            <c:if test="${sessionScope.currentUser.banned}">
              <div class="card-soft stack-xs" style="border: 1px solid rgba(220, 38, 38, 0.25);">
                <div class="row">
                  <span class="badge badge-error">ACCOUNT SUSPENDED</span>
                  <strong class="label-lg"><c:out value="${sessionScope.currentUser.userName}" /></strong>
                </div>
                <p class="body-sm"><strong>Ban Reason:</strong> <c:out value="${not empty sessionScope.currentUser.banReason ? sessionScope.currentUser.banReason : 'Policy Violation'}" /></p>
                <p class="body-sm text-muted"><strong>Detail:</strong> <c:out value="${not empty sessionScope.currentUser.banMessage ? sessionScope.currentUser.banMessage : 'No additional details provided.'}" /></p>
              </div>
            </c:if>

            <c:forEach var="bcls" items="${bannedClassrooms}">
              <div class="card-soft stack-xs" style="border: 1px solid rgba(220, 38, 38, 0.25);">
                <div class="row-between row-wrap">
                  <div class="row">
                    <span class="badge badge-error">CLASSROOM BANNED</span>
                    <strong class="label-lg"><c:out value="${bcls.className}" /></strong>
                  </div>
                  <span class="body-sm text-subtle"><c:out value="${bcls.updatedAt}" /></span>
                </div>
                <p class="body-sm"><strong>Ban Reason:</strong> <c:out value="${not empty bcls.banReason ? bcls.banReason : 'Policy Violation'}" /></p>
                <p class="body-sm text-muted"><strong>Detail:</strong> <c:out value="${not empty bcls.banMessage ? bcls.banMessage : 'No additional details provided.'}" /></p>
              </div>
            </c:forEach>

            <c:if test="${sessionScope.currentUser.role == 'ADMIN' && not empty activeThreadUser}">
              <c:if test="${activeThreadUser.banned}">
                <div class="card-soft stack-xs" style="border: 1px solid rgba(220, 38, 38, 0.25);">
                  <div class="row">
                    <span class="badge badge-error">USER BANNED</span>
                    <strong class="label-lg"><c:out value="${activeThreadUser.userName}" /></strong>
                  </div>
                  <p class="body-sm"><strong>Ban Reason:</strong> <c:out value="${not empty activeThreadUser.banReason ? activeThreadUser.banReason : 'Policy Violation'}" /></p>
                  <p class="body-sm text-muted"><strong>Detail:</strong> <c:out value="${not empty activeThreadUser.banMessage ? activeThreadUser.banMessage : 'No additional details provided.'}" /></p>
                </div>
              </c:if>
              <c:forEach var="tbcls" items="${threadUserBannedClassrooms}">
                <div class="card-soft stack-xs" style="border: 1px solid rgba(220, 38, 38, 0.25);">
                  <div class="row">
                    <span class="badge badge-error">USER CLASSROOM BANNED</span>
                    <strong class="label-lg"><c:out value="${tbcls.className}" /></strong>
                  </div>
                  <p class="body-sm"><strong>Ban Reason:</strong> <c:out value="${not empty tbcls.banReason ? tbcls.banReason : 'Policy Violation'}" /></p>
                  <p class="body-sm text-muted"><strong>Detail:</strong> <c:out value="${not empty tbcls.banMessage ? tbcls.banMessage : 'No additional details provided.'}" /></p>
                </div>
              </c:forEach>
            </c:if>
          </section>
        </c:if>

        <div class="grid-12">
          <!-- Left 5 Cols: Request Custom Category / Tag & Request Status -->
          <div class="col-5 stack-lg">
            <section class="card stack-md">
              <div class="row-between row-wrap" style="gap: 10px;">
                <div class="stack-xs">
                  <h2 class="title-lg row">
                    <span class="material-symbols-outlined text-primary">add_circle</span>
                    <span>Custom Categories &amp; Tags</span>
                  </h2>
                  <p class="body-sm text-muted">Need a new classroom subject category or Community Feed topic tag?</p>
                </div>
                <button class="btn btn-primary btn-sm" type="button" data-toggle-target="catTagRequestFormWrap">
                  <span class="material-symbols-outlined icon-xs">add</span>
                  <span>Request Category or Tag</span>
                </button>
              </div>

              <form id="catTagRequestFormWrap" class="stack-md is-hidden" method="post" action="<c:url value='/support-center/requests' />" style="padding-top: 12px; border-top: 1px solid var(--color-border-subtle);">
                <div class="grid-2">
                  <div class="form-group">
                    <label class="form-label" for="reqTypeSelect">Request Type</label>
                    <select id="reqTypeSelect" name="type" class="form-select">
                      <option value="CATEGORY">Classroom Category</option>
                      <option value="TAG">Community Tag</option>
                    </select>
                  </div>
                  <div class="form-group">
                    <label class="form-label" for="reqNameInput">Proposed Name <span class="text-error">*</span></label>
                    <input id="reqNameInput" name="name" class="form-input" type="text" required maxlength="60" placeholder="e.g. Robotics & IoT" />
                  </div>
                </div>

                <div class="form-group">
                  <label class="form-label" for="reqNoteInput">Reason / Details (Optional)</label>
                  <textarea id="reqNoteInput" name="note" class="form-textarea" rows="2" placeholder="Briefly describe how this category or tag will be used..."></textarea>
                </div>

                <div class="row" style="justify-content: flex-end; gap: 8px;">
                  <button class="btn btn-ghost btn-sm" type="button" data-toggle-target="catTagRequestFormWrap">Cancel</button>
                  <button class="btn btn-primary btn-sm" type="submit">
                    <span class="material-symbols-outlined icon-xs">send</span>
                    <span>Submit Request to Admin</span>
                  </button>
                </div>
              </form>
            </section>

            <!-- User's Submitted Requests (or All Requests for Admin) -->
            <section class="card stack-md">
              <h2 class="title-md row">
                <span class="material-symbols-outlined text-secondary">history</span>
                <span><c:out value="${sessionScope.currentUser.role == 'ADMIN' ? 'Recent Category & Tag Requests' : 'My Category & Tag Requests'}" /></span>
              </h2>

              <c:set var="reqList" value="${sessionScope.currentUser.role == 'ADMIN' ? allRequests : myRequests}" />
              <c:choose>
                <c:when test="${not empty reqList}">
                  <div class="stack-sm">
                    <c:forEach var="r" items="${reqList}">
                      <div class="card-soft stack-xs">
                        <div class="row-between">
                          <div class="row">
                            <span class="badge ${r.type == 'CATEGORY' ? 'badge-primary' : 'badge-secondary'}"><c:out value="${r.type}" /></span>
                            <strong class="label-lg"><c:out value="${r.name}" /></strong>
                          </div>
                          <span class="badge ${r.status == 'ACCEPTED' ? 'badge-secondary' : (r.status == 'DECLINED' ? 'badge-error' : 'badge-tertiary')}">
                            <c:out value="${r.status}" />
                          </span>
                        </div>
                        <c:if test="${not empty r.note}">
                          <span class="body-sm text-muted"><c:out value="${r.note}" /></span>
                        </c:if>
                        <c:if test="${not empty r.adminNote}">
                          <span class="body-sm text-primary">Admin reply: "<c:out value="${r.adminNote}" />"</span>
                        </c:if>
                      </div>
                    </c:forEach>
                  </div>
                </c:when>
                <c:otherwise>
                  <p class="body-sm text-muted">No category or tag requests submitted yet.</p>
                </c:otherwise>
              </c:choose>
            </section>
          </div>

          <!-- Right 7 Cols: Direct Text Chat with Admin -->
          <div class="col-7 stack-lg">
            <section class="card stack-md">
              <div class="row-between" style="border-bottom: 1px solid var(--color-border-subtle); padding-bottom: 12px;">
                <div class="row">
                  <span class="icon-box icon-box-primary" style="width: 36px; height: 36px;">
                    <span class="material-symbols-outlined icon-sm">support_agent</span>
                  </span>
                  <div>
                    <h2 class="title-lg">
                      <c:choose>
                        <c:when test="${sessionScope.currentUser.role == 'ADMIN' && not empty activeThreadUser}">
                          Chat with <c:out value="${activeThreadUser.userName}" />
                        </c:when>
                        <c:otherwise>Direct Message with Admin Support</c:otherwise>
                      </c:choose>
                    </h2>
                    <p class="body-sm text-muted">Ask questions, follow up on custom categories/tags, or get help with your classrooms.</p>
                  </div>
                </div>

                <c:if test="${sessionScope.currentUser.role == 'ADMIN' && not empty allUsers}">
                  <form method="get" action="<c:url value='/support-center' />">
                    <select name="threadUserId" class="form-select" style="width: auto; padding: 6px 28px 6px 10px;" onchange="this.form.submit()">
                      <c:forEach var="u" items="${allUsers}">
                        <c:if test="${u.id != sessionScope.currentUser.id}">
                          <option value="<c:out value='${u.id}' />" ${not empty activeThreadUser && activeThreadUser.id == u.id ? 'selected' : ''}>
                            <c:out value="${u.userName}" />
                          </option>
                        </c:if>
                      </c:forEach>
                    </select>
                  </form>
                </c:if>
              </div>

              <div class="stack-sm" style="min-height: 300px; max-height: 420px; overflow-y: auto; padding: 6px 2px;">
                <c:choose>
                  <c:when test="${not empty chatMessages}">
                    <c:forEach var="msg" items="${chatMessages}">
                      <c:set var="isMine" value="${msg.senderId == sessionScope.currentUser.id}" />
                      <div class="card-soft stack-xs" style="${isMine ? 'margin-left: 56px; border-color: var(--color-primary-fixed-dim);' : 'margin-right: 56px;'}">
                        <div class="row-between">
                          <strong class="label-md ${msg.fromAdmin ? 'text-primary' : ''}">
                            <c:out value="${msg.senderName}" />
                            <c:if test="${msg.fromAdmin}"> &bull; Admin</c:if>
                          </strong>
                          <span class="body-sm text-subtle"><c:out value="${msg.createdAt}" /></span>
                        </div>
                        <p class="body-md"><c:out value="${msg.content}" /></p>
                      </div>
                    </c:forEach>
                  </c:when>
                  <c:otherwise>
                    <div class="card-soft stack-xs" style="text-align: center; padding: 36px 20px;">
                      <span class="material-symbols-outlined text-muted" style="font-size: 32px;">chat_bubble_outline</span>
                      <strong class="title-md">Start a conversation</strong>
                      <p class="body-sm text-muted">Send a message below to chat directly with the administrator.</p>
                    </div>
                  </c:otherwise>
                </c:choose>
              </div>

              <form class="row" method="post" action="<c:url value='/support-center/messages' />">
                <c:if test="${not empty activeThreadUser}">
                  <input type="hidden" name="threadUserId" value="<c:out value='${activeThreadUser.id}' />" />
                </c:if>
                <input class="form-input" name="content" type="text" required placeholder="Type your message..." />
                <button class="btn btn-primary" type="submit">
                  <span class="material-symbols-outlined icon-sm">send</span>
                  <span>Send</span>
                </button>
              </form>
            </section>
          </div>
        </div>
      </div>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Direct Messages" scope="request" />
<c:set var="activeNav" value="messages" scope="request" />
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
            <h1 class="headline-lg">Direct Messages</h1>
            <p class="body-md text-muted">Message teachers, students, and peers across Global Classroom, and share photos or study files.</p>
          </div>
        </div>

        <div class="grid-12">
          <!-- Left 4 Cols: People & Conversation Directory -->
          <aside class="col-4 card stack-md">
            <div class="row-between">
              <h2 class="title-md row"><span class="material-symbols-outlined text-primary">people</span> Classmates &amp; Chats</h2>
            </div>

            <div class="input-with-icon">
              <span class="material-symbols-outlined icon-sm">search</span>
              <input id="peopleSearchInput" class="form-input" style="padding-top: 6px; padding-bottom: 6px;" type="text" placeholder="Search classmate or chat..." />
            </div>

            <div class="stack-xs" style="max-height: 460px; overflow-y: auto;">
              <c:choose>
                <c:when test="${not empty contacts}">
                  <c:forEach var="u" items="${contacts}">
                    <c:if test="${u.id != sessionScope.currentUser.id}">
                      <a class="quick-item js-person-row ${not empty activePartner && activePartner.id == u.id ? 'is-active' : ''}"
                         data-person-search="<c:out value='${u.userName} ${u.email}' />"
                         href="<c:url value='/messages?userId=${u.id}' />">
                        <div class="row" style="min-width: 0;">
                          <span class="avatar avatar-sm avatar-indigo">
                            <c:choose>
                              <c:when test="${not empty u.profilePhoto}">
                                <img src="<c:url value='${u.profilePhoto}' />" alt="User" />
                              </c:when>
                              <c:otherwise>
                                <c:out value="${not empty u.userName ? u.userName.substring(0, 1).toUpperCase() : 'U'}" />
                              </c:otherwise>
                            </c:choose>
                          </span>
                          <div style="min-width: 0;">
                            <strong class="label-md truncate" style="display:block;"><c:out value="${u.userName}" /></strong>
                            <span class="body-sm text-muted truncate" style="display:block;"><c:out value="${u.email}" /></span>
                          </div>
                        </div>
                        <span class="material-symbols-outlined icon-sm text-muted">chevron_right</span>
                      </a>
                    </c:if>
                  </c:forEach>
                </c:when>
                <c:otherwise>
                  <p class="body-sm text-muted" style="padding: 12px 4px;">
                    No classmates or active conversations yet. Join a classroom or click Message on someone's profile to start chatting.
                  </p>
                </c:otherwise>
              </c:choose>
            </div>
          </aside>

          <!-- Right 8 Cols: Active 1-on-1 Chat Thread with Photo & File Sharing -->
          <section class="col-8 card stack-md">
            <c:choose>
              <c:when test="${not empty activePartner}">
                <div class="row-between" style="border-bottom: 1px solid var(--color-border-subtle); padding-bottom: 12px;">
                  <div class="row">
                    <a href="<c:url value='/profile/${activePartner.id}' />" title="View profile">
                      <span class="avatar avatar-md avatar-indigo">
                        <c:choose>
                          <c:when test="${not empty activePartner.profilePhoto}">
                            <img src="<c:url value='${activePartner.profilePhoto}' />" alt="Partner" />
                          </c:when>
                          <c:otherwise>
                            <c:out value="${not empty activePartner.userName ? activePartner.userName.substring(0, 1).toUpperCase() : 'U'}" />
                          </c:otherwise>
                        </c:choose>
                      </span>
                    </a>
                    <div>
                      <a class="title-lg text-primary" href="<c:url value='/profile/${activePartner.id}' />"><c:out value="${activePartner.userName}" /></a>
                      <div class="body-sm text-muted"><c:out value="${activePartner.email}" /></div>
                    </div>
                  </div>
                  <a class="btn btn-secondary btn-sm" href="<c:url value='/profile/${activePartner.id}' />">
                    <span class="material-symbols-outlined icon-xs">badge</span>
                    <span>View Profile</span>
                  </a>
                </div>

                <!-- Messages Stream -->
                <div class="stack-sm" style="min-height: 320px; max-height: 440px; overflow-y: auto; padding: 6px 2px;">
                  <c:choose>
                    <c:when test="${not empty directMessages}">
                      <c:forEach var="dm" items="${directMessages}">
                        <c:set var="isMine" value="${dm.senderId == sessionScope.currentUser.id}" />
                        <div class="card-soft stack-xs"
                             style="${isMine ? 'margin-left: 56px; border-color: var(--color-primary-fixed-dim);' : 'margin-right: 56px;'}"
                             data-file-url="<c:if test='${not empty dm.fileUrl}'><c:url value='${dm.fileUrl}' /></c:if>"
                             data-file-type="<c:out value='${dm.fileType}' />"
                             data-file-name="<c:out value='${dm.fileName}' />">
                          <div class="row-between">
                            <a class="label-md ${isMine ? 'text-primary' : ''}" href="<c:url value='/profile/${dm.senderId}' />"><strong><c:out value="${dm.senderName}" /></strong></a>
                            <span class="body-sm text-subtle"><c:out value="${dm.createdAt}" /></span>
                          </div>
                          <c:if test="${not empty dm.content}">
                            <p class="body-md"><c:out value="${dm.content}" /></p>
                          </c:if>
                          <div class="js-image-preview-slot"></div>
                          <c:if test="${not empty dm.fileUrl}">
                            <div class="row-between">
                              <a class="label-sm text-primary row" href="<c:url value='${dm.fileUrl}' />" target="_blank" download="<c:out value='${dm.fileName}' />">
                                <span class="material-symbols-outlined icon-xs">attachment</span>
                                <span><c:out value="${dm.fileName}" /></span>
                              </a>
                              <button class="btn btn-tonal btn-sm js-image-preview-btn is-hidden" type="button">
                                <span class="material-symbols-outlined icon-xs">visibility</span> Preview
                              </button>
                            </div>
                          </c:if>
                        </div>
                      </c:forEach>
                    </c:when>
                    <c:otherwise>
                      <div class="card-soft stack-xs" style="text-align: center; padding: 36px 20px;">
                        <span class="material-symbols-outlined text-muted" style="font-size: 32px;">chat</span>
                        <strong class="title-md">No messages with <c:out value="${activePartner.userName}" /> yet</strong>
                        <p class="body-sm text-muted">Send a message, photo, or file below to start chatting.</p>
                      </div>
                    </c:otherwise>
                  </c:choose>
                </div>

                <!-- Message & Photo/File Composer -->
                <form class="stack-sm" method="post" enctype="multipart/form-data" action="<c:url value='/messages/send' />">
                  <input type="hidden" name="receiverId" value="<c:out value='${activePartner.id}' />" />
                  <div class="row">
                    <input class="form-input" name="content" type="text" placeholder="Write a message to <c:out value='${activePartner.userName}' />..." />
                    <input class="form-input" style="max-width: 220px;" name="file" type="file" title="Attach photo or file" />
                    <button class="btn btn-primary" type="submit" style="flex-shrink: 0;">
                      <span class="material-symbols-outlined icon-sm">send</span>
                      <span>Send</span>
                    </button>
                  </div>
                </form>
              </c:when>
              <c:otherwise>
                <p class="body-sm text-muted">Select a user from the directory on the left to start messaging.</p>
              </c:otherwise>
            </c:choose>
          </section>
        </div>
      </div>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

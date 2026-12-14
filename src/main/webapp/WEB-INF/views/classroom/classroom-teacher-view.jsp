<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="activeTab" value="${not empty activeTab ? activeTab : 'stream'}" scope="request" />
<c:set var="pageTitle" value="${activeTab == 'materials' ? 'Classroom Materials' : 'Classroom Stream'}" scope="request" />
<c:set var="activeNav" value="my-classrooms" scope="request" />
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
        <%@ include file="/WEB-INF/fragments/classroom-hero.jsp" %>

        <c:if test="${not empty successMessage}">
          <div class="alert-banner alert-success">
            <span class="row"><span class="material-symbols-outlined icon-sm">check_circle</span> <c:out value="${successMessage}" /></span>
          </div>
        </c:if>
        <c:if test="${not empty errorMessage}">
          <div class="alert-banner alert-error">
            <span class="row"><span class="material-symbols-outlined icon-sm">error</span> <c:out value="${errorMessage}" /></span>
          </div>
        </c:if>

        <!-- 8-Col Stream / Materials Feed + 4-Col Classroom Tools Sidebar -->
        <div class="grid-12">
          <div class="col-8 stack-lg">
            <%-- STREAM TAB VIEW --%>
            <c:if test="${activeTab == 'stream'}">
              <div class="card row-between row-wrap" style="padding: 12px 16px;">
                <div class="row">
                  <span class="material-symbols-outlined text-primary">dynamic_feed</span>
                  <div>
                    <h2 class="title-md">Classroom Stream (<c:out value="${not empty streamTotalCount ? streamTotalCount : 0}" />)</h2>
                    <span class="body-sm text-muted">Announcements, materials, assignments, quizzes &amp; questions</span>
                  </div>
                </div>
                <c:if test="${classroom.role == 'TEACHER' || empty classroom.role}">
                  <div style="position: relative;">
                    <button id="createClassworkMenuBtn" class="btn btn-primary btn-sm" type="button"
                            onclick="document.getElementById('createClassworkDropdown').classList.toggle('is-hidden');">
                      <span class="material-symbols-outlined icon-sm">add_circle</span>
                      <span>Create Classwork</span>
                      <span class="material-symbols-outlined icon-sm">expand_more</span>
                    </button>
                    <div id="createClassworkDropdown" class="card stack-xs is-hidden"
                         style="position: absolute; right: 0; top: calc(100% + 6px); width: 220px; padding: 8px; z-index: 40; box-shadow: 0 12px 28px rgba(15, 23, 42, 0.16);">
                      <button type="button" class="quick-item" style="width: 100%; border: none; background: transparent; cursor: pointer; text-align: left;"
                              onclick="openStreamClassworkModal('createClassroomPostModal')">
                        <span class="row"><span class="material-symbols-outlined icon-sm text-primary">campaign</span> <span>Announcement</span></span>
                      </button>
                      <button type="button" class="quick-item" style="width: 100%; border: none; background: transparent; cursor: pointer; text-align: left;"
                              onclick="openStreamClassworkModal('createStreamAssignmentModal')">
                        <span class="row"><span class="material-symbols-outlined icon-sm text-secondary">assignment_add</span> <span>Assignment</span></span>
                      </button>
                      <button type="button" class="quick-item" style="width: 100%; border: none; background: transparent; cursor: pointer; text-align: left;"
                              onclick="openStreamClassworkModal('createStreamQuizModal')">
                        <span class="row"><span class="material-symbols-outlined icon-sm text-primary">quiz</span> <span>Quiz</span></span>
                      </button>
                      <button type="button" class="quick-item" style="width: 100%; border: none; background: transparent; cursor: pointer; text-align: left;"
                              onclick="openStreamClassworkModal('createStreamQuestionModal')">
                        <span class="row"><span class="material-symbols-outlined icon-sm text-secondary">help</span> <span>Question</span></span>
                      </button>
                    </div>
                  </div>
                </c:if>
              </div>

              <c:choose>
                <c:when test="${not empty streamFeed}">
                  <div class="stack-md">
                    <c:forEach var="feedItem" items="${streamFeed}">
                      <%-- 1. ANNOUNCEMENT POST --%>
                      <c:if test="${feedItem.itemType == 'POST'}">
                        <c:set var="post" value="${feedItem.post}" />
                        <article class="card stack-md">
                          <div class="row-between row-wrap">
                            <div class="row">
                              <a href="<c:url value='/profile/${post.authorId}' />" title="View profile">
                                <span class="avatar avatar-sm avatar-indigo">
                                  <c:choose>
                                    <c:when test="${not empty post.authorProfilePhoto}">
                                      <img src="<c:url value='${post.authorProfilePhoto}' />" alt="Author" />
                                    </c:when>
                                    <c:otherwise>
                                      <c:out value="${not empty post.authorName ? post.authorName.substring(0, 1).toUpperCase() : 'T'}" />
                                    </c:otherwise>
                                  </c:choose>
                                </span>
                              </a>
                              <div>
                                <div class="row row-wrap">
                                  <strong class="label-lg">Teacher: <a class="text-primary" href="<c:url value='/profile/${post.authorId}' />"><c:out value="${post.authorName}" /></a></strong>
                                  <span class="badge badge-primary">Announcement</span>
                                </div>
                                <span class="body-sm text-muted"><c:out value="${post.createdAt}" /></span>
                              </div>
                            </div>
                            <div class="row">
                              <c:if test="${classroom.role == 'TEACHER' || empty classroom.role || (not empty sessionScope.currentUser && sessionScope.currentUser.id == post.authorId)}">
                                <form method="post" action="<c:url value='/classrooms/${clsId}/posts/${post.id}/archive' />" style="display:inline-flex; margin:0;">
                                  <button class="btn btn-tonal btn-sm" type="submit" title="Archive post">
                                    <span class="material-symbols-outlined icon-xs">archive</span>
                                    <span>Archive</span>
                                  </button>
                                </form>
                                <form method="post" action="<c:url value='/classrooms/${clsId}/posts/${post.id}/delete' />" style="display:inline-flex; margin:0;" onsubmit="return confirm('Delete this post permanently?');">
                                  <button class="btn btn-tonal btn-sm text-error" type="submit" title="Delete post">
                                    <span class="material-symbols-outlined icon-xs">delete</span>
                                    <span>Delete</span>
                                  </button>
                                </form>
                              </c:if>
                            </div>
                          </div>
                          <div class="stack-xs">
                            <h4 class="title-lg"><c:out value="${post.title}" /></h4>
                            <p class="body-md text-muted"><c:out value="${post.content}" /></p>
                          </div>

                          <c:if test="${not empty post.materials}">
                            <div class="grid-2">
                              <c:forEach var="pmat" items="${post.materials}">
                                <div class="attachment-card"
                                     data-file-url="<c:url value='${pmat.fileUrl}' />"
                                     data-file-type="<c:out value='${pmat.fileType}' />"
                                     data-file-name="<c:out value='${pmat.fileName}' />">
                                  <div class="js-image-preview-slot"></div>
                                  <div class="row-between">
                                    <div class="row" style="min-width: 0;">
                                      <span class="icon-box icon-box-primary"><span class="material-symbols-outlined icon-sm">attachment</span></span>
                                      <div style="min-width: 0;">
                                        <strong class="label-md truncate" style="display:block;"><c:out value="${pmat.fileName}" /></strong>
                                        <div class="body-sm text-muted"><c:out value="${not empty pmat.fileType ? pmat.fileType : 'FILE'}" /></div>
                                      </div>
                                    </div>
                                    <div class="row">
                                      <button class="btn btn-tonal btn-sm js-image-preview-btn is-hidden" type="button">
                                        <span class="material-symbols-outlined icon-xs">visibility</span> Preview
                                      </button>
                                      <a class="btn btn-tonal btn-sm" href="<c:url value='${pmat.fileUrl}' />" target="_blank" download="<c:out value='${pmat.fileName}' />">
                                        <span class="material-symbols-outlined icon-xs">download</span>
                                      </a>
                                    </div>
                                  </div>
                                </div>
                              </c:forEach>
                            </div>
                          </c:if>

                          <div class="row" style="padding-top: 6px; border-top: 1px solid var(--color-border-subtle);">
                            <button class="btn btn-tonal btn-sm" type="button"
                                    onclick="document.getElementById('cls-comments-${post.id}').classList.toggle('is-hidden');">
                              <span class="material-symbols-outlined icon-xs">chat_bubble</span>
                              <span>Comments (<c:out value="${post.comments.size()}" />)</span>
                            </button>
                          </div>
                          <div id="cls-comments-${post.id}" class="comment-box is-hidden">
                            <span class="label-md text-primary row">
                              <span class="material-symbols-outlined icon-sm">forum</span>
                              <span>Comments (<c:out value="${post.comments.size()}" />)</span>
                            </span>
                            <c:forEach var="cmt" items="${post.comments}">
                              <div class="comment-item">
                                <a href="<c:url value='/profile/${cmt.authorId}' />" title="View profile">
                                  <span class="avatar avatar-sm">
                                    <c:choose>
                                      <c:when test="${not empty cmt.authorProfilePhoto}">
                                        <img src="<c:url value='${cmt.authorProfilePhoto}' />" alt="Author" />
                                      </c:when>
                                      <c:otherwise>
                                        <c:out value="${not empty cmt.authorName ? cmt.authorName.substring(0, 1).toUpperCase() : 'U'}" />
                                      </c:otherwise>
                                    </c:choose>
                                  </span>
                                </a>
                                <div class="stack-xs" style="flex:1;">
                                  <div class="row-between">
                                    <a class="label-md text-primary" href="<c:url value='/profile/${cmt.authorId}' />"><strong><c:out value="${cmt.authorName}" /></strong></a>
                                    <div class="row" style="gap: 6px; align-items: center;">
                                      <span class="body-sm text-subtle"><c:out value="${cmt.createdAt}" /></span>
                                      <c:if test="${not empty sessionScope.currentUser && sessionScope.currentUser.id == cmt.authorId}">
                                        <form method="post" action="<c:url value='/classrooms/${clsId}/comments/${cmt.id}/delete' />" style="display:inline-flex; margin:0;" onsubmit="return confirm('Delete this comment?');">
                                          <input type="hidden" name="targetType" value="POST" />
                                          <input type="hidden" name="targetId" value="<c:out value='${post.id}' />" />
                                          <button class="btn-icon text-error" type="submit" title="Delete comment" style="padding: 2px;">
                                            <span class="material-symbols-outlined icon-xs">delete</span>
                                          </button>
                                        </form>
                                      </c:if>
                                    </div>
                                  </div>
                                  <p class="body-sm"><c:out value="${cmt.content}" /></p>
                                </div>
                              </div>
                            </c:forEach>
                            <form class="row" method="post" action="<c:url value='/classrooms/${clsId}/comments' />">
                              <input type="hidden" name="targetType" value="POST" />
                              <input type="hidden" name="targetId" value="<c:out value='${post.id}' />" />
                              <input class="form-input" style="padding: 8px 12px;" name="content" type="text" required placeholder="Write a comment on this post..." />
                              <button class="btn btn-tonal btn-sm" type="submit">Comment</button>
                            </form>
                          </div>
                        </article>
                      </c:if>

                      <%-- 2. LEARNING MATERIAL --%>
                      <c:if test="${feedItem.itemType == 'MATERIAL'}">
                        <c:set var="mat" value="${feedItem.material}" />
                        <article class="card stack-sm"
                                 data-file-url="<c:url value='${mat.fileUrl}' />"
                                 data-file-type="<c:out value='${mat.fileType}' />"
                                 data-file-name="<c:out value='${mat.fileName}' />">
                          <div class="row-between row-wrap" style="align-items: flex-start;">
                            <div class="row-md" style="align-items: flex-start;">
                              <span class="icon-box icon-box-error"><span class="material-symbols-outlined icon-sm">description</span></span>
                              <div class="stack-xs">
                                <div class="row row-wrap">
                                  <span class="badge badge-neutral">Material</span>
                                  <span class="body-sm text-muted"><c:out value="${mat.uploadedAt}" /></span>
                                </div>
                                <h4 class="title-md"><c:out value="${mat.title}" /></h4>
                                <c:if test="${not empty mat.description}">
                                  <p class="body-sm text-muted"><c:out value="${mat.description}" /></p>
                                </c:if>
                                <span class="body-sm text-subtle"><c:out value="${mat.fileName}" /> &bull; <c:out value="${mat.fileType}" /></span>
                              </div>
                            </div>
                            <div class="row">
                              <button class="btn btn-tonal btn-sm js-image-preview-btn is-hidden" type="button">
                                <span class="material-symbols-outlined icon-xs">visibility</span> Preview
                              </button>
                              <a class="btn btn-tonal btn-sm" href="<c:url value='${mat.fileUrl}' />" target="_blank" download="<c:out value='${mat.fileName}' />">
                                <span class="material-symbols-outlined icon-xs">download</span> Download
                              </a>
                              <a class="btn btn-ghost btn-sm" href="<c:url value='/classrooms/${clsId}/materials' />">Materials</a>
                            </div>
                          </div>
                          <div class="js-image-preview-slot"></div>
                        </article>
                      </c:if>

                      <%-- 3. ASSIGNMENT --%>
                      <c:if test="${feedItem.itemType == 'ASSIGNMENT'}">
                        <c:set var="asg" value="${feedItem.assignment}" />
                        <article class="card row-between row-wrap" style="gap: 12px;">
                          <div class="row-md" style="align-items: flex-start; flex: 1; min-width: 240px;">
                            <span class="icon-box icon-box-secondary"><span class="material-symbols-outlined icon-sm">assignment</span></span>
                            <div class="stack-xs">
                              <div class="row row-wrap">
                                <span class="badge badge-secondary">Assignment</span>
                                <span class="badge badge-neutral"><c:out value="${asg.maxScore}" /> pts</span>
                                <c:if test="${asg.specificStudentsOnly}">
                                  <span class="badge badge-neutral">Selected Students</span>
                                </c:if>
                              </div>
                              <h4 class="title-md"><c:out value="${asg.title}" /></h4>
                              <div class="body-sm text-muted">
                                Posted by <a class="text-primary" href="<c:url value='/profile/${not empty asg.createdById ? asg.createdById : classroom.ownerId}' />"><strong><c:out value="${not empty asg.createdByName ? asg.createdByName : classroom.ownerName}" /></strong></a>
                                &bull; <c:out value="${asg.createdAt}" />
                                <c:if test="${not empty asg.dueDate}"> &bull; Due <c:out value="${asg.dueDate}" /></c:if>
                              </div>
                            </div>
                          </div>
                          <a class="btn btn-primary btn-sm" href="<c:url value='/classrooms/${clsId}/assignments/${asg.id}' />">
                            <span>Open Assignment</span>
                            <span class="material-symbols-outlined icon-xs">arrow_forward</span>
                          </a>
                        </article>
                      </c:if>

                      <%-- 4. QUIZ --%>
                      <c:if test="${feedItem.itemType == 'QUIZ'}">
                        <c:set var="qz" value="${feedItem.classwork}" />
                        <article class="card row-between row-wrap" style="gap: 12px;">
                          <div class="row-md" style="align-items: flex-start; flex: 1; min-width: 240px;">
                            <span class="icon-box icon-box-primary"><span class="material-symbols-outlined icon-sm">quiz</span></span>
                            <div class="stack-xs">
                              <div class="row row-wrap">
                                <span class="badge badge-primary">Quiz</span>
                                <span class="badge badge-neutral"><c:out value="${qz.maxScore}" /> pts</span>
                                <span class="badge badge-neutral">
                                  <c:choose>
                                    <c:when test="${qz.revealType == 'IMMEDIATE'}">Instant Reveal</c:when>
                                    <c:when test="${qz.revealType == 'MANUAL'}"><c:out value="${qz.answerRevealed ? 'Revealed' : 'Teacher Reveal'}" /></c:when>
                                    <c:otherwise><c:out value="${qz.duePassed ? 'Revealed (Due)' : 'Reveals on Due'}" /></c:otherwise>
                                  </c:choose>
                                </span>
                                <c:if test="${qz.specificStudentsOnly}">
                                  <span class="badge badge-neutral">Selected Students</span>
                                </c:if>
                              </div>
                              <h4 class="title-md"><c:out value="${qz.title}" /></h4>
                              <div class="body-sm text-muted">
                                Posted by <a class="text-primary" href="<c:url value='/profile/${qz.createdById}' />"><strong><c:out value="${qz.createdByName}" /></strong></a>
                                &bull; <c:out value="${qz.createdAt}" />
                                <c:if test="${not empty qz.dueDate}"> &bull; Due <c:out value="${qz.dueDate}" /></c:if>
                                &bull; <c:out value="${qz.responseCount}" /> response(s)
                              </div>
                            </div>
                          </div>
                          <a class="btn btn-primary btn-sm" href="<c:url value='/classrooms/${clsId}/quizzes/${qz.id}' />">
                            <span>Open Quiz</span>
                            <span class="material-symbols-outlined icon-xs">arrow_forward</span>
                          </a>
                        </article>
                      </c:if>

                      <%-- 5. QUESTION --%>
                      <c:if test="${feedItem.itemType == 'QUESTION'}">
                        <c:set var="qs" value="${feedItem.classwork}" />
                        <article class="card row-between row-wrap" style="gap: 12px;">
                          <div class="row-md" style="align-items: flex-start; flex: 1; min-width: 240px;">
                            <span class="icon-box icon-box-secondary"><span class="material-symbols-outlined icon-sm">help</span></span>
                            <div class="stack-xs">
                              <div class="row row-wrap">
                                <span class="badge badge-tertiary">Question</span>
                                <span class="badge badge-neutral"><c:out value="${qs.maxScore}" /> pts</span>
                                <c:if test="${qs.specificStudentsOnly}">
                                  <span class="badge badge-neutral">Selected Students</span>
                                </c:if>
                              </div>
                              <h4 class="title-md"><c:out value="${qs.title}" /></h4>
                              <div class="body-sm text-muted">
                                Posted by <a class="text-primary" href="<c:url value='/profile/${qs.createdById}' />"><strong><c:out value="${qs.createdByName}" /></strong></a>
                                &bull; <c:out value="${qs.createdAt}" />
                                <c:if test="${not empty qs.dueDate}"> &bull; Due <c:out value="${qs.dueDate}" /></c:if>
                                &bull; <c:out value="${qs.responseCount}" /> answer(s)
                              </div>
                            </div>
                          </div>
                          <a class="btn btn-primary btn-sm" href="<c:url value='/classrooms/${clsId}/questions/${qs.id}' />">
                            <span>Open Question</span>
                            <span class="material-symbols-outlined icon-xs">arrow_forward</span>
                          </a>
                        </article>
                      </c:if>
                    </c:forEach>
                  </div>
                </c:when>
                <c:otherwise>
                  <section class="card stack-sm" style="text-align: center; padding: 36px 24px;">
                    <span class="material-symbols-outlined text-muted" style="font-size: 36px;">dynamic_feed</span>
                    <h3 class="title-lg">Nothing in the classroom stream yet</h3>
                    <p class="body-sm text-muted">
                      <c:choose>
                        <c:when test="${classroom.role == 'TEACHER'}">Click "Create Classwork" above to post an announcement, assignment, quiz, or question.</c:when>
                        <c:otherwise>When your teacher posts announcements, materials, assignments, quizzes, or questions, they will appear here.</c:otherwise>
                      </c:choose>
                    </p>
                  </section>
                </c:otherwise>
              </c:choose>

              <c:if test="${classroom.role == 'TEACHER' || empty classroom.role}">
                <%-- MODAL 1: CREATE ANNOUNCEMENT --%>
                <div id="createClassroomPostModal" class="modal-backdrop is-hidden" role="dialog" aria-modal="true" aria-labelledby="clsPostModalTitle">
                  <form class="modal-dialog card-accent-top" method="post" enctype="multipart/form-data" action="<c:url value='/classrooms/${clsId}/posts' />">
                    <div class="modal-header">
                      <div class="row-md">
                        <span class="icon-box icon-box-primary" style="width: 36px; height: 36px;">
                          <span class="material-symbols-outlined icon-sm">campaign</span>
                        </span>
                        <div>
                          <div class="row">
                            <h2 id="clsPostModalTitle" class="headline-sm">Post Classroom Announcement</h2>
                            <span class="badge badge-secondary">
                              <span class="material-symbols-outlined icon-xs">sell</span>
                              <c:out value="${clsName}" /> &bull; <strong>Teacher</strong>
                            </span>
                          </div>
                          <p class="body-sm text-muted">Visible to all enrolled students in this classroom stream.</p>
                        </div>
                      </div>
                      <button class="btn-icon btn-icon-round" type="button" data-close-modal="createClassroomPostModal" aria-label="Close modal">
                        <span class="material-symbols-outlined">close</span>
                      </button>
                    </div>
                    <div class="modal-body stack-md">
                      <div class="form-group">
                        <label class="form-label">Announcement Title <span class="text-error">*</span></label>
                        <input class="form-input" name="title" type="text" placeholder="e.g. Week 4 Lab Notes" required />
                      </div>
                      <div class="form-group">
                        <label class="form-label">Details <span class="text-error">*</span></label>
                        <textarea class="form-textarea" name="content" rows="4" placeholder="Write announcement details or paste external links for your students..." required></textarea>
                      </div>
                      <div class="form-group">
                        <label class="form-label">Attach File / Image (Optional)</label>
                        <input class="form-input" name="file" type="file" />
                      </div>
                      <div id="schedulePostGroup" class="form-group is-hidden">
                        <label class="form-label" for="clsPostScheduleInput">Schedule Date &amp; Time <span class="text-error">*</span></label>
                        <input id="clsPostScheduleInput" class="form-input" name="scheduledAtStr" type="datetime-local" data-future-only="true" />
                      </div>
                    </div>
                    <div class="modal-footer" style="gap: 8px;">
                      <button class="btn btn-ghost" type="button" data-close-modal="createClassroomPostModal">Cancel</button>
                      <select id="clsPostActionMode" name="actionMode" class="form-select" style="width: auto;"
                              onchange="(function(sel){
                                var sched = document.getElementById('schedulePostGroup');
                                var inp = document.getElementById('clsPostScheduleInput');
                                var lbl = document.getElementById('clsPostSubmitLabel');
                                var ico = document.getElementById('clsPostSubmitIcon');
                                if (sel.value === 'SCHEDULE') {
                                  sched.classList.remove('is-hidden');
                                  inp.required = true;
                                  lbl.textContent = 'Schedule';
                                  ico.textContent = 'schedule_send';
                                } else if (sel.value === 'DRAFT') {
                                  sched.classList.add('is-hidden');
                                  inp.required = false;
                                  lbl.textContent = 'Save Draft';
                                  ico.textContent = 'save';
                                } else {
                                  sched.classList.add('is-hidden');
                                  inp.required = false;
                                  lbl.textContent = 'Post';
                                  ico.textContent = 'send';
                                }
                              })(this)">
                        <option value="PUBLISH" selected>Post</option>
                        <option value="SCHEDULE">Schedule</option>
                        <option value="DRAFT">Save draft</option>
                      </select>
                      <button class="btn btn-primary" type="submit">
                        <span id="clsPostSubmitIcon" class="material-symbols-outlined icon-sm">send</span>
                        <span id="clsPostSubmitLabel">Post</span>
                      </button>
                    </div>
                  </form>
                </div>

                <%-- MODAL 2: CREATE ASSIGNMENT FROM STREAM --%>
                <div id="createStreamAssignmentModal" class="modal-backdrop is-hidden" role="dialog" aria-modal="true" aria-labelledby="streamAsgModalTitle">
                  <form class="modal-dialog card-accent-top" method="post" enctype="multipart/form-data" action="<c:url value='/classrooms/${clsId}/assignments/create' />">
                    <input type="hidden" name="redirectTo" value="stream" />
                    <div class="modal-header">
                      <div class="row-md">
                        <span class="icon-box icon-box-secondary" style="width: 36px; height: 36px;">
                          <span class="material-symbols-outlined icon-sm">assignment_add</span>
                        </span>
                        <div>
                          <h2 id="streamAsgModalTitle" class="headline-sm">Create Assignment</h2>
                          <p class="body-sm text-muted">Assign tasks to the whole class or specific students.</p>
                        </div>
                      </div>
                      <button class="btn-icon btn-icon-round" type="button" data-close-modal="createStreamAssignmentModal" aria-label="Close modal">
                        <span class="material-symbols-outlined">close</span>
                      </button>
                    </div>
                    <div class="modal-body stack-md" style="max-height: 70vh; overflow-y: auto;">
                      <div class="form-group">
                        <label class="form-label">Assignment Title <span class="text-error">*</span></label>
                        <input class="form-input" name="title" type="text" required placeholder="e.g. Week 5 Project Submission" />
                      </div>
                      <div class="grid-2">
                        <div class="form-group">
                          <label class="form-label">Max Score <span class="text-error">*</span></label>
                          <input class="form-input" name="maxScore" type="number" min="1" max="1000" value="100" required />
                        </div>
                        <div class="form-group">
                          <label class="form-label">Due Date &amp; Time</label>
                          <input class="form-input" name="dueDateStr" type="datetime-local" data-future-only="true" />
                        </div>
                      </div>
                      <div class="form-group">
                        <label class="form-label">Late Submission Policy</label>
                        <select class="form-select" name="allowLateSubmission">
                          <option value="true" selected>Allow late submissions</option>
                          <option value="false">Do not allow late turn-ins</option>
                        </select>
                      </div>
                      <div class="form-group">
                        <label class="form-label">Instructions <span class="text-error">*</span></label>
                        <textarea class="form-textarea" name="description" rows="3" required placeholder="Describe what students need to submit..."></textarea>
                      </div>
                      <div class="card-soft stack-xs">
                        <label class="row" style="cursor: pointer; font-weight: 600;">
                          <input type="checkbox" name="specificStudentsEnabled" value="true"
                                 onchange="document.getElementById('streamAsgStudents').classList.toggle('is-hidden', !this.checked)" />
                          <span>Assign to specific selected students only (Optional)</span>
                        </label>
                        <div id="streamAsgStudents" class="is-hidden row row-wrap" style="gap: 8px; padding-top: 6px;">
                          <c:forEach var="mem" items="${members}">
                            <c:if test="${mem.role == 'STUDENT'}">
                              <label class="badge badge-neutral" style="cursor: pointer; padding: 6px 10px;">
                                <input type="checkbox" name="assignedStudentIds" value="${mem.userId}" style="margin-right: 6px;" />
                                <span><c:out value="${mem.userName}" /></span>
                              </label>
                            </c:if>
                          </c:forEach>
                        </div>
                      </div>
                      <div class="form-group">
                        <label class="form-label">Attach Starter File (Optional)</label>
                        <input class="form-input" name="file" type="file" />
                      </div>
                    </div>
                    <div class="modal-footer">
                      <button class="btn btn-ghost" type="button" data-close-modal="createStreamAssignmentModal">Cancel</button>
                      <button class="btn btn-primary" type="submit">
                        <span class="material-symbols-outlined icon-sm">publish</span>
                        <span>Create Assignment</span>
                      </button>
                    </div>
                  </form>
                </div>

                <%-- MODAL 3: CREATE QUIZ FROM STREAM --%>
                <div id="createStreamQuizModal" class="modal-backdrop is-hidden" role="dialog" aria-modal="true" aria-labelledby="streamQuizModalTitle">
                  <form class="modal-dialog card-accent-top" method="post" enctype="multipart/form-data" action="<c:url value='/classrooms/${clsId}/quizzes/create' />">
                    <input type="hidden" name="redirectTo" value="stream" />
                    <div class="modal-header">
                      <div class="row-md">
                        <span class="icon-box icon-box-primary" style="width: 36px; height: 36px;">
                          <span class="material-symbols-outlined icon-sm">quiz</span>
                        </span>
                        <div>
                          <h2 id="streamQuizModalTitle" class="headline-sm">Create Quiz</h2>
                          <p class="body-sm text-muted">Multiple-choice question with right-answer scoring &amp; reveal control.</p>
                        </div>
                      </div>
                      <button class="btn-icon btn-icon-round" type="button" data-close-modal="createStreamQuizModal" aria-label="Close modal">
                        <span class="material-symbols-outlined">close</span>
                      </button>
                    </div>
                    <div class="modal-body stack-md" style="max-height: 70vh; overflow-y: auto;">
                      <div class="form-group">
                        <label class="form-label">Quiz Title / Question <span class="text-error">*</span></label>
                        <input class="form-input" name="title" type="text" required placeholder="e.g. Which HTTP method is idempotent?" />
                      </div>
                      <div class="grid-2">
                        <div class="form-group">
                          <label class="form-label">Score for Right Answer <span class="text-error">*</span></label>
                          <input class="form-input" name="maxScore" type="number" min="1" max="1000" value="10" required />
                        </div>
                        <div class="form-group">
                          <label class="form-label">Due Date &amp; Time <span id="streamQuizDueMark" class="text-error is-hidden">*</span></label>
                          <input id="streamQuizDueDate" class="form-input" name="dueDateStr" type="datetime-local" data-future-only="true" />
                        </div>
                      </div>
                      <div class="form-group">
                        <label class="form-label">Additional Instructions (Optional)</label>
                        <textarea class="form-textarea" name="description" rows="2" placeholder="Optional context or explanation..."></textarea>
                      </div>
                      <div class="card-soft stack-sm">
                        <div class="row-between">
                          <div>
                            <div class="title-sm">Options &amp; Right Answer</div>
                            <span class="body-sm text-muted">Select one as Right. Click + to add options.</span>
                          </div>
                          <button type="button" class="btn btn-tonal btn-sm" onclick="addStreamQuizOption()">
                            <span class="material-symbols-outlined icon-sm">add</span>
                            <span>Add Option</span>
                          </button>
                        </div>
                        <div id="streamQuizOptionsContainer" class="stack-xs">
                          <div class="row quiz-option-row" style="gap: 8px; align-items: center;">
                            <label class="row" style="gap: 4px; cursor: pointer; white-space: nowrap;">
                              <input type="radio" name="correctOptionIndex" value="0" checked required />
                              <span class="label-sm text-secondary">Right</span>
                            </label>
                            <input type="text" name="options" class="form-input" required placeholder="Option 1" />
                            <button type="button" class="btn-icon" onclick="removeStreamQuizOption(this)">
                              <span class="material-symbols-outlined icon-sm">close</span>
                            </button>
                          </div>
                          <div class="row quiz-option-row" style="gap: 8px; align-items: center;">
                            <label class="row" style="gap: 4px; cursor: pointer; white-space: nowrap;">
                              <input type="radio" name="correctOptionIndex" value="1" required />
                              <span class="label-sm text-secondary">Right</span>
                            </label>
                            <input type="text" name="options" class="form-input" required placeholder="Option 2" />
                            <button type="button" class="btn-icon" onclick="removeStreamQuizOption(this)">
                              <span class="material-symbols-outlined icon-sm">close</span>
                            </button>
                          </div>
                        </div>
                      </div>
                      <div class="form-group">
                        <label class="form-label">Result Reveal Type <span class="text-error">*</span></label>
                        <select name="revealType" class="form-select" onchange="toggleStreamQuizDue(this)">
                          <option value="IMMEDIATE">Reveal immediately &amp; give credit when student selects an answer</option>
                          <option value="MANUAL">Reveal when teacher clicks the Reveal button</option>
                          <option value="AFTER_DUE">Reveal automatically when due date is reached</option>
                        </select>
                      </div>
                      <div class="card-soft stack-xs">
                        <label class="row" style="cursor: pointer; font-weight: 600;">
                          <input type="checkbox" name="specificStudentsEnabled" value="true"
                                 onchange="document.getElementById('streamQuizStudents').classList.toggle('is-hidden', !this.checked)" />
                          <span>Assign to specific selected students only (Optional)</span>
                        </label>
                        <div id="streamQuizStudents" class="is-hidden row row-wrap" style="gap: 8px; padding-top: 6px;">
                          <c:forEach var="mem" items="${members}">
                            <c:if test="${mem.role == 'STUDENT'}">
                              <label class="badge badge-neutral" style="cursor: pointer; padding: 6px 10px;">
                                <input type="checkbox" name="assignedStudentIds" value="${mem.userId}" style="margin-right: 6px;" />
                                <span><c:out value="${mem.userName}" /></span>
                              </label>
                            </c:if>
                          </c:forEach>
                        </div>
                      </div>
                      <div class="form-group">
                        <label class="form-label">Attach File (Optional)</label>
                        <input class="form-input" name="file" type="file" />
                      </div>
                    </div>
                    <div class="modal-footer">
                      <button class="btn btn-ghost" type="button" data-close-modal="createStreamQuizModal">Cancel</button>
                      <button class="btn btn-primary" type="submit">
                        <span class="material-symbols-outlined icon-sm">publish</span>
                        <span>Create Quiz</span>
                      </button>
                    </div>
                  </form>
                </div>

                <%-- MODAL 4: CREATE QUESTION FROM STREAM --%>
                <div id="createStreamQuestionModal" class="modal-backdrop is-hidden" role="dialog" aria-modal="true" aria-labelledby="streamQuestionModalTitle">
                  <form class="modal-dialog card-accent-top" method="post" enctype="multipart/form-data" action="<c:url value='/classrooms/${clsId}/questions/create' />">
                    <input type="hidden" name="redirectTo" value="stream" />
                    <div class="modal-header">
                      <div class="row-md">
                        <span class="icon-box icon-box-secondary" style="width: 36px; height: 36px;">
                          <span class="material-symbols-outlined icon-sm">help</span>
                        </span>
                        <div>
                          <h2 id="streamQuestionModalTitle" class="headline-sm">Create Question</h2>
                          <p class="body-sm text-muted">Students write their own answer and you award the score.</p>
                        </div>
                      </div>
                      <button class="btn-icon btn-icon-round" type="button" data-close-modal="createStreamQuestionModal" aria-label="Close modal">
                        <span class="material-symbols-outlined">close</span>
                      </button>
                    </div>
                    <div class="modal-body stack-md" style="max-height: 70vh; overflow-y: auto;">
                      <div class="form-group">
                        <label class="form-label">Question Title / Prompt <span class="text-error">*</span></label>
                        <input class="form-input" name="title" type="text" required placeholder="e.g. Compare REST vs GraphQL in your own words" />
                      </div>
                      <div class="grid-2">
                        <div class="form-group">
                          <label class="form-label">Max Score <span class="text-error">*</span></label>
                          <input class="form-input" name="maxScore" type="number" min="1" max="1000" value="10" required />
                        </div>
                        <div class="form-group">
                          <label class="form-label">Due Date &amp; Time</label>
                          <input class="form-input" name="dueDateStr" type="datetime-local" data-future-only="true" />
                        </div>
                      </div>
                      <div class="form-group">
                        <label class="form-label">Additional Instructions (Optional)</label>
                        <textarea class="form-textarea" name="description" rows="3" placeholder="Provide extra guidance or rubric..."></textarea>
                      </div>
                      <div class="card-soft stack-xs">
                        <label class="row" style="cursor: pointer; font-weight: 600;">
                          <input type="checkbox" name="specificStudentsEnabled" value="true"
                                 onchange="document.getElementById('streamQuestionStudents').classList.toggle('is-hidden', !this.checked)" />
                          <span>Assign to specific selected students only (Optional)</span>
                        </label>
                        <div id="streamQuestionStudents" class="is-hidden row row-wrap" style="gap: 8px; padding-top: 6px;">
                          <c:forEach var="mem" items="${members}">
                            <c:if test="${mem.role == 'STUDENT'}">
                              <label class="badge badge-neutral" style="cursor: pointer; padding: 6px 10px;">
                                <input type="checkbox" name="assignedStudentIds" value="${mem.userId}" style="margin-right: 6px;" />
                                <span><c:out value="${mem.userName}" /></span>
                              </label>
                            </c:if>
                          </c:forEach>
                        </div>
                      </div>
                      <div class="form-group">
                        <label class="form-label">Attach File (Optional)</label>
                        <input class="form-input" name="file" type="file" />
                      </div>
                    </div>
                    <div class="modal-footer">
                      <button class="btn btn-ghost" type="button" data-close-modal="createStreamQuestionModal">Cancel</button>
                      <button class="btn btn-primary" type="submit">
                        <span class="material-symbols-outlined icon-sm">publish</span>
                        <span>Create Question</span>
                      </button>
                    </div>
                  </form>
                </div>
              </c:if>
            </c:if>

            <%-- MATERIALS TAB VIEW --%>
            <c:if test="${activeTab == 'materials'}">
              <!-- Materials Header & Search -->
              <section class="card stack-md">
                <div class="row-between row-wrap">
                  <div>
                    <h2 class="headline-sm">Classroom Learning Materials &amp; Resources</h2>
                    <p class="body-md text-muted"><c:out value="${not empty materials ? materials.size() : 0}" /> uploaded resource(s) for this classroom</p>
                  </div>
                  <c:if test="${classroom.role == 'TEACHER' || empty classroom.role}">
                    <button class="btn btn-primary" type="button" onclick="document.getElementById('uploadMaterialBox').classList.toggle('is-hidden')">
                      <span class="material-symbols-outlined icon-sm">cloud_upload</span>
                      <span>+ Upload Material</span>
                    </button>
                  </c:if>
                </div>
              </section>

              <!-- Collapsible Upload Learning Material Form (Direct File Upload) -->
              <c:if test="${classroom.role == 'TEACHER' || empty classroom.role}">
                <form id="uploadMaterialBox" class="card stack-md is-hidden" method="post" enctype="multipart/form-data" action="<c:url value='/classrooms/${clsId}/materials/upload' />">
                  <div class="row-between">
                    <h3 class="title-md row">
                      <span class="material-symbols-outlined icon-sm text-primary">cloud_upload</span>
                      <span>Upload Classroom Learning Material</span>
                    </h3>
                    <button class="btn-icon" type="button" onclick="document.getElementById('uploadMaterialBox').classList.add('is-hidden')">
                      <span class="material-symbols-outlined">close</span>
                    </button>
                  </div>
                  <div class="grid-2">
                    <div class="form-group">
                      <label class="form-label">Material Title <span class="text-error">*</span></label>
                      <input class="form-input" name="title" type="text" placeholder="e.g. Module 1 Lecture Slides" required />
                    </div>
                    <div class="form-group">
                      <label class="form-label">Choose File <span class="text-error">*</span></label>
                      <input class="form-input" name="file" type="file" required />
                    </div>
                  </div>
                  <div class="form-group">
                    <label class="form-label">Description / Notes</label>
                    <input class="form-input" name="description" type="text" placeholder="Optional description or instructions (paste any external links here)..." />
                  </div>
                  <div class="card-soft stack-xs">
                    <label class="row" style="cursor: pointer; font-weight: 600;">
                      <input type="checkbox" name="specificStudentsEnabled" value="true"
                             onchange="document.getElementById('uploadMatStudents').classList.toggle('is-hidden', !this.checked)" />
                      <span>Visible to specific selected students only (Optional)</span>
                    </label>
                    <div id="uploadMatStudents" class="is-hidden row row-wrap" style="gap: 8px; padding-top: 6px;">
                      <c:forEach var="mem" items="${members}">
                        <c:if test="${mem.role == 'STUDENT'}">
                          <label class="badge badge-neutral" style="cursor: pointer; padding: 6px 10px;">
                            <input type="checkbox" name="assignedStudentIds" value="${mem.userId}" style="margin-right: 6px;" />
                            <span><c:out value="${mem.userName}" /></span>
                          </label>
                        </c:if>
                      </c:forEach>
                    </div>
                  </div>
                  <div class="row" style="justify-content: flex-end;">
                    <button class="btn btn-primary btn-sm" type="submit">
                      <span class="material-symbols-outlined icon-xs">upload_file</span>
                      <span>Upload Material</span>
                    </button>
                  </div>
                </form>
              </c:if>

              <!-- Materials List -->
              <div class="stack-md">
                <c:choose>
                  <c:when test="${not empty materials}">
                    <c:forEach var="mat" items="${materials}">
                      <article class="card stack-md"
                               data-file-url="<c:url value='${mat.fileUrl}' />"
                               data-file-type="<c:out value='${mat.fileType}' />"
                               data-file-name="<c:out value='${mat.fileName}' />">
                        <div class="row-between row-wrap" style="align-items: flex-start;">
                          <div class="row-md" style="align-items: flex-start;">
                            <span class="icon-box icon-box-error"><span class="material-symbols-outlined icon-lg">description</span></span>
                            <div class="stack-xs">
                              <div class="row row-wrap" style="gap: 8px;">
                                <h3 class="title-lg"><c:out value="${mat.title}" /></h3>
                                <c:if test="${mat.specificStudentsOnly}">
                                  <span class="badge badge-tertiary">Specific Students (<c:out value="${mat.assignedStudentIds.size()}" />)</span>
                                </c:if>
                              </div>
                              <p class="body-md text-muted"><c:out value="${mat.description}" /></p>
                              <span class="body-sm text-subtle"><c:out value="${mat.fileName}" /> &bull; <c:out value="${mat.fileType}" /> &bull; <c:out value="${mat.uploadedAt}" /></span>
                            </div>
                          </div>
                          <div class="row">
                            <button class="btn btn-tonal btn-sm js-image-preview-btn is-hidden" type="button">
                              <span class="material-symbols-outlined icon-xs">visibility</span> Preview
                            </button>
                            <a class="btn btn-primary btn-sm" href="<c:url value='${mat.fileUrl}' />" target="_blank" download="<c:out value='${mat.fileName}' />">
                              <span class="material-symbols-outlined icon-xs">download</span> Download
                            </a>
                          </div>
                        </div>
                        <div class="js-image-preview-slot"></div>

                        <%-- Classroom Material Comments Toggle & Collapsible Thread --%>
                        <div class="row row-wrap" style="gap: 8px; padding-top: 6px; border-top: 1px solid var(--color-border-subtle);">
                          <button class="btn btn-tonal btn-sm" type="button"
                                  onclick="document.getElementById('mat-comments-${mat.id}').classList.toggle('is-hidden');">
                            <span class="material-symbols-outlined icon-xs">chat_bubble</span>
                            <span>Comments (<c:out value="${mat.comments.size()}" />)</span>
                          </button>
                          <c:if test="${classroom.role == 'TEACHER' || empty classroom.role}">
                            <button class="btn btn-tonal btn-sm" type="button"
                                    onclick="document.getElementById('edit-mat-audience-${mat.id}').classList.toggle('is-hidden');">
                              <span class="material-symbols-outlined icon-xs">group</span>
                              <span>Edit Audience</span>
                            </button>
                            <form method="post" action="<c:url value='/classrooms/${clsId}/materials/${mat.id}/delete' />" style="display:inline-flex; margin:0;" onsubmit="return confirm('Delete this learning material permanently?');">
                              <button class="btn btn-tonal btn-sm text-error" type="submit" title="Delete material">
                                <span class="material-symbols-outlined icon-xs">delete</span>
                                <span>Delete</span>
                              </button>
                            </form>
                          </c:if>
                        </div>
                        <c:if test="${classroom.role == 'TEACHER' || empty classroom.role}">
                          <form id="edit-mat-audience-${mat.id}" class="card-soft stack-sm is-hidden" method="post"
                                action="<c:url value='/classrooms/${clsId}/materials/${mat.id}/audience' />">
                            <div class="row-between">
                              <strong class="label-md">Who can see this material?</strong>
                              <button class="btn-icon" type="button" onclick="document.getElementById('edit-mat-audience-${mat.id}').classList.add('is-hidden')">
                                <span class="material-symbols-outlined icon-sm">close</span>
                              </button>
                            </div>
                            <label class="row" style="cursor: pointer; font-weight: 600;">
                              <input type="checkbox" name="specificStudentsEnabled" value="true"
                                     <c:if test="${mat.specificStudentsOnly}">checked</c:if>
                                     onchange="document.getElementById('edit-mat-students-${mat.id}').classList.toggle('is-hidden', !this.checked)" />
                              <span>Show only to specific selected students (uncheck for All Students)</span>
                            </label>
                            <div id="edit-mat-students-${mat.id}" class="${mat.specificStudentsOnly ? '' : 'is-hidden'} row row-wrap" style="gap: 8px; padding-top: 4px;">
                              <c:forEach var="mem" items="${members}">
                                <c:if test="${mem.role == 'STUDENT'}">
                                  <c:set var="isMatAssigned" value="false" />
                                  <c:forEach var="aid" items="${mat.assignedStudentIds}">
                                    <c:if test="${aid == mem.userId}"><c:set var="isMatAssigned" value="true" /></c:if>
                                  </c:forEach>
                                  <label class="badge badge-neutral" style="cursor: pointer; padding: 6px 10px;">
                                    <input type="checkbox" name="assignedStudentIds" value="${mem.userId}" style="margin-right: 6px;"
                                           <c:if test="${isMatAssigned}">checked</c:if> />
                                    <span><c:out value="${mem.userName}" /></span>
                                  </label>
                                </c:if>
                              </c:forEach>
                            </div>
                            <div class="row" style="justify-content: flex-end; gap: 8px;">
                              <button class="btn btn-ghost btn-sm" type="button" onclick="document.getElementById('edit-mat-audience-${mat.id}').classList.add('is-hidden')">Cancel</button>
                              <button class="btn btn-primary btn-sm" type="submit">Save Audience</button>
                            </div>
                          </form>
                        </c:if>
                        <div id="mat-comments-${mat.id}" class="comment-box is-hidden">
                          <span class="label-md text-primary row">
                            <span class="material-symbols-outlined icon-sm">forum</span>
                            <span>Questions &amp; Notes (<c:out value="${mat.comments.size()}" />)</span>
                          </span>

                          <c:forEach var="cmt" items="${mat.comments}">
                            <div class="comment-item">
                              <a href="<c:url value='/profile/${cmt.authorId}' />" title="View profile">
                                <span class="avatar avatar-sm">
                                  <c:choose>
                                    <c:when test="${not empty cmt.authorProfilePhoto}">
                                      <img src="<c:url value='${cmt.authorProfilePhoto}' />" alt="Author" />
                                    </c:when>
                                    <c:otherwise>
                                      <c:out value="${not empty cmt.authorName ? cmt.authorName.substring(0, 1).toUpperCase() : 'U'}" />
                                    </c:otherwise>
                                  </c:choose>
                                </span>
                              </a>
                              <div class="stack-xs" style="flex:1;">
                                <div class="row-between">
                                  <a class="label-md text-primary" href="<c:url value='/profile/${cmt.authorId}' />"><strong><c:out value="${cmt.authorName}" /></strong></a>
                                  <div class="row" style="gap: 6px; align-items: center;">
                                    <span class="body-sm text-subtle"><c:out value="${cmt.createdAt}" /></span>
                                    <c:if test="${not empty sessionScope.currentUser && sessionScope.currentUser.id == cmt.authorId}">
                                      <form method="post" action="<c:url value='/classrooms/${clsId}/comments/${cmt.id}/delete' />" style="display:inline-flex; margin:0;" onsubmit="return confirm('Delete this comment?');">
                                        <input type="hidden" name="targetType" value="CLASSROOM_MATERIAL" />
                                        <input type="hidden" name="targetId" value="<c:out value='${mat.id}' />" />
                                        <button class="btn-icon text-error" type="submit" title="Delete comment" style="padding: 2px;">
                                          <span class="material-symbols-outlined icon-xs">delete</span>
                                        </button>
                                      </form>
                                    </c:if>
                                  </div>
                                </div>
                                <p class="body-sm"><c:out value="${cmt.content}" /></p>
                              </div>
                            </div>
                          </c:forEach>

                          <form class="row" method="post" action="<c:url value='/classrooms/${clsId}/comments' />">
                            <input type="hidden" name="targetType" value="CLASSROOM_MATERIAL" />
                            <input type="hidden" name="targetId" value="<c:out value='${mat.id}' />" />
                            <input class="form-input" style="padding: 8px 12px;" name="content" type="text" required placeholder="Ask a question or add a note on this material..." />
                            <button class="btn btn-tonal btn-sm" type="submit">Reply</button>
                          </form>
                        </div>
                      </article>
                    </c:forEach>
                  </c:when>
                  <c:otherwise>
                    <section class="card stack-sm" style="text-align: center; padding: 36px 24px;">
                      <span class="material-symbols-outlined text-muted" style="font-size: 36px;">folder_open</span>
                      <h3 class="title-lg">No learning materials uploaded yet</h3>
                      <p class="body-sm text-muted">
                        <c:choose>
                          <c:when test="${classroom.role == 'TEACHER'}">Click "+ Upload Material" above to share slides, PDFs, or reference files with your students.</c:when>
                          <c:otherwise>Your teacher has not uploaded any learning materials yet.</c:otherwise>
                        </c:choose>
                      </p>
                    </section>
                  </c:otherwise>
                </c:choose>
              </div>
            </c:if>
          </div>

          <!-- Right 4-Col Live Classroom Summary (Quick Actions Removed) -->
          <aside class="col-4 stack-lg">

            <section class="card stack-md">
              <h2 class="title-md row"><span class="material-symbols-outlined text-secondary">monitoring</span> Classroom Summary</h2>
              <div class="grid-2">
                <div class="card-soft stack-xs">
                  <span class="label-sm text-muted">STUDENTS</span>
                  <strong class="headline-md text-primary"><c:out value="${not empty studentCount ? studentCount : 0}" /></strong>
                </div>
                <div class="card-soft stack-xs">
                  <span class="label-sm text-muted">ASSIGNMENTS</span>
                  <strong class="headline-md text-secondary"><c:out value="${not empty assignmentsCount ? assignmentsCount : 0}" /></strong>
                </div>
                <div class="card-soft stack-xs">
                  <span class="label-sm text-muted">QUIZZES</span>
                  <strong class="headline-md text-primary"><c:out value="${not empty quizzesCount ? quizzesCount : 0}" /></strong>
                </div>
                <div class="card-soft stack-xs">
                  <span class="label-sm text-muted">QUESTIONS</span>
                  <strong class="headline-md text-secondary"><c:out value="${not empty questionsCount ? questionsCount : 0}" /></strong>
                </div>
                <div class="card-soft stack-xs">
                  <span class="label-sm text-muted">ANNOUNCEMENTS</span>
                  <strong class="headline-md"><c:out value="${not empty postsCount ? postsCount : 0}" /></strong>
                </div>
                <div class="card-soft stack-xs">
                  <span class="label-sm text-muted">MATERIALS</span>
                  <strong class="headline-md"><c:out value="${not empty materialsCount ? materialsCount : 0}" /></strong>
                </div>
              </div>
            </section>
          </aside>
        </div>
      </div>
    </main>
  </div>
  <script>
    function openStreamClassworkModal(modalId) {
      var dd = document.getElementById('createClassworkDropdown');
      if (dd) dd.classList.add('is-hidden');
      var modal = document.getElementById(modalId);
      if (modal) modal.classList.remove('is-hidden');
    }

    function reindexStreamQuizOptions() {
      var c = document.getElementById('streamQuizOptionsContainer');
      if (!c) return;
      c.querySelectorAll('.quiz-option-row').forEach(function(row, idx) {
        var r = row.querySelector('input[type="radio"]');
        var inp = row.querySelector('input[name="options"]');
        if (r) r.value = String(idx);
        if (inp) inp.placeholder = 'Option ' + (idx + 1);
      });
    }

    function addStreamQuizOption() {
      var c = document.getElementById('streamQuizOptionsContainer');
      if (!c) return;
      var count = c.querySelectorAll('.quiz-option-row').length;
      var row = document.createElement('div');
      row.className = 'row quiz-option-row';
      row.style.gap = '8px';
      row.style.alignItems = 'center';
      row.innerHTML =
        '<label class="row" style="gap: 4px; cursor: pointer; white-space: nowrap;">' +
          '<input type="radio" name="correctOptionIndex" value="' + count + '" required />' +
          '<span class="label-sm text-secondary">Right</span>' +
        '</label>' +
        '<input type="text" name="options" class="form-input" required placeholder="Option ' + (count + 1) + '" />' +
        '<button type="button" class="btn-icon" onclick="removeStreamQuizOption(this)">' +
          '<span class="material-symbols-outlined icon-sm">close</span>' +
        '</button>';
      c.appendChild(row);
    }

    function removeStreamQuizOption(btn) {
      var c = document.getElementById('streamQuizOptionsContainer');
      if (!c) return;
      if (c.querySelectorAll('.quiz-option-row').length <= 2) {
        alert('A quiz must have at least 2 options.');
        return;
      }
      var row = btn.closest('.quiz-option-row');
      if (row) row.remove();
      reindexStreamQuizOptions();
      if (!c.querySelector('input[type="radio"]:checked')) {
        var first = c.querySelector('input[type="radio"]');
        if (first) first.checked = true;
      }
    }

    function toggleStreamQuizDue(sel) {
      var due = document.getElementById('streamQuizDueDate');
      var mark = document.getElementById('streamQuizDueMark');
      var req = sel && sel.value === 'AFTER_DUE';
      if (due) due.required = req;
      if (mark) mark.classList.toggle('is-hidden', !req);
    }

    document.addEventListener('click', function(e) {
      var dd = document.getElementById('createClassworkDropdown');
      var btn = document.getElementById('createClassworkMenuBtn');
      if (dd && btn && !dd.contains(e.target) && !btn.contains(e.target)) {
        dd.classList.add('is-hidden');
      }
    });
  </script>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

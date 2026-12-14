<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Community Feed" scope="request" />
<c:set var="activeNav" value="feed" scope="request" />
<c:set var="alwaysShowHeader" value="true" scope="request" />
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
        <div class="stack-lg" style="max-width: 960px; margin: 0 auto;">
          <!-- Primary Feed Column (Full Width - Right Quick Action Sidebar Removed) -->
          <div class="stack-lg">
            <c:if test="${not empty successMessage}">
              <div class="alert-banner alert-success">
                <span class="row"><span class="material-symbols-outlined icon-sm">check_circle</span> <c:out value="${successMessage}" /></span>
              </div>
            </c:if>

            <!-- Clean Top Bar: Reddit Hot / New / Top Sort, Search & Popup Post Modal Trigger -->
            <div class="card stack-sm" style="padding: 12px 16px;">
              <div class="row-between row-wrap">
                <div class="pill-group">
                  <c:url var="hotSortUrl" value="/community">
                    <c:param name="sort" value="hot" />
                    <c:if test="${not empty activeTag}"><c:param name="tag" value="${activeTag}" /></c:if>
                  </c:url>
                  <c:url var="newSortUrl" value="/community">
                    <c:param name="sort" value="new" />
                    <c:if test="${not empty activeTag}"><c:param name="tag" value="${activeTag}" /></c:if>
                  </c:url>
                  <c:url var="topSortUrl" value="/community">
                    <c:param name="sort" value="top" />
                    <c:if test="${not empty activeTag}"><c:param name="tag" value="${activeTag}" /></c:if>
                  </c:url>
                  <a class="filter-pill ${empty activeSort || activeSort == 'hot' ? 'is-active' : ''}" href="${hotSortUrl}">
                    <span class="material-symbols-outlined icon-xs">local_fire_department</span> Hot
                  </a>
                  <a class="filter-pill ${activeSort == 'new' ? 'is-active' : ''}" href="${newSortUrl}">
                    <span class="material-symbols-outlined icon-xs">schedule</span> New
                  </a>
                  <a class="filter-pill ${activeSort == 'top' ? 'is-active' : ''}" href="${topSortUrl}">
                    <span class="material-symbols-outlined icon-xs">trending_up</span> Top
                  </a>
                  <c:if test="${not empty sessionScope.currentUser}">
                    <a class="filter-pill" href="<c:url value='/classrooms/drafts' />">My Drafts</a>
                  </c:if>
                </div>
                <div class="row row-wrap">
                  <form class="input-with-icon" style="width: 240px;" method="get" action="<c:url value='/community' />">
                    <input type="hidden" name="sort" value="<c:out value='${empty activeSort ? "hot" : activeSort}' />" />
                    <c:if test="${not empty activeTag}">
                      <input type="hidden" name="tag" value="<c:out value='${activeTag}' />" />
                    </c:if>
                    <span class="material-symbols-outlined icon-sm">search</span>
                    <input class="form-input" style="padding-top: 6px; padding-bottom: 6px;" name="q" type="text" value="<c:out value='${param.q}' />" placeholder="Search posts or #tags..." />
                  </form>
                  <c:choose>
                    <c:when test="${not empty sessionScope.currentUser}">
                      <button class="btn btn-primary btn-sm" type="button" data-open-modal="createCommunityPostModal">
                        <span class="material-symbols-outlined icon-sm">edit_square</span>
                        <span>+ New Post</span>
                      </button>
                    </c:when>
                    <c:otherwise>
                      <a class="btn btn-primary btn-sm" href="<c:url value='/auth/login' />">
                        <span class="material-symbols-outlined icon-sm">login</span>
                        <span>Log In to Post</span>
                      </a>
                    </c:otherwise>
                  </c:choose>
                </div>
              </div>

              <!-- Clickable Tag Filter Strip -->
              <c:if test="${not empty availableTags}">
                <div class="pill-group row-wrap" style="padding-top: 6px; border-top: 1px solid var(--color-border-subtle);">
                  <c:url var="allTagsUrl" value="/community">
                    <c:param name="sort" value="${empty activeSort ? 'hot' : activeSort}" />
                  </c:url>
                  <a class="filter-pill ${empty activeTag ? 'is-active' : ''}" href="${allTagsUrl}">All Tags</a>
                  <c:forEach var="tg" items="${availableTags}">
                    <c:url var="tagFilterUrl" value="/community">
                      <c:param name="sort" value="${empty activeSort ? 'hot' : activeSort}" />
                      <c:param name="tag" value="${tg.name}" />
                    </c:url>
                    <a class="filter-pill ${activeTag == tg.name ? 'is-active' : ''}" href="${tagFilterUrl}">#<c:out value="${tg.name}" /></a>
                  </c:forEach>
                </div>
              </c:if>
            </div>

            <!-- Feed Posts List -->
            <c:choose>
              <c:when test="${not empty posts}">
                <div class="stack-md">
                  <c:forEach var="post" items="${posts}">
                    <article class="card stack-md">
                      <div class="row-between row-wrap">
                        <div class="row-md">
                          <a href="<c:url value='/profile/${post.authorId}' />" title="View profile">
                            <span class="avatar avatar-md avatar-indigo">
                              <c:choose>
                                <c:when test="${not empty post.authorProfilePhoto}">
                                  <img src="<c:url value='${post.authorProfilePhoto}' />" alt="Author" />
                                </c:when>
                                <c:otherwise>
                                  <c:out value="${not empty post.authorName ? post.authorName.substring(0, 1).toUpperCase() : 'U'}" />
                                </c:otherwise>
                              </c:choose>
                            </span>
                          </a>
                          <div>
                            <div class="row row-wrap">
                              <a class="title-md text-primary" href="<c:url value='/profile/${post.authorId}' />"><c:out value="${post.authorName}" /></a>
                              <span class="badge badge-primary"><c:out value="${post.visibility}" /></span>
                              <c:if test="${not empty post.customTag}">
                                <c:forTokens var="ptag" items="${post.customTag}" delims=",">
                                  <c:url var="postTagChipUrl" value="/community">
                                    <c:param name="tag" value="${ptag.trim()}" />
                                  </c:url>
                                  <a class="badge badge-tertiary" href="${postTagChipUrl}" title="Filter posts by #<c:out value='${ptag.trim()}' />">
                                    <span class="material-symbols-outlined icon-xs">tag</span>
                                    <span><c:out value="${ptag.trim()}" /></span>
                                  </a>
                                </c:forTokens>
                              </c:if>
                              <c:if test="${not empty post.taggedClassroomId && not empty post.taggedClassroomName}">
                                <a class="badge badge-secondary" href="<c:url value='/explore/classrooms/${post.taggedClassroomId}' />" title="View tagged classroom">
                                  <span class="material-symbols-outlined icon-xs">sell</span>
                                  <span><c:out value="${post.taggedClassroomName}" /></span>
                                  <span>&bull;</span>
                                  <c:choose>
                                    <c:when test="${post.taggedClassroomRole == 'TEACHER'}">
                                      <strong>Teacher</strong>
                                    </c:when>
                                    <c:when test="${post.taggedClassroomRole == 'STUDENT'}">
                                      <strong>Student</strong>
                                    </c:when>
                                    <c:otherwise>
                                      <strong>Explorer (Not Joined)</strong>
                                    </c:otherwise>
                                  </c:choose>
                                </a>
                              </c:if>
                            </div>
                            <span class="body-sm text-muted"><c:out value="${post.createdAt}" /></span>
                          </div>
                        </div>

                        <c:if test="${not empty sessionScope.currentUser && (sessionScope.currentUser.id == post.authorId || sessionScope.currentUser.role == 'ADMIN')}">
                          <div class="row">
                            <form method="post" action="<c:url value='/community/posts/${post.id}/archive' />" style="margin:0;">
                              <button class="btn btn-tonal btn-sm" type="submit" title="Archive post">
                                <span class="material-symbols-outlined icon-xs">archive</span>
                                <span>Archive</span>
                              </button>
                            </form>
                            <form method="post" action="<c:url value='/community/posts/${post.id}/delete' />" style="margin:0;" onsubmit="return confirm('Delete this community post permanently?');">
                              <button class="btn btn-tonal btn-sm text-error" type="submit" title="Delete post">
                                <span class="material-symbols-outlined icon-xs">delete</span>
                                <span>Delete</span>
                              </button>
                            </form>
                          </div>
                        </c:if>
                      </div>

                      <div class="stack-xs">
                        <h2 class="title-lg"><c:out value="${post.title}" /></h2>
                        <p class="body-lg"><c:out value="${post.content}" /></p>
                      </div>

                      <!-- Attached Files / Images (with Automatic Image Preview & Lightbox) -->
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

                      <!-- Reddit Engagement Bar: Upvote / Downvote / Comments / Report -->
                      <div class="row-between row-wrap" style="padding-top: 8px; border-top: 1px solid var(--color-border-subtle);">
                        <div class="row row-wrap">
                          <c:choose>
                            <c:when test="${not empty sessionScope.currentUser}">
                              <form method="post" action="<c:url value='/community/posts/${post.id}/vote' />" style="display:inline-flex; margin:0;">
                                <input type="hidden" name="vote" value="1" />
                                <input type="hidden" name="sort" value="<c:out value='${empty activeSort ? "hot" : activeSort}' />" />
                                <button class="btn ${post.currentUserVote == 1 ? 'btn-primary' : 'btn-tonal'} btn-sm" type="submit" title="Upvote">
                                  <span class="material-symbols-outlined icon-xs">arrow_upward</span>
                                  <span><c:out value="${post.upvoteCount}" /></span>
                                </button>
                              </form>
                              <span class="label-md mono ${post.netScore > 0 ? 'text-primary' : (post.netScore < 0 ? 'text-error' : 'text-muted')}">
                                <c:out value="${post.netScore > 0 ? '+'.concat(post.netScore) : post.netScore}" /> pts
                              </span>
                              <form method="post" action="<c:url value='/community/posts/${post.id}/vote' />" style="display:inline-flex; margin:0;">
                                <input type="hidden" name="vote" value="-1" />
                                <input type="hidden" name="sort" value="<c:out value='${empty activeSort ? "hot" : activeSort}' />" />
                                <button class="btn ${post.currentUserVote == -1 ? 'btn-danger-soft' : 'btn-tonal'} btn-sm" type="submit" title="Downvote">
                                  <span class="material-symbols-outlined icon-xs">arrow_downward</span>
                                  <span><c:out value="${post.downvoteCount}" /></span>
                                </button>
                              </form>
                            </c:when>
                            <c:otherwise>
                              <a class="btn btn-tonal btn-sm" href="<c:url value='/auth/login' />">
                                <span class="material-symbols-outlined icon-xs">arrow_upward</span>
                                <span><c:out value="${post.upvoteCount}" /></span>
                              </a>
                              <span class="label-md mono text-muted"><c:out value="${post.netScore}" /> pts</span>
                              <a class="btn btn-tonal btn-sm" href="<c:url value='/auth/login' />">
                                <span class="material-symbols-outlined icon-xs">arrow_downward</span>
                                <span><c:out value="${post.downvoteCount}" /></span>
                              </a>
                            </c:otherwise>
                          </c:choose>

                          <button class="btn btn-tonal btn-sm" type="button"
                                  onclick="document.getElementById('comments-${post.id}').classList.toggle('is-hidden');">
                            <span class="material-symbols-outlined icon-xs">chat_bubble</span>
                            <span><c:out value="${post.comments.size()}" /> comment(s)</span>
                          </button>
                        </div>

                        <div class="row">
                          <c:if test="${post.highReportWarning && not empty sessionScope.currentUser && sessionScope.currentUser.role == 'ADMIN'}">
                            <span class="badge badge-error">
                              <span class="material-symbols-outlined icon-xs">warning</span>
                              <span><c:out value="${post.reportCount}" /> Reports (Warning)</span>
                            </span>
                          </c:if>
                          <c:if test="${not empty sessionScope.currentUser}">
                            <button class="btn ${post.reportedByCurrentUser ? 'btn-danger-soft' : 'btn-tonal'} btn-sm"
                                    type="button"
                                    data-report-post-id="<c:out value='${post.id}' />"
                                    data-report-post-title="<c:out value='${post.title}' />">
                              <span class="material-symbols-outlined icon-xs">flag</span>
                              <span><c:out value="${post.reportedByCurrentUser ? 'Reported' : 'Report'}" /></span>
                            </button>
                          </c:if>
                        </div>
                      </div>

                      <!-- Discussion Thread (Hidden until user clicks Comments button) -->
                      <div id="comments-${post.id}" class="comment-box is-hidden">
                        <span class="label-md text-primary row">
                          <span class="material-symbols-outlined icon-sm">forum</span>
                          <span>Discussion (<c:out value="${post.comments.size()}" />)</span>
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
                                    <form method="post" action="<c:url value='/community/posts/${post.id}/comments/${cmt.id}/delete' />" style="display:inline-flex; margin:0;" onsubmit="return confirm('Delete this comment?');">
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

                        <c:choose>
                          <c:when test="${not empty sessionScope.currentUser}">
                            <form class="row" method="post" action="<c:url value='/community/posts/${post.id}/comments' />">
                              <input class="form-input" style="padding: 8px 12px;" name="content" type="text" required placeholder="Write a comment..." />
                              <button class="btn btn-tonal btn-sm" type="submit">Comment</button>
                            </form>
                          </c:when>
                          <c:otherwise>
                            <a class="label-sm text-primary" href="<c:url value='/auth/login' />">Log in to join the discussion &rarr;</a>
                          </c:otherwise>
                        </c:choose>
                      </div>
                    </article>
                  </c:forEach>
                </div>
              </c:when>

              <c:otherwise>
                <section class="card stack-sm" style="text-align: center; padding: 40px 24px;">
                  <span class="material-symbols-outlined text-muted" style="font-size: 38px;">forum</span>
                  <h2 class="title-lg">No community posts yet</h2>
                  <p class="body-sm text-muted">Be the first to share a post, tag a classroom, or upload a study resource.</p>
                  <c:if test="${not empty sessionScope.currentUser}">
                    <div class="row" style="justify-content: center;">
                      <button class="btn btn-primary btn-sm" type="button" data-open-modal="createCommunityPostModal">
                        <span class="material-symbols-outlined icon-sm">edit_square</span>
                        <span>+ Create First Post</span>
                      </button>
                    </div>
                  </c:if>
                </section>
              </c:otherwise>
            </c:choose>
          </div>
        </div>
      </div>

      <!-- Popup Create Community Post Modal -->
      <c:if test="${not empty sessionScope.currentUser}">
        <div id="createCommunityPostModal" class="modal-backdrop is-hidden" role="dialog" aria-modal="true" aria-labelledby="createPostModalTitle">
          <form class="modal-dialog card-accent-top" method="post" enctype="multipart/form-data" action="<c:url value='/community/posts' />">
            <div class="modal-header">
              <div class="row-md">
                <span class="icon-box icon-box-primary" style="width: 36px; height: 36px;">
                  <span class="material-symbols-outlined icon-sm">edit_square</span>
                </span>
                <div>
                  <h2 id="createPostModalTitle" class="headline-sm">Create Community Post</h2>
                  <p class="body-sm text-muted">Share resources, ask questions, or tag a classroom with your role.</p>
                </div>
              </div>
              <button class="btn-icon btn-icon-round" type="button" data-close-modal="createCommunityPostModal" aria-label="Close modal">
                <span class="material-symbols-outlined">close</span>
              </button>
            </div>

            <div class="modal-body stack-md">
              <div class="form-group">
                <label class="form-label" for="modalPostTitle">Post Title <span class="text-error">*</span></label>
                <input id="modalPostTitle" name="title" class="form-input" type="text" placeholder="e.g. Study tips or cohort update" required />
              </div>

              <div class="grid-2">
                <div class="form-group">
                  <div class="row-between">
                    <label class="form-label" for="modalTaggedClassroomSelect">Tag a Classroom (Optional)</label>
                    <span id="liveTaggedRoleBadge" class="badge badge-secondary is-hidden"></span>
                  </div>
                  <select id="modalTaggedClassroomSelect" name="taggedClassroomId" class="form-select">
                    <option value="" data-role="">No classroom tag</option>
                    <c:forEach var="tcls" items="${taggableClassrooms}">
                      <c:set var="roleLabel" value="${tcls.role == 'TEACHER' ? 'Teacher' : (tcls.role == 'STUDENT' ? 'Student' : 'Explorer (Not Joined)')}" />
                      <option value="<c:out value='${tcls.id}' />"
                              data-name="<c:out value='${tcls.className}' />"
                              data-role="<c:out value='${roleLabel}' />">
                        <c:out value="${tcls.className}" /> &mdash; [<c:out value="${roleLabel}" />]
                      </option>
                    </c:forEach>
                  </select>
                </div>

                <div class="form-group">
                  <div class="row-between">
                    <label class="form-label">Topic Tags (Select Multiple)</label>
                    <a class="label-sm text-primary" href="<c:url value='/support-center' />">+ Request Tag</a>
                  </div>
                  <div class="card-soft row row-wrap" style="gap: 8px; padding: 10px; max-height: 115px; overflow-y: auto;">
                    <c:forEach var="tg" items="${availableTags}">
                      <label class="row" style="cursor: pointer; gap: 5px; background: var(--color-surface-lowest); border: 1px solid var(--color-border-subtle); border-radius: 999px; padding: 4px 10px; font-size: 12px;">
                        <input type="checkbox" name="customTags" value="<c:out value='${tg.name}' />" />
                        <span>#<c:out value="${tg.name}" /></span>
                      </label>
                    </c:forEach>
                  </div>
                </div>
              </div>
              <span class="body-sm text-muted">Your role in any tagged classroom (Teacher, Student, or Explorer if not joined) is shown inside the tag.</span>

              <div class="form-group">
                <label class="form-label" for="modalPostContent">Content <span class="text-error">*</span></label>
                <textarea id="modalPostContent" name="content" class="form-textarea" rows="4" required placeholder="Share knowledge, study resources, or announce your classroom to the community..."></textarea>
              </div>

              <div class="grid-2">
                <div class="form-group">
                  <label class="form-label" for="modalPostFile">Attachment (Image or File)</label>
                  <input id="modalPostFile" name="file" class="form-input" type="file" />
                </div>
                <div class="form-group">
                  <label class="form-label" for="modalPostVisibility">Visibility</label>
                  <select id="modalPostVisibility" name="visibility" class="form-select">
                    <option value="PUBLIC" selected>Public Feed</option>
                    <option value="PRIVATE">Private (Only Me)</option>
                  </select>
                </div>
              </div>
            </div>

            <div class="modal-footer">
              <button class="btn btn-ghost" type="button" data-close-modal="createCommunityPostModal">Cancel</button>
              <div class="row">
                <button class="btn btn-tonal" type="submit" name="statusOverride" value="DRAFT">Save as Draft</button>
                <button class="btn btn-primary" type="submit">
                  <span class="material-symbols-outlined icon-sm">send</span>
                  <span>Publish Post</span>
                </button>
              </div>
            </div>
          </form>
        </div>

        <!-- Popup Report Community Post Modal -->
        <div id="reportCommunityPostModal" class="modal-backdrop is-hidden" role="dialog" aria-modal="true" aria-labelledby="reportPostModalTitle">
          <form id="reportCommunityPostForm" class="modal-dialog card-accent-top" method="post" action="">
            <input type="hidden" name="sort" value="<c:out value='${empty activeSort ? "hot" : activeSort}' />" />
            <div class="modal-header">
              <div class="row-md">
                <span class="icon-box icon-box-error" style="width: 36px; height: 36px;">
                  <span class="material-symbols-outlined icon-sm">flag</span>
                </span>
                <div>
                  <h2 id="reportPostModalTitle" class="headline-sm">Report Community Post</h2>
                  <p id="reportPostModalSubtitle" class="body-sm text-muted">Posts reaching 10 reports trigger an immediate warning alert to the Admin.</p>
                </div>
              </div>
              <button class="btn-icon btn-icon-round" type="button" data-close-modal="reportCommunityPostModal" aria-label="Close modal">
                <span class="material-symbols-outlined">close</span>
              </button>
            </div>

            <div class="modal-body stack-md">
              <div class="form-group">
                <label class="form-label" for="reportReasonSelect">Violation Reason <span class="text-error">*</span></label>
                <select id="reportReasonSelect" name="reason" class="form-select" required>
                  <option value="Spam or Promotional Scam">Spam or Promotional Scam</option>
                  <option value="Harassment or Hate Speech">Harassment or Hate Speech</option>
                  <option value="Academic Cheating / Exam Leak">Academic Cheating / Exam Leak</option>
                  <option value="Misinformation or Fake Course">Misinformation or Fake Course</option>
                  <option value="Inappropriate or Offensive Media">Inappropriate or Offensive Media</option>
                </select>
              </div>

              <div class="form-group">
                <label class="form-label" for="reportDetailsInput">Additional Context (Optional)</label>
                <textarea id="reportDetailsInput" name="details" class="form-textarea" rows="3" placeholder="Provide any helpful context for the Admin moderation team..."></textarea>
              </div>
            </div>

            <div class="modal-footer">
              <button class="btn btn-ghost" type="button" data-close-modal="reportCommunityPostModal">Cancel</button>
              <button class="btn btn-primary" type="submit" style="background-color: var(--color-error);">
                <span class="material-symbols-outlined icon-sm">flag</span>
                <span>Submit Report</span>
              </button>
            </div>
          </form>
        </div>
      </c:if>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

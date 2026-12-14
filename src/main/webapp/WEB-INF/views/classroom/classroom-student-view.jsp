<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Student Classroom Workspace" scope="request" />
<c:set var="activeNav" value="my-classrooms" scope="request" />
<c:set var="activeTab" value="stream" scope="request" />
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

        <c:if test="${not empty myMembership && myMembership.completed}">
          <section class="card stack-md" style="border: 2px solid var(--color-secondary);">
            <div class="row-between row-wrap">
              <div class="row-md">
                <span class="material-symbols-outlined text-secondary" style="font-size: 36px;">workspace_premium</span>
                <div class="stack-xs">
                  <div class="row row-wrap">
                    <strong class="title-lg">Course Completed &amp; Certified!</strong>
                    <span class="badge badge-secondary"><c:out value="${myMembership.badgeTitle}" /></span>
                  </div>
                  <span class="body-sm text-muted">
                    Credential ID: <strong class="mono"><c:out value="${myMembership.certificateCode}" /></strong> &bull; Displayed on your profile.
                  </span>
                </div>
              </div>
              <div class="row">
                <a class="btn btn-secondary btn-sm" href="<c:url value='/profile/${sessionScope.currentUser.id}' />">View Profile</a>
                <a class="btn btn-primary btn-sm" href="<c:url value='/certificates/${myMembership.certificateCode}' />">
                  <span class="material-symbols-outlined icon-xs">workspace_premium</span>
                  <span>Open Certificate</span>
                </a>
              </div>
            </div>

            <!-- Graduate Rating & Optional Feedback Form -->
            <form class="card-soft stack-sm" method="post" action="<c:url value='/classrooms/${clsId}/review' />">
              <input type="hidden" name="redirectTo" value="student" />
              <div class="row-between row-wrap">
                <strong class="label-lg row text-primary">
                  <span class="material-symbols-outlined icon-sm icon-filled text-star">star</span>
                  <span><c:out value="${not empty myMembership.rating ? 'Your Classroom Rating & Feedback (Click to Update)' : 'Rate This Classroom (Optional Feedback)'}" /></span>
                </strong>
                <div class="row row-wrap" style="gap: 10px;">
                  <c:forEach begin="1" end="5" var="starVal">
                    <label class="row" style="cursor: pointer; gap: 4px;">
                      <input type="radio" name="rating" value="${starVal}" required ${myMembership.rating == starVal || (empty myMembership.rating && starVal == 5) ? 'checked' : ''} />
                      <span class="label-md text-star" style="font-weight: 700;">${starVal} &#9733;</span>
                    </label>
                  </c:forEach>
                </div>
              </div>
              <div class="row row-wrap" style="gap: 8px;">
                <input class="form-input" style="flex: 1; min-width: 220px;" type="text" name="feedback" maxlength="1000"
                       value="<c:out value='${myMembership.reviewFeedback}' />"
                       placeholder="Optional feedback about this classroom, instructor, or lessons..." />
                <button class="btn btn-primary btn-sm" type="submit">
                  <span class="material-symbols-outlined icon-xs">send</span>
                  <span><c:out value="${not empty myMembership.rating ? 'Update Rating' : 'Submit Rating'}" /></span>
                </button>
              </div>
            </form>
          </section>
        </c:if>

        <!-- Main Content Grid (8 Col Left, 4 Col Right) -->
        <div class="grid-12">
          <!-- LEFT COLUMN: Unified Classroom Stream (Announcements, Materials, Assignments, Quizzes, Questions) -->
          <div class="col-8 stack-lg">
            <section class="stack-md">
              <div class="card row-between row-wrap" style="padding: 12px 16px;">
                <div class="row">
                  <span class="material-symbols-outlined text-primary">dynamic_feed</span>
                  <div>
                    <h2 class="title-md">Classroom Stream (<c:out value="${not empty streamTotalCount ? streamTotalCount : 0}" />)</h2>
                    <span class="body-sm text-muted">All announcements, materials, assignments, quizzes &amp; questions</span>
                  </div>
                </div>
              </div>

              <c:choose>
                <c:when test="${not empty streamFeed}">
                  <c:forEach var="feedItem" items="${streamFeed}">
                    <c:if test="${feedItem.itemType == 'POST'}">
                      <c:set var="post" value="${feedItem.post}" />
                      <article class="card stack-md">
                        <div class="row-between">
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
                        </div>

                        <div class="stack-xs">
                          <h3 class="title-lg"><c:out value="${post.title}" /></h3>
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
                                  onclick="document.getElementById('stu-comments-${post.id}').classList.toggle('is-hidden');">
                            <span class="material-symbols-outlined icon-xs">chat_bubble</span>
                            <span>Comments (<c:out value="${post.comments.size()}" />)</span>
                          </button>
                        </div>
                        <div id="stu-comments-${post.id}" class="comment-box is-hidden">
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
                            <input class="form-input" style="padding: 8px 12px;" name="content" type="text" required placeholder="Write a comment on this announcement..." />
                            <button class="btn btn-tonal btn-sm" type="submit">Comment</button>
                          </form>
                        </div>
                      </article>
                    </c:if>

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
                          </div>
                        </div>
                        <div class="js-image-preview-slot"></div>
                      </article>
                    </c:if>

                    <c:if test="${feedItem.itemType == 'ASSIGNMENT'}">
                      <c:set var="asg" value="${feedItem.assignment}" />
                      <article class="card row-between row-wrap" style="gap: 12px;">
                        <div class="row-md" style="align-items: flex-start; flex: 1; min-width: 240px;">
                          <span class="icon-box icon-box-secondary"><span class="material-symbols-outlined icon-sm">assignment</span></span>
                          <div class="stack-xs">
                            <div class="row row-wrap">
                              <span class="badge badge-secondary">Assignment</span>
                              <span class="badge badge-neutral"><c:out value="${asg.maxScore}" /> pts</span>
                            </div>
                            <h4 class="title-md"><c:out value="${asg.title}" /></h4>
                            <div class="body-sm text-muted">
                              By <a class="text-primary" href="<c:url value='/profile/${not empty asg.createdById ? asg.createdById : classroom.ownerId}' />"><strong><c:out value="${not empty asg.createdByName ? asg.createdByName : classroom.ownerName}" /></strong></a>
                              <c:if test="${not empty asg.dueDate}"> &bull; Due <c:out value="${asg.dueDate}" /></c:if>
                            </div>
                          </div>
                        </div>
                        <a class="btn btn-primary btn-sm" href="<c:url value='/classrooms/${clsId}/assignments/${asg.id}' />">Open</a>
                      </article>
                    </c:if>

                    <c:if test="${feedItem.itemType == 'QUIZ'}">
                      <c:set var="qz" value="${feedItem.classwork}" />
                      <article class="card row-between row-wrap" style="gap: 12px;">
                        <div class="row-md" style="align-items: flex-start; flex: 1; min-width: 240px;">
                          <span class="icon-box icon-box-primary"><span class="material-symbols-outlined icon-sm">quiz</span></span>
                          <div class="stack-xs">
                            <div class="row row-wrap">
                              <span class="badge badge-primary">Quiz</span>
                              <span class="badge badge-neutral"><c:out value="${qz.maxScore}" /> pts</span>
                            </div>
                            <h4 class="title-md"><c:out value="${qz.title}" /></h4>
                            <div class="body-sm text-muted">
                              By <a class="text-primary" href="<c:url value='/profile/${qz.createdById}' />"><strong><c:out value="${qz.createdByName}" /></strong></a>
                              <c:if test="${not empty qz.dueDate}"> &bull; Due <c:out value="${qz.dueDate}" /></c:if>
                            </div>
                          </div>
                        </div>
                        <a class="btn btn-primary btn-sm" href="<c:url value='/classrooms/${clsId}/quizzes/${qz.id}' />">Take Quiz</a>
                      </article>
                    </c:if>

                    <c:if test="${feedItem.itemType == 'QUESTION'}">
                      <c:set var="qs" value="${feedItem.classwork}" />
                      <article class="card row-between row-wrap" style="gap: 12px;">
                        <div class="row-md" style="align-items: flex-start; flex: 1; min-width: 240px;">
                          <span class="icon-box icon-box-secondary"><span class="material-symbols-outlined icon-sm">help</span></span>
                          <div class="stack-xs">
                            <div class="row row-wrap">
                              <span class="badge badge-tertiary">Question</span>
                              <span class="badge badge-neutral"><c:out value="${qs.maxScore}" /> pts</span>
                            </div>
                            <h4 class="title-md"><c:out value="${qs.title}" /></h4>
                            <div class="body-sm text-muted">
                              By <a class="text-primary" href="<c:url value='/profile/${qs.createdById}' />"><strong><c:out value="${qs.createdByName}" /></strong></a>
                              <c:if test="${not empty qs.dueDate}"> &bull; Due <c:out value="${qs.dueDate}" /></c:if>
                            </div>
                          </div>
                        </div>
                        <a class="btn btn-primary btn-sm" href="<c:url value='/classrooms/${clsId}/questions/${qs.id}' />">Answer</a>
                      </article>
                    </c:if>
                  </c:forEach>
                </c:when>
                <c:otherwise>
                  <div class="card stack-xs" style="text-align: center; padding: 32px;">
                    <span class="material-symbols-outlined text-muted" style="font-size: 32px;">dynamic_feed</span>
                    <strong class="title-md">Nothing in the classroom stream yet</strong>
                    <p class="body-sm text-muted">Updates, materials, assignments, quizzes, and questions from your teacher will appear here.</p>
                  </div>
                </c:otherwise>
              </c:choose>
            </section>
          </div>

          <!-- RIGHT COLUMN: Real Student Standing -->
          <aside class="col-4 stack-lg">
            <section class="card stack-md">
              <div class="row-between">
                <span class="eyebrow" style="color: var(--color-on-surface-variant);">Your Standing</span>
                <c:if test="${not empty myRank}">
                  <span class="badge badge-tertiary"><span class="material-symbols-outlined icon-xs">military_tech</span> Rank #<c:out value="${myRank.rank}" /></span>
                </c:if>
              </div>

              <div class="row-between">
                <div>
                  <span class="display-lg"><c:out value="${not empty myRank ? myRank.totalScore : 0}" /></span>
                  <span class="title-md text-secondary">pts</span>
                </div>
                <div style="text-align: right;">
                  <div class="label-sm text-muted">Graded Work</div>
                  <strong class="title-md">
                    <c:out value="${not empty myRank ? myRank.gradedCount : 0}" />
                  </strong>
                </div>
              </div>

              <a class="btn btn-tonal btn-block" href="<c:url value='/classrooms/${clsId}/leaderboard' />">
                <span class="material-symbols-outlined icon-sm">leaderboard</span>
                <span>View Full Leaderboard</span>
              </a>
            </section>
          </aside>
        </div>
      </div>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Classroom Overview" scope="request" />
<c:set var="activeNav" value="explore" scope="request" />
<c:set var="alwaysShowHeader" value="true" scope="request" />
<c:set var="isPaidCls" value="${classroom.pricingType == 'PAID' && classroom.tuitionFee > 0}" />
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
      <!-- Dimmed Background Preview -->
      <div class="page-container backdrop-preview" aria-hidden="true">
        <div class="row-between">
          <h1 class="headline-lg">Explore Classrooms</h1>
          <span class="badge badge-secondary">Public Directory</span>
        </div>
        <div class="grid-3">
          <div class="card"><div class="course-thumb course-thumb-indigo"></div></div>
          <div class="card"><div class="course-thumb course-thumb-emerald"></div></div>
          <div class="card"><div class="course-thumb course-thumb-violet"></div></div>
        </div>
      </div>

      <!-- Slide-Over Public Classroom Overview Drawer -->
      <div class="drawer-backdrop"></div>
      <aside class="drawer-panel" role="dialog" aria-modal="true" aria-labelledby="drawerTitle">
        <div class="drawer-header">
          <div class="row row-wrap">
            <span class="badge badge-primary"><c:out value="${empty classroom.category ? 'Programming' : classroom.category}" /></span>
            <c:choose>
              <c:when test="${isPaidCls}">
                <span class="badge badge-primary"><fmt:formatNumber value="${classroom.tuitionFee}" type="number" groupingUsed="true" /> MMK</span>
              </c:when>
              <c:otherwise>
                <span class="badge badge-secondary">Free Public Classroom</span>
              </c:otherwise>
            </c:choose>
          </div>
          <div class="row">
            <a class="btn btn-ghost btn-sm" href="<c:url value='/explore' />" title="Close drawer">
              <span class="material-symbols-outlined">close</span>
            </a>
          </div>
        </div>

        <div class="drawer-body">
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
          <c:if test="${classroom.ownerBanned}">
            <div class="alert-banner alert-error">
              <span class="row"><span class="material-symbols-outlined icon-sm">gavel</span> <span><strong>Owner Teacher Banned:</strong> The owner teacher of this classroom is currently banned and this classroom is now Private.</span></span>
            </div>
          </c:if>

          <!-- FOMO Enrollment Countdown & Limited Seats Text -->
          <c:if test="${(classroom.enrollDurationEnabled && not empty classroom.enrollDeadlineIso) || (classroom.enrollLimitEnabled && classroom.maxStudents > 0)}">
            <div class="stack-xs" style="width: 100%; padding: 4px 0;">
              <div class="row-between row-wrap">
                <strong class="label-lg row" style="color: #b45309;">
                  <span class="material-symbols-outlined icon-sm" style="color: #d97706;">local_fire_department</span>
                  <span>
                    <c:choose>
                      <c:when test="${classroom.enrollmentClosed}">Enrollment Window Has Ended</c:when>
                      <c:when test="${classroom.enrollmentFull}">This Cohort Is Currently Full</c:when>
                      <c:otherwise>Limited Enrollment</c:otherwise>
                    </c:choose>
                  </span>
                </strong>
                <c:if test="${classroom.enrollLimitEnabled && classroom.maxStudents > 0}">
                  <span class="label-md" style="color: ${classroom.enrollmentFull ? 'var(--color-error)' : '#b45309'}; font-weight: 600;">
                    <c:choose>
                      <c:when test="${classroom.enrollmentFull}">0 / <c:out value="${classroom.maxStudents}" /> Spots Left</c:when>
                      <c:otherwise>Only <c:out value="${classroom.spotsLeft}" /> of <c:out value="${classroom.maxStudents}" /> Spots Left</c:otherwise>
                    </c:choose>
                  </span>
                </c:if>
              </div>
              <c:if test="${classroom.enrollDurationEnabled && not empty classroom.enrollDeadlineIso}">
                <div class="body-sm mono" style="color: #92400e; font-weight: 600;" data-fomo-countdown="<c:out value='${classroom.enrollDeadlineIso}' />">
                  Loading countdown...
                </div>
              </c:if>
            </div>
          </c:if>

          <c:if test="${not empty latestPaymentRequest && empty classroom.role}">
            <c:choose>
              <c:when test="${latestPaymentRequest.status == 'PENDING'}">
                <div class="alert-banner">
                  <div class="stack-xs">
                    <strong class="label-lg text-tertiary row">
                      <span class="material-symbols-outlined icon-sm">hourglass_top</span>
                      <span>Payment Pending Admin Verification</span>
                    </strong>
                    <span class="body-sm text-muted">
                      Submitted via <strong><c:out value="${latestPaymentRequest.paymentMethod}" /></strong>
                      (<c:out value="${latestPaymentRequest.walletAccountName}" /> &bull; Last 6 Digits: <strong class="mono">#<c:out value="${latestPaymentRequest.transactionLastSix}" /></strong>).
                      You will be enrolled automatically once the Admin confirms your payment.
                    </span>
                  </div>
                </div>
              </c:when>
              <c:when test="${latestPaymentRequest.status == 'DECLINED'}">
                <div class="alert-banner alert-error">
                  <div class="stack-xs">
                    <strong class="label-lg row">
                      <span class="material-symbols-outlined icon-sm">error</span>
                      <span>Previous Payment Declined: <c:out value="${latestPaymentRequest.declineReason}" /></span>
                    </strong>
                    <c:if test="${not empty latestPaymentRequest.adminNote}">
                      <span class="body-sm">Admin note: "<c:out value="${latestPaymentRequest.adminNote}" />"</span>
                    </c:if>
                    <span class="body-sm">Please verify your wallet account name and transaction last 6 digits and resubmit your payment.</span>
                  </div>
                </div>
              </c:when>
            </c:choose>
          </c:if>

          <c:if test="${not empty classroom.coverPhoto}">
            <div class="course-thumb" style="height: 170px; border-radius: var(--radius-lg);">
              <img src="<c:url value='${classroom.coverPhoto}' />" alt="<c:out value='${classroom.className}' />" />
            </div>
          </c:if>
          <!-- Hero & Real Stats -->
          <section class="stack-md">
            <div class="row row-wrap">
              <span class="badge badge-neutral">Level: <c:out value="${empty classroom.level ? 'BEGINNER' : classroom.level}" /></span>
              <span class="badge badge-neutral">Created <c:out value="${classroom.createdAt}" /></span>
              <span class="badge badge-tertiary">
                <span class="material-symbols-outlined icon-xs icon-filled text-star">star</span>
                <span>
                  <fmt:formatNumber value="${classroom.averageRating}" minFractionDigits="1" maxFractionDigits="1" />
                  (<c:out value="${classroom.ratingCount}" /> vote<c:if test="${classroom.ratingCount != 1}">s</c:if>)
                </span>
              </span>
            </div>
            <h1 id="drawerTitle" class="headline-lg"><c:out value="${classroom.className}" /></h1>
            <p class="body-lg text-muted">
              <c:out value="${not empty classroom.description ? classroom.description : 'Join this public classroom to access announcements, study materials, and assignments.'}" />
            </p>

            <c:if test="${classroom.requirementEnabled && not empty classroom.requirementDescription}">
              <div class="card-soft stack-xs" style="border-color: var(--color-primary-fixed-dim);">
                <strong class="label-lg text-primary row">
                  <span class="material-symbols-outlined icon-sm">verified_user</span>
                  <span>Enrollment Prerequisite Requirement</span>
                </strong>
                <p class="body-sm text-muted"><c:out value="${classroom.requirementDescription}" /></p>
                <span class="body-sm text-subtle">You will be asked to upload a file or write proof for Owner Teacher approval during enrollment.</span>
              </div>
            </c:if>

            <div class="grid-3 card-soft">
              <div class="stack-xs">
                <span class="label-sm text-muted">Enrolled Students</span>
                <span class="title-md row"><span class="material-symbols-outlined icon-sm text-primary">group</span> <c:out value="${classroom.studentCount}" /></span>
              </div>
              <div class="stack-xs">
                <span class="label-sm text-muted">Materials</span>
                <span class="title-md row"><span class="material-symbols-outlined icon-sm text-secondary">folder_open</span> <c:out value="${not empty materialsCount ? materialsCount : 0}" /></span>
              </div>
              <div class="stack-xs">
                <span class="label-sm text-muted">Assignments</span>
                <span class="title-md row"><span class="material-symbols-outlined icon-sm text-primary">assignment</span> <c:out value="${not empty assignmentsCount ? assignmentsCount : 0}" /></span>
              </div>
            </div>
          </section>

          <!-- Instructor Card -->
          <section class="card-soft stack-md">
            <div class="row-between row-wrap">
              <div class="row-md">
                <a href="<c:url value='/profile/${classroom.ownerId}' />" title="View instructor profile">
                  <span class="avatar avatar-lg avatar-indigo">
                    <c:choose>
                      <c:when test="${not empty classroom.ownerProfilePhoto}">
                        <img src="<c:url value='${classroom.ownerProfilePhoto}' />" alt="Instructor" />
                      </c:when>
                      <c:otherwise>
                        <c:out value="${not empty classroom.ownerName ? classroom.ownerName.substring(0, 1).toUpperCase() : 'T'}" />
                      </c:otherwise>
                    </c:choose>
                  </span>
                </a>
                <div class="stack-xs">
                  <div class="row">
                    <a class="title-lg text-primary" href="<c:url value='/profile/${classroom.ownerId}' />"><c:out value="${classroom.ownerName}" /></a>
                    <span class="badge badge-primary">Instructor</span>
                  </div>
                  <span class="body-sm text-muted">Course Creator &amp; Lead Teacher</span>
                </div>
              </div>
            </div>
            <c:if test="${not empty classroom.ownerBio}">
              <p class="body-md text-muted"><c:out value="${classroom.ownerBio}" /></p>
            </c:if>
          </section>

          <!-- What You Get Inside -->
          <section class="stack-sm">
            <h2 class="title-lg">What's Included in this Classroom</h2>
            <div class="card stack-xs">
              <strong class="title-md row"><span class="material-symbols-outlined icon-sm text-primary">campaign</span> Stream Announcements (<c:out value="${not empty postsCount ? postsCount : 0}" />)</strong>
              <p class="body-sm text-muted">Follow class announcements, discussions, and attached updates from your instructor.</p>
            </div>
            <div class="card stack-xs">
              <strong class="title-md row"><span class="material-symbols-outlined icon-sm text-secondary">folder_open</span> Learning Materials (<c:out value="${not empty materialsCount ? materialsCount : 0}" />)</strong>
              <p class="body-sm text-muted">Download lecture files, preview attached images, and ask questions on each resource.</p>
            </div>
            <div class="card stack-xs">
              <strong class="title-md row"><span class="material-symbols-outlined icon-sm text-primary">assignment</span> Assignments &amp; Leaderboard (<c:out value="${not empty assignmentsCount ? assignmentsCount : 0}" />)</strong>
              <p class="body-sm text-muted">Submit assignment work, receive teacher grades &amp; feedback, and track your cohort rank.</p>
            </div>
          </section>

          <!-- Ratings & Graduate Student Feedback -->
          <section class="stack-md">
            <div class="row-between row-wrap">
              <h2 class="title-lg row">
                <span class="material-symbols-outlined icon-filled text-star">star</span>
                <span>Course Ratings &amp; Student Feedback</span>
              </h2>
              <div class="row" style="gap: 4px;">
                <c:forEach begin="1" end="5" var="stIdx">
                  <span class="material-symbols-outlined icon-sm ${classroom.averageRating >= stIdx - 0.2 ? 'icon-filled text-star' : 'text-muted'}">star</span>
                </c:forEach>
                <strong class="title-md"><fmt:formatNumber value="${classroom.averageRating}" minFractionDigits="1" maxFractionDigits="1" /></strong>
                <span class="body-sm text-muted">(<c:out value="${classroom.ratingCount}" /> vote<c:if test="${classroom.ratingCount != 1}">s</c:if>)</span>
              </div>
            </div>

            <!-- Allow Completed Students to Rate / Update Rating directly in Overview Popup -->
            <c:if test="${not empty myMembership && myMembership.completed}">
              <form class="card-soft stack-sm" method="post" action="<c:url value='/classrooms/${classroom.id}/review' />">
                <input type="hidden" name="redirectTo" value="overview" />
                <div class="row-between row-wrap">
                  <strong class="label-lg text-primary">
                    <c:out value="${not empty myMembership.rating ? 'Update Your Rating & Feedback' : 'You Completed This Course - Rate It!'}" />
                  </strong>
                  <div class="row" style="gap: 6px;">
                    <c:forEach begin="1" end="5" var="starVal">
                      <label style="cursor: pointer; display: inline-flex; align-items: center; gap: 2px;">
                        <input type="radio" name="rating" value="${starVal}" required ${myMembership.rating == starVal || (empty myMembership.rating && starVal == 5) ? 'checked' : ''} />
                        <span class="label-sm">${starVal}&#9733;</span>
                      </label>
                    </c:forEach>
                  </div>
                </div>
                <textarea class="form-textarea" name="feedback" rows="2" maxlength="1000" placeholder="Optional: Share your experience with this course..."><c:out value="${myMembership.reviewFeedback}" /></textarea>
                <div class="row" style="justify-content: flex-end;">
                  <button class="btn btn-primary btn-sm" type="submit">
                    <span class="material-symbols-outlined icon-xs">star</span>
                    <span><c:out value="${not empty myMembership.rating ? 'Update Review' : 'Submit Rating'}" /></span>
                  </button>
                </div>
              </form>
            </c:if>

            <c:choose>
              <c:when test="${not empty classroomReviews}">
                <div class="stack-sm">
                  <c:forEach var="rev" items="${classroomReviews}">
                    <article class="card stack-xs">
                      <div class="row-between row-wrap">
                        <a class="row" href="<c:url value='/profile/${rev.userId}' />" style="text-decoration: none;">
                          <span class="avatar avatar-sm avatar-indigo">
                            <c:choose>
                              <c:when test="${not empty rev.profilePhoto}">
                                <img src="<c:url value='${rev.profilePhoto}' />" alt="<c:out value='${rev.userName}' />" />
                              </c:when>
                              <c:otherwise>
                                <c:out value="${not empty rev.userName ? rev.userName.substring(0, 1).toUpperCase() : 'S'}" />
                              </c:otherwise>
                            </c:choose>
                          </span>
                          <strong class="label-lg text-primary"><c:out value="${rev.userName}" /></strong>
                          <span class="badge badge-secondary" style="font-size: 10px;">Verified Graduate</span>
                        </a>
                        <div class="row" style="gap: 2px;" title="${rev.rating} out of 5 stars">
                          <c:forEach begin="1" end="5" var="rStar">
                            <span class="material-symbols-outlined icon-xs ${rStar <= rev.rating ? 'icon-filled text-star' : 'text-muted'}">star</span>
                          </c:forEach>
                        </div>
                      </div>
                      <c:if test="${not empty rev.reviewFeedback}">
                        <p class="body-sm text-muted"><c:out value="${rev.reviewFeedback}" /></p>
                      </c:if>
                      <span class="body-sm text-subtle">Rated <c:out value="${rev.reviewedAt}" /></span>
                    </article>
                  </c:forEach>
                </div>
              </c:when>
              <c:otherwise>
                <div class="card-soft">
                  <p class="body-sm text-muted">No student ratings yet. Only students who complete this course can submit a rating and feedback.</p>
                </div>
              </c:otherwise>
            </c:choose>
          </section>
        </div>

        <div class="drawer-footer">
          <div>
            <c:choose>
              <c:when test="${isPaidCls}">
                <div class="headline-sm text-primary"><fmt:formatNumber value="${classroom.tuitionFee}" type="number" groupingUsed="true" /> MMK</div>
                <div class="body-sm text-muted">One-time tuition &bull; KBZPay, WavePay, AYA Pay &amp; Card</div>
              </c:when>
              <c:otherwise>
                <div class="headline-sm text-secondary">Free Public Enrollment (0 MMK)</div>
                <div class="body-sm text-muted">Instant access to classroom stream, materials &amp; assignments</div>
              </c:otherwise>
            </c:choose>
          </div>
          <div class="row">
            <a class="btn btn-secondary" href="<c:url value='/explore' />">Back to Explore</a>
            <c:choose>
              <c:when test="${classroom.role == 'TEACHER'}">
                <a class="btn btn-primary btn-lg" href="<c:url value='/classrooms/${classroom.id}/stream' />">
                  <span>Open Teacher Workspace</span>
                  <span class="material-symbols-outlined icon-sm">arrow_forward</span>
                </a>
              </c:when>
              <c:when test="${classroom.role == 'STUDENT'}">
                <a class="btn btn-primary btn-lg" href="<c:url value='/classrooms/${classroom.id}/student' />">
                  <span>Continue to Classroom</span>
                  <span class="material-symbols-outlined icon-sm">arrow_forward</span>
                </a>
              </c:when>
              <c:when test="${classroom.enrollmentClosed}">
                <button class="btn btn-secondary btn-lg" type="button" disabled>
                  <span class="material-symbols-outlined icon-sm">timer_off</span>
                  <span>Enrollment Closed</span>
                </button>
              </c:when>
              <c:when test="${classroom.enrollmentFull}">
                <button class="btn btn-secondary btn-lg" type="button" disabled>
                  <span class="material-symbols-outlined icon-sm">group_off</span>
                  <span>Class Full (<c:out value="${classroom.maxStudents}" />/<c:out value="${classroom.maxStudents}" />)</span>
                </button>
              </c:when>
              <c:when test="${not empty sessionScope.currentUser && (isPaidCls || classroom.requirementEnabled) && not empty latestPaymentRequest && (latestPaymentRequest.status == 'PENDING' || latestPaymentRequest.requirementStatus == 'PENDING')}">
                <a class="btn btn-tonal btn-lg" href="<c:url value='/classrooms/my' />">
                  <span class="material-symbols-outlined icon-sm text-tertiary">hourglass_top</span>
                  <span>View Pending Status in My Classrooms</span>
                </a>
              </c:when>
              <c:when test="${not empty sessionScope.currentUser && (isPaidCls || classroom.requirementEnabled)}">
                <a class="btn btn-primary btn-lg" href="<c:url value='/explore/classrooms/${classroom.id}/checkout' />">
                  <span class="material-symbols-outlined icon-sm">verified_user</span>
                  <span>
                    <c:choose>
                      <c:when test="${isPaidCls && classroom.requirementEnabled}">
                        Submit Requirement &amp; Pay (<fmt:formatNumber value="${classroom.tuitionFee}" type="number" groupingUsed="true" /> MMK)
                      </c:when>
                      <c:when test="${isPaidCls}">
                        Proceed to Payment (<fmt:formatNumber value="${classroom.tuitionFee}" type="number" groupingUsed="true" /> MMK)
                      </c:when>
                      <c:otherwise>
                        Submit Requirement Proof &amp; Apply
                      </c:otherwise>
                    </c:choose>
                  </span>
                </a>
              </c:when>
              <c:when test="${not empty sessionScope.currentUser}">
                <form method="post" action="<c:url value='/explore/classrooms/${classroom.id}/enroll' />" style="margin:0;">
                  <button class="btn btn-primary btn-lg" type="submit">
                    <span>Enroll for Free</span>
                    <span class="material-symbols-outlined icon-sm">login</span>
                  </button>
                </form>
              </c:when>
              <c:otherwise>
                <a class="btn btn-primary btn-lg" href="<c:url value='/auth/login' />">
                  <span>Log In to Enroll</span>
                  <span class="material-symbols-outlined icon-sm">login</span>
                </a>
              </c:otherwise>
            </c:choose>
          </div>
        </div>
      </aside>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

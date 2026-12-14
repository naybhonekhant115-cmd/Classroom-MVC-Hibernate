<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="To Check - Pending Actions" scope="request" />
<c:set var="activeNav" value="to-check" scope="request" />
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
              <h1 class="headline-lg">To Check</h1>
              <span class="badge ${toCheckCount > 0 ? 'badge-tertiary' : 'badge-secondary'}">
                <span class="material-symbols-outlined icon-xs">fact_check</span>
                <span><c:out value="${not empty toCheckCount ? toCheckCount : 0}" /> Pending</span>
              </span>
            </div>
            <p class="body-md text-muted">
              Review and confirm pending classroom join requests, grade student submissions, and handle items waiting for your action.
            </p>
          </div>
          <div class="row" style="gap: 8px;">
            <c:if test="${toCheckCount > 0 || not empty bannedClassroomsForUser || not empty pendingJoinRequests || not empty ungradedSubmissions || not empty ungradedQuestionResponses || not empty manualQuizzesToReveal || not empty nearDeadlineAssignments || not empty nearDeadlineClasswork || not empty recentAssignments || not empty recentClasswork || not empty recentMaterials || not empty studentActionNeeded || not empty studentPendingTracking || not empty adminPaymentsToVerify || not empty adminRefundsToProcess || not empty adminPendingWithdrawals || not empty adminPendingTaxonomy || not empty adminCriticalReports}">
              <form method="post" action="<c:url value='/to-check/clear' />" style="margin:0;">
                <button class="btn btn-tonal btn-sm" type="submit">
                  <span class="material-symbols-outlined icon-xs">clear_all</span>
                  <span>Clear All</span>
                </button>
              </form>
            </c:if>
            <a class="btn btn-secondary btn-sm" href="<c:url value='/classrooms/my' />">
              <span class="material-symbols-outlined icon-sm">school</span>
              <span>My Classrooms</span>
            </a>
          </div>
        </div>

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

        <!-- 0. Classroom Suspension / Ban Notices -->
        <c:if test="${not empty bannedClassroomsForUser}">
          <section class="card stack-md" style="border-left: 4px solid var(--color-error);">
            <div class="row-between row-wrap">
              <div>
                <h2 class="title-lg row text-error">
                  <span class="material-symbols-outlined">gavel</span>
                  <span>Classroom Moderation Notices (<c:out value="${bannedClassroomsForUser.size()}" />)</span>
                </h2>
                <p class="body-sm text-muted">One or more of your classrooms have been suspended by an administrator. Review the reason and details in Support Center.</p>
              </div>
              <a class="btn btn-tonal btn-sm" href="<c:url value='/support-center' />">
                <span class="material-symbols-outlined icon-xs">support_agent</span>
                <span>Open Support Center</span>
              </a>
            </div>
            <div class="stack-sm">
              <c:forEach var="bcls" items="${bannedClassroomsForUser}">
                <div class="card-soft stack-xs" style="border: 1px solid rgba(220, 38, 38, 0.25);">
                  <div class="row-between row-wrap">
                    <div class="row row-wrap">
                      <span class="badge badge-error">BANNED</span>
                      <strong class="title-md"><c:out value="${bcls.className}" /></strong>
                    </div>
                    <span class="body-sm text-subtle"><c:out value="${bcls.updatedAt}" /></span>
                  </div>
                  <p class="body-sm"><strong>Ban Reason:</strong> <c:out value="${not empty bcls.banReason ? bcls.banReason : 'Policy Violation'}" /></p>
                  <c:if test="${not empty bcls.banMessage}">
                    <p class="body-sm text-muted"><strong>Detail:</strong> <c:out value="${bcls.banMessage}" /></p>
                  </c:if>
                </div>
              </c:forEach>
            </div>
          </section>
        </c:if>

        <!-- 1. Teacher: Pending Student Join / Prerequisite Requirement Requests -->
        <c:if test="${not empty pendingJoinRequests}">
          <section class="card stack-md" style="border-left: 4px solid var(--color-primary-container);">
            <div class="row-between row-wrap">
              <div>
                <h2 class="title-lg row">
                  <span class="material-symbols-outlined text-primary">how_to_reg</span>
                  <span>Join Classroom Requests to Confirm (<c:out value="${pendingJoinRequests.size()}" />)</span>
                </h2>
                <p class="body-sm text-muted">Students submitted prerequisite proof to join your classrooms. Approve to unlock enrollment, or reject with a reason.</p>
              </div>
            </div>

            <div class="stack-sm">
              <c:forEach var="req" items="${pendingJoinRequests}">
                <div class="card-soft stack-sm">
                  <div class="row-between row-wrap">
                    <div class="row row-wrap">
                      <a class="title-md text-primary" href="<c:url value='/profile/${req.studentId}' />"><c:out value="${req.studentName}" /></a>
                      <span class="body-sm text-muted">wants to join</span>
                      <strong class="title-md"><c:out value="${req.classroomName}" /></strong>
                      <c:if test="${req.amount > 0}">
                        <span class="badge badge-primary"><fmt:formatNumber value="${req.amount}" type="number" groupingUsed="true" /> <c:out value="${req.currency}" /></span>
                      </c:if>
                    </div>
                    <span class="body-sm text-subtle"><c:out value="${req.createdAt}" /></span>
                  </div>

                  <c:if test="${not empty req.requirementProofText}">
                    <p class="body-sm"><strong>Proof submitted:</strong> <c:out value="${req.requirementProofText}" /></p>
                  </c:if>

                  <c:if test="${not empty req.requirementProofFileUrl}">
                    <div class="attachment-card"
                         data-file-url="<c:url value='${req.requirementProofFileUrl}' />"
                         data-file-name="<c:out value='${req.requirementProofFileName}' />">
                      <div class="js-image-preview-slot"></div>
                      <div class="row-between">
                        <a class="label-sm text-primary row" href="<c:url value='${req.requirementProofFileUrl}' />" target="_blank" download="<c:out value='${req.requirementProofFileName}' />">
                          <span class="material-symbols-outlined icon-xs">attachment</span>
                          <span><c:out value="${req.requirementProofFileName}" /></span>
                        </a>
                        <button class="btn btn-tonal btn-sm js-image-preview-btn is-hidden" type="button">
                          <span class="material-symbols-outlined icon-xs">visibility</span> Preview
                        </button>
                      </div>
                    </div>
                  </c:if>

                  <form class="row row-wrap" method="post" action="<c:url value='/to-check/requests/${req.id}/review' />" style="gap: 8px; padding-top: 6px; border-top: 1px solid var(--color-border-subtle);">
                    <input class="form-input" style="flex: 1; min-width: 220px; padding: 6px 10px;" name="rejectReason" type="text" placeholder="Reason (optional / required if rejecting)..." />
                    <button class="btn btn-primary btn-sm" type="submit" name="action" value="APPROVE">
                      <span class="material-symbols-outlined icon-xs">check_circle</span>
                      <span>Approve Join</span>
                    </button>
                    <button class="btn btn-danger-soft btn-sm" type="submit" name="action" value="REJECT">
                      <span class="material-symbols-outlined icon-xs">cancel</span>
                      <span>Reject</span>
                    </button>
                  </form>
                </div>
              </c:forEach>
            </div>
          </section>
        </c:if>

        <!-- 2. Teacher: Ungraded Assignment Submissions -->
        <c:if test="${not empty ungradedSubmissions}">
          <section class="card stack-md">
            <div class="row-between row-wrap">
              <div>
                <h2 class="title-lg row">
                  <span class="material-symbols-outlined text-tertiary">grading</span>
                  <span>Assignment Submissions to Grade (<c:out value="${ungradedSubmissions.size()}" />)</span>
                </h2>
                <p class="body-sm text-muted">Student submissions waiting for your score and feedback.</p>
              </div>
            </div>

            <div class="stack-sm">
              <c:forEach var="sub" items="${ungradedSubmissions}">
                <div class="card-soft row-between row-wrap">
                  <div class="stack-xs">
                    <div class="row row-wrap">
                      <a class="title-md text-primary" href="<c:url value='/profile/${sub.studentId}' />"><c:out value="${sub.studentName}" /></a>
                      <span class="body-sm text-muted">submitted</span>
                      <strong class="title-md"><c:out value="${sub.assignmentTitle}" /></strong>
                      <span class="badge badge-neutral"><c:out value="${sub.classroomName}" /></span>
                    </div>
                    <span class="body-sm text-subtle">Submitted <c:out value="${sub.submittedAt}" /> &bull; Status: <c:out value="${sub.status}" /></span>
                  </div>
                  <a class="btn btn-primary btn-sm" href="<c:url value='/classrooms/${sub.classroomId}/assignments/${sub.assignmentId}' />">
                    <span class="material-symbols-outlined icon-xs">rate_review</span>
                    <span>Grade Now</span>
                  </a>
                </div>
              </c:forEach>
            </div>
          </section>
        </c:if>

        <!-- 2a-1. Teacher: Ungraded Question Answers -->
        <c:if test="${not empty ungradedQuestionResponses}">
          <section class="card stack-md" style="border-left: 4px solid var(--color-primary);">
            <div>
              <h2 class="title-lg row">
                <span class="material-symbols-outlined text-primary">help</span>
                <span>Question Answers to Grade (<c:out value="${ungradedQuestionResponses.size()}" />)</span>
              </h2>
              <p class="body-sm text-muted">Students wrote answers to your classroom questions and are waiting for a score.</p>
            </div>
            <div class="stack-sm">
              <c:forEach var="qresp" items="${ungradedQuestionResponses}">
                <div class="card-soft row-between row-wrap">
                  <div class="stack-xs">
                    <div class="row row-wrap">
                      <a class="title-md text-primary" href="<c:url value='/profile/${qresp.studentId}' />"><c:out value="${qresp.studentName}" /></a>
                      <span class="body-sm text-muted">answered</span>
                      <strong class="title-md"><c:out value="${qresp.itemTitle}" /></strong>
                      <span class="badge badge-neutral"><c:out value="${qresp.classroomName}" /></span>
                      <span class="badge badge-tertiary"><c:out value="${qresp.maxScore}" /> pts</span>
                    </div>
                    <span class="body-sm text-subtle">Submitted <c:out value="${qresp.submittedAt}" /></span>
                  </div>
                  <a class="btn btn-primary btn-sm" href="<c:url value='/classrooms/${qresp.classroomId}/questions/${qresp.itemId}' />">
                    <span class="material-symbols-outlined icon-xs">grade</span>
                    <span>Grade Answer</span>
                  </a>
                </div>
              </c:forEach>
            </div>
          </section>
        </c:if>

        <!-- 2a-2. Teacher: Manual-Reveal Quizzes Waiting to Be Revealed -->
        <c:if test="${not empty manualQuizzesToReveal}">
          <section class="card stack-md" style="border-left: 4px solid var(--color-secondary);">
            <div>
              <h2 class="title-lg row">
                <span class="material-symbols-outlined text-secondary">quiz</span>
                <span>Quizzes Waiting for Teacher Reveal (<c:out value="${manualQuizzesToReveal.size()}" />)</span>
              </h2>
              <p class="body-sm text-muted">Students have submitted answers to these manual-reveal quizzes. Click Reveal to show the right answer and award credits.</p>
            </div>
            <div class="stack-sm">
              <c:forEach var="qz" items="${manualQuizzesToReveal}">
                <div class="card-soft row-between row-wrap">
                  <div class="stack-xs">
                    <div class="row row-wrap">
                      <span class="badge badge-primary">QUIZ</span>
                      <strong class="title-md"><c:out value="${qz.title}" /></strong>
                      <span class="badge badge-neutral"><c:out value="${qz.classroomName}" /></span>
                      <span class="badge badge-secondary"><c:out value="${qz.responseCount}" /> response(s)</span>
                    </div>
                    <span class="body-sm text-subtle">
                      Posted <c:out value="${qz.createdAt}" />
                      <c:if test="${not empty qz.dueDate}"> &bull; Due <c:out value="${qz.dueDate}" /></c:if>
                    </span>
                  </div>
                  <a class="btn btn-primary btn-sm" href="<c:url value='/classrooms/${qz.classroomId}/quizzes/${qz.id}' />">
                    <span class="material-symbols-outlined icon-xs">visibility</span>
                    <span>Review &amp; Reveal</span>
                  </a>
                </div>
              </c:forEach>
            </div>
          </section>
        </c:if>

        <!-- 2b. Student: Assignments Near Deadline (Due Within 72 Hours) -->
        <c:if test="${not empty nearDeadlineAssignments}">
          <section class="card stack-md" style="border-left: 4px solid var(--color-error);">
            <div>
              <h2 class="title-lg row">
                <span class="material-symbols-outlined text-error">alarm</span>
                <span>Assignments Near Deadline (<c:out value="${nearDeadlineAssignments.size()}" />)</span>
              </h2>
              <p class="body-sm text-muted">Unsubmitted assignments due within the next 72 hours. Submit before the deadline!</p>
            </div>
            <div class="stack-sm">
              <c:forEach var="asg" items="${nearDeadlineAssignments}">
                <div class="card-soft row-between row-wrap">
                  <div class="stack-xs">
                    <div class="row row-wrap">
                      <strong class="title-md"><c:out value="${asg.title}" /></strong>
                      <span class="badge badge-neutral"><c:out value="${asg.classroomName}" /></span>
                      <span class="badge badge-error">Due <c:out value="${asg.dueDate}" /></span>
                    </div>
                    <c:if test="${not empty asg.dueDateIso}">
                      <span class="body-sm mono" style="color: #b45309; font-weight: 600;" data-fomo-countdown="<c:out value='${asg.dueDateIso}' />" data-countdown-prefix="Due in " data-countdown-expired="Deadline passed">Checking time left...</span>
                    </c:if>
                  </div>
                  <a class="btn btn-primary btn-sm" href="<c:url value='/classrooms/${asg.classroomId}/assignments/${asg.id}' />">
                    <span class="material-symbols-outlined icon-xs">upload_file</span>
                    <span>Submit Now</span>
                  </a>
                </div>
              </c:forEach>
            </div>
          </section>
        </c:if>

        <!-- 2b-2. Student: Quizzes & Questions Near Deadline (Due Within 72 Hours) -->
        <c:if test="${not empty nearDeadlineClasswork}">
          <section class="card stack-md" style="border-left: 4px solid var(--color-error);">
            <div>
              <h2 class="title-lg row">
                <span class="material-symbols-outlined text-error">alarm</span>
                <span>Quizzes &amp; Questions Near Deadline (<c:out value="${nearDeadlineClasswork.size()}" />)</span>
              </h2>
              <p class="body-sm text-muted">Unanswered quizzes and questions due within the next 72 hours.</p>
            </div>
            <div class="stack-sm">
              <c:forEach var="cw" items="${nearDeadlineClasswork}">
                <c:set var="cwSeg" value="${cw.itemType == 'QUIZ' ? 'quizzes' : 'questions'}" />
                <div class="card-soft row-between row-wrap">
                  <div class="stack-xs">
                    <div class="row row-wrap">
                      <span class="badge ${cw.itemType == 'QUIZ' ? 'badge-primary' : 'badge-tertiary'}"><c:out value="${cw.itemType}" /></span>
                      <strong class="title-md"><c:out value="${cw.title}" /></strong>
                      <span class="badge badge-neutral"><c:out value="${cw.classroomName}" /></span>
                      <span class="badge badge-error">Due <c:out value="${cw.dueDate}" /></span>
                    </div>
                    <c:if test="${not empty cw.dueDateIso}">
                      <span class="body-sm mono" style="color: #b45309; font-weight: 600;" data-fomo-countdown="<c:out value='${cw.dueDateIso}' />" data-countdown-prefix="Due in " data-countdown-expired="Deadline passed">Checking time left...</span>
                    </c:if>
                  </div>
                  <a class="btn btn-primary btn-sm" href="<c:url value='/classrooms/${cw.classroomId}/${cwSeg}/${cw.id}' />">
                    <span class="material-symbols-outlined icon-xs"><c:out value="${cw.itemType == 'QUIZ' ? 'quiz' : 'edit_note'}" /></span>
                    <span><c:out value="${cw.itemType == 'QUIZ' ? 'Take Quiz' : 'Answer Now'}" /></span>
                  </a>
                </div>
              </c:forEach>
            </div>
          </section>
        </c:if>

        <!-- 2c. Student: Newly Posted Assignments (Last 7 Days) -->
        <c:if test="${not empty recentAssignments}">
          <section class="card stack-md">
            <div>
              <h2 class="title-lg row">
                <span class="material-symbols-outlined text-primary">assignment</span>
                <span>Newly Posted Assignments (<c:out value="${recentAssignments.size()}" />)</span>
              </h2>
              <p class="body-sm text-muted">New unsubmitted assignments posted in your enrolled classrooms within the last 7 days.</p>
            </div>
            <div class="stack-sm">
              <c:forEach var="asg" items="${recentAssignments}">
                <div class="card-soft row-between row-wrap">
                  <div class="stack-xs">
                    <div class="row row-wrap">
                      <strong class="title-md"><c:out value="${asg.title}" /></strong>
                      <span class="badge badge-primary"><c:out value="${asg.classroomName}" /></span>
                      <span class="badge badge-neutral"><c:out value="${asg.maxScore}" /> pts</span>
                    </div>
                    <span class="body-sm text-subtle">
                      Posted <c:out value="${asg.createdAt}" />
                      <c:if test="${not empty asg.dueDate}"> &bull; Due <c:out value="${asg.dueDate}" /></c:if>
                    </span>
                  </div>
                  <a class="btn btn-secondary btn-sm" href="<c:url value='/classrooms/${asg.classroomId}/assignments/${asg.id}' />">Open Assignment</a>
                </div>
              </c:forEach>
            </div>
          </section>
        </c:if>

        <!-- 2c-2. Student: Newly Posted Quizzes & Questions (Last 7 Days) -->
        <c:if test="${not empty recentClasswork}">
          <section class="card stack-md">
            <div>
              <h2 class="title-lg row">
                <span class="material-symbols-outlined text-primary">quiz</span>
                <span>Newly Posted Quizzes &amp; Questions (<c:out value="${recentClasswork.size()}" />)</span>
              </h2>
              <p class="body-sm text-muted">New unanswered quizzes and questions posted in your enrolled classrooms within the last 7 days.</p>
            </div>
            <div class="stack-sm">
              <c:forEach var="cw" items="${recentClasswork}">
                <c:set var="cwSeg" value="${cw.itemType == 'QUIZ' ? 'quizzes' : 'questions'}" />
                <div class="card-soft row-between row-wrap">
                  <div class="stack-xs">
                    <div class="row row-wrap">
                      <span class="badge ${cw.itemType == 'QUIZ' ? 'badge-primary' : 'badge-tertiary'}"><c:out value="${cw.itemType}" /></span>
                      <strong class="title-md"><c:out value="${cw.title}" /></strong>
                      <span class="badge badge-neutral"><c:out value="${cw.classroomName}" /></span>
                      <span class="badge badge-neutral"><c:out value="${cw.maxScore}" /> pts</span>
                    </div>
                    <span class="body-sm text-subtle">
                      Posted <c:out value="${cw.createdAt}" />
                      <c:if test="${not empty cw.dueDate}"> &bull; Due <c:out value="${cw.dueDate}" /></c:if>
                    </span>
                  </div>
                  <a class="btn btn-secondary btn-sm" href="<c:url value='/classrooms/${cw.classroomId}/${cwSeg}/${cw.id}' />">
                    <c:out value="${cw.itemType == 'QUIZ' ? 'Open Quiz' : 'Open Question'}" />
                  </a>
                </div>
              </c:forEach>
            </div>
          </section>
        </c:if>

        <!-- 2d. Student: Newly Uploaded Learning Materials (Last 7 Days) -->
        <c:if test="${not empty recentMaterials}">
          <section class="card stack-md">
            <div>
              <h2 class="title-lg row">
                <span class="material-symbols-outlined text-secondary">folder_open</span>
                <span>Newly Uploaded Materials (<c:out value="${recentMaterials.size()}" />)</span>
              </h2>
              <p class="body-sm text-muted">New study resources uploaded in your enrolled classrooms within the last 7 days.</p>
            </div>
            <div class="stack-sm">
              <c:forEach var="mat" items="${recentMaterials}">
                <div class="card-soft row-between row-wrap">
                  <div class="stack-xs">
                    <div class="row row-wrap">
                      <strong class="title-md"><c:out value="${mat.title}" /></strong>
                      <c:if test="${not empty mat.classroomName}">
                        <span class="badge badge-secondary"><c:out value="${mat.classroomName}" /></span>
                      </c:if>
                    </div>
                    <span class="body-sm text-subtle"><c:out value="${mat.fileName}" /> &bull; Uploaded <c:out value="${mat.uploadedAt}" /></span>
                  </div>
                  <a class="btn btn-tonal btn-sm" href="<c:url value='/classrooms/${mat.classroomId}/materials' />">Open Materials</a>
                </div>
              </c:forEach>
            </div>
          </section>
        </c:if>

        <!-- 3. Admin Action Queue -->
        <c:if test="${sessionScope.currentUser.role == 'ADMIN' && (not empty adminPaymentsToVerify || not empty adminRefundsToProcess || not empty adminPendingWithdrawals || not empty adminPendingTaxonomy || not empty adminCriticalReports)}">
          <section class="card stack-md" style="border-left: 4px solid var(--color-secondary);">
            <div class="row-between row-wrap">
              <div>
                <h2 class="title-lg row">
                  <span class="material-symbols-outlined text-secondary">admin_panel_settings</span>
                  <span>Admin Pending Confirmations</span>
                </h2>
                <p class="body-sm text-muted">Platform items requiring Administrator review in the Control Hub.</p>
              </div>
              <a class="btn btn-primary btn-sm" href="<c:url value='/control-hub' />">Open Control Hub</a>
            </div>

            <div class="grid-2">
              <c:if test="${not empty adminPaymentsToVerify}">
                <a class="quick-item" href="<c:url value='/control-hub?tab=payments' />">
                  <span class="row"><span class="material-symbols-outlined text-primary">payments</span> <strong><c:out value="${adminPaymentsToVerify.size()}" /> Tuition Payment(s) to Confirm</strong></span>
                  <span class="material-symbols-outlined icon-sm text-muted">arrow_forward</span>
                </a>
              </c:if>
              <c:if test="${not empty adminRefundsToProcess}">
                <a class="quick-item" href="<c:url value='/control-hub?tab=payments' />">
                  <span class="row"><span class="material-symbols-outlined text-error">currency_exchange</span> <strong><c:out value="${adminRefundsToProcess.size()}" /> Student Refund(s) Requested</strong></span>
                  <span class="material-symbols-outlined icon-sm text-muted">arrow_forward</span>
                </a>
              </c:if>
              <c:if test="${not empty adminPendingWithdrawals}">
                <a class="quick-item" href="<c:url value='/control-hub?tab=withdrawals' />">
                  <span class="row"><span class="material-symbols-outlined text-tertiary">account_balance_wallet</span> <strong><c:out value="${adminPendingWithdrawals.size()}" /> Teacher Withdrawal(s) Pending</strong></span>
                  <span class="material-symbols-outlined icon-sm text-muted">arrow_forward</span>
                </a>
              </c:if>
              <c:if test="${not empty adminPendingTaxonomy}">
                <a class="quick-item" href="<c:url value='/control-hub?tab=requests' />">
                  <span class="row"><span class="material-symbols-outlined text-secondary">category</span> <strong><c:out value="${adminPendingTaxonomy.size()}" /> Category/Tag Request(s)</strong></span>
                  <span class="material-symbols-outlined icon-sm text-muted">arrow_forward</span>
                </a>
              </c:if>
              <c:if test="${not empty adminCriticalReports}">
                <a class="quick-item" href="<c:url value='/control-hub?tab=reports' />">
                  <span class="row"><span class="material-symbols-outlined text-error">warning</span> <strong><c:out value="${adminCriticalReports.size()}" /> Post(s) with 10+ Reports</strong></span>
                  <span class="material-symbols-outlined icon-sm text-muted">arrow_forward</span>
                </a>
              </c:if>
            </div>
          </section>
        </c:if>

        <!-- 4. Student Action-Needed Applications (Refund / Resubmit) -->
        <c:if test="${not empty studentActionNeeded}">
          <section class="card stack-md" style="border-left: 4px solid var(--color-error);">
            <h2 class="title-lg row">
              <span class="material-symbols-outlined text-error">priority_high</span>
              <span>Your Classroom Applications Needing Attention (<c:out value="${studentActionNeeded.size()}" />)</span>
            </h2>

            <div class="stack-sm">
              <c:forEach var="req" items="${studentActionNeeded}">
                <div class="card-soft stack-sm">
                  <div class="row-between row-wrap">
                    <strong class="title-md"><c:out value="${req.classroomName}" /></strong>
                    <div class="row">
                      <span class="badge badge-neutral">Req: <c:out value="${req.requirementStatus}" /></span>
                      <span class="badge badge-error">Pay: <c:out value="${req.status}" /></span>
                    </div>
                  </div>
                  <c:if test="${req.requirementStatus == 'REJECTED'}">
                    <p class="body-sm text-error">Rejected by Owner Teacher: <strong><c:out value="${req.requirementRejectReason}" /></strong></p>
                    <form class="row" method="post" action="<c:url value='/classrooms/requests/${req.id}/refund-info' />">
                      <input class="form-input" name="refundAccountInfo" type="text" required placeholder="Wallet account info for refund (e.g. KBZPay 09...)"
                             value="<c:out value='${not empty req.refundAccountInfo ? req.refundAccountInfo : ""}' />" />
                      <button class="btn btn-primary btn-sm" type="submit">Submit Refund Info</button>
                    </form>
                  </c:if>
                  <c:if test="${req.status == 'DECLINED'}">
                    <div class="row-between row-wrap">
                      <span class="body-sm text-error">Payment declined: <strong><c:out value="${req.declineReason}" /></strong></span>
                      <a class="btn btn-secondary btn-sm" href="<c:url value='/explore/classrooms/${req.classroomId}/checkout' />">Resubmit Payment</a>
                    </div>
                  </c:if>
                </div>
              </c:forEach>
            </div>
          </section>
        </c:if>

        <!-- 5. Student Pending Tracking -->
        <c:if test="${not empty studentPendingTracking}">
          <section class="card stack-md">
            <h2 class="title-md row">
              <span class="material-symbols-outlined text-tertiary">hourglass_top</span>
              <span>Your Pending Applications Waiting for Approval (<c:out value="${studentPendingTracking.size()}" />)</span>
            </h2>
            <div class="stack-sm">
              <c:forEach var="req" items="${studentPendingTracking}">
                <div class="card-soft row-between row-wrap">
                  <strong class="title-md"><c:out value="${req.classroomName}" /></strong>
                  <div class="row">
                    <span class="badge badge-tertiary">Requirement: <c:out value="${req.requirementStatus}" /></span>
                    <span class="badge badge-tertiary">Payment: <c:out value="${req.status}" /></span>
                  </div>
                </div>
              </c:forEach>
            </div>
          </section>
        </c:if>

        <!-- Empty State: All Caught Up! -->
        <c:if test="${empty pendingJoinRequests && empty ungradedSubmissions && empty ungradedQuestionResponses && empty manualQuizzesToReveal && empty nearDeadlineAssignments && empty nearDeadlineClasswork && empty recentAssignments && empty recentClasswork && empty recentMaterials && empty studentActionNeeded && empty studentPendingTracking && empty adminPaymentsToVerify && empty adminRefundsToProcess && empty adminPendingWithdrawals && empty adminPendingTaxonomy && empty adminCriticalReports}">
          <section class="card stack-sm" style="text-align: center; padding: 48px 24px;">
            <span class="material-symbols-outlined text-secondary" style="font-size: 46px;">task_alt</span>
            <h2 class="headline-sm">All Caught Up!</h2>
            <p class="body-md text-muted">You have no pending join requests, submissions to grade, or actions waiting to confirm.</p>
          </section>
        </c:if>
      </div>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

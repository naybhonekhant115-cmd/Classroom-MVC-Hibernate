<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Classroom People" scope="request" />
<c:set var="activeNav" value="my-classrooms" scope="request" />
<c:set var="activeTab" value="people" scope="request" />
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

        <div class="stack-lg">
          <div class="stack-lg">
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

            <c:set var="isOwnerTeacher" value="${not empty sessionScope.currentUser && sessionScope.currentUser.id == classroom.ownerId}" />

            <!-- Owner Teacher: Student Prerequisite Requirement Proofs Pending Review -->
            <c:if test="${isOwnerTeacher && not empty enrollmentRequests}">
              <section class="card stack-md" style="border-color: var(--color-primary-fixed-dim);">
                <div class="row-between row-wrap">
                  <div>
                    <h2 class="title-lg row">
                      <span class="material-symbols-outlined text-primary">fact_check</span>
                      <span>Student Prerequisite Requirement Applications (<c:out value="${enrollmentRequests.size()}" />)</span>
                    </h2>
                    <p class="body-sm text-muted">Approve students who meet your prerequisite requirement, or reject with a reason (paid students are automatically queued for a refund upon rejection).</p>
                  </div>
                </div>

                <div class="stack-sm">
                  <c:forEach var="er" items="${enrollmentRequests}">
                    <c:if test="${er.requirementStatus != 'NOT_REQUIRED'}">
                      <div class="card-soft stack-sm">
                        <div class="row-between row-wrap">
                          <div class="row">
                            <a class="title-md text-primary" href="<c:url value='/profile/${er.studentId}' />"><c:out value="${er.studentName}" /></a>
                            <span class="body-sm text-muted">(<c:out value="${er.studentEmail}" />)</span>
                            <a class="btn btn-tonal btn-sm" href="<c:url value='/messages?userId=${er.studentId}' />">
                              <span class="material-symbols-outlined icon-xs">chat</span> Message
                            </a>
                          </div>
                          <div class="row">
                            <span class="badge ${er.requirementStatus == 'APPROVED' ? 'badge-secondary' : (er.requirementStatus == 'REJECTED' ? 'badge-error' : 'badge-tertiary')}">
                              Requirement: <c:out value="${er.requirementStatus}" />
                            </span>
                            <span class="badge badge-neutral">Payment: <c:out value="${er.status}" /></span>
                          </div>
                        </div>

                        <c:if test="${not empty er.requirementProofText}">
                          <p class="body-sm"><strong>Proof submitted:</strong> <c:out value="${er.requirementProofText}" /></p>
                        </c:if>

                        <c:if test="${not empty er.requirementProofFileUrl}">
                          <div class="attachment-card"
                               data-file-url="<c:url value='${er.requirementProofFileUrl}' />"
                               data-file-name="<c:out value='${er.requirementProofFileName}' />">
                            <div class="js-image-preview-slot"></div>
                            <div class="row-between">
                              <a class="label-sm text-primary row" href="<c:url value='${er.requirementProofFileUrl}' />" target="_blank" download="<c:out value='${er.requirementProofFileName}' />">
                                <span class="material-symbols-outlined icon-xs">attachment</span>
                                <span><c:out value="${er.requirementProofFileName}" /></span>
                              </a>
                              <button class="btn btn-tonal btn-sm js-image-preview-btn is-hidden" type="button">
                                <span class="material-symbols-outlined icon-xs">visibility</span> Preview
                              </button>
                            </div>
                          </div>
                        </c:if>

                        <c:if test="${er.requirementStatus == 'PENDING'}">
                          <form class="row row-wrap" method="post" action="<c:url value='/classrooms/${clsId}/people/requests/${er.id}/review' />">
                            <input class="form-input" style="flex: 1; min-width: 220px; padding: 6px 10px;" name="rejectReason" type="text" placeholder="Reason (required if rejecting)..." />
                            <button class="btn btn-primary btn-sm" type="submit" name="action" value="APPROVE">
                              <span class="material-symbols-outlined icon-xs">check_circle</span>
                              <span>Approve Requirement</span>
                            </button>
                            <button class="btn btn-danger-soft btn-sm" type="submit" name="action" value="REJECT">
                              <span class="material-symbols-outlined icon-xs">cancel</span>
                              <span>Reject &amp; Refund</span>
                            </button>
                          </form>
                        </c:if>
                      </div>
                    </c:if>
                  </c:forEach>
                </div>
              </section>
            </c:if>

            <!-- Filter & Search -->
            <div class="card row-between row-wrap" style="padding: 12px 16px;">
              <div class="pill-group">
                <span class="badge badge-primary">Teachers (<c:out value="${not empty teachers ? teachers.size() : 0}" />)</span>
                <span class="badge badge-secondary">Students (<c:out value="${not empty students ? students.size() : 0}" />)</span>
              </div>
              <div class="input-with-icon" style="width: 260px;">
                <span class="material-symbols-outlined icon-sm">search</span>
                <input id="peopleSearchInput" class="form-input" style="padding-top: 7px; padding-bottom: 7px;" type="text" placeholder="Search member name or email..." />
              </div>
            </div>

            <!-- Teachers Section -->
            <section class="card stack-md">
              <div class="row-between">
                <h2 class="title-lg row">
                  <span class="material-symbols-outlined text-primary">co_present</span>
                  <span>Teachers</span>
                </h2>
                <span class="label-sm text-muted"><c:out value="${not empty teachers ? teachers.size() : 0}" /> instructor(s)</span>
              </div>

              <div class="stack-sm">
                <c:choose>
                  <c:when test="${not empty teachers}">
                    <c:forEach var="t" items="${teachers}">
                      <div class="profile-row js-person-row" data-person-search="<c:out value='${t.userName} ${t.email}' />">
                        <div class="row-md">
                          <a href="<c:url value='/profile/${t.userId}' />" title="View profile">
                            <span class="avatar avatar-md avatar-indigo">
                              <c:choose>
                                <c:when test="${not empty t.profilePhoto}">
                                  <img src="<c:url value='${t.profilePhoto}' />" alt="Avatar" />
                                </c:when>
                                <c:otherwise>
                                  <c:out value="${not empty t.userName ? t.userName.substring(0, 1).toUpperCase() : 'T'}" />
                                </c:otherwise>
                              </c:choose>
                            </span>
                          </a>
                          <div class="stack-xs">
                            <div class="row">
                              <a class="title-md text-primary" href="<c:url value='/profile/${t.userId}' />"><c:out value="${t.userName}" /></a>
                              <c:if test="${classroom.ownerId == t.userId}">
                                <span class="badge badge-primary">Owner Teacher</span>
                              </c:if>
                            </div>
                            <span class="body-sm text-muted"><c:out value="${t.email}" /></span>
                          </div>
                        </div>
                        <div class="row row-wrap">
                          <c:if test="${not empty sessionScope.currentUser && sessionScope.currentUser.id != t.userId}">
                            <a class="btn btn-tonal btn-sm" href="<c:url value='/messages?userId=${t.userId}' />">
                              <span class="material-symbols-outlined icon-xs">chat</span>
                              <span>Message</span>
                            </a>
                          </c:if>
                          <c:if test="${isOwnerTeacher && classroom.ownerId != t.userId}">
                            <form method="post" action="<c:url value='/classrooms/${clsId}/people/${t.id}/revoke' />" style="margin:0;" onsubmit="return confirm('Revoke Teacher role and demote back to Student?');">
                              <button class="btn btn-danger-soft btn-sm" type="submit" title="Revoke Teacher permissions">
                                <span class="material-symbols-outlined icon-xs">person_remove</span>
                                <span>Revoke Teacher</span>
                              </button>
                            </form>
                          </c:if>
                          <span class="badge badge-primary">TEACHER</span>
                        </div>
                      </div>
                    </c:forEach>
                  </c:when>
                  <c:otherwise>
                    <p class="body-sm text-muted">No teachers listed.</p>
                  </c:otherwise>
                </c:choose>
              </div>
            </section>

            <!-- Students Section (with Multi-Select & Single Promote to Teacher for Teachers) -->
            <section class="card stack-md">
              <form id="batchPromoteForm" method="post" action="<c:url value='/classrooms/${clsId}/people/promote' />" style="display:none;"></form>
              <div class="row-between row-wrap">
                <div class="row">
                  <h2 class="title-lg row">
                    <span class="material-symbols-outlined text-secondary">group</span>
                    <span>Classmates &amp; Enrolled Students</span>
                  </h2>
                  <span class="label-sm text-muted">(<c:out value="${not empty students ? students.size() : 0}" />)</span>
                </div>

                <c:if test="${classroom.role == 'TEACHER' && not empty students}">
                  <div class="row row-wrap">
                    <label class="row body-sm text-muted" style="cursor: pointer;">
                      <input id="selectAllStudentsPromote" type="checkbox" />
                      <span>Select All</span>
                    </label>
                    <button id="batchPromoteBtn" class="btn btn-primary btn-sm" type="submit" form="batchPromoteForm" disabled>
                      <span class="material-symbols-outlined icon-xs">shield_person</span>
                      <span>Promote Selected to Teacher</span>
                    </button>
                  </div>
                </c:if>
              </div>

              <div class="stack-sm">
                <c:choose>
                  <c:when test="${not empty students}">
                    <c:forEach var="st" items="${students}">
                      <div class="profile-row js-person-row" data-person-search="<c:out value='${st.userName} ${st.email}' />">
                        <div class="row-md">
                          <c:if test="${classroom.role == 'TEACHER'}">
                            <input class="js-promote-checkbox" type="checkbox" name="memberIds" value="<c:out value='${st.id}' />" form="batchPromoteForm" title="Select student to promote to Teacher" />
                          </c:if>
                          <a href="<c:url value='/profile/${st.userId}' />" title="View profile">
                            <span class="avatar avatar-md">
                              <c:choose>
                                <c:when test="${not empty st.profilePhoto}">
                                  <img src="<c:url value='${st.profilePhoto}' />" alt="Avatar" />
                                </c:when>
                                <c:otherwise>
                                  <c:out value="${not empty st.userName ? st.userName.substring(0, 1).toUpperCase() : 'S'}" />
                                </c:otherwise>
                              </c:choose>
                            </span>
                          </a>
                          <div class="stack-xs">
                            <div class="row row-wrap">
                              <a class="title-md text-primary" href="<c:url value='/profile/${st.userId}' />"><c:out value="${st.userName}" /></a>
                              <c:if test="${not empty sessionScope.currentUser && sessionScope.currentUser.id == st.userId}">
                                <span class="badge badge-secondary">You</span>
                              </c:if>
                              <c:if test="${st.completed}">
                                <a class="badge badge-secondary" href="<c:url value='/certificates/${st.certificateCode}' />" title="View Certificate">
                                  <span class="material-symbols-outlined icon-xs">workspace_premium</span>
                                  <span>Certified (<c:out value="${st.earnedMark}" />/<c:out value="${st.totalMark}" /> pts)</span>
                                </a>
                              </c:if>
                            </div>
                            <span class="body-sm text-muted">
                              <c:out value="${st.email}" /> &bull; Assignments Submitted: <strong><c:out value="${st.submittedAssignmentsCount}" /> / <c:out value="${st.totalAssignmentsCount}" /></strong>
                            </span>
                          </div>
                        </div>
                        <div class="row row-wrap">
                          <c:if test="${not empty sessionScope.currentUser && sessionScope.currentUser.id != st.userId}">
                            <a class="btn btn-tonal btn-sm" href="<c:url value='/messages?userId=${st.userId}' />">
                              <span class="material-symbols-outlined icon-xs">chat</span>
                              <span>Message</span>
                            </a>
                          </c:if>
                          <c:if test="${isOwnerTeacher}">
                            <c:choose>
                              <c:when test="${st.completed}">
                                <a class="btn btn-secondary btn-sm" href="<c:url value='/certificates/${st.certificateCode}' />">
                                  <span class="material-symbols-outlined icon-xs">workspace_premium</span>
                                  <span>Certificate</span>
                                </a>
                              </c:when>
                              <c:when test="${st.eligibleForCompletion}">
                                <form method="post" action="<c:url value='/classrooms/${clsId}/people/${st.id}/complete' />" style="margin:0;">
                                  <button class="btn btn-primary btn-sm" type="submit" title="Award Badge &amp; Certificate">
                                    <span class="material-symbols-outlined icon-xs">workspace_premium</span>
                                    <span>Mark Completed</span>
                                  </button>
                                </form>
                              </c:when>
                              <c:otherwise>
                                <button class="btn btn-tonal btn-sm" type="button" disabled title="Student must submit all ${st.totalAssignmentsCount} assignments before completion">
                                  <span class="material-symbols-outlined icon-xs">hourglass_empty</span>
                                  <span><c:out value="${st.submittedAssignmentsCount}" />/<c:out value="${st.totalAssignmentsCount}" /> Tasks</span>
                                </button>
                              </c:otherwise>
                            </c:choose>
                          </c:if>
                          <c:if test="${classroom.role == 'TEACHER'}">
                            <form method="post" action="<c:url value='/classrooms/${clsId}/people/${st.id}/promote' />" style="margin:0;">
                              <button class="btn btn-tonal btn-sm text-primary" type="submit" title="Promote this student to Teacher">
                                <span class="material-symbols-outlined icon-xs">shield_person</span>
                                <span>Make Teacher</span>
                              </button>
                            </form>
                            <form method="post" action="<c:url value='/classrooms/${clsId}/people/${st.id}/remove' />" style="margin:0;" onsubmit="return confirm('Remove this student from the classroom?');">
                              <button class="btn btn-tonal btn-sm text-error" type="submit" title="Remove student">
                                <span class="material-symbols-outlined icon-xs">person_remove</span>
                                <span>Remove</span>
                              </button>
                            </form>
                          </c:if>
                        </div>
                      </div>
                    </c:forEach>
                  </c:when>
                  <c:otherwise>
                    <div class="card-soft stack-xs" style="text-align: center; padding: 24px;">
                      <span class="material-symbols-outlined text-muted" style="font-size: 28px;">person_search</span>
                      <strong class="title-md">No students enrolled yet</strong>
                      <c:if test="${isTeacher}">
                        <p class="body-sm text-muted">Share class code <strong class="mono text-primary"><c:out value="${clsCode}" /></strong> or copy the invite link so students can join this classroom.</p>
                      </c:if>
                    </div>
                  </c:otherwise>
                </c:choose>
              </div>
            </section>
          </div>
        </div>
      </div>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

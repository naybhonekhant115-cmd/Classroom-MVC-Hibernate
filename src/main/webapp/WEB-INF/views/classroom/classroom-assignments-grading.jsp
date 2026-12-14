<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Assignments & Grading" scope="request" />
<c:set var="activeNav" value="my-classrooms" scope="request" />
<c:set var="activeTab" value="assignments" scope="request" />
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

        <!-- Filter & Create Assignment Bar -->
        <div class="card row-between row-wrap" style="padding: 10px 14px;">
          <div class="row row-wrap">
            <span class="badge badge-primary">All Assignments (<c:out value="${not empty assignments ? assignments.size() : 0}" />)</span>
            <div class="input-with-icon" style="width: 240px;">
              <span class="material-symbols-outlined icon-sm">search</span>
              <input id="assignmentSearchInput" class="form-input" style="padding-top: 6px; padding-bottom: 6px;" type="text" placeholder="Filter assignments..." />
            </div>
          </div>
          <c:if test="${classroom.role == 'TEACHER' || empty classroom.role}">
            <button class="btn btn-primary btn-sm" type="button" onclick="document.getElementById('createAssignmentBox').classList.toggle('is-hidden')">
              <span class="material-symbols-outlined icon-sm">add_circle</span>
              <span>+ Create Assignment</span>
            </button>
          </c:if>
        </div>

        <!-- Collapsible Create Assignment Form (Teacher Only) -->
        <c:if test="${classroom.role == 'TEACHER' || empty classroom.role}">
          <form id="createAssignmentBox" class="card stack-md ${empty showCreateForm ? 'is-hidden' : ''}" method="post" enctype="multipart/form-data" action="<c:url value='/classrooms/${clsId}/assignments/create' />">
            <div class="row-between">
              <h2 class="title-lg row">
                <span class="material-symbols-outlined text-primary">assignment_add</span>
                <span>Create New Classroom Assignment</span>
              </h2>
              <button class="btn-icon" type="button" onclick="document.getElementById('createAssignmentBox').classList.add('is-hidden')">
                <span class="material-symbols-outlined">close</span>
              </button>
            </div>
            <div class="grid-3">
              <div class="form-group">
                <label class="form-label" for="asgTitle">Assignment Title <span class="text-error">*</span></label>
                <input id="asgTitle" name="title" class="form-input" type="text" required placeholder="e.g. Assignment 1: Core Architecture" />
              </div>
              <div class="form-group">
                <label class="form-label" for="asgMaxScore">Max Score (Points) <span class="text-error">*</span></label>
                <input id="asgMaxScore" name="maxScore" class="form-input" type="number" min="1" max="1000" value="100" required />
              </div>
              <div class="form-group">
                <label class="form-label" for="asgDueDate">Due Date &amp; Time</label>
                <input id="asgDueDate" name="dueDateStr" class="form-input" type="datetime-local" data-future-only="true" />
              </div>
              <div class="form-group">
                <label class="form-label" for="asgAllowLate">Late Submission Policy</label>
                <select id="asgAllowLate" name="allowLateSubmission" class="form-select">
                  <option value="true" selected>Allow late submissions</option>
                  <option value="false">Do not allow late turn-ins</option>
                </select>
              </div>
            </div>
            <div class="form-group">
              <label class="form-label" for="asgDesc">Instructions, Links &amp; Rubric Criteria <span class="text-error">*</span></label>
              <textarea id="asgDesc" name="description" class="form-textarea" rows="3" required placeholder="Describe requirements, deliverables, grading criteria, or paste reference links here..."></textarea>
            </div>
            <div class="form-group">
              <label class="form-label" for="asgFile">Upload Starter Material File (Optional)</label>
              <input id="asgFile" name="file" class="form-input" type="file" />
            </div>

            <!-- Optional: Assign to Specific Selected Students Only -->
            <div class="card-soft stack-sm">
              <div class="row-between">
                <div class="stack-xs">
                  <strong class="label-lg row"><span class="material-symbols-outlined icon-xs text-primary">group</span> Assign to Specific Students Only (Optional)</strong>
                  <span class="body-sm text-muted">Leave OFF to assign to all enrolled students. Turn ON to select specific students.</span>
                </div>
                <label class="switch" title="Assign to specific students">
                  <input id="asgSpecificStudentsToggle" type="checkbox" name="specificStudentsEnabled" value="true"
                         onchange="document.getElementById('asgStudentPicker').classList.toggle('is-hidden', !this.checked);" />
                  <span class="switch-slider"></span>
                </label>
              </div>
              <div id="asgStudentPicker" class="stack-xs is-hidden" style="padding-top: 6px; border-top: 1px solid var(--color-border-subtle);">
                <c:set var="hasStudentsForAsg" value="false" />
                <div class="row row-wrap" style="gap: 8px;">
                  <c:forEach var="mem" items="${members}">
                    <c:if test="${mem.role == 'STUDENT'}">
                      <c:set var="hasStudentsForAsg" value="true" />
                      <label class="row" style="cursor: pointer; gap: 6px; background: var(--color-surface-lowest); border: 1px solid var(--color-border-subtle); border-radius: 8px; padding: 6px 10px; font-size: 13px;">
                        <input type="checkbox" name="assignedStudentIds" value="<c:out value='${mem.userId}' />" />
                        <span><c:out value="${mem.userName}" /></span>
                      </label>
                    </c:if>
                  </c:forEach>
                </div>
                <c:if test="${!hasStudentsForAsg}">
                  <span class="body-sm text-muted">No students enrolled in this classroom yet.</span>
                </c:if>
              </div>
            </div>
            <div class="row" style="justify-content: flex-end;">
              <button class="btn btn-primary" type="submit">
                <span class="material-symbols-outlined icon-sm">publish</span>
                <span>Publish Assignment</span>
              </button>
            </div>
          </form>
        </c:if>

        <!-- Minimal Assignments View: Show List Only Until User Clicks an Assignment -->
        <c:choose>
          <c:when test="${not empty activeAssignment}">
            <div class="row-between row-wrap">
              <a class="btn btn-secondary btn-sm" href="<c:url value='/classrooms/${clsId}/assignments' />">
                <span class="material-symbols-outlined icon-xs">arrow_back</span>
                <span>Back to All Assignments</span>
              </a>
            </div>

            <!-- 7-Col Assignment Deep Dive + 5-Col Grading & Submissions Panel -->
            <div class="grid-12">
              <div class="col-7 stack-lg">
                <!-- Active Assignment Card -->
                <article class="card stack-md" style="border: 2px solid var(--color-primary-container);">
                  <div class="row-between row-wrap">
                    <div class="row row-wrap">
                      <span class="badge badge-primary">ASSIGNMENT</span>
                      <span class="badge ${not empty activeAssignment.dueDate ? 'badge-error' : 'badge-neutral'}">
                        <span class="material-symbols-outlined icon-xs">schedule</span>
                        <c:choose>
                          <c:when test="${not empty activeAssignment.dueDate}">Due <c:out value="${activeAssignment.dueDate}" /></c:when>
                          <c:otherwise>No due date</c:otherwise>
                        </c:choose>
                      </span>
                      <c:if test="${!activeAssignment.allowLateSubmission}">
                        <span class="badge badge-neutral">
                          <span class="material-symbols-outlined icon-xs">lock_clock</span>
                          <span>No Late Turn-ins</span>
                        </span>
                      </c:if>
                    </div>
                    <div class="row">
                      <c:set var="isAssignmentCreator" value="${(classroom.role == 'TEACHER' || empty classroom.role) && (empty activeAssignment.createdById || sessionScope.currentUser.id == activeAssignment.createdById)}" />
                      <span class="badge badge-neutral">
                        <c:out value="${not empty activeAssignment.maxScore ? activeAssignment.maxScore : 100}" /> pts
                      </span>
                      <c:if test="${isAssignmentCreator}">
                        <button class="btn btn-tonal btn-sm" type="button" onclick="document.getElementById('editAsgDueDateForm').classList.toggle('is-hidden')" title="Add or edit due date">
                          <span class="material-symbols-outlined icon-xs">event</span>
                          <span><c:out value="${not empty activeAssignment.dueDate ? 'Edit Due' : 'Add Due Date'}" /></span>
                        </button>
                        <button class="btn btn-tonal btn-sm" type="button" onclick="document.getElementById('editAsgAudienceForm').classList.toggle('is-hidden')" title="Edit visible students">
                          <span class="material-symbols-outlined icon-xs">group</span>
                          <span>Edit Audience</span>
                        </button>
                        <form method="post" action="<c:url value='/classrooms/${clsId}/assignments/${activeAssignment.id}/archive' />" style="display:inline-flex; margin:0;">
                          <button class="btn btn-tonal btn-sm" type="submit" title="Archive assignment">
                            <span class="material-symbols-outlined icon-xs">archive</span>
                            <span>Archive</span>
                          </button>
                        </form>
                        <form method="post" action="<c:url value='/classrooms/${clsId}/assignments/${activeAssignment.id}/delete' />" style="display:inline-flex; margin:0;" onsubmit="return confirm('Delete this assignment and all student submissions permanently?');">
                          <button class="btn btn-tonal btn-sm text-error" type="submit" title="Delete assignment">
                            <span class="material-symbols-outlined icon-xs">delete</span>
                            <span>Delete</span>
                          </button>
                        </form>
                      </c:if>
                    </div>
                  </div>

                  <h2 class="headline-sm"><c:out value="${activeAssignment.title}" /></h2>

                  <div class="row row-wrap body-sm text-muted">
                    <span class="badge badge-primary">
                      <span class="material-symbols-outlined icon-xs">co_present</span>
                      <span>Created by Teacher: <a href="<c:url value='/profile/${not empty activeAssignment.createdById ? activeAssignment.createdById : classroom.ownerId}' />" style="color: inherit; text-decoration: underline;"><strong><c:out value="${not empty activeAssignment.createdByName ? activeAssignment.createdByName : classroom.ownerName}" /></strong></a></span>
                    </span>
                    <c:if test="${activeAssignment.specificStudentsOnly}">
                      <span class="badge badge-tertiary">
                        <span class="material-symbols-outlined icon-xs">group</span>
                        <span>Specific Students (<c:out value="${activeAssignment.assignedStudentIds.size()}" />)</span>
                      </span>
                    </c:if>
                    <span>&bull;</span>
                    <span>Created <c:out value="${activeAssignment.createdAt}" /></span>
                  </div>

                  <c:if test="${isAssignmentCreator}">
                    <form id="editAsgDueDateForm" class="card-soft stack-sm is-hidden" method="post"
                          action="<c:url value='/classrooms/${clsId}/assignments/${activeAssignment.id}/due-date' />">
                      <div class="row-between">
                        <strong class="label-md">Due Date &amp; Late Policy</strong>
                        <button class="btn-icon" type="button" onclick="document.getElementById('editAsgDueDateForm').classList.add('is-hidden')">
                          <span class="material-symbols-outlined icon-sm">close</span>
                        </button>
                      </div>
                      <div class="grid-2">
                        <div class="form-group">
                          <label class="form-label" for="editAsgDueInput">Due Date &amp; Time (leave empty to clear)</label>
                          <input id="editAsgDueInput" name="dueDateStr" class="form-input" type="datetime-local" data-future-only="true"
                                 value="<c:out value='${activeAssignment.dueDateIso}' />" />
                        </div>
                        <div class="form-group">
                          <label class="form-label" for="editAsgLateSelect">Late Submission Policy</label>
                          <select id="editAsgLateSelect" name="allowLateSubmission" class="form-select">
                            <option value="true" ${activeAssignment.allowLateSubmission ? 'selected' : ''}>Allow late submissions</option>
                            <option value="false" ${!activeAssignment.allowLateSubmission ? 'selected' : ''}>Do not allow late turn-ins</option>
                          </select>
                        </div>
                      </div>
                      <div class="row" style="justify-content: flex-end; gap: 8px;">
                        <button class="btn btn-ghost btn-sm" type="button" onclick="document.getElementById('editAsgDueInput').value='';">Clear Date</button>
                        <button class="btn btn-ghost btn-sm" type="button" onclick="document.getElementById('editAsgDueDateForm').classList.add('is-hidden')">Cancel</button>
                        <button class="btn btn-primary btn-sm" type="submit">Save Due Date</button>
                      </div>
                    </form>

                    <form id="editAsgAudienceForm" class="card-soft stack-sm is-hidden" method="post"
                          action="<c:url value='/classrooms/${clsId}/assignments/${activeAssignment.id}/audience' />">
                      <div class="row-between">
                        <strong class="label-md">Who can see this assignment?</strong>
                        <button class="btn-icon" type="button" onclick="document.getElementById('editAsgAudienceForm').classList.add('is-hidden')">
                          <span class="material-symbols-outlined icon-sm">close</span>
                        </button>
                      </div>
                      <label class="row" style="cursor: pointer; font-weight: 600;">
                        <input type="checkbox" name="specificStudentsEnabled" value="true"
                               <c:if test="${activeAssignment.specificStudentsOnly}">checked</c:if>
                               onchange="document.getElementById('editAsgStudents').classList.toggle('is-hidden', !this.checked)" />
                        <span>Show only to specific selected students (uncheck for All Students)</span>
                      </label>
                      <div id="editAsgStudents" class="${activeAssignment.specificStudentsOnly ? '' : 'is-hidden'} row row-wrap" style="gap: 8px; padding-top: 4px;">
                        <c:forEach var="mem" items="${members}">
                          <c:if test="${mem.role == 'STUDENT'}">
                            <c:set var="isAsgAssigned" value="false" />
                            <c:forEach var="aid" items="${activeAssignment.assignedStudentIds}">
                              <c:if test="${aid == mem.userId}"><c:set var="isAsgAssigned" value="true" /></c:if>
                            </c:forEach>
                            <label class="badge badge-neutral" style="cursor: pointer; padding: 6px 10px;">
                              <input type="checkbox" name="assignedStudentIds" value="${mem.userId}" style="margin-right: 6px;"
                                     <c:if test="${isAsgAssigned}">checked</c:if> />
                              <span><c:out value="${mem.userName}" /></span>
                            </label>
                          </c:if>
                        </c:forEach>
                      </div>
                      <div class="row" style="justify-content: flex-end; gap: 8px;">
                        <button class="btn btn-ghost btn-sm" type="button" onclick="document.getElementById('editAsgAudienceForm').classList.add('is-hidden')">Cancel</button>
                        <button class="btn btn-primary btn-sm" type="submit">Save Audience</button>
                      </div>
                    </form>
                  </c:if>

                  <p class="body-md"><c:out value="${activeAssignment.description}" /></p>

                  <!-- Starter Materials (Dynamic AssignmentMaterialModel List + Teacher Add Material Form) -->
                  <div class="stack-sm">
                    <div class="row-between">
                      <h3 class="title-md">Starter Materials &amp; Criteria (<c:out value="${not empty activeAssignment.materials ? activeAssignment.materials.size() : 0}" /> files)</h3>
                      <c:if test="${isAssignmentCreator}">
                        <button class="label-sm text-primary" type="button" onclick="document.getElementById('addAsgMatForm').classList.toggle('is-hidden')">
                          + Attach Material
                        </button>
                      </c:if>
                    </div>

                    <c:if test="${isAssignmentCreator}">
                      <form id="addAsgMatForm" class="card-soft row is-hidden" method="post" enctype="multipart/form-data" action="<c:url value='/classrooms/${clsId}/assignments/${activeAssignment.id}/materials' />">
                        <input name="file" class="form-input" type="file" required />
                        <button class="btn btn-primary btn-sm" type="submit" style="flex-shrink: 0;">
                          <span class="material-symbols-outlined icon-xs">upload_file</span>
                          <span>Upload File</span>
                        </button>
                      </form>
                    </c:if>

                    <c:choose>
                      <c:when test="${not empty activeAssignment.materials}">
                        <div class="grid-2">
                          <c:forEach var="amat" items="${activeAssignment.materials}">
                            <div class="attachment-card"
                                 data-file-url="<c:url value='${amat.fileUrl}' />"
                                 data-file-type="<c:out value='${amat.fileType}' />"
                                 data-file-name="<c:out value='${amat.fileName}' />">
                              <div class="js-image-preview-slot"></div>
                              <div class="row-between">
                                <div class="row" style="min-width: 0;">
                                  <span class="icon-box icon-box-primary"><span class="material-symbols-outlined icon-sm">folder_zip</span></span>
                                  <div style="min-width: 0;">
                                    <strong class="label-md truncate" style="display:block;"><c:out value="${amat.fileName}" /></strong>
                                    <div class="body-sm text-muted"><c:out value="${not empty amat.fileType ? amat.fileType : 'FILE'}" /></div>
                                  </div>
                                </div>
                                <div class="row">
                                  <button class="btn btn-tonal btn-sm js-image-preview-btn is-hidden" type="button">
                                    <span class="material-symbols-outlined icon-xs">visibility</span> Preview
                                  </button>
                                  <a class="btn btn-tonal btn-sm" href="<c:url value='${amat.fileUrl}' />" target="_blank" download="<c:out value='${amat.fileName}' />">
                                    <span class="material-symbols-outlined icon-xs">download</span>
                                  </a>
                                </div>
                              </div>
                            </div>
                          </c:forEach>
                        </div>
                      </c:when>
                      <c:otherwise>
                        <p class="body-sm text-muted">No starter materials attached to this assignment yet.</p>
                      </c:otherwise>
                    </c:choose>
                  </div>

                  <!-- Assignment Q&A (Dynamic CommentModel List + Add Comment Form) -->
                  <div class="comment-box">
                    <h3 class="title-md row">
                      <span class="material-symbols-outlined icon-sm text-muted">forum</span>
                      <span>Class Questions &amp; Discussion (<c:out value="${not empty activeAssignment.comments ? activeAssignment.comments.size() : 0}" />)</span>
                    </h3>

                    <c:forEach var="cmt" items="${activeAssignment.comments}">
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
                              <span class="body-sm text-muted"><c:out value="${cmt.createdAt}" /></span>
                              <c:if test="${not empty sessionScope.currentUser && sessionScope.currentUser.id == cmt.authorId}">
                                <form method="post" action="<c:url value='/classrooms/${clsId}/comments/${cmt.id}/delete' />" style="display:inline-flex; margin:0;" onsubmit="return confirm('Delete this comment?');">
                                  <input type="hidden" name="targetType" value="ASSIGNMENT" />
                                  <input type="hidden" name="targetId" value="<c:out value='${activeAssignment.id}' />" />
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
                      <input type="hidden" name="targetType" value="ASSIGNMENT" />
                      <input type="hidden" name="targetId" value="<c:out value='${activeAssignment.id}' />" />
                      <input class="form-input" style="padding: 8px 12px;" name="content" type="text" required placeholder="Ask a question about this assignment..." />
                      <button class="btn btn-primary btn-sm" type="submit">Ask</button>
                    </form>
                  </div>
                </article>
              </div>

              <!-- Right 5-Col Grading & Submissions Panel (Teacher Grades / Student Submits) -->
              <aside class="col-5 stack-lg">
                <c:choose>
                  <%-- STUDENT VIEW: Submit Work for Active Assignment (Form hidden until clicked; locked when GRADED) --%>
                  <c:when test="${classroom.role == 'STUDENT'}">
                    <section class="card stack-md">
                      <div class="row-between">
                        <h2 class="title-lg">Your Submission</h2>
                        <c:choose>
                          <c:when test="${not empty mySubmission}">
                            <span class="badge badge-secondary"><c:out value="${mySubmission.status}" /></span>
                          </c:when>
                          <c:otherwise>
                            <span class="badge badge-tertiary">NOT SUBMITTED</span>
                          </c:otherwise>
                        </c:choose>
                      </div>

                      <c:if test="${not empty mySubmission && mySubmission.status == 'GRADED'}">
                        <div class="card-soft stack-xs" style="border-color: var(--color-secondary);">
                          <div class="row-between">
                            <span class="label-sm text-muted">FINAL GRADE (LOCKED)</span>
                            <strong class="headline-sm text-secondary"><c:out value="${mySubmission.score}" /> / <c:out value="${activeAssignment.maxScore}" /> pts</strong>
                          </div>
                          <c:if test="${not empty mySubmission.feedback}">
                            <p class="body-sm text-muted"><strong>Feedback:</strong> <c:out value="${mySubmission.feedback}" /></p>
                          </c:if>
                        </div>
                      </c:if>

                      <c:if test="${not empty mySubmission}">
                        <div class="card-soft stack-xs">
                          <span class="label-sm text-muted">SUBMITTED ANSWER</span>
                          <p class="body-sm"><c:out value="${mySubmission.submissionText}" /></p>
                          <span class="body-sm text-subtle">Submitted <c:out value="${mySubmission.submittedAt}" /></span>
                          <c:if test="${not empty mySubmission.fileUrl}">
                            <div class="attachment-card" style="margin-top: 6px;"
                                 data-file-url="<c:url value='${mySubmission.fileUrl}' />"
                                 data-file-name="<c:out value='${mySubmission.fileName}' />">
                              <div class="js-image-preview-slot"></div>
                              <div class="row-between">
                                <a class="label-sm text-primary row" href="<c:url value='${mySubmission.fileUrl}' />" target="_blank" download="<c:out value='${mySubmission.fileName}' />">
                                  <span class="material-symbols-outlined icon-xs">attachment</span>
                                  <span><c:out value="${not empty mySubmission.fileName ? mySubmission.fileName : 'Download submitted file'}" /></span>
                                </a>
                                <button class="btn btn-tonal btn-sm js-image-preview-btn is-hidden" type="button">
                                  <span class="material-symbols-outlined icon-xs">visibility</span> Preview
                                </button>
                              </div>
                            </div>
                          </c:if>
                        </div>
                      </c:if>

                      <c:choose>
                        <c:when test="${not empty mySubmission && mySubmission.status == 'GRADED'}">
                          <p class="body-sm text-muted">This assignment has already been graded and can no longer be modified.</p>
                        </c:when>
                        <c:when test="${activeAssignment.duePassed && !activeAssignment.allowLateSubmission}">
                          <div class="card-soft row" style="align-items: flex-start; border-color: var(--color-error);">
                            <span class="material-symbols-outlined icon-sm text-error">lock_clock</span>
                            <span class="body-sm text-error">
                              The due date has passed and late turn-ins are not allowed for this assignment.
                            </span>
                          </div>
                        </c:when>
                        <c:otherwise>
                          <button class="btn btn-primary btn-block" type="button"
                                  onclick="document.getElementById('studentSubmitForm').classList.toggle('is-hidden');">
                            <span class="material-symbols-outlined icon-sm">upload_file</span>
                            <span><c:out value="${not empty mySubmission ? 'Resubmit Assignment' : 'Submit Assignment'}" /></span>
                          </button>

                          <form id="studentSubmitForm" class="stack-md is-hidden" method="post" enctype="multipart/form-data" action="<c:url value='/classrooms/${clsId}/assignments/${activeAssignment.id}/submit' />" style="padding-top: 10px; border-top: 1px solid var(--color-border-subtle);">
                            <div class="form-group">
                              <label class="form-label" for="subText">Submission Answer / Notes / Links <span class="text-error">*</span></label>
                              <textarea id="subText" name="submissionText" class="form-textarea" rows="4" required placeholder="Write your answer or paste your GitHub / project link directly here..."></textarea>
                            </div>
                            <div class="form-group">
                              <label class="form-label" for="subFile">Upload Work File (Optional)</label>
                              <input id="subFile" name="file" class="form-input" type="file" />
                            </div>
                            <button class="btn btn-primary btn-block" type="submit">
                              <span class="material-symbols-outlined icon-sm">send</span>
                              <span>Turn In Assignment</span>
                            </button>
                          </form>
                        </c:otherwise>
                      </c:choose>
                    </section>
                  </c:when>

                  <%-- TEACHER VIEW: Grade Student Submissions (Only Assignment Creator Can Grade; Locked Once Graded) --%>
                  <c:otherwise>
                    <c:set var="isAssignmentCreator" value="${not empty sessionScope.currentUser && not empty activeAssignment && sessionScope.currentUser.id == activeAssignment.createdById}" />
                    <section class="card stack-md">
                      <div class="row-between row-wrap">
                        <h2 class="title-lg">Grading &amp; Submissions</h2>
                        <span class="badge badge-primary"><c:out value="${not empty submissions ? submissions.size() : 0}" /> Submitted</span>
                      </div>

                      <c:if test="${not empty activeAssignment && !isAssignmentCreator}">
                        <div class="card-soft row" style="align-items: flex-start;">
                          <span class="material-symbols-outlined icon-sm text-tertiary">lock</span>
                          <span class="body-sm text-muted">
                            Only the teacher who created this assignment (<strong><c:out value="${activeAssignment.createdByName}" /></strong>) can grade student submissions.
                          </span>
                        </div>
                      </c:if>

                      <c:choose>
                        <c:when test="${not empty submissions}">
                          <c:forEach var="sub" items="${submissions}">
                            <div class="card-soft stack-md">
                              <div class="row-between">
                                <div class="row">
                                  <a href="<c:url value='/profile/${sub.studentId}' />" title="View student profile">
                                    <span class="avatar avatar-sm avatar-indigo">
                                      <c:out value="${not empty sub.studentName ? sub.studentName.substring(0, 1).toUpperCase() : 'S'}" />
                                    </span>
                                  </a>
                                  <div>
                                    <a class="label-lg text-primary" href="<c:url value='/profile/${sub.studentId}' />"><strong><c:out value="${sub.studentName}" /></strong></a>
                                    <div class="body-sm text-muted">Submitted <c:out value="${sub.submittedAt}" /></div>
                                  </div>
                                </div>
                                <span class="badge ${sub.status == 'GRADED' ? 'badge-secondary' : 'badge-tertiary'}"><c:out value="${sub.status}" /></span>
                              </div>

                              <div class="card stack-xs" style="padding: 10px 12px;"
                                   data-file-url="<c:if test='${not empty sub.fileUrl}'><c:url value='${sub.fileUrl}' /></c:if>"
                                   data-file-name="<c:out value='${sub.fileName}' />">
                                <p class="body-sm"><c:out value="${sub.submissionText}" /></p>
                                <div class="js-image-preview-slot"></div>
                                <c:if test="${not empty sub.fileUrl}">
                                  <div class="row-between">
                                    <a class="label-sm text-primary row" href="<c:url value='${sub.fileUrl}' />" target="_blank" download="<c:out value='${sub.fileName}' />">
                                      <span class="material-symbols-outlined icon-xs">download</span>
                                      <span><c:out value="${not empty sub.fileName ? sub.fileName : 'Download Submitted File'}" /></span>
                                    </a>
                                    <button class="btn btn-tonal btn-sm js-image-preview-btn is-hidden" type="button">
                                      <span class="material-symbols-outlined icon-xs">visibility</span> Preview
                                    </button>
                                  </div>
                                </c:if>
                              </div>

                              <c:choose>
                                <c:when test="${sub.status == 'GRADED'}">
                                  <div class="row-between row-wrap body-sm" style="padding-top: 6px; border-top: 1px solid var(--color-border-subtle);">
                                    <span class="text-secondary">
                                      <span class="material-symbols-outlined icon-xs">lock</span>
                                      Graded: <strong><c:out value="${sub.score}" /> / <c:out value="${activeAssignment.maxScore}" /> pts</strong>
                                    </span>
                                    <c:if test="${not empty sub.feedback}">
                                      <span class="text-muted">Feedback: "<c:out value="${sub.feedback}" />"</span>
                                    </c:if>
                                  </div>
                                </c:when>
                                <c:when test="${isAssignmentCreator}">
                                  <form class="stack-sm" method="post" action="<c:url value='/classrooms/${clsId}/assignments/${activeAssignment.id}/grade' />" style="margin:0;">
                                    <input type="hidden" name="submissionId" value="<c:out value='${sub.id}' />" />
                                    <div class="grid-2">
                                      <div class="form-group">
                                        <label class="form-label">Score (Max <c:out value="${activeAssignment.maxScore}" />)</label>
                                        <input name="score" class="form-input" type="number" min="0" max="${not empty activeAssignment.maxScore ? activeAssignment.maxScore : 100}" required />
                                      </div>
                                      <div class="form-group">
                                        <label class="form-label">Feedback</label>
                                        <input name="feedback" class="form-input" type="text" placeholder="Great work..." />
                                      </div>
                                    </div>
                                    <button class="btn btn-primary btn-sm btn-block" type="submit">
                                      <span class="material-symbols-outlined icon-xs">task_alt</span>
                                      <span>Save Grade</span>
                                    </button>
                                  </form>
                                </c:when>
                                <c:otherwise>
                                  <span class="body-sm text-muted">Awaiting grade from <strong><c:out value="${activeAssignment.createdByName}" /></strong>.</span>
                                </c:otherwise>
                              </c:choose>
                            </div>
                          </c:forEach>
                        </c:when>

                        <c:otherwise>
                          <div class="card-soft stack-xs" style="text-align: center; padding: 24px;">
                            <span class="material-symbols-outlined text-muted" style="font-size: 28px;">inbox</span>
                            <strong class="title-md">No student submissions yet</strong>
                            <p class="body-sm text-muted">When students turn in work for this assignment, their submissions will appear here for grading.</p>
                          </div>
                        </c:otherwise>
                      </c:choose>
                    </section>
                  </c:otherwise>
                </c:choose>
              </aside>
            </div>
          </c:when>

          <%-- DEFAULT MINIMAL LIST VIEW: Click an Assignment to Open Details --%>
          <c:otherwise>
            <section id="assignmentsList" class="stack-sm">
              <h2 class="title-md">Assignments in this Classroom (<c:out value="${not empty assignments ? assignments.size() : 0}" />)</h2>
              <c:choose>
                <c:when test="${not empty assignments}">
                  <c:forEach var="asg" items="${assignments}">
                    <div class="card card-hover row-between js-assignment-row"
                         data-assignment-search="<c:out value='${asg.title}' />"
                         style="padding: 14px 16px;">
                      <a href="<c:url value='/classrooms/${clsId}/assignments/${asg.id}' />" style="flex: 1; min-width: 0;">
                        <div class="row row-wrap" style="gap: 8px;">
                          <strong class="title-md"><c:out value="${asg.title}" /></strong>
                          <c:if test="${asg.specificStudentsOnly}">
                            <span class="badge badge-tertiary" style="font-size: 11px;">Specific Students (<c:out value="${asg.assignedStudentIds.size()}" />)</span>
                          </c:if>
                          <c:if test="${!asg.allowLateSubmission}">
                            <span class="badge badge-neutral" style="font-size: 11px;">No Late Turn-ins</span>
                          </c:if>
                        </div>
                        <div class="body-sm text-muted">
                          <span>Created by Teacher: <strong><c:out value="${not empty asg.createdByName ? asg.createdByName : classroom.ownerName}" /></strong></span>
                          &bull;
                          <c:choose>
                            <c:when test="${not empty asg.dueDate}">Due <c:out value="${asg.dueDate}" /></c:when>
                            <c:otherwise>No due date</c:otherwise>
                          </c:choose>
                          &bull; <c:out value="${asg.maxScore}" /> pts
                        </div>
                      </a>
                      <div class="row">
                        <c:if test="${(classroom.role == 'TEACHER' || empty classroom.role) && (empty asg.createdById || sessionScope.currentUser.id == asg.createdById)}">
                          <form method="post" action="<c:url value='/classrooms/${clsId}/assignments/${asg.id}/archive' />" style="display:inline-flex; margin:0;">
                            <button class="btn-icon" type="submit" title="Archive assignment">
                              <span class="material-symbols-outlined icon-sm">archive</span>
                            </button>
                          </form>
                          <form method="post" action="<c:url value='/classrooms/${clsId}/assignments/${asg.id}/delete' />" style="display:inline-flex; margin:0;" onsubmit="return confirm('Delete this assignment permanently?');">
                            <button class="btn-icon text-error" type="submit" title="Delete assignment">
                              <span class="material-symbols-outlined icon-sm">delete</span>
                            </button>
                          </form>
                        </c:if>
                        <a href="<c:url value='/classrooms/${clsId}/assignments/${asg.id}' />" class="btn-icon" title="Open assignment">
                          <span class="material-symbols-outlined text-muted">chevron_right</span>
                        </a>
                      </div>
                    </div>
                  </c:forEach>
                </c:when>
                <c:otherwise>
                  <article class="card stack-sm" style="text-align: center; padding: 36px 24px;">
                    <span class="material-symbols-outlined text-muted" style="font-size: 36px;">assignment</span>
                    <h2 class="title-lg">No assignments yet</h2>
                    <p class="body-sm text-muted">
                      <c:choose>
                        <c:when test="${classroom.role == 'TEACHER' || empty classroom.role}">Click "+ Create Assignment" above to publish your first assignment.</c:when>
                        <c:otherwise>Your teacher has not posted any assignments in this classroom yet.</c:otherwise>
                      </c:choose>
                    </p>
                  </article>
                </c:otherwise>
              </c:choose>
            </section>
          </c:otherwise>
        </c:choose>
      </div>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

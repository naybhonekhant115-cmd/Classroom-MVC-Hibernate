<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="isQuizMode" value="${classworkMode == 'QUIZ'}" />
<c:set var="pageTitle" value="${isQuizMode ? 'Classroom Quizzes' : 'Classroom Questions'}" scope="request" />
<c:set var="activeNav" value="my-classrooms" scope="request" />
<c:set var="itemsList" value="${isQuizMode ? quizzes : questions}" />
<c:set var="baseSegment" value="${isQuizMode ? 'quizzes' : 'questions'}" />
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

        <!-- Top Filter & Create Bar -->
        <div class="card row-between row-wrap" style="padding: 10px 14px;">
          <div class="row row-wrap">
            <c:if test="${not empty activeItem}">
              <a class="btn btn-tonal btn-sm" href="<c:url value='/classrooms/${clsId}/${baseSegment}' />">
                <span class="material-symbols-outlined icon-sm">arrow_back</span>
                <span>All <c:out value="${isQuizMode ? 'Quizzes' : 'Questions'}" /></span>
              </a>
            </c:if>
            <span class="badge badge-primary">
              <c:out value="${isQuizMode ? 'All Quizzes' : 'All Questions'}" /> (<c:out value="${not empty itemsList ? itemsList.size() : 0}" />)
            </span>
            <div class="input-with-icon" style="width: 240px;">
              <span class="material-symbols-outlined icon-sm">search</span>
              <input id="classworkSearchInput" class="form-input" style="padding-top: 6px; padding-bottom: 6px;" type="text" placeholder="Filter ${isQuizMode ? 'quizzes' : 'questions'}..." />
            </div>
          </div>
          <c:if test="${classroom.role == 'TEACHER' || empty classroom.role}">
            <button class="btn btn-primary btn-sm" type="button" onclick="document.getElementById('createClassworkBox').classList.toggle('is-hidden')">
              <span class="material-symbols-outlined icon-sm">add_circle</span>
              <span>+ Create <c:out value="${isQuizMode ? 'Quiz' : 'Question'}" /></span>
            </button>
          </c:if>
        </div>

        <!-- Collapsible Create Quiz / Question Form (Teacher Only) -->
        <c:if test="${classroom.role == 'TEACHER' || empty classroom.role}">
          <form id="createClassworkBox" class="card stack-md is-hidden" method="post" enctype="multipart/form-data"
                action="<c:url value='/classrooms/${clsId}/${baseSegment}/create' />">
            <div class="row-between">
              <h2 class="title-lg row">
                <span class="material-symbols-outlined text-primary"><c:out value="${isQuizMode ? 'quiz' : 'help'}" /></span>
                <span>Create New <c:out value="${isQuizMode ? 'Quiz' : 'Question'}" /></span>
              </h2>
              <button class="btn-icon" type="button" onclick="document.getElementById('createClassworkBox').classList.add('is-hidden')">
                <span class="material-symbols-outlined">close</span>
              </button>
            </div>

            <div class="grid-3">
              <div class="form-group">
                <label class="form-label" for="cwTitle"><c:out value="${isQuizMode ? 'Quiz Title / Question' : 'Question Title / Prompt'}" /> <span class="text-error">*</span></label>
                <input id="cwTitle" name="title" class="form-input" type="text" required
                       placeholder="${isQuizMode ? 'e.g. Which protocol is stateless?' : 'e.g. Explain how dependency injection works'}" />
              </div>
              <div class="form-group">
                <label class="form-label" for="cwMaxScore">Score / Points <span class="text-error">*</span></label>
                <input id="cwMaxScore" name="maxScore" class="form-input" type="number" min="1" max="1000" value="10" required />
              </div>
              <div class="form-group">
                <label class="form-label" for="cwDueDate">Due Date &amp; Time <span id="cwDueRequiredMark" class="text-error is-hidden">*</span></label>
                <input id="cwDueDate" name="dueDateStr" class="form-input" type="datetime-local" data-future-only="true" />
              </div>
            </div>

            <div class="form-group">
              <label class="form-label" for="cwDescription">Additional Instructions (Optional)</label>
              <textarea id="cwDescription" name="description" class="form-textarea" rows="2" placeholder="Add context, hints, or grading guidelines..."></textarea>
            </div>

            <c:if test="${isQuizMode}">
              <!-- Dynamic Multiple-Choice Options Builder -->
              <div class="card-soft stack-sm">
                <div class="row-between row-wrap">
                  <div>
                    <div class="title-md">Answer Options &amp; Right Answer</div>
                    <p class="body-sm text-muted">Mark the radio button next to the right answer. Click + to add more options.</p>
                  </div>
                  <button type="button" class="btn btn-tonal btn-sm" onclick="addQuizOptionRow('cwQuizOptionsContainer')">
                    <span class="material-symbols-outlined icon-sm">add</span>
                    <span>Add Option</span>
                  </button>
                </div>
                <div id="cwQuizOptionsContainer" class="stack-xs">
                  <div class="row quiz-option-row" style="gap: 10px; align-items: center;">
                    <label class="row" style="gap: 4px; cursor: pointer; white-space: nowrap;" title="Mark as right answer">
                      <input type="radio" name="correctOptionIndex" value="0" checked required />
                      <span class="label-sm text-secondary" style="font-weight: 700;">Right</span>
                    </label>
                    <input type="text" name="options" class="form-input" required placeholder="Option 1" />
                    <button type="button" class="btn-icon" onclick="removeQuizOptionRow(this, 'cwQuizOptionsContainer')" title="Remove option">
                      <span class="material-symbols-outlined icon-sm">close</span>
                    </button>
                  </div>
                  <div class="row quiz-option-row" style="gap: 10px; align-items: center;">
                    <label class="row" style="gap: 4px; cursor: pointer; white-space: nowrap;" title="Mark as right answer">
                      <input type="radio" name="correctOptionIndex" value="1" required />
                      <span class="label-sm text-secondary" style="font-weight: 700;">Right</span>
                    </label>
                    <input type="text" name="options" class="form-input" required placeholder="Option 2" />
                    <button type="button" class="btn-icon" onclick="removeQuizOptionRow(this, 'cwQuizOptionsContainer')" title="Remove option">
                      <span class="material-symbols-outlined icon-sm">close</span>
                    </button>
                  </div>
                </div>
              </div>

              <!-- 3 Result Reveal Modes -->
              <div class="form-group">
                <label class="form-label" for="cwRevealType">Result Reveal Type <span class="text-error">*</span></label>
                <select id="cwRevealType" name="revealType" class="form-select" onchange="toggleDueRequiredForReveal(this, 'cwDueDate', 'cwDueRequiredMark')">
                  <option value="IMMEDIATE">Reveal immediately &amp; give credit when student selects an answer</option>
                  <option value="MANUAL">Reveal when teacher clicks the Reveal button</option>
                  <option value="AFTER_DUE">Reveal automatically when due date is reached</option>
                </select>
              </div>
            </c:if>

            <!-- Optional Specific Students Selector -->
            <div class="card-soft stack-xs">
              <label class="row" style="cursor: pointer; font-weight: 600;">
                <input type="checkbox" name="specificStudentsEnabled" value="true"
                       onchange="document.getElementById('cwSpecificStudentsList').classList.toggle('is-hidden', !this.checked)" />
                <span>Assign to specific selected students only (Optional)</span>
              </label>
              <div id="cwSpecificStudentsList" class="is-hidden stack-xs" style="padding-top: 6px;">
                <div class="row row-wrap" style="gap: 10px;">
                  <c:set var="hasStudentsCw" value="false" />
                  <c:forEach var="mem" items="${members}">
                    <c:if test="${mem.role == 'STUDENT'}">
                      <c:set var="hasStudentsCw" value="true" />
                      <label class="badge badge-neutral" style="cursor: pointer; padding: 6px 10px;">
                        <input type="checkbox" name="assignedStudentIds" value="${mem.userId}" style="margin-right: 6px;" />
                        <span><c:out value="${mem.userName}" /></span>
                      </label>
                    </c:if>
                  </c:forEach>
                  <c:if test="${not hasStudentsCw}">
                    <span class="body-sm text-muted">No students enrolled yet.</span>
                  </c:if>
                </div>
              </div>
            </div>

            <div class="form-group">
              <label class="form-label" for="cwFile">Attach File (Optional &mdash; Image, PDF, Document)</label>
              <input id="cwFile" name="file" class="form-input" type="file" />
            </div>

            <div class="row" style="justify-content: flex-end;">
              <button class="btn btn-ghost" type="button" onclick="document.getElementById('createClassworkBox').classList.add('is-hidden')">Cancel</button>
              <button class="btn btn-primary" type="submit">
                <span class="material-symbols-outlined icon-sm">publish</span>
                <span>Publish <c:out value="${isQuizMode ? 'Quiz' : 'Question'}" /></span>
              </button>
            </div>
          </form>
        </c:if>

        <!-- Active Item Detail View (Shown ONLY when user clicks a Quiz or Question) -->
        <c:if test="${not empty activeItem}">
          <div class="grid-12">
            <!-- Left 8-Col Main Content -->
            <div class="col-8 stack-lg">
              <article class="card stack-md">
                <div class="row-between row-wrap">
                  <div class="row row-wrap">
                    <span class="badge ${isQuizMode ? 'badge-primary' : 'badge-tertiary'}">
                      <c:out value="${isQuizMode ? 'QUIZ' : 'QUESTION'}" />
                    </span>
                    <span class="badge badge-secondary"><c:out value="${activeItem.maxScore}" /> pts</span>
                    <c:if test="${isQuizMode}">
                      <c:choose>
                        <c:when test="${activeItem.revealType == 'IMMEDIATE'}">
                          <span class="badge badge-neutral">Instant Reveal</span>
                        </c:when>
                        <c:when test="${activeItem.revealType == 'MANUAL'}">
                          <span class="badge ${activeItem.answerRevealed ? 'badge-secondary' : 'badge-tertiary'}">
                            <c:out value="${activeItem.answerRevealed ? 'Teacher Revealed' : 'Teacher Reveal Pending'}" />
                          </span>
                        </c:when>
                        <c:when test="${activeItem.revealType == 'AFTER_DUE'}">
                          <span class="badge ${activeItem.duePassed ? 'badge-secondary' : 'badge-neutral'}">
                            <c:out value="${activeItem.duePassed ? 'Revealed (Due Reached)' : 'Reveals When Due'}" />
                          </span>
                        </c:when>
                      </c:choose>
                    </c:if>
                    <c:if test="${activeItem.specificStudentsOnly}">
                      <span class="badge badge-neutral">Selected Students</span>
                    </c:if>
                  </div>
                  <c:set var="isClassworkCreator" value="${classroom.role == 'TEACHER' && (empty activeItem.createdById || sessionScope.currentUser.id == activeItem.createdById)}" />
                  <c:if test="${isClassworkCreator}">
                    <div class="row" style="gap: 8px;">
                      <button type="button" class="btn btn-tonal btn-sm"
                              onclick="document.getElementById('editCwDueDateForm').classList.toggle('is-hidden')">
                        <span class="material-symbols-outlined icon-xs">event</span>
                        <span><c:out value="${not empty activeItem.dueDate ? 'Edit Due' : 'Add Due Date'}" /></span>
                      </button>
                      <button type="button" class="btn btn-tonal btn-sm"
                              onclick="document.getElementById('editCwAudienceForm').classList.toggle('is-hidden')">
                        <span class="material-symbols-outlined icon-xs">group</span>
                        <span>Edit Audience</span>
                      </button>
                      <form method="post" action="<c:url value='/classrooms/${clsId}/${baseSegment}/${activeItem.id}/delete' />"
                            style="margin: 0;"
                            onsubmit="return confirm('Delete this ${isQuizMode ? 'quiz' : 'question'} and all responses?');">
                        <button type="submit" class="btn btn-tonal btn-sm text-error">
                          <span class="material-symbols-outlined icon-xs">delete</span>
                          <span>Delete</span>
                        </button>
                      </form>
                    </div>
                  </c:if>
                </div>

                <h2 class="headline-sm"><c:out value="${activeItem.title}" /></h2>

                <div class="row row-wrap body-sm text-muted" style="gap: 14px;">
                  <span>
                    Posted by
                    <a href="<c:url value='/profile/${activeItem.createdById}' />" class="text-primary" style="font-weight: 600;">
                      <c:out value="${activeItem.createdByName}" />
                    </a>
                  </span>
                  <span>Created: <c:out value="${activeItem.createdAt}" /></span>
                  <c:if test="${not empty activeItem.dueDate}">
                    <span class="${activeItem.duePassed ? 'text-error' : ''}" style="font-weight: 600;">
                      Due: <c:out value="${activeItem.dueDate}" />
                    </span>
                  </c:if>
                </div>

                <c:if test="${isClassworkCreator}">
                  <form id="editCwDueDateForm" class="card-soft stack-sm is-hidden" method="post"
                        action="<c:url value='/classrooms/${clsId}/${baseSegment}/${activeItem.id}/due-date' />">
                    <div class="row-between">
                      <strong class="label-md">Due Date &amp; Time</strong>
                      <button class="btn-icon" type="button" onclick="document.getElementById('editCwDueDateForm').classList.add('is-hidden')">
                        <span class="material-symbols-outlined icon-sm">close</span>
                      </button>
                    </div>
                    <div class="form-group">
                      <label class="form-label" for="editCwDueInput">Due Date &amp; Time (leave empty to clear)</label>
                      <input id="editCwDueInput" name="dueDateStr" class="form-input" type="datetime-local" data-future-only="true"
                             value="<c:out value='${activeItem.dueDateIso}' />" />
                    </div>
                    <div class="row" style="justify-content: flex-end; gap: 8px;">
                      <button class="btn btn-ghost btn-sm" type="button" onclick="document.getElementById('editCwDueInput').value='';">Clear Date</button>
                      <button class="btn btn-ghost btn-sm" type="button" onclick="document.getElementById('editCwDueDateForm').classList.add('is-hidden')">Cancel</button>
                      <button class="btn btn-primary btn-sm" type="submit">Save Due Date</button>
                    </div>
                  </form>

                  <form id="editCwAudienceForm" class="card-soft stack-sm is-hidden" method="post"
                        action="<c:url value='/classrooms/${clsId}/${baseSegment}/${activeItem.id}/audience' />">
                    <div class="row-between">
                      <strong class="label-md">Who can see this <c:out value="${isQuizMode ? 'quiz' : 'question'}" />?</strong>
                      <button class="btn-icon" type="button" onclick="document.getElementById('editCwAudienceForm').classList.add('is-hidden')">
                        <span class="material-symbols-outlined icon-sm">close</span>
                      </button>
                    </div>
                    <label class="row" style="cursor: pointer; font-weight: 600;">
                      <input type="checkbox" name="specificStudentsEnabled" value="true"
                             <c:if test="${activeItem.specificStudentsOnly}">checked</c:if>
                             onchange="document.getElementById('editCwStudents').classList.toggle('is-hidden', !this.checked)" />
                      <span>Show only to specific selected students (uncheck for All Students)</span>
                    </label>
                    <div id="editCwStudents" class="${activeItem.specificStudentsOnly ? '' : 'is-hidden'} row row-wrap" style="gap: 8px; padding-top: 4px;">
                      <c:forEach var="mem" items="${members}">
                        <c:if test="${mem.role == 'STUDENT'}">
                          <c:set var="isCwAssigned" value="false" />
                          <c:forEach var="aid" items="${activeItem.assignedStudentIds}">
                            <c:if test="${aid == mem.userId}"><c:set var="isCwAssigned" value="true" /></c:if>
                          </c:forEach>
                          <label class="badge badge-neutral" style="cursor: pointer; padding: 6px 10px;">
                            <input type="checkbox" name="assignedStudentIds" value="${mem.userId}" style="margin-right: 6px;"
                                   <c:if test="${isCwAssigned}">checked</c:if> />
                            <span><c:out value="${mem.userName}" /></span>
                          </label>
                        </c:if>
                      </c:forEach>
                    </div>
                    <div class="row" style="justify-content: flex-end; gap: 8px;">
                      <button class="btn btn-ghost btn-sm" type="button" onclick="document.getElementById('editCwAudienceForm').classList.add('is-hidden')">Cancel</button>
                      <button class="btn btn-primary btn-sm" type="submit">Save Audience</button>
                    </div>
                  </form>
                </c:if>

                <c:if test="${not empty activeItem.description}">
                  <div class="card-soft body-md" style="white-space: pre-wrap;"><c:out value="${activeItem.description}" /></div>
                </c:if>

                <c:if test="${not empty activeItem.fileUrl}">
                  <div class="attachment-card"
                       data-file-url="<c:url value='${activeItem.fileUrl}' />"
                       data-file-type="<c:out value='${activeItem.fileType}' />"
                       data-file-name="<c:out value='${activeItem.fileName}' />">
                    <div class="js-image-preview-slot"></div>
                    <div class="row-between">
                      <div class="row" style="min-width: 0;">
                        <span class="icon-box icon-box-primary"><span class="material-symbols-outlined icon-sm">attach_file</span></span>
                        <div style="min-width: 0;">
                          <strong class="label-md truncate" style="display: block;"><c:out value="${activeItem.fileName}" /></strong>
                          <span class="body-sm text-muted"><c:out value="${not empty activeItem.fileType ? activeItem.fileType : 'FILE'}" /></span>
                        </div>
                      </div>
                      <div class="row">
                        <button class="btn btn-tonal btn-sm js-image-preview-btn is-hidden" type="button">
                          <span class="material-symbols-outlined icon-xs">visibility</span> Preview
                        </button>
                        <a class="btn btn-tonal btn-sm" href="<c:url value='${activeItem.fileUrl}' />" target="_blank" download="<c:out value='${activeItem.fileName}' />">
                          <span class="material-symbols-outlined icon-xs">download</span> Download
                        </a>
                      </div>
                    </div>
                  </div>
                </c:if>

                <!-- QUIZ INTERACTION SECTION -->
                <c:if test="${isQuizMode}">
                  <c:choose>
                    <%-- TEACHER VIEW OF QUIZ --%>
                    <c:when test="${classroom.role == 'TEACHER'}">
                      <div class="stack-sm">
                        <div class="row-between row-wrap">
                          <h3 class="title-md">Answer Key</h3>
                          <c:if test="${isClassworkCreator && activeItem.revealType == 'MANUAL' && !activeItem.answerRevealed}">
                            <form method="post" action="<c:url value='/classrooms/${clsId}/quizzes/${activeItem.id}/reveal' />" style="margin: 0;">
                              <button type="submit" class="btn btn-primary btn-sm">
                                <span class="material-symbols-outlined icon-sm">visibility</span>
                                <span>Reveal Answer &amp; Give Credits</span>
                              </button>
                            </form>
                          </c:if>
                        </div>
                        <c:forEach var="opt" items="${activeItem.options}" varStatus="st">
                          <div class="card-soft row-between" style="padding: 12px 14px; ${st.index == activeItem.correctOptionIndex ? 'border: 2px solid #16a34a; background: #ecfdf5;' : ''}">
                            <div class="row">
                              <span class="badge ${st.index == activeItem.correctOptionIndex ? 'badge-secondary' : 'badge-neutral'}">${st.index + 1}</span>
                              <span style="font-weight: ${st.index == activeItem.correctOptionIndex ? '700' : '500'};"><c:out value="${opt}" /></span>
                            </div>
                            <c:if test="${st.index == activeItem.correctOptionIndex}">
                              <span class="badge badge-secondary row">
                                <span class="material-symbols-outlined icon-xs">check_circle</span>
                                <span>Right Answer (+<c:out value="${activeItem.maxScore}" /> pts)</span>
                              </span>
                            </c:if>
                          </div>
                        </c:forEach>
                      </div>
                    </c:when>

                    <%-- STUDENT VIEW OF QUIZ --%>
                    <c:otherwise>
                      <c:choose>
                        <c:when test="${empty myResponse}">
                          <c:choose>
                            <c:when test="${(activeItem.revealType == 'MANUAL' && activeItem.answerRevealed) || activeItem.duePassed}">
                              <div class="alert-banner alert-error">
                                <span>This quiz is closed for new submissions.</span>
                              </div>
                            </c:when>
                            <c:otherwise>
                              <form method="post" action="<c:url value='/classrooms/${clsId}/quizzes/${activeItem.id}/submit' />" class="stack-sm">
                                <h3 class="title-md">Select Your Answer</h3>
                                <c:forEach var="opt" items="${activeItem.options}" varStatus="st">
                                  <label class="card-soft row" style="padding: 12px 14px; cursor: pointer; gap: 12px;">
                                    <input type="radio" name="selectedOptionIndex" value="${st.index}" required />
                                    <span style="font-weight: 500;"><c:out value="${opt}" /></span>
                                  </label>
                                </c:forEach>
                                <div class="row" style="justify-content: flex-end;">
                                  <button type="submit" class="btn btn-primary">
                                    <span class="material-symbols-outlined icon-sm">send</span>
                                    <span>Submit Answer</span>
                                  </button>
                                </div>
                              </form>
                            </c:otherwise>
                          </c:choose>
                        </c:when>

                        <%-- STUDENT ALREADY ANSWERED QUIZ --%>
                        <c:otherwise>
                          <c:choose>
                            <c:when test="${activeItem.resultsVisibleToStudent}">
                              <div class="alert-banner ${myResponse.correct ? 'alert-success' : 'alert-error'}">
                                <span class="row">
                                  <span class="material-symbols-outlined icon-sm"><c:out value="${myResponse.correct ? 'check_circle' : 'cancel'}" /></span>
                                  <strong>
                                    <c:out value="${myResponse.correct ? 'Correct Answer!' : 'Incorrect Answer.'}" />
                                    Score: <c:out value="${myResponse.score != null ? myResponse.score : 0}" /> / <c:out value="${activeItem.maxScore}" /> pts
                                  </strong>
                                </span>
                              </div>
                              <div class="stack-xs">
                                <c:forEach var="opt" items="${activeItem.options}" varStatus="st">
                                  <c:set var="isRight" value="${st.index == activeItem.correctOptionIndex}" />
                                  <c:set var="isPicked" value="${st.index == myResponse.selectedOptionIndex}" />
                                  <div class="card-soft row-between"
                                       style="padding: 12px 14px; ${isRight ? 'border: 2px solid #16a34a; background: #ecfdf5;' : (isPicked ? 'border: 2px solid #dc2626; background: #fef2f2;' : '')}">
                                    <div class="row">
                                      <span class="badge ${isRight ? 'badge-secondary' : 'badge-neutral'}">${st.index + 1}</span>
                                      <span style="font-weight: ${(isRight || isPicked) ? '700' : '400'};"><c:out value="${opt}" /></span>
                                    </div>
                                    <div class="row">
                                      <c:if test="${isPicked}">
                                        <span class="badge badge-neutral">Your Choice</span>
                                      </c:if>
                                      <c:if test="${isRight}">
                                        <span class="badge badge-secondary">Right Answer</span>
                                      </c:if>
                                    </div>
                                  </div>
                                </c:forEach>
                              </div>
                            </c:when>

                            <c:otherwise>
                              <div class="card-soft stack-xs">
                                <div class="row-between">
                                  <span class="badge badge-primary">Answer Recorded</span>
                                  <span class="body-sm text-muted">Submitted: <c:out value="${myResponse.submittedAt}" /></span>
                                </div>
                                <p class="body-md"><strong>Your selected answer:</strong> <c:out value="${myResponse.selectedOptionText}" /></p>
                                <p class="body-sm text-muted">
                                  <c:choose>
                                    <c:when test="${activeItem.revealType == 'MANUAL'}">
                                      The right answer and your credit will be revealed once your teacher clicks Reveal.
                                    </c:when>
                                    <c:otherwise>
                                      The right answer and your credit will be revealed automatically after the due date (<c:out value="${activeItem.dueDate}" />).
                                    </c:otherwise>
                                  </c:choose>
                                </p>
                              </div>
                            </c:otherwise>
                          </c:choose>
                        </c:otherwise>
                      </c:choose>
                    </c:otherwise>
                  </c:choose>
                </c:if>

                <!-- QUESTION STUDENT ANSWER SECTION -->
                <c:if test="${!isQuizMode && classroom.role != 'TEACHER'}">
                  <div class="stack-sm">
                    <c:if test="${not empty myResponse}">
                      <div class="card-soft stack-xs">
                        <div class="row-between row-wrap">
                          <span class="badge ${myResponse.graded ? 'badge-secondary' : 'badge-primary'}">
                            <c:out value="${myResponse.graded ? 'GRADED' : 'SUBMITTED'}" />
                          </span>
                          <c:if test="${myResponse.graded}">
                            <strong class="text-secondary" style="font-size: 16px;">
                              <c:out value="${myResponse.score}" /> / <c:out value="${activeItem.maxScore}" /> pts
                            </strong>
                          </c:if>
                        </div>
                        <div class="body-sm text-muted">Your submitted answer (<c:out value="${myResponse.submittedAt}" />):</div>
                        <div class="body-md" style="white-space: pre-wrap; font-weight: 500;"><c:out value="${myResponse.answerText}" /></div>
                        <c:if test="${myResponse.graded && not empty myResponse.feedback}">
                          <div class="body-sm text-muted" style="border-top: 1px solid var(--color-border-subtle); padding-top: 8px; margin-top: 6px;">
                            <strong>Teacher Feedback:</strong> <c:out value="${myResponse.feedback}" />
                          </div>
                        </c:if>
                      </div>
                    </c:if>

                    <c:if test="${empty myResponse || (!myResponse.graded && !activeItem.duePassed)}">
                      <c:choose>
                        <c:when test="${activeItem.duePassed && empty myResponse}">
                          <div class="alert-banner alert-error">The due date for this question has passed.</div>
                        </c:when>
                        <c:otherwise>
                          <div class="row">
                            <button type="button" class="btn btn-primary btn-sm"
                                    onclick="document.getElementById('studentQuestionAnswerForm').classList.toggle('is-hidden')">
                              <span class="material-symbols-outlined icon-sm">edit_note</span>
                              <span><c:out value="${empty myResponse ? 'Write Your Answer' : 'Update Your Answer'}" /></span>
                            </button>
                          </div>
                          <form id="studentQuestionAnswerForm" class="stack-sm is-hidden"
                                method="post" action="<c:url value='/classrooms/${clsId}/questions/${activeItem.id}/submit' />">
                            <div class="form-group">
                              <label class="form-label" for="studentAnswerText">Your Written Answer <span class="text-error">*</span></label>
                              <textarea id="studentAnswerText" name="answerText" class="form-textarea" rows="4" required
                                        placeholder="Type your answer clearly..."></textarea>
                            </div>
                            <div class="row" style="justify-content: flex-end;">
                              <button type="submit" class="btn btn-primary">
                                <span class="material-symbols-outlined icon-sm">send</span>
                                <span>Submit Answer</span>
                              </button>
                            </div>
                          </form>
                        </c:otherwise>
                      </c:choose>
                    </c:if>
                  </div>
                </c:if>
              </article>

              <!-- TEACHER RESPONSES & GRADING LIST -->
              <c:if test="${classroom.role == 'TEACHER'}">
                <section class="card stack-md">
                  <div class="row-between">
                    <h3 class="title-lg">Student Responses (<c:out value="${not empty responses ? responses.size() : 0}" />)</h3>
                  </div>

                  <c:if test="${empty responses}">
                    <div class="stack-xs" style="text-align: center; padding: 24px;">
                      <span class="material-symbols-outlined text-muted" style="font-size: 32px;">inbox</span>
                      <div class="title-md">No student responses yet</div>
                      <p class="body-sm text-muted">Responses will appear here as students submit their answers.</p>
                    </div>
                  </c:if>

                  <c:forEach var="resp" items="${responses}">
                    <div class="card-soft stack-sm">
                      <div class="row-between row-wrap">
                        <div class="row">
                          <a href="<c:url value='/profile/${resp.studentId}' />" class="title-md text-primary">
                            <c:out value="${resp.studentName}" />
                          </a>
                          <span class="body-sm text-muted"><c:out value="${resp.submittedAt}" /></span>
                        </div>
                        <div class="row">
                          <c:choose>
                            <c:when test="${isQuizMode}">
                              <c:if test="${resp.graded}">
                                <span class="badge ${resp.correct ? 'badge-secondary' : 'badge-error'}">
                                  <c:out value="${resp.correct ? 'Correct' : 'Incorrect'}" /> &bull; <c:out value="${resp.score}" /> / <c:out value="${activeItem.maxScore}" /> pts
                                </span>
                              </c:if>
                              <c:if test="${!resp.graded}">
                                <span class="badge badge-tertiary">Pending Reveal</span>
                              </c:if>
                            </c:when>
                            <c:otherwise>
                              <c:if test="${resp.graded}">
                                <span class="badge badge-secondary">
                                  Graded: <c:out value="${resp.score}" /> / <c:out value="${activeItem.maxScore}" /> pts
                                </span>
                              </c:if>
                              <c:if test="${!resp.graded}">
                                <span class="badge badge-tertiary">Needs Grading</span>
                              </c:if>
                            </c:otherwise>
                          </c:choose>
                        </div>
                      </div>

                      <c:if test="${isQuizMode}">
                        <div class="body-md">
                          Selected option: <strong><c:out value="${resp.selectedOptionText}" /></strong>
                        </div>
                      </c:if>

                      <c:if test="${!isQuizMode}">
                        <div class="body-md" style="white-space: pre-wrap; background: #fff; padding: 10px 12px; border-radius: 8px; border: 1px solid var(--color-border-subtle);">
                          <c:out value="${resp.answerText}" />
                        </div>

                        <c:choose>
                          <c:when test="${resp.graded}">
                            <c:if test="${not empty resp.feedback}">
                              <div class="body-sm text-muted"><strong>Feedback:</strong> <c:out value="${resp.feedback}" /></div>
                            </c:if>
                            <div class="label-sm text-secondary">Score finalized and locked.</div>
                          </c:when>
                          <c:otherwise>
                            <form method="post" action="<c:url value='/classrooms/${clsId}/questions/${activeItem.id}/grade' />" class="row row-wrap" style="gap: 10px; align-items: flex-end;">
                              <input type="hidden" name="responseId" value="${resp.id}" />
                              <div class="form-group" style="width: 130px; margin: 0;">
                                <label class="form-label">Score (0&ndash;<c:out value="${activeItem.maxScore}" />)</label>
                                <input type="number" name="score" class="form-input" min="0" max="${activeItem.maxScore}" required placeholder="Score" />
                              </div>
                              <div class="form-group" style="flex: 1; min-width: 180px; margin: 0;">
                                <label class="form-label">Feedback (Optional)</label>
                                <input type="text" name="feedback" class="form-input" placeholder="Good explanation..." />
                              </div>
                              <button type="submit" class="btn btn-primary btn-sm">
                                <span class="material-symbols-outlined icon-sm">grade</span>
                                <span>Give Score</span>
                              </button>
                            </form>
                          </c:otherwise>
                        </c:choose>
                      </c:if>
                    </div>
                  </c:forEach>
                </section>
              </c:if>
            </div>

            <!-- Right 4-Col Switcher -->
            <aside class="col-4 stack-md">
              <div class="card stack-sm">
                <h3 class="title-md">All <c:out value="${isQuizMode ? 'Quizzes' : 'Questions'}" /></h3>
                <c:forEach var="it" items="${itemsList}">
                  <a href="<c:url value='/classrooms/${clsId}/${baseSegment}/${it.id}' />"
                     class="card-soft row-between"
                     style="padding: 10px 12px; text-decoration: none; color: inherit; ${it.id == activeItem.id ? 'border: 1.5px solid var(--color-primary);' : ''}">
                    <div class="stack-xs" style="gap: 2px; min-width: 0;">
                      <div class="label-lg truncate"><c:out value="${it.title}" /></div>
                      <div class="body-sm text-muted"><c:out value="${it.maxScore}" /> pts &bull; <c:out value="${it.responseCount}" /> response(s)</div>
                    </div>
                    <span class="material-symbols-outlined icon-sm text-muted">chevron_right</span>
                  </a>
                </c:forEach>
              </div>
            </aside>
          </div>
        </c:if>

        <!-- Minimized List View (Shown when no specific item is clicked yet) -->
        <c:if test="${empty activeItem}">
          <section class="stack-sm" id="classworkListSection">
            <c:if test="${empty itemsList}">
              <div class="card stack-sm" style="text-align: center; padding: 36px 24px;">
                <span class="material-symbols-outlined text-muted" style="font-size: 36px;"><c:out value="${isQuizMode ? 'quiz' : 'help'}" /></span>
                <div class="title-lg">No <c:out value="${isQuizMode ? 'quizzes' : 'questions'}" /> yet</div>
                <p class="body-sm text-muted">
                  <c:out value="${classroom.role == 'TEACHER' ? 'Click + Create above or use Create Classwork on the Stream tab.' : 'Check back when your teacher posts classwork.'}" />
                </p>
              </div>
            </c:if>

            <c:forEach var="it" items="${itemsList}">
              <a href="<c:url value='/classrooms/${clsId}/${baseSegment}/${it.id}' />"
                 class="card row-between classwork-list-card"
                 data-search-text="<c:out value='${it.title} ${it.createdByName}' />"
                 style="padding: 14px 18px; text-decoration: none; color: inherit;">
                <div class="stack-xs" style="gap: 4px;">
                  <div class="row row-wrap" style="gap: 8px;">
                    <span class="badge ${isQuizMode ? 'badge-primary' : 'badge-tertiary'}">
                      <c:out value="${isQuizMode ? 'QUIZ' : 'QUESTION'}" />
                    </span>
                    <span class="title-md"><c:out value="${it.title}" /></span>
                    <c:if test="${it.specificStudentsOnly}">
                      <span class="badge badge-neutral">Selected Students</span>
                    </c:if>
                  </div>
                  <div class="row row-wrap body-sm text-muted" style="gap: 12px;">
                    <span>By <c:out value="${it.createdByName}" /></span>
                    <span><c:out value="${it.maxScore}" /> pts</span>
                    <c:if test="${isQuizMode}">
                      <span>
                        <c:choose>
                          <c:when test="${it.revealType == 'IMMEDIATE'}">Instant Reveal</c:when>
                          <c:when test="${it.revealType == 'MANUAL'}"><c:out value="${it.answerRevealed ? 'Revealed' : 'Teacher Reveal'}" /></c:when>
                          <c:otherwise><c:out value="${it.duePassed ? 'Revealed (Due)' : 'Reveals on Due'}" /></c:otherwise>
                        </c:choose>
                      </span>
                    </c:if>
                    <c:if test="${not empty it.dueDate}">
                      <span>Due <c:out value="${it.dueDate}" /></span>
                    </c:if>
                    <span><c:out value="${it.responseCount}" /> response(s)</span>
                  </div>
                </div>
                <span class="material-symbols-outlined text-muted">chevron_right</span>
              </a>
            </c:forEach>
          </section>
        </c:if>

      </div>
    </main>
  </div>

  <script>
    function reindexQuizOptions(containerId) {
      var container = document.getElementById(containerId);
      if (!container) return;
      var rows = container.querySelectorAll('.quiz-option-row');
      rows.forEach(function(row, idx) {
        var radio = row.querySelector('input[type="radio"]');
        var input = row.querySelector('input[name="options"]');
        if (radio) radio.value = String(idx);
        if (input) input.placeholder = 'Option ' + (idx + 1);
      });
    }

    function addQuizOptionRow(containerId) {
      var container = document.getElementById(containerId);
      if (!container) return;
      var count = container.querySelectorAll('.quiz-option-row').length;
      var row = document.createElement('div');
      row.className = 'row quiz-option-row';
      row.style.gap = '10px';
      row.style.alignItems = 'center';
      row.innerHTML =
        '<label class="row" style="gap: 4px; cursor: pointer; white-space: nowrap;" title="Mark as right answer">' +
          '<input type="radio" name="correctOptionIndex" value="' + count + '" required />' +
          '<span class="label-sm text-secondary" style="font-weight: 700;">Right</span>' +
        '</label>' +
        '<input type="text" name="options" class="form-input" required placeholder="Option ' + (count + 1) + '" />' +
        '<button type="button" class="btn-icon" onclick="removeQuizOptionRow(this, \'' + containerId + '\')" title="Remove option">' +
          '<span class="material-symbols-outlined icon-sm">close</span>' +
        '</button>';
      container.appendChild(row);
    }

    function removeQuizOptionRow(btn, containerId) {
      var container = document.getElementById(containerId);
      if (!container) return;
      var rows = container.querySelectorAll('.quiz-option-row');
      if (rows.length <= 2) {
        alert('A quiz must have at least 2 options.');
        return;
      }
      var row = btn.closest('.quiz-option-row');
      if (row) row.remove();
      reindexQuizOptions(containerId);
      if (!container.querySelector('input[type="radio"]:checked')) {
        var firstRadio = container.querySelector('input[type="radio"]');
        if (firstRadio) firstRadio.checked = true;
      }
    }

    function toggleDueRequiredForReveal(selectEl, dueInputId, markId) {
      var dueInput = document.getElementById(dueInputId);
      var mark = document.getElementById(markId);
      var isAfterDue = selectEl && selectEl.value === 'AFTER_DUE';
      if (dueInput) dueInput.required = isAfterDue;
      if (mark) mark.classList.toggle('is-hidden', !isAfterDue);
    }

    (function() {
      var search = document.getElementById('classworkSearchInput');
      if (search) {
        search.addEventListener('input', function() {
          var q = search.value.trim().toLowerCase();
          document.querySelectorAll('.classwork-list-card').forEach(function(card) {
            var txt = (card.getAttribute('data-search-text') || '').toLowerCase();
            card.style.display = (!q || txt.indexOf(q) !== -1) ? '' : 'none';
          });
        });
      }
    })();
  </script>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

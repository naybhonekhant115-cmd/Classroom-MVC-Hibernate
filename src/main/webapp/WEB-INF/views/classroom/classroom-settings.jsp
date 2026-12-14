<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Classroom Settings" scope="request" />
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

        <c:set var="isClassroomOwner" value="${not empty sessionScope.currentUser && sessionScope.currentUser.id == classroom.ownerId}" />
        <div class="grid-12">
          <div class="col-8 stack-lg">
            <c:choose>
              <c:when test="${isClassroomOwner}">
                <!-- General Details Form -->
                <form class="card stack-md" method="post" enctype="multipart/form-data" action="<c:url value='/classrooms/${clsId}/settings' />">
                  <h2 class="title-lg row">
                    <span class="material-symbols-outlined text-primary">tune</span>
                    <span>Classroom Details &amp; Background Photo</span>
                  </h2>
                  <div class="form-group">
                    <label class="form-label" for="clsCoverFileInput">Classroom Background Cover Photo</label>
                    <c:if test="${not empty classroom.coverPhoto}">
                      <div class="course-thumb" style="height: 120px; border-radius: var(--radius-md); margin-bottom: 6px;">
                        <img src="<c:url value='${classroom.coverPhoto}' />" alt="Current Classroom Cover" />
                      </div>
                      <label class="row body-sm text-error" style="cursor: pointer; margin-bottom: 6px; gap: 6px;">
                        <input type="checkbox" name="removeCoverPhoto" value="true" />
                        <span>Remove current background photo</span>
                      </label>
                    </c:if>
                    <input id="clsCoverFileInput" class="form-input" name="coverFile" type="file" accept="image/*" />
                    <span class="body-sm text-muted">Choose an image file to update the classroom header background and directory card thumbnail.</span>
                  </div>
                  <div class="form-group">
                    <label class="form-label" for="clsNameInput">Classroom Name <span class="text-error">*</span></label>
                    <input id="clsNameInput" class="form-input" name="className" type="text" required value="<c:out value='${classroom.className}' />" />
                  </div>
                  <div class="grid-2">
                    <div class="form-group">
                      <label class="form-label" for="clsCategorySelect">Subject Category</label>
                      <select id="clsCategorySelect" name="category" class="form-select">
                        <c:choose>
                          <c:when test="${not empty categories}">
                            <c:forEach var="cat" items="${categories}">
                              <option value="<c:out value='${cat.name}' />" ${classroom.category == cat.name ? 'selected' : ''}><c:out value="${cat.name}" /></option>
                            </c:forEach>
                          </c:when>
                          <c:otherwise>
                            <option value="Programming" ${classroom.category == 'Programming' ? 'selected' : ''}>Programming</option>
                            <option value="Design" ${classroom.category == 'Design' ? 'selected' : ''}>Design</option>
                            <option value="Business" ${classroom.category == 'Business' ? 'selected' : ''}>Business</option>
                            <option value="Math" ${classroom.category == 'Math' ? 'selected' : ''}>Math</option>
                            <option value="Languages" ${classroom.category == 'Languages' ? 'selected' : ''}>Languages</option>
                          </c:otherwise>
                        </c:choose>
                      </select>
                    </div>
                    <div class="form-group">
                      <label class="form-label" for="clsVisibilitySelect">Directory Visibility</label>
                      <select id="clsVisibilitySelect" name="visibility" class="form-select">
                        <option value="PUBLIC" ${classroom.visibility != 'PRIVATE' ? 'selected' : ''}>Public (Listed in Explore Classrooms)</option>
                        <option value="PRIVATE" ${classroom.visibility == 'PRIVATE' ? 'selected' : ''}>Private (Invite Link &amp; Code Only)</option>
                      </select>
                    </div>
                  </div>
                  <div class="form-group">
                    <label class="form-label" for="clsDescInput">Description</label>
                    <textarea id="clsDescInput" class="form-textarea" name="description" rows="4"><c:out value="${classroom.description}" /></textarea>
                  </div>

                  <div class="card-soft stack-md">
                    <div class="row-between">
                      <strong class="title-md row"><span class="material-symbols-outlined icon-sm text-primary">payments</span> Enrollment Pricing &amp; Tuition (MMK)</strong>
                      <c:choose>
                        <c:when test="${classroom.pricingType == 'PAID' && classroom.tuitionFee > 0}">
                          <span class="badge badge-primary"><fmt:formatNumber value="${classroom.tuitionFee}" type="number" groupingUsed="true" /> MMK</span>
                        </c:when>
                        <c:otherwise>
                          <span class="badge badge-secondary">Free Enrollment</span>
                        </c:otherwise>
                      </c:choose>
                    </div>
                    <div class="grid-2">
                      <div class="form-group">
                        <label class="form-label" for="clsPricingTypeSelect">Pricing Model</label>
                        <select id="clsPricingTypeSelect" name="pricingType" class="form-select">
                          <option value="FREE" ${classroom.pricingType != 'PAID' ? 'selected' : ''}>Free (0 MMK)</option>
                          <option value="PAID" ${classroom.pricingType == 'PAID' ? 'selected' : ''}>Paid Tuition (MMK)</option>
                        </select>
                      </div>
                      <div class="form-group">
                        <label class="form-label" for="clsTuitionFeeInput">Tuition Fee (MMK)</label>
                        <div class="row">
                          <input id="clsTuitionFeeInput" name="tuitionFee" class="form-input mono" type="number" min="0" step="500"
                                 value="<c:out value='${not empty classroom.tuitionFee && classroom.tuitionFee > 0 ? classroom.tuitionFee : 50000}' />" />
                          <span class="badge badge-neutral mono">MMK</span>
                        </div>
                      </div>
                    </div>
                    <span class="body-sm text-muted">When set to Paid, new students must complete payment in MMK via KBZPay, WavePay, AYA Pay, or Card before joining.</span>
                  </div>

                  <!-- Enrollment Prerequisite Requirement Toggle (On / Off) -->
                  <div class="card-soft stack-md">
                    <div class="row-between">
                      <div class="stack-xs">
                        <strong class="title-md row"><span class="material-symbols-outlined icon-sm text-primary">verified_user</span> Enrollment Prerequisite Requirement</strong>
                        <span class="body-sm text-muted">Require new students to submit proof (file or text) for Owner Teacher approval before enrollment.</span>
                      </div>
                      <label class="switch" title="Toggle enrollment requirement">
                        <input id="settingsRequirementToggle" type="checkbox" name="requirementEnabled" value="true" ${classroom.requirementEnabled ? 'checked' : ''} />
                        <span class="switch-slider"></span>
                      </label>
                    </div>
                    <div id="settingsRequirementDescGroup" class="form-group ${classroom.requirementEnabled ? '' : 'is-hidden'}">
                      <label class="form-label" for="settingsReqDescInput">Requirement Instructions</label>
                      <textarea id="settingsReqDescInput" name="requirementDescription" class="form-textarea" rows="3" placeholder="Describe what proof students must submit to join..."><c:out value="${classroom.requirementDescription}" /></textarea>
                    </div>
                  </div>

                  <!-- Optional Enrollment Limit Toggle (On / Off) -->
                  <div class="card-soft stack-md">
                    <div class="row-between">
                      <div class="stack-xs">
                        <strong class="title-md row"><span class="material-symbols-outlined icon-sm text-primary">group_add</span> Optional Enrollment Limit</strong>
                        <span class="body-sm text-muted">Prevent too many students from joining by capping total enrollment seats.</span>
                      </div>
                      <label class="switch" title="Toggle enrollment seat limit">
                        <input id="settingsEnrollLimitToggle" type="checkbox" name="enrollLimitEnabled" value="true" ${classroom.enrollLimitEnabled ? 'checked' : ''}
                               onchange="document.getElementById('settingsEnrollLimitGroup').classList.toggle('is-hidden', !this.checked); document.getElementById('settingsMaxStudentsInput').required = this.checked;" />
                        <span class="switch-slider"></span>
                      </label>
                    </div>
                    <div id="settingsEnrollLimitGroup" class="form-group ${classroom.enrollLimitEnabled ? '' : 'is-hidden'}">
                      <label class="form-label" for="settingsMaxStudentsInput">Maximum Students Allowed</label>
                      <input id="settingsMaxStudentsInput" name="maxStudents" class="form-input mono" type="number" min="1" max="10000"
                             value="<c:out value='${not empty classroom.maxStudents ? classroom.maxStudents : 30}' />" />
                    </div>
                  </div>

                  <!-- Optional Enrollment Duration & FOMO Countdown Toggle (On / Off) -->
                  <div class="card-soft stack-md">
                    <div class="row-between">
                      <div class="stack-xs">
                        <strong class="title-md row"><span class="material-symbols-outlined icon-sm text-tertiary">timer</span> Optional Enrollment Duration &amp; Countdown Alert</strong>
                        <span class="body-sm text-muted">Display a live FOMO countdown timer and stop new enrollments after the deadline.</span>
                      </div>
                      <label class="switch" title="Toggle enrollment duration countdown">
                        <input id="settingsEnrollDurationToggle" type="checkbox" name="enrollDurationEnabled" value="true" ${classroom.enrollDurationEnabled ? 'checked' : ''}
                               onchange="document.getElementById('settingsEnrollDurationGroup').classList.toggle('is-hidden', !this.checked); document.getElementById('settingsEnrollDeadlineInput').required = this.checked;" />
                        <span class="switch-slider"></span>
                      </label>
                    </div>
                    <div id="settingsEnrollDurationGroup" class="stack-sm ${classroom.enrollDurationEnabled ? '' : 'is-hidden'}">
                      <div class="form-group">
                        <label class="form-label" for="settingsEnrollDeadlineInput">Enrollment Closes At</label>
                        <input id="settingsEnrollDeadlineInput" name="enrollDeadlineStr" class="form-input mono" type="datetime-local" data-future-only="true"
                               value="<c:out value='${classroom.enrollDeadlineIso}' />" />
                      </div>
                      <div class="row row-wrap" style="gap: 6px;">
                        <span class="body-sm text-muted">Quick duration:</span>
                        <button type="button" class="btn btn-tonal btn-sm" data-deadline-preset="24" data-deadline-target="settingsEnrollDeadlineInput">+24 Hours</button>
                        <button type="button" class="btn btn-tonal btn-sm" data-deadline-preset="72" data-deadline-target="settingsEnrollDeadlineInput">+3 Days</button>
                        <button type="button" class="btn btn-tonal btn-sm" data-deadline-preset="168" data-deadline-target="settingsEnrollDeadlineInput">+7 Days</button>
                        <button type="button" class="btn btn-tonal btn-sm" data-deadline-preset="336" data-deadline-target="settingsEnrollDeadlineInput">+14 Days</button>
                      </div>
                    </div>
                  </div>

                  <div class="row" style="justify-content: flex-end;">
                    <button class="btn btn-primary" type="submit">
                      <span class="material-symbols-outlined icon-sm">save</span>
                      <span>Save Changes</span>
                    </button>
                  </div>
                </form>

                <!-- Class Invite Code Management -->
                <form class="card stack-md" method="post" action="<c:url value='/classrooms/${clsId}/regenerate-code' />">
                  <input type="hidden" name="redirect" value="settings" />
                  <div class="row-between">
                    <h2 class="title-lg row">
                      <span class="material-symbols-outlined text-primary">vpn_key</span>
                      <span>Class Invite Code Security</span>
                    </h2>
                    <span class="badge badge-neutral mono"><c:out value="${classroom.classCode}" /></span>
                  </div>
                  <p class="body-sm text-muted">If your class code or invite link was leaked, enter a custom code below or leave it blank to randomly generate a brand new code and invite link.</p>
                  <c:if test="${not empty classroom.inviteHash}">
                    <div class="row">
                      <input class="form-input mono" style="font-size: 12px;" type="text" readonly value="<c:out value='${inviteUrl}' />" onclick="this.select();" />
                      <button class="btn btn-tonal btn-sm" type="button" data-copy="<c:out value='${inviteUrl}' />" style="flex-shrink: 0;">
                        <span class="material-symbols-outlined icon-xs">link</span>
                        <span>Copy Invite Link</span>
                      </button>
                    </div>
                  </c:if>
                  <div class="row">
                    <input class="form-input mono" name="newCode" type="text" placeholder="Enter custom code (e.g. JAVA2026) or leave empty for random" maxlength="20" />
                    <button class="btn btn-secondary" type="submit" style="flex-shrink: 0;">
                      <span class="material-symbols-outlined icon-sm">sync</span>
                      <span>Update / Reset Code</span>
                    </button>
                  </div>
                </form>
              </c:when>

              <c:otherwise>
                <div class="card stack-sm">
                  <h2 class="title-lg">Classroom Settings</h2>
                  <p class="body-md text-muted">Only the classroom owner can modify classroom settings.</p>
                </div>
              </c:otherwise>
            </c:choose>
          </div>

          <aside class="col-4 stack-lg">
            <section class="card stack-md">
              <h2 class="title-md row"><span class="material-symbols-outlined text-tertiary">archive</span> Archive Status</h2>
              <c:choose>
                <c:when test="${classroom.archived}">
                  <p class="body-sm text-muted">This classroom is currently archived and hidden from active lists and new joins.</p>
                  <c:if test="${isClassroomOwner}">
                    <form method="post" action="<c:url value='/classrooms/${clsId}/restore' />" style="margin:0;">
                      <button class="btn btn-primary btn-block" type="submit">
                        <span class="material-symbols-outlined icon-sm">unarchive</span>
                        <span>Restore Classroom</span>
                      </button>
                    </form>
                  </c:if>
                </c:when>
                <c:otherwise>
                  <p class="body-sm text-muted">Archiving moves this classroom out of your active list into your Archive without losing any posts, materials, or grades.</p>
                  <c:if test="${isClassroomOwner}">
                    <form method="post" action="<c:url value='/classrooms/${clsId}/archive' />" style="margin:0;" onsubmit="return confirm('Archive this classroom?');">
                      <button class="btn btn-tonal btn-block" type="submit">
                        <span class="material-symbols-outlined icon-sm">archive</span>
                        <span>Archive Classroom</span>
                      </button>
                    </form>
                  </c:if>
                </c:otherwise>
              </c:choose>
            </section>
          </aside>
        </div>
      </div>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Create New Classroom" scope="request" />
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

    <main class="app-main" style="padding-bottom: 96px;">
      <form class="page-container" method="post" enctype="multipart/form-data" action="<c:url value='/classrooms/create' />">
        <!-- Top Breadcrumb Row -->
        <div class="row-between row-wrap">
          <nav class="breadcrumbs">
            <a href="<c:url value='/explore' />" class="row"><span class="material-symbols-outlined icon-sm">arrow_back</span> Explore Classrooms</a>
            <span>/</span>
            <span class="breadcrumbs-current">Create New Classroom</span>
          </nav>
        </div>

        <!-- Title -->
        <div>
          <h1 class="headline-lg">Create a New Classroom</h1>
          <p class="body-md text-muted">Configure your curriculum space, set access permissions, and launch your learning cohort.</p>
        </div>

        <!-- 2-Column Workspace -->
        <div class="grid-12">
          <!-- Left Form Sections (8 Cols) -->
          <div class="col-8 stack-lg">
            <!-- Section 1: Classroom Identity -->
            <section class="card stack-md">
              <div class="row-between">
                <h2 class="title-lg row"><span class="material-symbols-outlined text-primary">badge</span> Classroom Identity &amp; Details</h2>
                <span class="badge badge-neutral">Required</span>
              </div>

              <div class="form-group">
                <div class="row-between">
                  <label class="form-label" for="classroom-title">Classroom Name</label>
                  <span id="title-char-counter" class="label-sm text-muted">0 / 80</span>
                </div>
                <input id="classroom-title" name="className" class="form-input" type="text" maxlength="80" required
                       value="<c:out value='${classroomModel.className}' />"
                       placeholder="e.g. Full-Stack Systems Design" />
                <span class="body-sm text-muted">A succinct, descriptive name helps students discover your cohort across search &amp; feeds.</span>
              </div>

              <div class="grid-2">
                <div class="form-group">
                  <label class="form-label" for="category-select">Subject Category</label>
                  <select id="category-select" name="category" class="form-select">
                    <c:choose>
                      <c:when test="${not empty categories}">
                        <c:forEach var="cat" items="${categories}">
                          <option value="<c:out value='${cat.name}' />"><c:out value="${cat.name}" /></option>
                        </c:forEach>
                      </c:when>
                      <c:otherwise>
                        <option value="Programming" selected>Programming</option>
                        <option value="Design">Design</option>
                        <option value="Business">Business</option>
                        <option value="Math">Math</option>
                        <option value="Languages">Languages</option>
                      </c:otherwise>
                    </c:choose>
                  </select>
                </div>

                <div class="form-group">
                  <label class="form-label" for="competency-select">Target Competency</label>
                  <select id="competency-select" name="level" class="form-select">
                    <option value="BEGINNER" selected>Beginner</option>
                    <option value="INTERMEDIATE">Intermediate</option>
                    <option value="ADVANCED">Advanced</option>
                  </select>
                </div>
              </div>

              <div class="form-group">
                <label class="form-label" for="desc-textarea">Cohort Overview &amp; Learning Objectives</label>
                <textarea id="desc-textarea" class="form-textarea" name="description" rows="4" required placeholder="Describe what students will learn, prerequisites, and course structure..."><c:out value="${classroomModel.description}" /></textarea>
              </div>

              <div class="form-group">
                <label class="form-label" for="cover-file-input">Classroom Background Cover Photo (Optional)</label>
                <input id="cover-file-input" name="coverFile" class="form-input" type="file" accept="image/*" />
                <span class="body-sm text-muted">Upload a banner image to personalize your classroom header and Explore directory card.</span>
              </div>

              <!-- Enrollment Prerequisite Requirement Toggle (On / Off) -->
              <div class="card-soft stack-md">
                <div class="row-between">
                  <div class="stack-xs">
                    <strong class="title-md row"><span class="material-symbols-outlined icon-sm text-primary">verified_user</span> Enrollment Prerequisite Requirement</strong>
                    <span class="body-sm text-muted">When turned ON, students must upload a file or write proof for your approval before joining.</span>
                  </div>
                  <label class="switch" title="Toggle enrollment requirement">
                    <input id="createRequirementToggle" type="checkbox" name="requirementEnabled" value="true" />
                    <span class="switch-slider"></span>
                  </label>
                </div>
                <div id="createRequirementDescGroup" class="form-group is-hidden">
                  <label class="form-label" for="req-desc-textarea">Requirement Instructions <span class="text-error">*</span></label>
                  <textarea id="req-desc-textarea" name="requirementDescription" class="form-textarea" rows="3" placeholder="Describe what proof students must provide (e.g. Prior programming certificate, GitHub link, or portfolio PDF)..."></textarea>
                </div>
              </div>

              <!-- Optional Enrollment Seat Limit Toggle (On / Off) -->
              <div class="card-soft stack-md">
                <div class="row-between">
                  <div class="stack-xs">
                    <strong class="title-md row"><span class="material-symbols-outlined icon-sm text-primary">group_add</span> Optional Enrollment Limit</strong>
                    <span class="body-sm text-muted">Cap the maximum number of students who can join (great for keeping free classes manageable).</span>
                  </div>
                  <label class="switch" title="Toggle enrollment seat limit">
                    <input id="createEnrollLimitToggle" type="checkbox" name="enrollLimitEnabled" value="true"
                           onchange="document.getElementById('createEnrollLimitGroup').classList.toggle('is-hidden', !this.checked); document.getElementById('createMaxStudentsInput').required = this.checked;" />
                    <span class="switch-slider"></span>
                  </label>
                </div>
                <div id="createEnrollLimitGroup" class="form-group is-hidden">
                  <label class="form-label" for="createMaxStudentsInput">Maximum Students Allowed <span class="text-error">*</span></label>
                  <input id="createMaxStudentsInput" name="maxStudents" class="form-input mono" type="number" min="1" max="10000" value="30" placeholder="e.g. 30" />
                  <span class="body-sm text-muted">Once this number of students enroll, new registrations will automatically close.</span>
                </div>
              </div>

              <!-- Optional Enrollment Duration & Live FOMO Countdown Toggle (On / Off) -->
              <div class="card-soft stack-md">
                <div class="row-between">
                  <div class="stack-xs">
                    <strong class="title-md row"><span class="material-symbols-outlined icon-sm text-tertiary">timer</span> Optional Enrollment Duration &amp; Countdown Alert</strong>
                    <span class="body-sm text-muted">Set an enrollment deadline to display a live FOMO countdown timer on Explore &amp; Overview pages.</span>
                  </div>
                  <label class="switch" title="Toggle enrollment duration countdown">
                    <input id="createEnrollDurationToggle" type="checkbox" name="enrollDurationEnabled" value="true"
                           onchange="document.getElementById('createEnrollDurationGroup').classList.toggle('is-hidden', !this.checked); document.getElementById('createEnrollDeadlineInput').required = this.checked;" />
                    <span class="switch-slider"></span>
                  </label>
                </div>
                <div id="createEnrollDurationGroup" class="stack-sm is-hidden">
                  <div class="form-group">
                    <label class="form-label" for="createEnrollDeadlineInput">Enrollment Closes At <span class="text-error">*</span></label>
                    <input id="createEnrollDeadlineInput" name="enrollDeadlineStr" class="form-input mono" type="datetime-local" data-future-only="true" />
                  </div>
                  <div class="row row-wrap" style="gap: 6px;">
                    <span class="body-sm text-muted">Quick duration:</span>
                    <button type="button" class="btn btn-tonal btn-sm" data-deadline-preset="24" data-deadline-target="createEnrollDeadlineInput">+24 Hours</button>
                    <button type="button" class="btn btn-tonal btn-sm" data-deadline-preset="72" data-deadline-target="createEnrollDeadlineInput">+3 Days</button>
                    <button type="button" class="btn btn-tonal btn-sm" data-deadline-preset="168" data-deadline-target="createEnrollDeadlineInput">+7 Days</button>
                    <button type="button" class="btn btn-tonal btn-sm" data-deadline-preset="336" data-deadline-target="createEnrollDeadlineInput">+14 Days</button>
                  </div>
                </div>
              </div>
            </section>

            <!-- Section 2: Access & Security -->
            <section class="card stack-md">
              <h2 class="title-lg row"><span class="material-symbols-outlined text-primary">vpn_key</span> Access &amp; Security Permissions</h2>

              <div class="grid-2">
                <label class="option-card is-selected">
                  <input type="radio" name="visibility" value="PUBLIC" checked />
                  <div class="stack-xs">
                    <strong class="title-md row">Public Classroom <span class="material-symbols-outlined icon-sm text-secondary">public</span></strong>
                    <span class="body-sm text-muted">Discoverable in the Global Classroom search index. Anyone can view preview curriculum.</span>
                  </div>
                </label>

                <label class="option-card">
                  <input type="radio" name="visibility" value="PRIVATE" />
                  <div class="stack-xs">
                    <strong class="title-md row">Private &amp; Invite Only <span class="material-symbols-outlined icon-sm text-muted">lock</span></strong>
                    <span class="body-sm text-muted">Hidden from public directory. Enrolled only via unique class code or invite link.</span>
                  </div>
                </label>
              </div>

              <div class="card-soft stack-md">
                <div class="row-between row-wrap">
                  <div>
                    <strong class="label-md">Editable / Regeneratable Class Code</strong>
                    <p class="body-sm text-muted">Customize the 6-12 character code or click Regenerate to rotate it at any time.</p>
                  </div>
                  <div class="row">
                    <input
                      id="createClassCodeInput"
                      name="classCode"
                      type="text"
                      minlength="6"
                      maxlength="12"
                      class="form-input mono text-primary text-bold"
                      style="width: 140px; padding: 6px 10px; text-transform: uppercase;"
                      value="<c:out value='${classroomModel.classCode}' />"
                    />
                    <button id="regenCreateCodeBtn" class="btn btn-secondary btn-sm" type="button" title="Generate new random code">
                      <span class="material-symbols-outlined icon-xs">sync</span> Regenerate
                    </button>
                    <button id="copyCreateCodeBtn" class="btn btn-secondary btn-sm" type="button" data-copy="<c:out value='${classroomModel.classCode}' />">
                      <span class="material-symbols-outlined icon-xs">content_copy</span> Copy
                    </button>
                  </div>
                </div>
              </div>
            </section>

            <!-- Section 3: Pricing & Tuition (MMK) -->
            <section class="card stack-md">
              <div class="row-between">
                <h2 class="title-lg row"><span class="material-symbols-outlined text-primary">monetization_on</span> Enrollment Pricing (MMK)</h2>
                <span class="badge badge-neutral">Currency: MMK</span>
              </div>

              <div class="grid-2">
                <label class="option-card is-selected" id="pricingFreeCard">
                  <input type="radio" name="pricingType" value="FREE" checked />
                  <div class="stack-xs">
                    <strong class="title-md row">Free Classroom <span class="material-symbols-outlined icon-sm text-secondary">volunteer_activism</span></strong>
                    <span class="body-sm text-muted">Students can join and access all materials, announcements, and assignments at 0 MMK.</span>
                  </div>
                </label>

                <label class="option-card" id="pricingPaidCard">
                  <input type="radio" name="pricingType" value="PAID" />
                  <div class="stack-xs">
                    <strong class="title-md row">Paid Classroom (MMK) <span class="material-symbols-outlined icon-sm text-primary">payments</span></strong>
                    <span class="body-sm text-muted">Require a one-time tuition payment in Myanmar Kyat (MMK) before students enroll.</span>
                  </div>
                </label>
              </div>

              <div id="tuitionFeeGroup" class="card-soft stack-sm is-hidden">
                <div class="form-group">
                  <label class="form-label" for="fee-input">Enrollment Tuition Fee (MMK) <span class="text-error">*</span></label>
                  <div class="row">
                    <input id="fee-input" name="tuitionFee" class="form-input mono" type="number" min="0" step="500" value="50000" placeholder="e.g. 50000" />
                    <span class="badge badge-neutral mono">MMK</span>
                  </div>
                  <span class="body-sm text-muted">Accepted via KBZPay, WavePay, AYA Pay, or Card at student checkout.</span>
                </div>
              </div>
            </section>
          </div>

          <!-- Right Sticky Live Preview (4 Cols) -->
          <aside class="col-4 sticky-panel stack-md">
            <div class="row-between">
              <span class="title-md row"><span class="material-symbols-outlined text-primary">visibility</span> Live Explorer Card</span>
              <span class="badge badge-secondary">Real-time sync</span>
            </div>

            <article class="course-card">
              <div id="preview-thumb" class="course-thumb course-thumb-indigo">
                <img id="preview-cover-img" class="is-hidden" alt="Cover preview" />
                <span id="preview-thumb-icon" class="material-symbols-outlined course-thumb-icon">hub</span>
                <span id="preview-category" class="badge badge-glass course-thumb-tl">Programming</span>
                <span id="preview-price-badge" class="badge badge-secondary-solid course-thumb-tr">Free</span>
              </div>
              <div class="course-card-body">
                <div class="stack-xs">
                  <span class="label-md row">
                    <span class="material-symbols-outlined icon-sm icon-filled text-star">star</span>
                    <strong>New Cohort</strong> <span class="text-muted">&bull; 0 Enrolled</span>
                  </span>
                  <h3 id="preview-title" class="title-lg line-clamp-2">Untitled Classroom</h3>
                  <p class="body-sm text-muted">Instructor: <c:out value="${not empty sessionScope.currentUser.userName ? sessionScope.currentUser.userName : 'Instructor'}" /></p>
                </div>
                <span id="preview-cta-btn" class="btn btn-primary btn-block" style="pointer-events: none;">View &amp; Enroll</span>
              </div>
            </article>
          </aside>
        </div>

        <!-- Sticky Bottom Submit Bar -->
        <div class="sticky-action-bar">
          <a class="btn btn-ghost" href="<c:url value='/classrooms/my' />">Cancel</a>
          <div class="row">
            <button class="btn btn-secondary" type="submit" name="action" value="DRAFT">Save as Draft</button>
            <button class="btn btn-primary btn-lg" type="submit" name="action" value="PUBLISH">
              <span>Create &amp; Continue</span>
              <span class="material-symbols-outlined icon-sm">arrow_forward</span>
            </button>
          </div>
        </div>
      </form>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

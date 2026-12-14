<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="${user.banned ? 'Profile' : user.userName.concat(' - Profile')}" scope="request" />
<c:set var="activeNav" value="profile" scope="request" />
<c:set var="uName" value="${user.userName}" />
<c:set var="uEmail" value="${user.email}" />
<c:set var="uRole" value="${user.role}" />
<c:set var="uPhoto" value="${user.profilePhoto}" />
<c:set var="uCover" value="${user.coverPhoto}" />
<c:set var="uBio" value="${user.bio}" />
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

        <c:choose>
          <c:when test="${user.banned}">
            <section class="card stack-sm" style="text-align: center; padding: 48px 24px;">
              <span class="material-symbols-outlined text-error" style="font-size: 40px;">gavel</span>
              <p class="title-lg">User is banned by platform</p>
            </section>
          </c:when>
          <c:otherwise>
        <div class="grid-12">
          <!-- Main Left Column (8 Cols) -->
          <div class="col-8 stack-lg">
            <!-- 1. LinkedIn-Style Profile Header Card (No inline forms; individual popup edit triggers) -->
            <section class="card card-flush">
              <div class="profile-banner" style="${not empty uCover ? 'background-image: url(\''.concat(pageContext.request.contextPath).concat(uCover).concat('\'); background-size: cover; background-position: center;') : ''}">
                <c:if test="${isOwnProfile}">
                  <div class="row" style="gap: 8px;">
                    <button class="btn btn-secondary btn-sm" type="button" data-open-modal="editCoverModal">
                      <span class="material-symbols-outlined icon-xs">wallpaper</span>
                      <span><c:out value="${not empty uCover ? 'Change Cover' : 'Add Cover'}" /></span>
                    </button>
                    <button class="btn btn-secondary btn-sm" type="button" data-open-modal="editPhotoModal">
                      <span class="material-symbols-outlined icon-xs">photo_camera</span>
                      <span>Change Photo</span>
                    </button>
                  </div>
                </c:if>
              </div>

              <div style="padding: 0 var(--space-lg) var(--space-lg);">
                <div class="profile-avatar-row">
                  <div class="profile-avatar-ring" style="position: relative;">
                    <span class="avatar avatar-xl avatar-indigo">
                      <c:choose>
                        <c:when test="${not empty uPhoto}">
                          <img src="<c:url value='${uPhoto}' />" alt="<c:out value='${uName}' />" />
                        </c:when>
                        <c:otherwise>
                          <c:out value="${not empty uName ? uName.substring(0, 1).toUpperCase() : 'U'}" />
                        </c:otherwise>
                      </c:choose>
                    </span>
                  </div>

                  <div class="row row-wrap">
                    <c:choose>
                      <c:when test="${isOwnProfile}">
                        <button class="btn btn-secondary btn-sm" type="button" data-open-modal="changePasswordModal">
                          <span class="material-symbols-outlined icon-xs">lock</span>
                          <span>Change Password</span>
                        </button>
                      </c:when>
                      <c:when test="${not empty sessionScope.currentUser}">
                        <a class="btn btn-primary btn-sm" href="<c:url value='/messages?userId=${user.id}' />">
                          <span class="material-symbols-outlined icon-xs">chat</span>
                          <span>Message <c:out value="${uName}" /></span>
                        </a>
                      </c:when>
                    </c:choose>
                  </div>
                </div>

                <!-- Name + Individual Popup Edit Button -->
                <div class="stack-sm">
                  <div class="row row-wrap">
                    <h1 class="headline-lg"><c:out value="${uName}" /></h1>
                    <span class="material-symbols-outlined icon-filled text-primary" title="Verified Account">verified</span>
                    <span class="badge badge-primary"><c:out value="${uRole}" /></span>
                    <c:if test="${isOwnProfile}">
                      <button class="btn-icon" type="button" data-open-modal="editNameModal" title="Edit Name">
                        <span class="material-symbols-outlined icon-sm">edit</span>
                      </button>
                    </c:if>
                  </div>

                  <!-- Email + Individual Popup Edit Button -->
                  <div class="row row-wrap body-sm text-subtle">
                    <span class="row">
                      <span class="material-symbols-outlined icon-xs">mail</span>
                      <span><c:out value="${uEmail}" /></span>
                    </span>
                    <c:if test="${isOwnProfile}">
                      <button class="label-sm text-primary" type="button" data-open-modal="editEmailModal" style="background:none;border:none;cursor:pointer;">
                        Edit Email
                      </button>
                    </c:if>
                    <span>&bull;</span>
                    <span>Joined <c:out value="${user.createdAt}" /></span>
                  </div>
                </div>
              </div>
            </section>

            <!-- 2. About / Bio Section (Individual Popup Edit Modal) -->
            <section class="card stack-sm">
              <div class="row-between">
                <h2 class="title-lg">About</h2>
                <c:if test="${isOwnProfile}">
                  <button class="btn btn-tonal btn-sm" type="button" data-open-modal="editBioModal">
                    <span class="material-symbols-outlined icon-xs">edit</span>
                    <span><c:out value="${not empty uBio ? 'Edit Bio' : 'Add Bio'}" /></span>
                  </button>
                </c:if>
              </div>
              <c:choose>
                <c:when test="${not empty uBio}">
                  <p class="body-md text-muted"><c:out value="${uBio}" /></p>
                </c:when>
                <c:otherwise>
                  <p class="body-sm text-subtle">No bio added yet.</p>
                </c:otherwise>
              </c:choose>
            </section>

            <!-- 3. Earned Badges & Course Certificates (Completed Courses Showcase) -->
            <section class="card stack-md">
              <div class="row-between row-wrap">
                <div>
                  <h2 class="title-lg row">
                    <span class="material-symbols-outlined text-primary">workspace_premium</span>
                    <span>Completed Courses, Badges &amp; Certificates (<c:out value="${not empty completedCertificates ? completedCertificates.size() : 0}" />)</span>
                  </h2>
                  <p class="body-sm text-muted">Courses completed and certified after submitting all assignments.</p>
                </div>
              </div>

              <c:choose>
                <c:when test="${not empty completedCertificates}">
                  <div class="stack-sm">
                    <c:forEach var="cert" items="${completedCertificates}">
                      <article class="card-soft row-between row-wrap">
                        <div class="row-md" style="align-items: flex-start;">
                          <span class="material-symbols-outlined text-primary" style="font-size: 36px;">workspace_premium</span>
                          <div class="stack-xs">
                            <strong class="title-lg"><c:out value="${cert.classroomName}" /></strong>
                            <div class="row row-wrap">
                              <span class="badge badge-primary">
                                <span class="material-symbols-outlined icon-xs">military_tech</span>
                                <c:out value="${cert.badgeTitle}" />
                              </span>
                              <c:if test="${isOwnProfile}">
                                <span class="badge ${cert.certificatePublic ? 'badge-secondary' : 'badge-neutral'}">
                                  <span class="material-symbols-outlined icon-xs"><c:out value="${cert.certificatePublic ? 'public' : 'lock'}" /></span>
                                  <span><c:out value="${cert.certificatePublic ? 'Public' : 'Private'}" /></span>
                                </span>
                              </c:if>
                            </div>
                            <span class="body-sm text-muted">
                              Certified by Instructor <strong><c:out value="${cert.ownerName}" /></strong> &bull; Score: <strong><c:out value="${cert.earnedMark}" /> / <c:out value="${cert.totalMark}" /> pts</strong>
                            </span>
                            <span class="body-sm text-subtle">
                              Credential ID: <span class="mono"><c:out value="${cert.certificateCode}" /></span> &bull; Completed <c:out value="${cert.completedAt}" />
                            </span>
                          </div>
                        </div>
                        <div class="row row-wrap" style="gap: 8px;">
                          <c:if test="${isOwnProfile}">
                            <form method="post" action="<c:url value='/profile/certificates/${cert.id}/visibility' />" style="margin:0;">
                              <input type="hidden" name="isPublic" value="${cert.certificatePublic ? 'false' : 'true'}" />
                              <button class="btn btn-tonal btn-sm" type="submit" title="Toggle certificate visibility">
                                <span class="material-symbols-outlined icon-xs"><c:out value="${cert.certificatePublic ? 'visibility_off' : 'public'}" /></span>
                                <span><c:out value="${cert.certificatePublic ? 'Make Private' : 'Make Public'}" /></span>
                              </button>
                            </form>
                          </c:if>
                          <a class="btn btn-secondary btn-sm" href="<c:url value='/certificates/${cert.certificateCode}' />">
                            <span class="material-symbols-outlined icon-xs">open_in_new</span>
                            <span>Show Certificate</span>
                          </a>
                        </div>
                      </article>
                    </c:forEach>
                  </div>
                </c:when>
                <c:otherwise>
                  <p class="body-sm text-muted">No completed course certificates yet.</p>
                </c:otherwise>
              </c:choose>
            </section>

            <!-- 4. Teaching Classrooms Section -->
            <c:if test="${not empty profileTeachingClassrooms}">
              <section class="card stack-md">
                <h2 class="title-lg row">
                  <span class="material-symbols-outlined text-secondary">co_present</span>
                  <span>Classrooms Instructed (<c:out value="${profileTeachingClassrooms.size()}" />)</span>
                </h2>
                <div class="grid-2">
                  <c:forEach var="tc" items="${profileTeachingClassrooms}">
                    <c:if test="${isOwnProfile || tc.visibility != 'PRIVATE'}">
                      <div class="card-soft stack-xs">
                        <div class="row-between">
                          <span class="badge badge-primary"><c:out value="${tc.category}" /> &bull; <c:out value="${tc.level}" /></span>
                          <c:if test="${isOwnProfile && tc.visibility == 'PRIVATE'}">
                            <span class="badge badge-neutral">Private</span>
                          </c:if>
                        </div>
                        <strong class="title-md"><c:out value="${tc.className}" /></strong>
                        <p class="body-sm text-muted line-clamp-2"><c:out value="${tc.description}" /></p>
                        <c:choose>
                          <c:when test="${isOwnProfile}">
                            <a class="label-sm text-primary" href="<c:url value='/classrooms/${tc.id}/stream' />">Open Workspace &rarr;</a>
                          </c:when>
                          <c:otherwise>
                            <a class="label-sm text-primary" href="<c:url value='/explore/classrooms/${tc.id}' />">View Classroom &rarr;</a>
                          </c:otherwise>
                        </c:choose>
                      </div>
                    </c:if>
                  </c:forEach>
                </div>
              </section>
            </c:if>

            <!-- 5. User's Public Community Posts -->
            <section class="card stack-md">
              <div class="row-between row-wrap">
                <div>
                  <h2 class="title-lg row">
                    <span class="material-symbols-outlined text-primary">forum</span>
                    <span>Community Posts (<c:out value="${not empty userCommunityPosts ? userCommunityPosts.size() : 0}" />)</span>
                  </h2>
                  <p class="body-sm text-muted">Public posts shared by <c:out value="${uName}" /> in the Community Feed.</p>
                </div>
                <a class="label-sm text-primary" href="<c:url value='/community' />">Open Community Feed &rarr;</a>
              </div>

              <c:choose>
                <c:when test="${not empty userCommunityPosts}">
                  <div class="stack-md">
                    <c:forEach var="post" items="${userCommunityPosts}">
                      <article class="card-soft stack-sm">
                        <div class="row-between row-wrap">
                          <div class="row row-wrap">
                            <c:if test="${not empty post.customTag}">
                              <c:forTokens var="ptag" items="${post.customTag}" delims=",">
                                <c:url var="profTagUrl" value="/community">
                                  <c:param name="tag" value="${ptag.trim()}" />
                                </c:url>
                                <a class="badge badge-tertiary" href="${profTagUrl}">
                                  <span class="material-symbols-outlined icon-xs">tag</span>
                                  <span><c:out value="${ptag.trim()}" /></span>
                                </a>
                              </c:forTokens>
                            </c:if>
                            <c:if test="${not empty post.taggedClassroomId && not empty post.taggedClassroomName}">
                              <a class="badge badge-secondary" href="<c:url value='/explore/classrooms/${post.taggedClassroomId}' />">
                                <span class="material-symbols-outlined icon-xs">sell</span>
                                <span><c:out value="${post.taggedClassroomName}" /></span>
                              </a>
                            </c:if>
                          </div>
                          <span class="body-sm text-subtle"><c:out value="${post.createdAt}" /></span>
                        </div>

                        <div class="stack-xs">
                          <strong class="title-md"><c:out value="${post.title}" /></strong>
                          <p class="body-sm text-muted"><c:out value="${post.content}" /></p>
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
                                  <span class="label-sm truncate"><c:out value="${pmat.fileName}" /></span>
                                  <a class="btn btn-tonal btn-sm" href="<c:url value='${pmat.fileUrl}' />" target="_blank" download="<c:out value='${pmat.fileName}' />">
                                    <span class="material-symbols-outlined icon-xs">download</span>
                                  </a>
                                </div>
                              </div>
                            </c:forEach>
                          </div>
                        </c:if>

                        <div class="row-between row-wrap" style="padding-top: 6px; border-top: 1px solid var(--color-border-subtle);">
                          <div class="row">
                            <span class="badge badge-neutral">
                              <span class="material-symbols-outlined icon-xs">arrow_upward</span>
                              <span><c:out value="${post.netScore > 0 ? '+'.concat(post.netScore) : post.netScore}" /> pts</span>
                            </span>
                            <span class="badge badge-neutral">
                              <span class="material-symbols-outlined icon-xs">chat_bubble</span>
                              <span><c:out value="${post.comments.size()}" /> comment(s)</span>
                            </span>
                          </div>
                          <c:url var="profPostUrl" value="/community">
                            <c:param name="q" value="${post.title}" />
                          </c:url>
                          <a class="label-sm text-primary" href="${profPostUrl}">View Post &rarr;</a>
                        </div>
                      </article>
                    </c:forEach>
                  </div>
                </c:when>
                <c:otherwise>
                  <p class="body-sm text-muted">No public community posts yet.</p>
                </c:otherwise>
              </c:choose>
            </section>
          </div>

          <!-- Right Sidebar (4 Cols): Earned Badges, Quick Edit Actions & Session -->
          <aside class="col-4 stack-lg">
            <section class="card stack-md">
              <h2 class="title-md row">
                <span class="material-symbols-outlined text-tertiary">military_tech</span>
                <span>Earned Skill Badges</span>
              </h2>
              <c:choose>
                <c:when test="${not empty completedCertificates}">
                  <div class="stack-sm">
                    <c:forEach var="cert" items="${completedCertificates}">
                      <a class="quick-item" href="<c:url value='/certificates/${cert.certificateCode}' />">
                        <div class="row" style="min-width: 0;">
                          <span class="material-symbols-outlined text-primary">verified</span>
                          <strong class="label-md truncate"><c:out value="${cert.badgeTitle}" /></strong>
                        </div>
                        <span class="material-symbols-outlined icon-xs text-muted">chevron_right</span>
                      </a>
                    </c:forEach>
                  </div>
                </c:when>
                <c:otherwise>
                  <p class="body-sm text-muted">Skill badges appear here automatically upon completing courses.</p>
                </c:otherwise>
              </c:choose>
            </section>

            <c:if test="${isOwnProfile}">
              <section class="card stack-md">
                <h3 class="title-md">Account &amp; Security</h3>
                <div class="stack-sm">
                  <button class="quick-item" type="button" data-open-modal="editNameModal" style="width:100%;">
                    <span class="row"><span class="material-symbols-outlined text-primary">badge</span> Edit Name</span>
                    <span class="material-symbols-outlined icon-sm text-muted">chevron_right</span>
                  </button>
                  <button class="quick-item" type="button" data-open-modal="editPhotoModal" style="width:100%;">
                    <span class="row"><span class="material-symbols-outlined text-primary">photo_camera</span> Change Profile Photo</span>
                    <span class="material-symbols-outlined icon-sm text-muted">chevron_right</span>
                  </button>
                  <button class="quick-item" type="button" data-open-modal="editCoverModal" style="width:100%;">
                    <span class="row"><span class="material-symbols-outlined text-secondary">wallpaper</span> Change Background Cover</span>
                    <span class="material-symbols-outlined icon-sm text-muted">chevron_right</span>
                  </button>
                  <button class="quick-item" type="button" data-open-modal="editBioModal" style="width:100%;">
                    <span class="row"><span class="material-symbols-outlined text-secondary">notes</span> Edit Bio</span>
                    <span class="material-symbols-outlined icon-sm text-muted">chevron_right</span>
                  </button>
                  <button class="quick-item" type="button" data-open-modal="editEmailModal" style="width:100%;">
                    <span class="row"><span class="material-symbols-outlined text-primary">mail</span> Change Email</span>
                    <span class="material-symbols-outlined icon-sm text-muted">chevron_right</span>
                  </button>
                  <button class="quick-item" type="button" data-open-modal="changePasswordModal" style="width:100%;">
                    <span class="row"><span class="material-symbols-outlined text-tertiary">lock</span> Change Password</span>
                    <span class="material-symbols-outlined icon-sm text-muted">chevron_right</span>
                  </button>
                </div>
                <a class="btn btn-danger-soft btn-block btn-sm" href="<c:url value='/auth/logout' />">
                  <span class="material-symbols-outlined icon-xs">logout</span>
                  <span>Log Out</span>
                </a>
              </section>
            </c:if>
          </aside>
        </div>
          </c:otherwise>
        </c:choose>
      </div>

      <%-- INDIVIDUAL POPUP MODALS FOR EDITING PROFILE FIELDS ONE BY ONE --%>
      <c:if test="${isOwnProfile && !user.banned}">
        <!-- 1. Popup Modal: Edit Full Name / Username -->
        <div id="editNameModal" class="modal-backdrop is-hidden" role="dialog" aria-modal="true" aria-labelledby="editNameTitle">
          <form class="modal-dialog card-accent-top" method="post" action="<c:url value='/profile/update' />">
            <div class="modal-header">
              <div class="row-md">
                <span class="icon-box icon-box-primary"><span class="material-symbols-outlined icon-sm">badge</span></span>
                <h2 id="editNameTitle" class="headline-sm">Edit Full Name</h2>
              </div>
              <button class="btn-icon btn-icon-round" type="button" data-close-modal="editNameModal">
                <span class="material-symbols-outlined">close</span>
              </button>
            </div>
            <div class="modal-body stack-md">
              <div class="form-group">
                <label class="form-label" for="modalUserNameInput">Full Name / Username <span class="text-error">*</span></label>
                <input id="modalUserNameInput" name="userName" class="form-input" type="text" minlength="4" maxlength="25" required value="<c:out value='${uName}' />" />
                <span class="body-sm text-muted">4 to 25 characters. Shown on your profile, classrooms, and certificates.</span>
              </div>
            </div>
            <div class="modal-footer">
              <button class="btn btn-ghost" type="button" data-close-modal="editNameModal">Cancel</button>
              <button class="btn btn-primary" type="submit">Save Name</button>
            </div>
          </form>
        </div>

        <!-- 2. Popup Modal: Change Profile Photo -->
        <div id="editPhotoModal" class="modal-backdrop is-hidden" role="dialog" aria-modal="true" aria-labelledby="editPhotoTitle">
          <form class="modal-dialog card-accent-top" method="post" enctype="multipart/form-data" action="<c:url value='/profile/update' />">
            <div class="modal-header">
              <div class="row-md">
                <span class="icon-box icon-box-primary"><span class="material-symbols-outlined icon-sm">photo_camera</span></span>
                <h2 id="editPhotoTitle" class="headline-sm">Update Profile Photo</h2>
              </div>
              <button class="btn-icon btn-icon-round" type="button" data-close-modal="editPhotoModal">
                <span class="material-symbols-outlined">close</span>
              </button>
            </div>
            <div class="modal-body stack-md">
              <div class="form-group">
                <label class="form-label" for="modalPhotoFileInput">Choose Image File <span class="text-error">*</span></label>
                <input id="modalPhotoFileInput" name="photoFile" class="form-input" type="file" accept="image/*" required />
                <span class="body-sm text-muted">Supports PNG, JPG, GIF, WEBP.</span>
              </div>
            </div>
            <div class="modal-footer">
              <button class="btn btn-ghost" type="button" data-close-modal="editPhotoModal">Cancel</button>
              <button class="btn btn-primary" type="submit">Upload Photo</button>
            </div>
          </form>
        </div>

        <!-- 2b. Popup Modal: Change Profile Background Cover Photo -->
        <div id="editCoverModal" class="modal-backdrop is-hidden" role="dialog" aria-modal="true" aria-labelledby="editCoverTitle">
          <form class="modal-dialog card-accent-top" method="post" enctype="multipart/form-data" action="<c:url value='/profile/update' />">
            <div class="modal-header">
              <div class="row-md">
                <span class="icon-box icon-box-secondary"><span class="material-symbols-outlined icon-sm">wallpaper</span></span>
                <h2 id="editCoverTitle" class="headline-sm">Update Profile Background</h2>
              </div>
              <button class="btn-icon btn-icon-round" type="button" data-close-modal="editCoverModal">
                <span class="material-symbols-outlined">close</span>
              </button>
            </div>
            <div class="modal-body stack-md">
              <c:if test="${not empty uCover}">
                <div class="course-thumb" style="height: 110px; border-radius: var(--radius-md);">
                  <img src="<c:url value='${uCover}' />" alt="Current Profile Background" />
                </div>
              </c:if>
              <div class="form-group">
                <label class="form-label" for="modalCoverFileInput">Choose Background Cover Image</label>
                <input id="modalCoverFileInput" name="coverFile" class="form-input" type="file" accept="image/*" />
                <span class="body-sm text-muted">Recommended wide banner image (PNG, JPG, GIF, WEBP).</span>
              </div>
            </div>
            <div class="modal-footer row-between">
              <div>
                <c:if test="${not empty uCover}">
                  <button class="btn btn-danger-soft btn-sm" type="submit" name="removeCoverPhoto" value="true" formnovalidate>
                    <span class="material-symbols-outlined icon-xs">delete</span>
                    <span>Remove Cover</span>
                  </button>
                </c:if>
              </div>
              <div class="row">
                <button class="btn btn-ghost" type="button" data-close-modal="editCoverModal">Cancel</button>
                <button class="btn btn-primary" type="submit">Save Background</button>
              </div>
            </div>
          </form>
        </div>

        <!-- 3. Popup Modal: Edit Bio -->
        <div id="editBioModal" class="modal-backdrop is-hidden" role="dialog" aria-modal="true" aria-labelledby="editBioTitle">
          <form class="modal-dialog card-accent-top" method="post" action="<c:url value='/profile/update' />">
            <div class="modal-header">
              <div class="row-md">
                <span class="icon-box icon-box-primary"><span class="material-symbols-outlined icon-sm">notes</span></span>
                <h2 id="editBioTitle" class="headline-sm">Edit About / Bio</h2>
              </div>
              <button class="btn-icon btn-icon-round" type="button" data-close-modal="editBioModal">
                <span class="material-symbols-outlined">close</span>
              </button>
            </div>
            <div class="modal-body stack-md">
              <div class="form-group">
                <label class="form-label" for="modalBioInput">Your Bio</label>
                <textarea id="modalBioInput" name="bio" class="form-textarea" rows="4" maxlength="500" placeholder="Write a short bio about your skills, experience, or learning goals..."><c:out value="${uBio}" /></textarea>
              </div>
            </div>
            <div class="modal-footer">
              <button class="btn btn-ghost" type="button" data-close-modal="editBioModal">Cancel</button>
              <button class="btn btn-primary" type="submit">Save Bio</button>
            </div>
          </form>
        </div>

        <!-- 4. Popup Modal: Edit Email Address -->
        <div id="editEmailModal" class="modal-backdrop is-hidden" role="dialog" aria-modal="true" aria-labelledby="editEmailTitle">
          <form class="modal-dialog card-accent-top" method="post" action="<c:url value='/profile/update' />">
            <div class="modal-header">
              <div class="row-md">
                <span class="icon-box icon-box-primary"><span class="material-symbols-outlined icon-sm">mail</span></span>
                <h2 id="editEmailTitle" class="headline-sm">Change Email Address</h2>
              </div>
              <button class="btn-icon btn-icon-round" type="button" data-close-modal="editEmailModal">
                <span class="material-symbols-outlined">close</span>
              </button>
            </div>
            <div class="modal-body stack-md">
              <div class="form-group">
                <label class="form-label" for="modalEmailInput">Email Address <span class="text-error">*</span></label>
                <input id="modalEmailInput" name="email" class="form-input" type="email" required value="<c:out value='${uEmail}' />" />
              </div>
            </div>
            <div class="modal-footer">
              <button class="btn btn-ghost" type="button" data-close-modal="editEmailModal">Cancel</button>
              <button class="btn btn-primary" type="submit">Save Email</button>
            </div>
          </form>
        </div>

        <!-- 5. Popup Modal: Change Password (Direct update when current password is known; Forgot Password OTP option below) -->
        <div id="changePasswordModal" class="modal-backdrop is-hidden" role="dialog" aria-modal="true" aria-labelledby="changePwdTitle">
          <div class="modal-dialog card-accent-top">
            <div class="modal-header">
              <div class="row-md">
                <span class="icon-box icon-box-primary"><span class="material-symbols-outlined icon-sm">lock</span></span>
                <div>
                  <h2 id="changePwdTitle" class="headline-sm">Change Password</h2>
                  <p class="body-sm text-muted">Enter your current password to update your login password immediately.</p>
                </div>
              </div>
              <button class="btn-icon btn-icon-round" type="button" data-close-modal="changePasswordModal">
                <span class="material-symbols-outlined">close</span>
              </button>
            </div>

            <form class="modal-body stack-md" method="post" action="<c:url value='/profile/change-password' />">
              <div class="form-group">
                <label class="form-label" for="current-password">Current Password <span class="text-error">*</span></label>
                <div style="position: relative;">
                  <input id="current-password" name="oldPassword" class="form-input" type="password" required placeholder="Enter current password" style="padding-right: 40px;" />
                  <button class="btn-icon input-action-right" type="button" data-toggle-password="current-password">
                    <span class="material-symbols-outlined icon-sm">visibility</span>
                  </button>
                </div>
              </div>

              <div class="form-group">
                <label class="form-label" for="new-password">New Password <span class="text-error">*</span></label>
                <div style="position: relative;">
                  <input id="new-password" name="newPassword" class="form-input" type="password" minlength="8" maxlength="25" required placeholder="8-25 characters" style="padding-right: 40px;" />
                  <button class="btn-icon input-action-right" type="button" data-toggle-password="new-password">
                    <span class="material-symbols-outlined icon-sm">visibility</span>
                  </button>
                </div>
              </div>

              <div class="form-group">
                <label class="form-label" for="confirm-password">Confirm New Password <span class="text-error">*</span></label>
                <div style="position: relative;">
                  <input id="confirm-password" name="confirmPassword" class="form-input" type="password" minlength="8" maxlength="25" required placeholder="Re-enter new password" style="padding-right: 40px;" />
                  <button class="btn-icon input-action-right" type="button" data-toggle-password="confirm-password">
                    <span class="material-symbols-outlined icon-sm">visibility</span>
                  </button>
                </div>
              </div>

              <div class="row-between" style="padding-top: 8px;">
                <button class="btn btn-ghost" type="button" data-close-modal="changePasswordModal">Cancel</button>
                <button class="btn btn-primary" type="submit">
                  <span class="material-symbols-outlined icon-sm">check</span>
                  <span>Update Password</span>
                </button>
              </div>
            </form>

            <!-- Forgot Password Option Inside Change Password Modal -->
            <div class="modal-footer">
              <span class="body-sm text-muted">Forgot your current password?</span>
              <form method="post" action="<c:url value='/profile/forgot-password-otp' />" style="margin:0;">
                <button class="btn btn-secondary btn-sm" type="submit" data-otp-loading="Sending Reset OTP...">
                  <span class="material-symbols-outlined icon-xs">lock_reset</span>
                  <span>Reset via Email OTP</span>
                </button>
              </form>
            </div>
          </div>
        </div>
      </c:if>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

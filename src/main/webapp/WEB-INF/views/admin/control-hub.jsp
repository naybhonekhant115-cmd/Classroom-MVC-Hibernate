<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Control Hub - Admin Dashboard" scope="request" />
<c:set var="activeNav" value="control-hub" scope="request" />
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
        <!-- Top Hero Header -->
        <div class="row-between row-wrap">
          <div class="stack-xs">
            <div class="row">
              <h1 class="headline-lg">Platform Control Hub</h1>
              <span class="badge badge-primary">
                <span class="material-symbols-outlined icon-xs">admin_panel_settings</span>
                Administrator
              </span>
            </div>
            <p class="body-md text-muted">
              Manage users, classrooms, categories, tags, custom requests, and direct support chats. You can also teach and enroll in classrooms like any normal user.
            </p>
          </div>
          <div class="row">
            <a class="btn btn-secondary btn-sm" href="<c:url value='/profile/settings' />">
              <span class="material-symbols-outlined icon-sm">manage_accounts</span>
              <span>My Profile &amp; Settings</span>
            </a>
            <a class="btn btn-primary btn-sm" href="<c:url value='/classrooms/my' />">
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

        <!-- High-Priority 10+ Reports Warning Banner for Admin -->
        <c:if test="${not empty criticalReportedPosts}">
          <div class="alert-banner alert-error">
            <div class="row-md">
              <span class="material-symbols-outlined">warning</span>
              <div class="stack-xs">
                <strong class="label-lg">URGENT MODERATION WARNING: <c:out value="${criticalReportedPosts.size()}" /> Post(s) Reached 10+ User Reports!</strong>
                <span class="body-sm">
                  <c:forEach var="crp" items="${criticalReportedPosts}" varStatus="st">
                    "<c:out value="${crp.title}" />" by <c:out value="${crp.authorName}" /> (<c:out value="${crp.reportCount}" /> reports)<c:if test="${!st.last}">, </c:if>
                  </c:forEach>
                </span>
              </div>
            </div>
            <a class="btn btn-danger-soft btn-sm" href="<c:url value='/control-hub?tab=reports' />">Review Reported Posts &rarr;</a>
          </div>
        </c:if>

        <!-- Summary Metrics -->
        <section class="grid-4" style="grid-template-columns: repeat(5, minmax(0, 1fr));">
          <div class="card stack-xs">
            <span class="label-sm text-muted">TOTAL USERS</span>
            <div class="row-between">
              <strong class="headline-lg"><c:out value="${not empty allUsers ? allUsers.size() : 0}" /></strong>
              <span class="badge badge-error"><c:out value="${bannedUsersCount}" /> Banned</span>
            </div>
          </div>
          <div class="card stack-xs">
            <span class="label-sm text-muted">TOTAL CLASSROOMS</span>
            <div class="row-between">
              <strong class="headline-lg"><c:out value="${not empty allClassrooms ? allClassrooms.size() : 0}" /></strong>
              <span class="badge badge-error"><c:out value="${bannedClassroomsCount}" /> Banned</span>
            </div>
          </div>
          <div class="card stack-xs">
            <span class="label-sm text-muted">CATEGORIES &amp; TAGS</span>
            <div class="row-between">
              <strong class="headline-lg"><c:out value="${(not empty categories ? categories.size() : 0) + (not empty tags ? tags.size() : 0)}" /></strong>
              <span class="badge badge-primary"><c:out value="${not empty categories ? categories.size() : 0}" /> Cat &bull; <c:out value="${not empty tags ? tags.size() : 0}" /> Tags</span>
            </div>
          </div>
          <div class="card stack-xs">
            <span class="label-sm text-muted">PENDING PAYMENTS</span>
            <div class="row-between">
              <strong class="headline-lg text-tertiary"><c:out value="${not empty pendingPaymentsCount ? pendingPaymentsCount : 0}" /></strong>
              <span class="badge badge-tertiary">Awaiting Confirm</span>
            </div>
          </div>
          <div class="card stack-xs">
            <span class="label-sm text-muted">PLATFORM COMMISSION</span>
            <div class="stack-xs" style="align-items: flex-start; gap: 4px;">
              <strong class="headline-lg text-secondary" style="font-size: 1.35rem; white-space: nowrap;"><fmt:formatNumber value="${not empty totalAdminCommission ? totalAdminCommission : 0}" type="number" groupingUsed="true" /> MMK</strong>
              <span class="badge badge-secondary" style="white-space: nowrap;">10% + 3% Fees</span>
            </div>
          </div>
        </section>

        <!-- Section Navigation Tabs -->
        <nav class="nav-tabs" aria-label="Control Hub sections">
          <a class="nav-tab ${activeTab == 'users' ? 'is-active' : ''}" href="<c:url value='/control-hub?tab=users' />">
            <span class="material-symbols-outlined icon-sm">group</span>
            <span>Users (<c:out value="${not empty allUsers ? allUsers.size() : 0}" />)</span>
          </a>
          <a class="nav-tab ${activeTab == 'classrooms' ? 'is-active' : ''}" href="<c:url value='/control-hub?tab=classrooms' />">
            <span class="material-symbols-outlined icon-sm">school</span>
            <span>Classrooms (<c:out value="${not empty allClassrooms ? allClassrooms.size() : 0}" />)</span>
          </a>
          <a class="nav-tab ${activeTab == 'payments' ? 'is-active' : ''}" href="<c:url value='/control-hub?tab=payments' />">
            <span class="material-symbols-outlined icon-sm">payments</span>
            <span>Payments (<c:out value="${not empty pendingPaymentsCount ? pendingPaymentsCount : 0}" />)</span>
          </a>
          <a class="nav-tab ${activeTab == 'withdrawals' ? 'is-active' : ''}" href="<c:url value='/control-hub?tab=withdrawals' />">
            <span class="material-symbols-outlined icon-sm">account_balance_wallet</span>
            <span>Withdrawals (<c:out value="${not empty pendingWithdrawalsCount ? pendingWithdrawalsCount : 0}" />)</span>
          </a>
          <a class="nav-tab ${activeTab == 'reports' ? 'is-active' : ''}" href="<c:url value='/control-hub?tab=reports' />">
            <span class="material-symbols-outlined icon-sm">flag</span>
            <span>Reported Posts (<c:out value="${not empty reportedPostsCount ? reportedPostsCount : 0}" />)</span>
          </a>
          <a class="nav-tab ${activeTab == 'taxonomy' ? 'is-active' : ''}" href="<c:url value='/control-hub?tab=taxonomy' />">
            <span class="material-symbols-outlined icon-sm">category</span>
            <span>Categories &amp; Tags</span>
          </a>
          <a class="nav-tab ${activeTab == 'requests' ? 'is-active' : ''}" href="<c:url value='/control-hub?tab=requests' />">
            <span class="material-symbols-outlined icon-sm">playlist_add_check</span>
            <span>Category/Tag Requests (<c:out value="${pendingRequestsCount}" />)</span>
          </a>
          <a class="nav-tab ${activeTab == 'support' ? 'is-active' : ''}" href="<c:url value='/control-hub?tab=support' />">
            <span class="material-symbols-outlined icon-sm">support_agent</span>
            <span>Support Chat (<c:out value="${not empty threadUsers ? threadUsers.size() : 0}" />)</span>
          </a>
        </nav>

        <!-- TAB 1: USERS MODERATION (Ban / Unban with Reason & Custom Message) -->
        <c:if test="${activeTab == 'users'}">
          <section class="card stack-md">
            <div class="row-between row-wrap">
              <div>
                <h2 class="title-lg">User Accounts &amp; Moderation</h2>
                <p class="body-sm text-muted">Banning a user blocks their login and active sessions and displays your selected reason and custom message.</p>
              </div>
            </div>

            <div class="stack-sm">
              <c:forEach var="u" items="${allUsers}">
                <div class="card-soft row-between row-wrap">
                  <div class="row-md">
                    <a href="<c:url value='/profile/${u.id}' />" title="View profile">
                      <span class="avatar avatar-md avatar-indigo">
                        <c:choose>
                          <c:when test="${not empty u.profilePhoto}">
                            <img src="<c:url value='${u.profilePhoto}' />" alt="User" />
                          </c:when>
                          <c:otherwise>
                            <c:out value="${not empty u.userName ? u.userName.substring(0, 1).toUpperCase() : 'U'}" />
                          </c:otherwise>
                        </c:choose>
                      </span>
                    </a>
                    <div class="stack-xs">
                      <div class="row row-wrap">
                        <a class="title-md text-primary" href="<c:url value='/profile/${u.id}' />"><c:out value="${u.userName}" /></a>
                        <span class="badge ${u.role == 'ADMIN' ? 'badge-primary' : 'badge-neutral'}"><c:out value="${u.role}" /></span>
                        <c:if test="${u.banned}">
                          <span class="badge badge-error">BANNED &bull; <c:out value="${u.banReason}" /></span>
                        </c:if>
                      </div>
                      <span class="body-sm text-muted"><c:out value="${u.email}" /></span>
                      <c:if test="${u.banned && not empty u.banMessage}">
                        <span class="body-sm text-error">Message: "<c:out value="${u.banMessage}" />"</span>
                      </c:if>
                    </div>
                  </div>

                  <div class="row">
                    <a class="btn btn-tonal btn-sm" href="<c:url value='/control-hub?tab=support&threadUserId=${u.id}' />">
                      <span class="material-symbols-outlined icon-xs">chat</span>
                      <span>Message</span>
                    </a>
                    <c:if test="${u.id != sessionScope.currentUser.id}">
                      <c:choose>
                        <c:when test="${u.banned}">
                          <form method="post" action="<c:url value='/control-hub/users/${u.id}/unban' />" style="margin:0;">
                            <button class="btn btn-secondary btn-sm" type="submit">
                              <span class="material-symbols-outlined icon-xs">lock_open</span>
                              <span>Unban User</span>
                            </button>
                          </form>
                        </c:when>
                        <c:otherwise>
                          <button class="btn btn-danger-soft btn-sm"
                                  type="button"
                                  data-ban-type="user"
                                  data-ban-id="<c:out value='${u.id}' />"
                                  data-ban-name="<c:out value='${u.userName}' />">
                            <span class="material-symbols-outlined icon-xs">block</span>
                            <span>Ban User</span>
                          </button>
                        </c:otherwise>
                      </c:choose>
                    </c:if>
                  </div>
                </div>
              </c:forEach>
            </div>
          </section>
        </c:if>

        <!-- TAB 2: CLASSROOMS MODERATION (Ban / Unban with Reason & Custom Message) -->
        <c:if test="${activeTab == 'classrooms'}">
          <section class="card stack-md">
            <div>
              <h2 class="title-lg">Classrooms Directory &amp; Moderation</h2>
              <p class="body-sm text-muted">Banning a classroom hides it from Explore, My Classrooms, and blocks student/teacher access.</p>
            </div>

            <div class="stack-sm">
              <c:forEach var="cls" items="${allClassrooms}">
                <div class="card-soft row-between row-wrap">
                  <div class="stack-xs" style="flex: 1; min-width: 240px;">
                    <div class="row row-wrap">
                      <strong class="title-md"><c:out value="${cls.className}" /></strong>
                      <span class="badge badge-neutral"><c:out value="${cls.category}" /></span>
                      <span class="badge badge-neutral mono">Code: <c:out value="${cls.classCode}" /></span>
                      <c:choose>
                        <c:when test="${cls.pricingType == 'PAID' && cls.tuitionFee > 0}">
                          <span class="badge badge-primary"><fmt:formatNumber value="${cls.tuitionFee}" type="number" groupingUsed="true" /> MMK</span>
                        </c:when>
                        <c:otherwise>
                          <span class="badge badge-secondary">Free</span>
                        </c:otherwise>
                      </c:choose>
                      <c:if test="${cls.banned}">
                        <span class="badge badge-error">BANNED &bull; <c:out value="${cls.banReason}" /></span>
                      </c:if>
                    </div>
                    <span class="body-sm text-muted">
                      Instructor: <strong><c:out value="${cls.ownerName}" /></strong> &bull; <c:out value="${cls.studentCount}" /> Student(s) &bull; Visibility: <c:out value="${cls.visibility}" />
                    </span>
                    <c:if test="${cls.banned && not empty cls.banMessage}">
                      <span class="body-sm text-error">Message: "<c:out value="${cls.banMessage}" />"</span>
                    </c:if>
                  </div>

                  <div class="row">
                    <c:choose>
                      <c:when test="${cls.banned}">
                        <form method="post" action="<c:url value='/control-hub/classrooms/${cls.id}/unban' />" style="margin:0;">
                          <button class="btn btn-secondary btn-sm" type="submit">
                            <span class="material-symbols-outlined icon-xs">lock_open</span>
                            <span>Unban Classroom</span>
                          </button>
                        </form>
                      </c:when>
                      <c:otherwise>
                        <button class="btn btn-danger-soft btn-sm"
                                type="button"
                                data-ban-type="classroom"
                                data-ban-id="<c:out value='${cls.id}' />"
                                data-ban-name="<c:out value='${cls.className}' />">
                          <span class="material-symbols-outlined icon-xs">block</span>
                          <span>Ban Classroom</span>
                        </button>
                      </c:otherwise>
                    </c:choose>
                  </div>
                </div>
              </c:forEach>
            </div>
          </section>
        </c:if>

        <!-- TAB 2B: PAID CLASSROOM PAYMENTS VERIFICATION (Confirm or Decline with Reason) -->
        <c:if test="${activeTab == 'payments'}">
          <section class="card stack-md">
            <div>
              <h2 class="title-lg">Classroom Tuition Payment Verification (MMK)</h2>
              <p class="body-sm text-muted">Verify the student's wallet account name and transaction last 6 digits. Students are enrolled into the paid classroom only after you confirm their payment.</p>
            </div>

            <c:choose>
              <c:when test="${not empty paymentRequests}">
                <div class="stack-sm">
                  <c:forEach var="pr" items="${paymentRequests}">
                    <div class="card-soft stack-sm">
                      <div class="row-between row-wrap">
                        <div class="stack-xs">
                          <div class="row row-wrap">
                            <span class="badge badge-primary"><c:out value="${pr.paymentMethod}" /></span>
                            <strong class="title-md"><fmt:formatNumber value="${pr.amount}" type="number" groupingUsed="true" /> <c:out value="${pr.currency}" /></strong>
                            <span>&bull;</span>
                            <strong class="label-lg">Classroom: <c:out value="${pr.classroomName}" /></strong>
                          </div>
                          <div class="body-sm text-muted">
                            Student: <a class="text-primary" href="<c:url value='/profile/${pr.studentId}' />"><strong><c:out value="${pr.studentName}" /></strong></a> (<c:out value="${pr.studentEmail}" />)
                            &bull; Wallet Account Name: <strong><c:out value="${pr.walletAccountName}" /></strong>
                            &bull; Last 6 Digits: <strong class="mono text-primary">#<c:out value="${pr.transactionLastSix}" /></strong>
                          </div>
                          <div class="row row-wrap">
                            <span class="badge ${pr.requirementStatus == 'APPROVED' || pr.requirementStatus == 'NOT_REQUIRED' ? 'badge-secondary' : (pr.requirementStatus == 'REJECTED' ? 'badge-error' : 'badge-tertiary')}">
                              Owner Teacher Requirement: <c:out value="${pr.requirementStatus}" />
                            </span>
                            <c:if test="${not empty pr.refundAccountInfo}">
                              <span class="badge badge-error">Refund To: <c:out value="${pr.refundAccountInfo}" /></span>
                            </c:if>
                          </div>
                          <span class="body-sm text-subtle">Submitted <c:out value="${pr.createdAt}" /></span>
                          <c:if test="${pr.status == 'CONFIRMED' && pr.adminCommissionAmount > 0}">
                            <div class="body-sm text-secondary">
                              Admin Commission (10%): <strong><fmt:formatNumber value="${pr.adminCommissionAmount}" type="number" groupingUsed="true" /> MMK</strong>
                              &bull; Teacher Credit (90%): <strong><fmt:formatNumber value="${pr.teacherCreditAmount}" type="number" groupingUsed="true" /> MMK</strong>
                            </div>
                          </c:if>
                        </div>

                        <span class="badge ${pr.status == 'CONFIRMED' ? 'badge-secondary' : (pr.status == 'DECLINED' ? 'badge-error' : 'badge-tertiary')}">
                          <c:out value="${pr.status}" />
                        </span>
                      </div>

                      <c:if test="${pr.status == 'DECLINED' && not empty pr.declineReason}">
                        <p class="body-sm text-error">
                          Decline Reason: <strong><c:out value="${pr.declineReason}" /></strong>
                          <c:if test="${not empty pr.adminNote}"> &mdash; "<c:out value="${pr.adminNote}" />"</c:if>
                        </p>
                      </c:if>

                      <c:if test="${pr.status == 'REFUND_REQUESTED'}">
                        <div class="row-between row-wrap" style="padding-top: 6px; border-top: 1px solid var(--color-border-subtle);">
                          <span class="body-sm text-error">
                            Owner Teacher rejected student requirement (<c:out value="${pr.requirementRejectReason}" />). Refund Account: <strong><c:out value="${not empty pr.refundAccountInfo ? pr.refundAccountInfo : pr.walletAccountName}" /></strong>
                          </span>
                          <form method="post" action="<c:url value='/control-hub/payments/${pr.id}/refund' />" style="margin:0;">
                            <button class="btn btn-primary btn-sm" type="submit">
                              <span class="material-symbols-outlined icon-xs">currency_exchange</span>
                              <span>Mark as Refunded</span>
                            </button>
                          </form>
                        </div>
                      </c:if>

                      <c:if test="${pr.status == 'PENDING'}">
                        <div class="row-between row-wrap" style="padding-top: 6px; border-top: 1px solid var(--color-border-subtle);">
                          <c:choose>
                            <c:when test="${pr.requirementStatus == 'PENDING'}">
                              <span class="body-sm text-tertiary">Waiting for Classroom Owner Teacher to approve student's prerequisite requirement proof before payment confirmation.</span>
                            </c:when>
                            <c:otherwise>
                              <form class="row" method="post" action="<c:url value='/control-hub/payments/${pr.id}/confirm' />" style="margin:0;">
                                <button class="btn btn-primary btn-sm" type="submit">
                                  <span class="material-symbols-outlined icon-xs">check_circle</span>
                                  <span>Confirm Payment &amp; Enroll Student</span>
                                </button>
                              </form>
                            </c:otherwise>
                          </c:choose>
                          <button class="btn btn-danger-soft btn-sm"
                                  type="button"
                                  data-decline-payment-id="<c:out value='${pr.id}' />"
                                  data-decline-payment-student="<c:out value='${pr.studentName}' />"
                                  data-decline-payment-classroom="<c:out value='${pr.classroomName}' />">
                            <span class="material-symbols-outlined icon-xs">cancel</span>
                            <span>Decline with Reason</span>
                          </button>
                        </div>
                      </c:if>
                    </div>
                  </c:forEach>
                </div>
              </c:when>
              <c:otherwise>
                <p class="body-sm text-muted">No classroom tuition payments submitted yet.</p>
              </c:otherwise>
            </c:choose>
          </section>
        </c:if>

        <!-- TAB 2D: TEACHER CREDIT WITHDRAWAL REQUESTS (3% Fee) -->
        <c:if test="${activeTab == 'withdrawals'}">
          <section class="card stack-md">
            <div>
              <h2 class="title-lg">Teacher Credit Withdrawal Requests (3% Transaction Fee)</h2>
              <p class="body-sm text-muted">Review teacher payout requests. Transfer the Net Payout to their selected account and mark Completed, or Decline to automatically refund their credit balance.</p>
            </div>

            <c:choose>
              <c:when test="${not empty allWithdrawals}">
                <div class="stack-sm">
                  <c:forEach var="w" items="${allWithdrawals}">
                    <div class="card-soft stack-sm">
                      <div class="row-between row-wrap">
                        <div class="stack-xs">
                          <div class="row row-wrap">
                            <span class="badge badge-primary"><c:out value="${w.paymentMethod}" /></span>
                            <strong class="title-md">Net Payout: <fmt:formatNumber value="${w.netAmount}" type="number" groupingUsed="true" /> <c:out value="${w.currency}" /></strong>
                            <span>&bull;</span>
                            <span class="body-sm text-muted">
                              Requested: <strong><fmt:formatNumber value="${w.requestedAmount}" type="number" groupingUsed="true" /> MMK</strong>
                              (3% Fee: <strong class="text-secondary"><fmt:formatNumber value="${w.transactionFee}" type="number" groupingUsed="true" /> MMK</strong>)
                            </span>
                          </div>
                          <div class="body-sm text-muted">
                            Teacher: <a class="text-primary" href="<c:url value='/profile/${w.teacherId}' />"><strong><c:out value="${w.teacherName}" /></strong></a> (<c:out value="${w.teacherEmail}" />)
                            &bull; Account Name: <strong><c:out value="${w.accountName}" /></strong>
                            &bull; Account No: <strong class="mono text-primary"><c:out value="${w.accountNumber}" /></strong>
                          </div>
                          <div class="body-sm text-subtle">
                            Requested: <c:out value="${w.createdAt}" />
                            <c:if test="${w.status != 'PENDING' && not empty w.updatedAt}"> &bull; Updated: <c:out value="${w.updatedAt}" /></c:if>
                          </div>
                        </div>

                        <span class="badge ${w.status == 'COMPLETED' ? 'badge-secondary' : (w.status == 'DECLINED' ? 'badge-error' : 'badge-tertiary')}">
                          <c:out value="${w.status}" />
                        </span>
                      </div>

                      <c:if test="${not empty w.adminNote}">
                        <div class="body-sm ${w.status == 'DECLINED' ? 'text-error' : (w.status == 'COMPLETED' ? 'text-secondary' : 'text-subtle')}">
                          Note / Remarks: <strong><c:out value="${w.adminNote}" /></strong>
                        </div>
                      </c:if>

                      <c:if test="${w.status == 'PENDING'}">
                        <div class="row-between row-wrap" style="padding-top: 6px; border-top: 1px solid var(--color-border-subtle); gap: 8px;">
                          <form class="row row-wrap" method="post" action="<c:url value='/control-hub/withdrawals/${w.id}/review' />" style="margin:0; gap: 8px; flex: 1;">
                            <input type="hidden" name="approve" value="true" />
                            <input class="form-input" type="text" name="adminRemarks" placeholder="Optional payout reference / remark..." style="max-width: 280px; padding: 6px 10px;" />
                            <button class="btn btn-primary btn-sm" type="submit">
                              <span class="material-symbols-outlined icon-xs">check_circle</span>
                              <span>Approve &amp; Mark Paid</span>
                            </button>
                          </form>
                          <form class="row" method="post" action="<c:url value='/control-hub/withdrawals/${w.id}/review' />" style="margin:0; gap: 8px;">
                            <input type="hidden" name="approve" value="false" />
                            <input type="hidden" name="adminRemarks" value="Declined by Admin; credit refunded to teacher wallet." />
                            <button class="btn btn-danger-soft btn-sm" type="submit">
                              <span class="material-symbols-outlined icon-xs">cancel</span>
                              <span>Decline &amp; Refund Credit</span>
                            </button>
                          </form>
                        </div>
                      </c:if>
                    </div>
                  </c:forEach>
                </div>
              </c:when>
              <c:otherwise>
                <p class="body-sm text-muted">No teacher withdrawal requests yet.</p>
              </c:otherwise>
            </c:choose>
          </section>
        </c:if>

        <!-- TAB 2C: REPORTED POSTS MODERATION (10+ Reports Warning Alert) -->
        <c:if test="${activeTab == 'reports'}">
          <section class="card stack-md">
            <div>
              <h2 class="title-lg">Reported Community Posts</h2>
              <p class="body-sm text-muted">Posts with 10 or more reports trigger an urgent warning alert. You can delete violating posts, ban the author, or dismiss false reports.</p>
            </div>

            <c:choose>
              <c:when test="${not empty reportedPosts}">
                <div class="stack-sm">
                  <c:forEach var="rp" items="${reportedPosts}">
                    <div class="card-soft stack-sm" style="${rp.highReportWarning ? 'border-color: #fecaca; background-color: var(--color-error-container);' : ''}">
                      <div class="row-between row-wrap">
                        <div class="stack-xs">
                          <div class="row row-wrap">
                            <strong class="title-md"><c:out value="${rp.title}" /></strong>
                            <span class="badge ${rp.highReportWarning ? 'badge-error' : 'badge-tertiary'}">
                              <span class="material-symbols-outlined icon-xs">flag</span>
                              <c:out value="${rp.reportCount}" /> Report(s)
                              <c:if test="${rp.highReportWarning}"> &bull; CRITICAL WARNING (10+)</c:if>
                            </span>
                            <span class="badge badge-neutral">Score: <c:out value="${rp.netScore}" /> pts</span>
                          </div>
                          <span class="body-sm text-muted">Author: <strong><c:out value="${rp.authorName}" /></strong> &bull; Posted <c:out value="${rp.createdAt}" /></span>
                        </div>

                        <div class="row">
                          <form method="post" action="<c:url value='/control-hub/reports/${rp.id}/dismiss' />" style="margin:0;">
                            <button class="btn btn-secondary btn-sm" type="submit">
                              <span class="material-symbols-outlined icon-xs">check</span>
                              <span>Dismiss Reports</span>
                            </button>
                          </form>
                          <form method="post" action="<c:url value='/control-hub/reports/${rp.id}/delete' />" style="margin:0;" onsubmit="return confirm('Delete this reported post permanently?');">
                            <button class="btn btn-danger-soft btn-sm" type="submit">
                              <span class="material-symbols-outlined icon-xs">delete</span>
                              <span>Delete Post</span>
                            </button>
                          </form>
                        </div>
                      </div>

                      <p class="body-md"><c:out value="${rp.content}" /></p>

                      <c:if test="${not empty rp.reports}">
                        <div class="stack-xs" style="padding-top: 6px; border-top: 1px solid var(--color-border-subtle);">
                          <strong class="label-sm text-muted">RECENT USER REPORTS:</strong>
                          <c:forEach var="rep" items="${rp.reports}" end="4">
                            <div class="body-sm text-muted">
                              &bull; <strong><c:out value="${rep.reason}" /></strong>
                              <c:if test="${not empty rep.details}"> &mdash; "<c:out value="${rep.details}" />"</c:if>
                              <span class="text-subtle"> (by <c:out value="${rep.reporterName}" />)</span>
                            </div>
                          </c:forEach>
                        </div>
                      </c:if>
                    </div>
                  </c:forEach>
                </div>
              </c:when>
              <c:otherwise>
                <p class="body-sm text-muted">No reported posts at this time.</p>
              </c:otherwise>
            </c:choose>
          </section>
        </c:if>

        <!-- TAB 3: CREATE & MANAGE CATEGORIES AND TAGS -->
        <c:if test="${activeTab == 'taxonomy'}">
          <div class="grid-2">
            <!-- Categories Card -->
            <section class="card stack-md">
              <div>
                <h2 class="title-lg row"><span class="material-symbols-outlined text-primary">category</span> Classroom Categories</h2>
                <p class="body-sm text-muted">Available across Explore Classrooms, Create Classroom, and Classroom Settings.</p>
              </div>

              <form class="row" method="post" action="<c:url value='/control-hub/taxonomy/create' />">
                <input type="hidden" name="type" value="CATEGORY" />
                <input class="form-input" name="name" type="text" required placeholder="New category name (e.g. Cybersecurity)" />
                <button class="btn btn-primary btn-sm" type="submit">+ Add Category</button>
              </form>

              <div class="stack-xs">
                <c:forEach var="cat" items="${categories}">
                  <div class="card-soft row-between" style="padding: 10px 14px;">
                    <div class="row">
                      <span class="material-symbols-outlined icon-sm text-primary">folder</span>
                      <strong class="label-lg"><c:out value="${cat.name}" /></strong>
                    </div>
                    <form method="post" action="<c:url value='/control-hub/taxonomy/${cat.id}/delete' />" style="margin:0;">
                      <button class="btn btn-tonal btn-sm text-error" type="submit" title="Delete category">
                        <span class="material-symbols-outlined icon-xs">delete</span>
                      </button>
                    </form>
                  </div>
                </c:forEach>
              </div>
            </section>

            <!-- Tags Card -->
            <section class="card stack-md">
              <div>
                <h2 class="title-lg row"><span class="material-symbols-outlined text-secondary">sell</span> Community Topic Tags</h2>
                <p class="body-sm text-muted">Users can attach these topic tags to their posts in the Community Feed.</p>
              </div>

              <form class="row" method="post" action="<c:url value='/control-hub/taxonomy/create' />">
                <input type="hidden" name="type" value="TAG" />
                <input class="form-input" name="name" type="text" required placeholder="New tag name (e.g. Hackathon)" />
                <button class="btn btn-primary btn-sm" type="submit">+ Add Tag</button>
              </form>

              <div class="stack-xs">
                <c:forEach var="tg" items="${tags}">
                  <div class="card-soft row-between" style="padding: 10px 14px;">
                    <div class="row">
                      <span class="material-symbols-outlined icon-sm text-secondary">tag</span>
                      <strong class="label-lg"><c:out value="${tg.name}" /></strong>
                    </div>
                    <form method="post" action="<c:url value='/control-hub/taxonomy/${tg.id}/delete' />" style="margin:0;">
                      <button class="btn btn-tonal btn-sm text-error" type="submit" title="Delete tag">
                        <span class="material-symbols-outlined icon-xs">delete</span>
                      </button>
                    </form>
                  </div>
                </c:forEach>
              </div>
            </section>
          </div>
        </c:if>

        <!-- TAB 4: USER REQUESTS FOR CUSTOM CATEGORIES & TAGS (Accept or Decline) -->
        <c:if test="${activeTab == 'requests'}">
          <section class="card stack-md">
            <div>
              <h2 class="title-lg">User Category &amp; Tag Requests</h2>
              <p class="body-sm text-muted">When you accept a user's request, the category or tag is automatically created and added to the live directory.</p>
            </div>

            <c:choose>
              <c:when test="${not empty taxonomyRequests}">
                <div class="stack-sm">
                  <c:forEach var="req" items="${taxonomyRequests}">
                    <div class="card-soft stack-sm">
                      <div class="row-between row-wrap">
                        <div class="row row-wrap">
                          <span class="badge ${req.type == 'CATEGORY' ? 'badge-primary' : 'badge-secondary'}"><c:out value="${req.type}" /></span>
                          <strong class="title-md"><c:out value="${req.name}" /></strong>
                          <span class="body-sm text-muted">requested by <strong><c:out value="${req.requesterName}" /></strong> (<c:out value="${req.requesterEmail}" />)</span>
                        </div>
                        <span class="badge ${req.status == 'ACCEPTED' ? 'badge-secondary' : (req.status == 'DECLINED' ? 'badge-error' : 'badge-tertiary')}">
                          <c:out value="${req.status}" />
                        </span>
                      </div>

                      <c:if test="${not empty req.note}">
                        <p class="body-sm text-muted">User note: "<c:out value="${req.note}" />"</p>
                      </c:if>
                      <c:if test="${not empty req.adminNote}">
                        <p class="body-sm text-primary">Admin note: "<c:out value="${req.adminNote}" />"</p>
                      </c:if>

                      <c:if test="${req.status == 'PENDING'}">
                        <form class="row row-wrap" method="post" action="<c:url value='/control-hub/requests/${req.id}/review' />">
                          <input class="form-input" style="flex: 1; min-width: 220px; padding: 6px 10px;" name="adminNote" type="text" placeholder="Optional response note to user..." />
                          <button class="btn btn-primary btn-sm" type="submit" name="action" value="ACCEPT">
                            <span class="material-symbols-outlined icon-xs">check</span>
                            <span>Accept &amp; Create</span>
                          </button>
                          <button class="btn btn-danger-soft btn-sm" type="submit" name="action" value="DECLINE">
                            <span class="material-symbols-outlined icon-xs">close</span>
                            <span>Decline</span>
                          </button>
                        </form>
                      </c:if>
                    </div>
                  </c:forEach>
                </div>
              </c:when>
              <c:otherwise>
                <p class="body-sm text-muted">No custom category or tag requests submitted yet.</p>
              </c:otherwise>
            </c:choose>
          </section>
        </c:if>

        <!-- TAB 5: SUPPORT CHAT (Direct User <-> Admin Messaging) -->
        <c:if test="${activeTab == 'support'}">
          <div class="grid-12">
            <aside class="col-4 card stack-md">
              <h2 class="title-md row"><span class="material-symbols-outlined text-primary">forum</span> User Conversations</h2>
              <div class="stack-xs">
                <c:forEach var="u" items="${allUsers}">
                  <c:if test="${u.id != sessionScope.currentUser.id}">
                    <a class="quick-item ${not empty activeThreadUser && activeThreadUser.id == u.id ? 'is-active' : ''}"
                       href="<c:url value='/control-hub?tab=support&threadUserId=${u.id}' />">
                      <div class="row" style="min-width:0;">
                        <span class="avatar avatar-sm avatar-indigo">
                          <c:out value="${not empty u.userName ? u.userName.substring(0, 1).toUpperCase() : 'U'}" />
                        </span>
                        <div style="min-width:0;">
                          <strong class="label-md truncate" style="display:block;"><c:out value="${u.userName}" /></strong>
                          <span class="body-sm text-muted truncate" style="display:block;"><c:out value="${u.email}" /></span>
                        </div>
                      </div>
                      <span class="material-symbols-outlined icon-sm text-muted">chevron_right</span>
                    </a>
                  </c:if>
                </c:forEach>
              </div>
            </aside>

            <section class="col-8 card stack-md">
              <c:choose>
                <c:when test="${not empty activeThreadUser}">
                  <div class="row-between" style="border-bottom: 1px solid var(--color-border-subtle); padding-bottom: 10px;">
                    <div class="row">
                      <span class="avatar avatar-sm avatar-indigo">
                        <c:out value="${not empty activeThreadUser.userName ? activeThreadUser.userName.substring(0, 1).toUpperCase() : 'U'}" />
                      </span>
                      <div>
                        <strong class="title-md"><c:out value="${activeThreadUser.userName}" /></strong>
                        <div class="body-sm text-muted"><c:out value="${activeThreadUser.email}" /></div>
                      </div>
                    </div>
                    <span class="badge badge-primary">Direct Support Thread</span>
                  </div>

                  <div class="stack-sm" style="max-height: 360px; overflow-y: auto; padding: 6px 2px;">
                    <c:choose>
                      <c:when test="${not empty threadMessages}">
                        <c:forEach var="msg" items="${threadMessages}">
                          <div class="card-soft stack-xs" style="${msg.fromAdmin ? 'margin-left: 48px; border-color: var(--color-primary-fixed-dim);' : 'margin-right: 48px;'}">
                            <div class="row-between">
                              <strong class="label-md ${msg.fromAdmin ? 'text-primary' : ''}">
                                <c:out value="${msg.senderName}" />
                                <c:if test="${msg.fromAdmin}"> (Admin)</c:if>
                              </strong>
                              <span class="body-sm text-subtle"><c:out value="${msg.createdAt}" /></span>
                            </div>
                            <p class="body-md"><c:out value="${msg.content}" /></p>
                          </div>
                        </c:forEach>
                      </c:when>
                      <c:otherwise>
                        <p class="body-sm text-muted" style="text-align: center; padding: 24px;">No messages in this conversation yet. Send a message below.</p>
                      </c:otherwise>
                    </c:choose>
                  </div>

                  <form class="row" method="post" action="<c:url value='/control-hub/messages/send' />">
                    <input type="hidden" name="threadUserId" value="<c:out value='${activeThreadUser.id}' />" />
                    <input class="form-input" name="content" type="text" required placeholder="Write a reply to <c:out value='${activeThreadUser.userName}' />..." />
                    <button class="btn btn-primary" type="submit">
                      <span class="material-symbols-outlined icon-sm">send</span>
                      <span>Send</span>
                    </button>
                  </form>
                </c:when>
                <c:otherwise>
                  <p class="body-sm text-muted">Select a user on the left to view or send support messages.</p>
                </c:otherwise>
              </c:choose>
            </section>
          </div>
        </c:if>
      </div>

      <!-- Shared Popup Ban Modal (Reason Preset + Custom Message Option) -->
      <div id="banActionModal" class="modal-backdrop is-hidden" role="dialog" aria-modal="true" aria-labelledby="banModalTitle">
        <form id="banActionForm" class="modal-dialog card-accent-top" method="post" action="">
          <div class="modal-header">
            <div class="row-md">
              <span class="icon-box icon-box-error" style="width: 36px; height: 36px;">
                <span class="material-symbols-outlined icon-sm">gavel</span>
              </span>
              <div>
                <h2 id="banModalTitle" class="headline-sm">Suspend / Ban</h2>
                <p id="banModalSubtitle" class="body-sm text-muted">Select a violation reason and optional custom message.</p>
              </div>
            </div>
            <button class="btn-icon btn-icon-round" type="button" data-close-modal="banActionModal" aria-label="Close modal">
              <span class="material-symbols-outlined">close</span>
            </button>
          </div>

          <div class="modal-body stack-md">
            <div class="form-group">
              <label class="form-label" for="banReasonSelect">Ban Reason <span class="text-error">*</span></label>
              <select id="banReasonSelect" name="banReason" class="form-select" required
                      onchange="var wrap = document.getElementById('banCustomReasonWrap'); var inp = document.getElementById('banCustomReasonInput'); var isOther = this.value === 'OTHER'; if (wrap) wrap.classList.toggle('is-hidden', !isOther); if (inp) { inp.required = isOther; if (isOther) inp.focus(); }">
                <option value="Spam or Misleading Content">Spam or Misleading Content</option>
                <option value="Harassment or Abusive Behavior">Harassment or Abusive Behavior</option>
                <option value="Academic Dishonesty / Plagiarism">Academic Dishonesty / Plagiarism</option>
                <option value="Fraudulent Payment / Scam">Fraudulent Payment / Scam</option>
                <option value="Prohibited or Copyrighted Material">Prohibited or Copyrighted Material</option>
                <option value="Terms of Service Violation">Terms of Service Violation</option>
                <option value="OTHER">Other (Custom Reason)</option>
              </select>
            </div>

            <div id="banCustomReasonWrap" class="form-group is-hidden">
              <label class="form-label" for="banCustomReasonInput">Custom Ban Reason <span class="text-error">*</span></label>
              <input id="banCustomReasonInput" name="customBanReason" type="text" class="form-input" maxlength="160" placeholder="Enter a clear ban reason..." />
            </div>

            <div class="form-group">
              <label class="form-label" for="banCustomMessageInput">Custom Message to User (Optional)</label>
              <textarea id="banCustomMessageInput" name="banMessage" class="form-textarea" rows="3" placeholder="Explain specific details or how the user can appeal via Support..."></textarea>
            </div>
          </div>

          <div class="modal-footer">
            <button class="btn btn-ghost" type="button" data-close-modal="banActionModal">Cancel</button>
            <button class="btn btn-primary" type="submit" style="background-color: var(--color-error);">
              <span class="material-symbols-outlined icon-sm">block</span>
              <span>Confirm Ban</span>
            </button>
          </div>
        </form>
      </div>

      <!-- Popup Decline Payment Modal (Preset Decline Reasons + Custom Note) -->
      <div id="declinePaymentModal" class="modal-backdrop is-hidden" role="dialog" aria-modal="true" aria-labelledby="declinePayModalTitle">
        <form id="declinePaymentForm" class="modal-dialog card-accent-top" method="post" action="">
          <div class="modal-header">
            <div class="row-md">
              <span class="icon-box icon-box-error" style="width: 36px; height: 36px;">
                <span class="material-symbols-outlined icon-sm">receipt_long</span>
              </span>
              <div>
                <h2 id="declinePayModalTitle" class="headline-sm">Decline Tuition Payment</h2>
                <p id="declinePayModalSubtitle" class="body-sm text-muted">Select a decline reason and optional custom note for the student.</p>
              </div>
            </div>
            <button class="btn-icon btn-icon-round" type="button" data-close-modal="declinePaymentModal" aria-label="Close modal">
              <span class="material-symbols-outlined">close</span>
            </button>
          </div>

          <div class="modal-body stack-md">
            <div class="form-group">
              <label class="form-label" for="declineReasonSelect">Decline Reason <span class="text-error">*</span></label>
              <select id="declineReasonSelect" name="declineReason" class="form-select" required>
                <option value="Transaction ID (Last 6 Digits) Not Found">Transaction ID (Last 6 Digits) Not Found</option>
                <option value="Wallet Account Name Mismatch">Wallet Account Name Mismatch</option>
                <option value="Transferred Amount Does Not Match Tuition Fee">Transferred Amount Does Not Match Tuition Fee</option>
                <option value="Duplicate or Already Used Transaction">Duplicate or Already Used Transaction</option>
                <option value="Payment Not Received in Wallet">Payment Not Received in Wallet</option>
              </select>
            </div>

            <div class="form-group">
              <label class="form-label" for="declineAdminNoteInput">Additional Message to Student (Optional)</label>
              <textarea id="declineAdminNoteInput" name="adminNote" class="form-textarea" rows="3" placeholder="Explain what the student should check before resubmitting their payment..."></textarea>
            </div>
          </div>

          <div class="modal-footer">
            <button class="btn btn-ghost" type="button" data-close-modal="declinePaymentModal">Cancel</button>
            <button class="btn btn-primary" type="submit" style="background-color: var(--color-error);">
              <span class="material-symbols-outlined icon-sm">cancel</span>
              <span>Confirm Decline</span>
            </button>
          </div>
        </form>
      </div>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

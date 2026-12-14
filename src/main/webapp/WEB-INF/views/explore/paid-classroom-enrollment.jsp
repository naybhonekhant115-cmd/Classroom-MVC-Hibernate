<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Classroom Enrollment & Verification" scope="request" />
<c:set var="activeNav" value="explore" scope="request" />
<c:set var="alwaysShowHeader" value="true" scope="request" />
<c:set var="isPaidCls" value="${classroom.pricingType == 'PAID' && classroom.tuitionFee > 0}" />
<c:set var="hasReq" value="${classroom.requirementEnabled}" />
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
      <div class="page-container backdrop-preview" aria-hidden="true">
        <div class="grid-3">
          <div class="card"><div class="course-thumb course-thumb-indigo"></div></div>
          <div class="card"><div class="course-thumb course-thumb-emerald"></div></div>
          <div class="card"><div class="course-thumb course-thumb-slate"></div></div>
        </div>
      </div>

      <!-- Paid & Prerequisite Requirement Enrollment Modal -->
      <div class="modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="enrollModalTitle">
        <form class="modal-dialog modal-dialog-lg card-accent-top" method="post" enctype="multipart/form-data" action="<c:url value='/explore/classrooms/${classroom.id}/checkout' />">
          <input type="hidden" name="classroomId" value="<c:out value='${classroom.id}' />" />
          <input type="hidden" id="paymentMethodInput" name="paymentMethod" value="${isPaidCls ? 'KBZPAY' : 'FREE'}" />

          <div class="modal-header">
            <div class="stack-xs">
              <div class="row">
                <span class="icon-box icon-box-primary" style="width: 32px; height: 32px;">
                  <span class="material-symbols-outlined icon-sm">verified_user</span>
                </span>
                <h1 id="enrollModalTitle" class="headline-md">Classroom Enrollment Application</h1>
                <c:if test="${isPaidCls}">
                  <span class="badge badge-primary"><fmt:formatNumber value="${classroom.tuitionFee}" type="number" groupingUsed="true" /> MMK</span>
                </c:if>
                <c:if test="${hasReq}">
                  <span class="badge badge-secondary">Requirement Proof Required</span>
                </c:if>
              </div>
              <p class="body-md text-muted">
                <c:choose>
                  <c:when test="${isPaidCls && hasReq}">Submit your prerequisite requirement proof for Owner Teacher approval and your MMK tuition payment details.</c:when>
                  <c:when test="${hasReq}">Submit your prerequisite requirement proof (text or file) for Owner Teacher approval.</c:when>
                  <c:otherwise>Complete your one-time tuition payment in Myanmar Kyat (MMK) for Admin verification.</c:otherwise>
                </c:choose>
              </p>
            </div>
            <a class="btn-icon btn-icon-round" href="<c:url value='/explore/classrooms/${classroom.id}' />" aria-label="Close dialog">
              <span class="material-symbols-outlined">close</span>
            </a>
          </div>

          <div class="modal-body">
            <!-- Classroom Summary -->
            <div class="card-soft row-md row-wrap" style="align-items: stretch;">
              <div class="course-thumb course-thumb-violet" style="width: 190px; border-radius: var(--radius-md); flex-shrink: 0;">
                <c:choose>
                  <c:when test="${not empty classroom.coverPhoto}">
                    <img src="<c:url value='${classroom.coverPhoto}' />" alt="<c:out value='${classroom.className}' />" />
                  </c:when>
                  <c:otherwise>
                    <span class="material-symbols-outlined course-thumb-icon">school</span>
                  </c:otherwise>
                </c:choose>
                <span class="badge badge-glass course-thumb-tl"><c:out value="${empty classroom.level ? 'BEGINNER' : classroom.level}" /></span>
              </div>
              <div class="stack-sm" style="flex: 1; min-width: 240px;">
                <div class="row row-wrap">
                  <span class="badge badge-primary"><c:out value="${empty classroom.category ? 'Programming' : classroom.category}" /></span>
                  <span class="badge badge-secondary"><c:out value="${isPaidCls ? 'Paid Classroom' : 'Free Classroom'}" /></span>
                </div>
                <h2 class="title-lg"><c:out value="${classroom.className}" /></h2>
                <div class="row row-wrap body-sm text-muted">
                  <span>Owner Teacher: <strong style="color: var(--color-on-surface);"><c:out value="${classroom.ownerName}" /></strong></span>
                  <span>&bull;</span>
                  <span><c:out value="${classroom.studentCount}" /> enrolled</span>
                </div>
              </div>
            </div>

            <!-- 1. Prerequisite Requirement Proof Section (When Requirement is Enabled) -->
            <c:if test="${hasReq}">
              <section class="card stack-md" style="border-color: var(--color-primary-fixed-dim);">
                <div class="stack-xs">
                  <strong class="title-md row text-primary">
                    <span class="material-symbols-outlined icon-sm">fact_check</span>
                    <span>Step 1: Classroom Prerequisite Requirement Proof</span>
                  </strong>
                  <p class="body-sm text-muted">
                    <strong>Teacher's Requirement:</strong> <c:out value="${classroom.requirementDescription}" />
                  </p>
                </div>

                <div class="form-group">
                  <label class="form-label" for="reqProofText">Your Requirement Proof / Explanation <span class="text-error">*</span></label>
                  <textarea id="reqProofText" name="requirementProofText" class="form-textarea" rows="3" required
                            placeholder="Write your background, qualification details, or paste links as proof for the Owner Teacher..."><c:out value="${latestPaymentRequest.requirementProofText}" /></textarea>
                </div>

                <div class="form-group">
                  <label class="form-label" for="reqProofFile">Upload Supporting File or Certificate Image (Optional)</label>
                  <input id="reqProofFile" name="requirementFile" class="form-input" type="file" />
                  <span class="body-sm text-subtle">Your proof is sent directly to the classroom owner (<c:out value="${classroom.ownerName}" />) for approval.</span>
                </div>
              </section>
            </c:if>

            <!-- 2. Payment & Summary Split (When Classroom is Paid) -->
            <c:if test="${isPaidCls}">
              <div class="grid-12">
                <div class="col-7 stack-md">
                  <div class="row-between">
                    <span class="label-lg text-bold row"><span class="material-symbols-outlined icon-sm text-primary">account_balance_wallet</span> Select Payment Method (MMK)</span>
                    <span class="label-sm text-secondary row"><span class="material-symbols-outlined icon-xs">lock</span> Secure Checkout</span>
                  </div>

                  <div class="payment-tabs">
                    <button class="payment-tab is-active" data-payment-tab="KBZPAY" type="button">
                      <span>KBZPay</span>
                      <span class="label-sm text-primary">KPay Wallet</span>
                    </button>
                    <button class="payment-tab" data-payment-tab="WAVEPAY" type="button">
                      <span>WavePay</span>
                      <span class="label-sm text-muted">Wave Money</span>
                    </button>
                    <button class="payment-tab" data-payment-tab="AYAPAY" type="button">
                      <span>AYA Pay</span>
                      <span class="label-sm text-muted">AYA Wallet</span>
                    </button>
                    <button class="payment-tab" data-payment-tab="CARD" type="button">
                      <span>MPU / Card</span>
                      <span class="label-sm text-muted">MPU / VISA</span>
                    </button>
                  </div>

                  <!-- Mobile Wallet Fields -->
                  <div id="walletFieldsContainer" class="card-soft stack-md">
                    <div class="form-group">
                      <label class="form-label" for="walletAccountName">Wallet Account Name <span class="text-error">*</span></label>
                      <input id="walletAccountName" name="walletAccountName" class="form-input" type="text" required
                             placeholder="Full name registered on wallet"
                             value="<c:out value='${sessionScope.currentUser.userName}' />" />
                    </div>
                    <div class="form-group">
                      <label class="form-label" for="paymentReference">Transaction Last 6 Digits <span class="text-error">*</span></label>
                      <input id="paymentReference" name="paymentReference" class="form-input mono" type="text" required
                             minlength="6" maxlength="6" pattern="[0-9]{6}"
                             title="Please enter the exact last 6 digits of your transaction ID"
                             placeholder="e.g. 894120" />
                      <span class="body-sm text-muted">Payment remains pending until the Owner Teacher approves your requirement and Admin confirms payment.</span>
                    </div>
                  </div>

                  <!-- MPU / Card Fields -->
                  <div id="cardFieldsContainer" class="card-soft stack-md is-hidden">
                    <div class="form-group">
                      <label class="form-label" for="cardholderName">Cardholder Name</label>
                      <input id="cardholderName" name="cardholderName" class="form-input" type="text" placeholder="Full name on card" value="<c:out value='${sessionScope.currentUser.userName}' />" />
                    </div>
                    <div class="form-group">
                      <label class="form-label" for="cardNumber">MPU / VISA Card Number</label>
                      <input id="cardNumber" name="cardNumber" class="form-input mono" type="text" placeholder="9504 0000 1234 5678" />
                    </div>
                  </div>
                </div>

                <div class="col-5 stack-md">
                  <div class="card-soft stack-md">
                    <div class="row-between">
                      <strong class="label-lg">Tuition Breakdown</strong>
                      <span class="badge badge-primary">MMK</span>
                    </div>
                    <div class="stack-sm body-md">
                      <div class="row-between text-muted">
                        <span>Classroom Tuition Fee</span>
                        <span><fmt:formatNumber value="${classroom.tuitionFee}" type="number" groupingUsed="true" /> MMK</span>
                      </div>
                      <div class="row-between text-muted">
                        <span>Refund Protection</span>
                        <span class="label-sm text-secondary">100% Refund if Rejected</span>
                      </div>
                    </div>
                    <div class="divider"></div>
                    <div class="row-between">
                      <div>
                        <strong class="label-lg">Total Tuition</strong>
                        <div class="body-sm text-muted">One-time fee</div>
                      </div>
                      <div style="text-align: right;">
                        <div class="headline-md text-primary"><fmt:formatNumber value="${classroom.tuitionFee}" type="number" groupingUsed="true" /> MMK</div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </c:if>
          </div>

          <div class="modal-footer">
            <a class="btn btn-ghost" href="<c:url value='/explore/classrooms/${classroom.id}' />">Cancel</a>
            <button class="btn btn-primary btn-lg" type="submit">
              <span class="material-symbols-outlined icon-sm icon-filled">send</span>
              <span>Submit Enrollment Application</span>
            </button>
          </div>
        </form>
      </div>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

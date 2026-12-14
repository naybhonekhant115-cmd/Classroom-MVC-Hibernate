<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Teacher Credit Wallet & Payouts" scope="request" />
<c:set var="activeNav" value="wallet" scope="request" />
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
              <h1 class="headline-lg">Credit Balance &amp; Withdrawals</h1>
              <span class="badge badge-primary">
                <span class="material-symbols-outlined icon-xs">account_balance_wallet</span>
                Teacher Wallet
              </span>
            </div>
            <p class="body-md text-muted">
              You earn <strong>90%</strong> of every confirmed paid classroom enrollment (10% platform commission).
              Redeem credits anytime via your preferred payment method (3% withdrawal transaction fee applies).
            </p>
          </div>
          <div class="row">
            <a class="btn btn-secondary btn-sm" href="<c:url value='/explore' />">
              <span class="material-symbols-outlined icon-sm">explore</span>
              <span>Explore Classrooms</span>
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

        <!-- Wallet KPI Summary -->
        <section class="grid-4">
          <div class="card stack-xs">
            <span class="label-sm text-muted">AVAILABLE CREDIT</span>
            <div class="row-between">
              <strong class="headline-lg text-primary">
                <fmt:formatNumber value="${not empty walletUser.creditBalance ? walletUser.creditBalance : 0}" type="number" groupingUsed="true" /> MMK
              </strong>
              <span class="badge badge-primary">Redeemable</span>
            </div>
          </div>
          <div class="card stack-xs">
            <span class="label-sm text-muted">TOTAL EARNED (90%)</span>
            <div class="row-between">
              <strong class="headline-lg text-secondary">
                <fmt:formatNumber value="${not empty totalEarnedCredits ? totalEarnedCredits : 0}" type="number" groupingUsed="true" /> MMK
              </strong>
              <span class="badge badge-secondary">From Tuition</span>
            </div>
          </div>
          <div class="card stack-xs">
            <span class="label-sm text-muted">PENDING WITHDRAWALS</span>
            <div class="row-between">
              <strong class="headline-lg text-tertiary">
                <fmt:formatNumber value="${not empty pendingWithdrawnAmount ? pendingWithdrawnAmount : 0}" type="number" groupingUsed="true" /> MMK
              </strong>
              <span class="badge badge-tertiary">Processing</span>
            </div>
          </div>
          <div class="card stack-xs">
            <span class="label-sm text-muted">TOTAL REDEEMED</span>
            <div class="row-between">
              <strong class="headline-lg">
                <fmt:formatNumber value="${not empty totalWithdrawnAmount ? totalWithdrawnAmount : 0}" type="number" groupingUsed="true" /> MMK
              </strong>
              <span class="badge badge-primary">Completed</span>
            </div>
          </div>
        </section>

        <!-- Withdrawal Request Form -->
        <section class="card stack-md">
          <div class="row-between row-wrap">
            <div>
              <h2 class="title-lg">Request Credit Withdrawal</h2>
              <p class="body-sm text-muted">Admin will transfer your net payout to the selected payment account. Minimum withdrawal is <strong>50,000 MMK</strong> per transaction and carries a 3% transaction fee.</p>
            </div>
            <div class="row" style="gap: 6px;">
              <span class="badge badge-primary">Min: 50,000 MMK</span>
              <span class="badge badge-tertiary">3% Transaction Fee</span>
            </div>
          </div>

          <c:set var="availBalance" value="${not empty walletUser.creditBalance ? walletUser.creditBalance : 0}" />
          <form method="post" action="<c:url value='/wallet/withdraw' />" class="stack-md">
            <div class="grid-2">
              <div class="form-group">
                <label class="form-label" for="withdrawAmount">Withdrawal Amount (MMK) <span class="text-error">*</span></label>
                <input id="withdrawAmount"
                       class="form-input"
                       type="number"
                       name="requestedAmount"
                       min="50000"
                       max="${availBalance >= 50000 ? availBalance : 50000}"
                       value="${availBalance >= 50000 ? availBalance : ''}"
                       placeholder="Min 50,000 MMK"
                       required />
                <span class="body-sm text-muted">Minimum: <strong class="mono">50,000 MMK</strong> &bull; Max available: <strong class="mono"><fmt:formatNumber value="${availBalance}" type="number" groupingUsed="true" /> MMK</strong></span>
              </div>

              <div class="form-group">
                <label class="form-label" for="withdrawMethod">Payment Method <span class="text-error">*</span></label>
                <select id="withdrawMethod" class="form-select" name="paymentMethod" required>
                  <option value="KBZPay">KBZPay</option>
                  <option value="WavePay">WavePay</option>
                  <option value="AYA Pay">AYA Pay</option>
                  <option value="CB Pay">CB Pay</option>
                  <option value="MPU / Bank Transfer">MPU / Bank Transfer</option>
                </select>
              </div>
            </div>

            <div class="grid-2">
              <div class="form-group">
                <label class="form-label" for="withdrawAccountName">Account Holder Name <span class="text-error">*</span></label>
                <input id="withdrawAccountName"
                       class="form-input"
                       type="text"
                       name="accountName"
                       placeholder="e.g. Daw Mya Mya"
                       required />
              </div>

              <div class="form-group">
                <label class="form-label" for="withdrawAccountNumber">Account / Phone Number <span class="text-error">*</span></label>
                <input id="withdrawAccountNumber"
                       class="form-input"
                       type="text"
                       name="accountNumber"
                       placeholder="e.g. 09-XXXXXXXXX or Bank Account No."
                       required />
              </div>
            </div>

            <div class="form-group">
              <label class="form-label" for="withdrawNotes">Notes for Admin (Optional)</label>
              <input id="withdrawNotes"
                     class="form-input"
                     type="text"
                     name="notes"
                     placeholder="Any bank branch or payout instructions..." />
            </div>

            <!-- Live 3% Fee Breakdown -->
            <div class="card-soft row-between row-wrap">
              <div class="stack-xs">
                <span class="label-sm text-muted">PAYOUT PREVIEW</span>
                <div class="body-sm">
                  Requested: <strong id="previewRequested">0</strong> MMK
                  &bull; 3% Fee: <strong class="text-error" id="previewFee">0</strong> MMK
                  &bull; Net Payout: <strong class="text-secondary" id="previewNet">0</strong> MMK
                </div>
              </div>
              <button class="btn btn-primary" type="submit" ${availBalance < 50000 ? 'disabled' : ''}>
                <span class="material-symbols-outlined icon-sm">payments</span>
                <span><c:out value="${availBalance < 50000 ? 'Need at least 50,000 MMK' : 'Submit Withdrawal Request'}" /></span>
              </button>
            </div>
          </form>
        </section>

        <!-- Withdrawal Transaction History -->
        <section class="card stack-md">
          <div>
            <h2 class="title-lg">Withdrawal Transaction History</h2>
            <p class="body-sm text-muted">Track the status of your payout requests (PENDING, COMPLETED, or DECLINED with automatic credit refund).</p>
          </div>

          <c:choose>
            <c:when test="${not empty withdrawals}">
              <div class="stack-sm">
                <c:forEach var="w" items="${withdrawals}">
                  <div class="card-soft stack-xs">
                    <div class="row-between row-wrap">
                      <div class="row row-wrap">
                        <span class="badge badge-primary"><c:out value="${w.paymentMethod}" /></span>
                        <strong class="title-md">
                          Net Payout: <fmt:formatNumber value="${w.netAmount}" type="number" groupingUsed="true" /> <c:out value="${w.currency}" />
                        </strong>
                        <span class="body-sm text-muted">
                          (Requested <fmt:formatNumber value="${w.requestedAmount}" type="number" groupingUsed="true" /> MMK &minus; 3% Fee <fmt:formatNumber value="${w.transactionFee}" type="number" groupingUsed="true" /> MMK)
                        </span>
                      </div>
                      <span class="badge ${w.status == 'COMPLETED' ? 'badge-secondary' : (w.status == 'DECLINED' ? 'badge-error' : 'badge-tertiary')}">
                        <c:out value="${w.status}" />
                      </span>
                    </div>
                    <div class="body-sm text-muted">
                      Payout Account: <strong><c:out value="${w.accountName}" /></strong> (<span class="mono"><c:out value="${w.accountNumber}" /></span>)
                      &bull; Requested: <c:out value="${w.createdAt}" />
                      <c:if test="${w.status != 'PENDING' && not empty w.updatedAt}"> &bull; Updated: <c:out value="${w.updatedAt}" /></c:if>
                    </div>
                    <c:if test="${not empty w.adminNote}">
                      <div class="body-sm ${w.status == 'DECLINED' ? 'text-error' : (w.status == 'COMPLETED' ? 'text-secondary' : 'text-subtle')}">
                        Note / Remarks: <strong><c:out value="${w.adminNote}" /></strong>
                      </div>
                    </c:if>
                  </div>
                </c:forEach>
              </div>
            </c:when>
            <c:otherwise>
              <p class="body-sm text-muted">No withdrawal requests submitted yet.</p>
            </c:otherwise>
          </c:choose>
        </section>

        <!-- Student Tuition Earnings Breakdown (90% Teacher Credit) -->
        <section class="card stack-md">
          <div>
            <h2 class="title-lg">Classroom Tuition Earnings (90% Credit)</h2>
            <p class="body-sm text-muted">Confirmed student payments for classrooms you own. Admin deducts a 10% commission and credits 90% to your wallet.</p>
          </div>

          <c:choose>
            <c:when test="${not empty earnings}">
              <div class="stack-sm">
                <c:forEach var="e" items="${earnings}">
                  <div class="card-soft row-between row-wrap">
                    <div class="stack-xs">
                      <div class="row row-wrap">
                        <strong class="label-lg"><c:out value="${e.classroomName}" /></strong>
                        <span>&bull;</span>
                        <span class="body-sm text-muted">Student: <a class="text-primary" href="<c:url value='/profile/${e.studentId}' />"><strong><c:out value="${e.studentName}" /></strong></a></span>
                      </div>
                      <div class="body-sm text-muted">
                        Tuition Paid: <strong><fmt:formatNumber value="${e.amount}" type="number" groupingUsed="true" /> MMK</strong>
                        &bull; Admin Commission (10%): <strong class="text-error">-<fmt:formatNumber value="${e.adminCommissionAmount}" type="number" groupingUsed="true" /> MMK</strong>
                        &bull; Confirmed: <c:out value="${e.createdAt}" />
                      </div>
                    </div>
                    <span class="badge badge-secondary">
                      +<fmt:formatNumber value="${e.teacherCreditAmount}" type="number" groupingUsed="true" /> MMK
                    </span>
                  </div>
                </c:forEach>
              </div>
            </c:when>
            <c:otherwise>
              <p class="body-sm text-muted">No confirmed paid student enrollments yet.</p>
            </c:otherwise>
          </c:choose>
        </section>

      </div>
    </main>
  </div>

  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
  <script>
    (function() {
      var input = document.getElementById('withdrawAmount');
      var reqEl = document.getElementById('previewRequested');
      var feeEl = document.getElementById('previewFee');
      var netEl = document.getElementById('previewNet');
      function updatePreview() {
        var val = parseInt(input && input.value ? input.value : '0', 10);
        if (isNaN(val) || val < 0) val = 0;
        var fee = Math.round(val * 0.03);
        var net = Math.max(0, val - fee);
        if (reqEl) reqEl.textContent = val.toLocaleString();
        if (feeEl) feeEl.textContent = fee.toLocaleString();
        if (netEl) netEl.textContent = net.toLocaleString();
      }
      if (input) {
        input.addEventListener('input', updatePreview);
        updatePreview();
      }
    })();
  </script>
</body>
</html>

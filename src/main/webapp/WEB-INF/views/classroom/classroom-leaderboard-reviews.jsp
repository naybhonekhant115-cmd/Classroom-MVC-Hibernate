<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Leaderboard & Reviews" scope="request" />
<c:set var="activeNav" value="my-classrooms" scope="request" />
<c:set var="activeTab" value="leaderboard" scope="request" />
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

        <!-- 8-Col Leaderboard + 4-Col Course Reviews -->
        <div class="grid-12">
          <div class="col-8 stack-lg">
            <!-- Current Student Rank Banner (if logged-in user is ranked in this cohort) -->
            <c:if test="${not empty myRank}">
              <section class="card row-between row-wrap" style="border-left: 4px solid var(--color-primary-container);">
                <div class="row-md">
                  <span class="icon-box icon-box-primary"><span class="material-symbols-outlined icon-lg">military_tech</span></span>
                  <div class="stack-xs">
                    <span class="label-sm text-primary">YOUR COHORT STANDING</span>
                    <strong class="title-lg">Rank #<c:out value="${myRank.rank}" /> &mdash; <c:out value="${myRank.studentName}" /></strong>
                  </div>
                </div>
                <div class="row-md">
                  <div style="text-align: right;">
                    <div class="label-sm text-muted">GRADED</div>
                    <strong class="title-md text-secondary">
                      <c:out value="${myRank.gradedCount}" /><c:if test="${not empty totalAssignments}"> / <c:out value="${totalAssignments}" /></c:if>
                    </strong>
                  </div>
                  <div style="text-align: right;">
                    <div class="label-sm text-muted">TOTAL SCORE</div>
                    <strong class="headline-sm text-primary"><c:out value="${myRank.totalScore}" /> pts</strong>
                  </div>
                </div>
              </section>
            </c:if>

            <!-- Top 3 Student Podium -->
            <section class="stack-md">
              <div class="row-between row-wrap">
                <h2 class="headline-sm row"><span class="material-symbols-outlined text-primary">emoji_events</span> Cohort Standings &amp; Podium</h2>
                <span class="label-sm text-muted row">
                  <span class="material-symbols-outlined icon-sm text-secondary">leaderboard</span>
                  <c:choose>
                    <c:when test="${not empty studentRanks}">
                      <span><c:out value="${studentRanks.size()}" /> enrolled student<c:if test="${studentRanks.size() != 1}">s</c:if></span>
                    </c:when>
                    <c:when test="${clsId == 'demo'}">
                      <span>Demo Preview</span>
                    </c:when>
                    <c:otherwise>
                      <span>Live Cohort Standings</span>
                    </c:otherwise>
                  </c:choose>
                </span>
              </div>

              <c:choose>
                <c:when test="${not empty studentRanks}">
                  <c:set var="first" value="${studentRanks[0]}" />
                  <c:set var="second" value="${studentRanks.size() >= 2 ? studentRanks[1] : null}" />
                  <c:set var="third" value="${studentRanks.size() >= 3 ? studentRanks[2] : null}" />

                  <div class="podium-grid">
                    <!-- #2 Silver (Left slot) -->
                    <c:choose>
                      <c:when test="${not empty second}">
                        <div class="podium-card">
                          <span class="badge badge-neutral">#2 Silver</span>
                          <a href="<c:url value='/profile/${second.studentId}' />" title="View profile">
                            <span class="avatar avatar-lg">
                              <c:out value="${not empty second.studentName ? second.studentName.substring(0, 1).toUpperCase() : 'S'}" />
                            </span>
                          </a>
                          <div>
                            <h3 class="title-md"><a class="text-primary" href="<c:url value='/profile/${second.studentId}' />"><c:out value="${second.studentName}" /></a></h3>
                            <p class="body-sm text-muted">Runner-Up</p>
                          </div>
                          <div class="podium-metrics">
                            <div><div class="label-sm text-muted">SCORE</div><strong class="title-lg"><c:out value="${second.totalScore}" /></strong></div>
                            <div>
                              <div class="label-sm text-muted">GRADED</div>
                              <strong class="title-lg text-secondary">
                                <c:out value="${second.gradedCount}" /><c:if test="${not empty totalAssignments && totalAssignments > 0}">/<c:out value="${totalAssignments}" /></c:if>
                              </strong>
                            </div>
                          </div>
                        </div>
                      </c:when>
                      <c:otherwise>
                        <div class="podium-card" style="opacity: 0.55;">
                          <span class="badge badge-neutral">#2 Silver</span>
                          <span class="avatar avatar-lg">2</span>
                          <div>
                            <h3 class="title-md text-muted">Open Spot</h3>
                            <p class="body-sm text-muted">Awaiting #2 rank</p>
                          </div>
                          <div class="podium-metrics">
                            <div><div class="label-sm text-muted">SCORE</div><strong class="title-lg">&mdash;</strong></div>
                            <div><div class="label-sm text-muted">GRADED</div><strong class="title-lg text-muted">&mdash;</strong></div>
                          </div>
                        </div>
                      </c:otherwise>
                    </c:choose>

                    <!-- #1 Gold Champion (Center slot) -->
                    <div class="podium-card podium-card-gold">
                      <span class="badge badge-tertiary"><span class="material-symbols-outlined icon-xs icon-filled text-star">workspace_premium</span> #1 Champion</span>
                      <a href="<c:url value='/profile/${first.studentId}' />" title="View profile">
                        <span class="avatar avatar-xl avatar-indigo">
                          <c:out value="${not empty first.studentName ? first.studentName.substring(0, 1).toUpperCase() : '1'}" />
                        </span>
                      </a>
                      <div>
                        <h3 class="title-lg"><a class="text-primary" href="<c:url value='/profile/${first.studentId}' />"><c:out value="${first.studentName}" /></a></h3>
                        <p class="body-sm text-muted">Top Ranked Student</p>
                      </div>
                      <div class="podium-metrics">
                        <div><div class="label-sm text-primary">TOTAL SCORE</div><strong class="headline-sm text-primary"><c:out value="${first.totalScore}" /></strong></div>
                        <div>
                          <div class="label-sm text-secondary">GRADED</div>
                          <strong class="headline-sm text-secondary">
                            <c:out value="${first.gradedCount}" /><c:if test="${not empty totalAssignments && totalAssignments > 0}">/<c:out value="${totalAssignments}" /></c:if>
                          </strong>
                        </div>
                      </div>
                      <span class="badge badge-primary">Leading Cohort</span>
                    </div>

                    <!-- #3 Bronze (Right slot) -->
                    <c:choose>
                      <c:when test="${not empty third}">
                        <div class="podium-card">
                          <span class="badge badge-tertiary">#3 Bronze</span>
                          <a href="<c:url value='/profile/${third.studentId}' />" title="View profile">
                            <span class="avatar avatar-lg">
                              <c:out value="${not empty third.studentName ? third.studentName.substring(0, 1).toUpperCase() : 'S'}" />
                            </span>
                          </a>
                          <div>
                            <h3 class="title-md"><a class="text-primary" href="<c:url value='/profile/${third.studentId}' />"><c:out value="${third.studentName}" /></a></h3>
                            <p class="body-sm text-muted">Top 3 Finisher</p>
                          </div>
                          <div class="podium-metrics">
                            <div><div class="label-sm text-muted">SCORE</div><strong class="title-lg"><c:out value="${third.totalScore}" /></strong></div>
                            <div>
                              <div class="label-sm text-muted">GRADED</div>
                              <strong class="title-lg text-secondary">
                                <c:out value="${third.gradedCount}" /><c:if test="${not empty totalAssignments && totalAssignments > 0}">/<c:out value="${totalAssignments}" /></c:if>
                              </strong>
                            </div>
                          </div>
                        </div>
                      </c:when>
                      <c:otherwise>
                        <div class="podium-card" style="opacity: 0.55;">
                          <span class="badge badge-neutral">#3 Bronze</span>
                          <span class="avatar avatar-lg">3</span>
                          <div>
                            <h3 class="title-md text-muted">Open Spot</h3>
                            <p class="body-sm text-muted">Awaiting #3 rank</p>
                          </div>
                          <div class="podium-metrics">
                            <div><div class="label-sm text-muted">SCORE</div><strong class="title-lg">&mdash;</strong></div>
                            <div><div class="label-sm text-muted">GRADED</div><strong class="title-lg text-muted">&mdash;</strong></div>
                          </div>
                        </div>
                      </c:otherwise>
                    </c:choose>
                  </div>
                </c:when>

                <c:when test="${clsId == 'demo'}">
                  <div class="podium-grid">
                    <div class="podium-card">
                      <span class="badge badge-neutral">#2 Silver</span>
                      <span class="avatar avatar-lg">MV</span>
                      <div>
                        <h3 class="title-md">Marcus Vance</h3>
                        <p class="body-sm text-muted">Staff UI Architect</p>
                      </div>
                      <div class="podium-metrics">
                        <div><div class="label-sm text-muted">SCORE</div><strong class="title-lg">940</strong></div>
                        <div><div class="label-sm text-muted">GRADED</div><strong class="title-lg text-secondary">4/4</strong></div>
                      </div>
                    </div>
                    <div class="podium-card podium-card-gold">
                      <span class="badge badge-tertiary"><span class="material-symbols-outlined icon-xs icon-filled text-star">workspace_premium</span> #1 Champion</span>
                      <span class="avatar avatar-xl avatar-indigo">ER</span>
                      <div>
                        <h3 class="title-lg">Elena Rostova</h3>
                        <p class="body-sm text-muted">Senior Frontend Engineer</p>
                      </div>
                      <div class="podium-metrics">
                        <div><div class="label-sm text-primary">TOTAL SCORE</div><strong class="headline-sm text-primary">985</strong></div>
                        <div><div class="label-sm text-secondary">GRADED</div><strong class="headline-sm text-secondary">4/4</strong></div>
                      </div>
                      <span class="badge badge-primary">+45 pts this week</span>
                    </div>
                    <div class="podium-card">
                      <span class="badge badge-tertiary">#3 Bronze</span>
                      <span class="avatar avatar-lg">AP</span>
                      <div>
                        <h3 class="title-md">Aisha Patel</h3>
                        <p class="body-sm text-muted">Lead Systems Specialist</p>
                      </div>
                      <div class="podium-metrics">
                        <div><div class="label-sm text-muted">SCORE</div><strong class="title-lg">915</strong></div>
                        <div><div class="label-sm text-muted">GRADED</div><strong class="title-lg text-secondary">4/4</strong></div>
                      </div>
                    </div>
                  </div>
                </c:when>

                <c:otherwise>
                  <div class="card stack-sm" style="text-align: center; padding: 28px;">
                    <span class="material-symbols-outlined text-muted" style="font-size: 32px;">emoji_events</span>
                    <h3 class="title-md">No student rankings yet</h3>
                    <p class="body-sm text-muted">Once students join this classroom and assignments are graded, the cohort podium and standings will appear here.</p>
                  </div>
                </c:otherwise>
              </c:choose>
            </section>

            <!-- Full Student Ranking Table (Maps directly to StudentRankModel) -->
            <section class="card card-flush">
              <div class="row-between row-wrap" style="padding: 14px 16px; background: var(--color-surface-low);">
                <div class="segmented-control" role="group" aria-label="Leaderboard filter">
                  <button class="segmented-btn is-active" type="button" data-leaderboard-filter="all">All Cohort</button>
                  <button class="segmented-btn" type="button" data-leaderboard-filter="top10">Top 10</button>
                  <button class="segmented-btn" type="button" data-leaderboard-filter="graded">Graded Only</button>
                </div>
                <div class="input-with-icon" style="width: 240px;">
                  <span class="material-symbols-outlined icon-sm">search</span>
                  <input id="leaderboardSearchInput" class="form-input" style="padding-top: 6px; padding-bottom: 6px;" type="text" placeholder="Search student..." />
                </div>
              </div>

              <div class="table-wrap">
                <table id="leaderboardTable" class="data-table">
                  <thead>
                    <tr>
                      <th style="width: 72px; text-align: center;">Rank</th>
                      <th>Student</th>
                      <th style="text-align: center;">Graded Count</th>
                      <th style="text-align: right;">Total Score</th>
                    </tr>
                  </thead>
                  <tbody>
                    <c:choose>
                      <c:when test="${not empty studentRanks}">
                        <c:forEach var="sr" items="${studentRanks}">
                          <c:set var="isCurrentUser" value="${not empty sessionScope.currentUser && sessionScope.currentUser.id == sr.studentId}" />
                          <tr data-rank="${sr.rank}"
                              data-graded="${sr.gradedCount}"
                              data-name="<c:out value='${sr.studentName}' />"
                              style="${isCurrentUser ? 'background-color: var(--color-primary-fixed);' : ''}">
                            <td style="text-align: center;">
                              <strong class="${sr.rank <= 3 ? 'text-primary' : ''}">#<c:out value="${sr.rank}" /></strong>
                            </td>
                            <td>
                              <div class="row">
                                <a class="row" href="<c:url value='/profile/${sr.studentId}' />" title="View profile" style="text-decoration: none;">
                                  <span class="avatar avatar-sm ${isCurrentUser ? 'avatar-indigo' : ''}">
                                    <c:out value="${not empty sr.studentName ? sr.studentName.substring(0, 1).toUpperCase() : 'S'}" />
                                  </span>
                                  <strong class="text-primary"><c:out value="${sr.studentName}" /></strong>
                                </a>
                                <c:if test="${isCurrentUser}">
                                  <span class="badge badge-primary">You</span>
                                </c:if>
                              </div>
                            </td>
                            <td style="text-align: center;">
                              <span class="badge ${sr.gradedCount > 0 ? 'badge-secondary' : 'badge-neutral'}">
                                <c:out value="${sr.gradedCount}" /> graded
                              </span>
                            </td>
                            <td style="text-align: right;">
                              <strong class="text-primary"><c:out value="${sr.totalScore}" /> pts</strong>
                            </td>
                          </tr>
                        </c:forEach>
                      </c:when>
                      <c:when test="${clsId == 'demo'}">
                        <tr data-rank="4" data-graded="4" data-name="Daniel Cho">
                          <td style="text-align: center;"><strong>#4</strong></td>
                          <td><div class="row"><span class="avatar avatar-sm avatar-indigo">DC</span><strong>Daniel Cho</strong></div></td>
                          <td style="text-align: center;"><span class="badge badge-secondary">4 graded</span></td>
                          <td style="text-align: right;"><strong class="text-primary">890 pts</strong></td>
                        </tr>
                        <tr data-rank="5" data-graded="4" data-name="Sofia Kowalski">
                          <td style="text-align: center;"><strong>#5</strong></td>
                          <td><div class="row"><span class="avatar avatar-sm">SK</span><strong>Sofia Kowalski</strong></div></td>
                          <td style="text-align: center;"><span class="badge badge-secondary">4 graded</span></td>
                          <td style="text-align: right;"><strong class="text-primary">875 pts</strong></td>
                        </tr>
                        <tr data-rank="6" data-graded="3" data-name="Alex Rivera">
                          <td style="text-align: center;"><strong>#6</strong></td>
                          <td><div class="row"><span class="avatar avatar-sm">AR</span><strong>Alex Rivera</strong></div></td>
                          <td style="text-align: center;"><span class="badge badge-neutral">3 graded</span></td>
                          <td style="text-align: right;"><strong class="text-primary">820 pts</strong></td>
                        </tr>
                      </c:when>
                      <c:otherwise>
                        <tr>
                          <td colspan="4" class="body-sm text-muted" style="text-align: center; padding: 24px;">
                            No enrolled students found in this classroom yet.
                          </td>
                        </tr>
                      </c:otherwise>
                    </c:choose>
                  </tbody>
                </table>
              </div>
            </section>
          </div>

          <!-- Right 4-Col Real Cohort Metrics & Quick Actions -->
          <aside class="col-4 stack-lg">
            <section class="card stack-md">
              <h2 class="title-lg row"><span class="material-symbols-outlined text-primary">analytics</span> Cohort Metrics</h2>
              <div class="grid-2">
                <div class="card-soft stack-xs">
                  <span class="label-sm text-muted">STUDENTS</span>
                  <strong class="headline-md text-primary"><c:out value="${not empty studentRanks ? studentRanks.size() : 0}" /></strong>
                </div>
                <div class="card-soft stack-xs">
                  <span class="label-sm text-muted">ASSIGNMENTS</span>
                  <strong class="headline-md text-secondary"><c:out value="${not empty totalAssignments ? totalAssignments : 0}" /></strong>
                </div>
                <div class="card-soft stack-xs">
                  <span class="label-sm text-muted">GRADED WORK</span>
                  <strong class="headline-md"><c:out value="${not empty totalGradedCount ? totalGradedCount : 0}" /></strong>
                </div>
                <div class="card-soft stack-xs">
                  <span class="label-sm text-muted">TOTAL POINTS</span>
                  <strong class="headline-md text-primary"><c:out value="${not empty totalCohortPoints ? totalCohortPoints : 0}" /></strong>
                </div>
              </div>
            </section>
          </aside>
        </div>
      </div>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

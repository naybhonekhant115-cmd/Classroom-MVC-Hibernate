<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Explore Classrooms" scope="request" />
<c:set var="activeNav" value="explore" scope="request" />
<c:set var="alwaysShowHeader" value="true" scope="request" />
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
        <div class="stack-lg">
          <!-- Main Catalog Area (Full Width - Quick Action Sidebar Removed) -->
          <div class="stack-lg">
            <section class="card stack-md">
              <div class="row-between row-wrap">
                <div class="stack-xs">
                  <span class="eyebrow">Global Directory</span>
                  <h1 class="headline-lg">Explore Public Classrooms</h1>
                </div>
                <p id="classroom-count-label" class="body-md text-muted">
                  Showing <c:out value="${not empty publicClassrooms ? publicClassrooms.size() : 0}" /> public classroom(s)
                </p>
              </div>

              <div class="row-between row-wrap">
                <div class="pill-group" role="group" aria-label="Category filters">
                  <button class="filter-pill is-active" data-filter-category="All" type="button">All</button>
                  <c:choose>
                    <c:when test="${not empty categories}">
                      <c:forEach var="cat" items="${categories}">
                        <button class="filter-pill" data-filter-category="<c:out value='${cat.name}' />" type="button"><c:out value="${cat.name}" /></button>
                      </c:forEach>
                    </c:when>
                    <c:otherwise>
                      <button class="filter-pill" data-filter-category="Programming" type="button">Programming</button>
                      <button class="filter-pill" data-filter-category="Design" type="button">Design</button>
                      <button class="filter-pill" data-filter-category="Business" type="button">Business</button>
                      <button class="filter-pill" data-filter-category="Math" type="button">Math</button>
                      <button class="filter-pill" data-filter-category="Languages" type="button">Languages</button>
                    </c:otherwise>
                  </c:choose>
                </div>

                <div class="row row-wrap">
                  <div class="pill-group" role="group" aria-label="Pricing filters">
                    <button class="filter-pill is-active" data-filter-pricing="All" type="button">All Pricing</button>
                    <button class="filter-pill" data-filter-pricing="Free" type="button">Free</button>
                    <button class="filter-pill" data-filter-pricing="Paid" type="button">Paid (MMK)</button>
                  </div>
                  <select id="sort-select" class="form-select" style="width: auto; padding-right: 32px;" aria-label="Sort classrooms">
                    <option value="newest">Newest</option>
                    <option value="popular">Most Popular</option>
                    <option value="rating">Highest Rated</option>
                  </select>
                </div>
              </div>
            </section>

            <!-- Classrooms Grid (Live Database List) -->
            <c:choose>
              <c:when test="${not empty publicClassrooms}">
                <section id="classrooms-grid" class="grid-4" data-page-size="30">
                  <c:forEach var="cls" items="${publicClassrooms}" varStatus="st">
                    <c:set var="isPaidCls" value="${cls.pricingType == 'PAID' && cls.tuitionFee > 0}" />
                    <article class="course-card"
                             data-category="<c:out value='${empty cls.category ? "Programming" : cls.category}' />"
                             data-pricing="${isPaidCls ? 'Paid' : 'Free'}"
                             data-rating="<c:out value='${cls.averageRating}' />"
                             data-students="<c:out value='${cls.studentCount}' />"
                             data-newest="${10000 - st.index}">
                      <div class="course-thumb ${isPaidCls ? 'course-thumb-violet' : 'course-thumb-indigo'}">
                        <c:choose>
                          <c:when test="${not empty cls.coverPhoto}">
                            <img src="<c:url value='${cls.coverPhoto}' />" alt="<c:out value='${cls.className}' />" />
                          </c:when>
                          <c:otherwise>
                            <span class="material-symbols-outlined course-thumb-icon">school</span>
                          </c:otherwise>
                        </c:choose>
                        <span class="badge badge-glass course-thumb-tl">
                          <span class="material-symbols-outlined icon-xs">public</span> <c:out value="${empty cls.level ? 'OPEN' : cls.level}" />
                        </span>
                        <c:choose>
                          <c:when test="${isPaidCls}">
                            <span class="badge badge-primary-solid course-thumb-tr"><fmt:formatNumber value="${cls.tuitionFee}" type="number" groupingUsed="true" /> MMK</span>
                          </c:when>
                          <c:otherwise>
                            <span class="badge badge-secondary-solid course-thumb-tr">Free</span>
                          </c:otherwise>
                        </c:choose>
                      </div>
                      <div class="course-card-body">
                        <div class="stack-sm">
                          <div class="row-between">
                            <span class="badge badge-neutral"><c:out value="${empty cls.category ? 'Programming' : cls.category}" /></span>
                            <c:choose>
                              <c:when test="${isPaidCls}">
                                <span class="label-md text-primary text-bold"><fmt:formatNumber value="${cls.tuitionFee}" type="number" groupingUsed="true" /> MMK</span>
                              </c:when>
                              <c:otherwise>
                                <span class="label-md text-secondary text-bold">Free</span>
                              </c:otherwise>
                            </c:choose>
                          </div>
                          <h2 class="title-lg line-clamp-2"><a href="<c:url value='/explore/classrooms/${cls.id}' />" style="color: inherit;"><c:out value="${cls.className}" /></a></h2>
                          <c:if test="${not empty cls.description}">
                            <p class="body-sm text-muted line-clamp-2"><c:out value="${cls.description}" /></p>
                          </c:if>
                          <a class="row" href="<c:url value='/profile/${cls.ownerId}' />" title="View instructor profile" style="text-decoration: none;">
                            <span class="avatar avatar-sm avatar-indigo">
                              <c:choose>
                                <c:when test="${not empty cls.ownerProfilePhoto}">
                                  <img src="<c:url value='${cls.ownerProfilePhoto}' />" alt="Instructor" />
                                </c:when>
                                <c:otherwise>
                                  <c:out value="${not empty cls.ownerName ? cls.ownerName.substring(0, 1).toUpperCase() : 'T'}" />
                                </c:otherwise>
                              </c:choose>
                            </span>
                            <span class="body-md text-muted truncate"><c:out value="${cls.ownerName}" /></span>
                          </a>
                        </div>
                        <div class="stack-sm">
                          <div class="row-between row-wrap" style="gap: 6px;">
                            <span class="row body-sm" style="gap: 4px;">
                              <span class="material-symbols-outlined icon-xs ${cls.ratingCount > 0 ? 'icon-filled text-star' : 'text-muted'}">star</span>
                              <c:choose>
                                <c:when test="${cls.ratingCount > 0}">
                                  <strong><fmt:formatNumber value="${cls.averageRating}" minFractionDigits="1" maxFractionDigits="1" /></strong>
                                  <span class="text-muted">(<c:out value="${cls.ratingCount}" /> vote<c:if test="${cls.ratingCount != 1}">s</c:if>)</span>
                                </c:when>
                                <c:otherwise>
                                  <span class="text-muted">0.0 (0 votes)</span>
                                </c:otherwise>
                              </c:choose>
                            </span>
                            <span class="row body-sm text-muted">
                              <span class="material-symbols-outlined icon-xs">group</span>
                              <span>
                                <c:out value="${cls.studentCount}" />
                                <c:if test="${cls.enrollLimitEnabled && cls.maxStudents > 0}"> / <c:out value="${cls.maxStudents}" /></c:if>
                                enrolled
                              </span>
                            </span>
                          </div>
                          <c:if test="${cls.enrollLimitEnabled && cls.maxStudents > 0}">
                            <div>
                              <c:choose>
                                <c:when test="${cls.enrollmentFull}">
                                  <span class="badge badge-error">Class Full</span>
                                </c:when>
                                <c:otherwise>
                                  <span class="badge badge-tertiary">Only <c:out value="${cls.spotsLeft}" /> spot<c:if test="${cls.spotsLeft != 1}">s</c:if> left!</span>
                                </c:otherwise>
                              </c:choose>
                            </div>
                          </c:if>
                          <c:if test="${cls.enrollDurationEnabled && not empty cls.enrollDeadlineIso}">
                            <div class="row" style="gap: 6px; font-size: 12px; color: #b45309; font-weight: 600;">
                              <span class="material-symbols-outlined icon-xs" style="color: #d97706;">local_fire_department</span>
                              <span data-fomo-countdown="<c:out value='${cls.enrollDeadlineIso}' />">Checking deadline...</span>
                            </div>
                          </c:if>
                          <c:choose>
                            <c:when test="${cls.role == 'TEACHER'}">
                              <a class="btn btn-primary btn-block" href="<c:url value='/classrooms/${cls.id}/stream' />">
                                <span>Go to Classroom</span>
                                <span class="material-symbols-outlined icon-xs">arrow_forward</span>
                              </a>
                            </c:when>
                            <c:when test="${cls.role == 'STUDENT'}">
                              <a class="btn btn-primary btn-block" href="<c:url value='/classrooms/${cls.id}/student' />">
                                <span>Go to Classroom</span>
                                <span class="material-symbols-outlined icon-xs">arrow_forward</span>
                              </a>
                            </c:when>
                            <c:when test="${cls.enrollmentClosed}">
                              <a class="btn btn-secondary btn-block" href="<c:url value='/explore/classrooms/${cls.id}' />">Enrollment Closed</a>
                            </c:when>
                            <c:when test="${cls.enrollmentFull}">
                              <a class="btn btn-secondary btn-block" href="<c:url value='/explore/classrooms/${cls.id}' />">Class Full (<c:out value="${cls.maxStudents}" />/<c:out value="${cls.maxStudents}" />)</a>
                            </c:when>
                            <c:otherwise>
                              <a class="btn btn-primary btn-block" href="<c:url value='/explore/classrooms/${cls.id}' />">
                                <c:choose>
                                  <c:when test="${isPaidCls}">View &amp; Buy (<fmt:formatNumber value="${cls.tuitionFee}" type="number" groupingUsed="true" /> MMK)</c:when>
                                  <c:otherwise>View &amp; Enroll</c:otherwise>
                                </c:choose>
                              </a>
                            </c:otherwise>
                          </c:choose>
                        </div>
                      </div>
                    </article>
                  </c:forEach>
                </section>

                <!-- Pagination Bar (30 Classrooms Per Page) -->
                <nav id="explore-pagination" class="card row-between row-wrap" aria-label="Classroom pages" style="padding: 12px 16px; margin-top: 12px;">
                  <span id="explore-page-info" class="body-sm text-muted">Page 1 of 1 &bull; 30 per page</span>
                  <div id="explore-page-buttons" class="row row-wrap" style="gap: 6px;"></div>
                </nav>
              </c:when>

              <c:otherwise>
                <section class="card stack-sm" style="text-align: center; padding: 40px 24px;">
                  <span class="material-symbols-outlined text-muted" style="font-size: 38px;">explore</span>
                  <h2 class="title-lg">No public classrooms found</h2>
                  <p class="body-sm text-muted">
                    <c:choose>
                      <c:when test="${not empty param.q}">No public classrooms matched "<c:out value='${param.q}' />". Try clearing your search.</c:when>
                      <c:otherwise>Create a public classroom to list it in the global directory.</c:otherwise>
                    </c:choose>
                  </p>
                  <div class="row" style="justify-content: center;">
                    <c:if test="${not empty param.q}">
                      <a class="btn btn-secondary btn-sm" href="<c:url value='/explore' />">Clear Search</a>
                    </c:if>
                    <a class="btn btn-primary btn-sm" href="<c:url value='/classrooms/create' />">+ Create Classroom</a>
                  </div>
                </section>
              </c:otherwise>
            </c:choose>
          </div>
        </div>
      </div>
    </main>
  </div>
  <script src="<c:url value='/js/app.js?v=20261204a' />"></script>
</body>
</html>

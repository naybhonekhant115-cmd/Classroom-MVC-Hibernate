package com.classroom.controller;

import java.time.LocalDateTime;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.classroom.model.AssignmentModel;
import com.classroom.model.ClassworkItemModel;
import com.classroom.model.ClassworkResponseModel;
import com.classroom.model.NotificationModel;
import com.classroom.model.PaymentRequestModel;
import com.classroom.model.Role;
import com.classroom.model.UserModel;
import com.classroom.service.AssignmentService;
import com.classroom.service.SupportService;

import lombok.RequiredArgsConstructor;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAdvice {

    private final SupportService supportService;
    private final AssignmentService assignmentService;

    @ModelAttribute
    public void populateNotificationsAndToCheck(HttpServletRequest request, HttpSession session) {
        if (session == null || request == null || !"GET".equalsIgnoreCase(request.getMethod())) {
            return;
        }
        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return;
        }
        String uid = currentUser.getId();
        try {
            List<NotificationModel> notifications = supportService.getUserNotifications(uid, 12);
            long unreadCount = supportService.getUnreadNotificationCount(uid);
            request.setAttribute("headerNotifications", notifications);
            request.setAttribute("unreadNotificationCount", unreadCount);

            long toCheckCount = 0L;
            LocalDateTime clearedAt = (LocalDateTime) session.getAttribute("toCheckClearedAt");
            // 1. Owner teacher: pending join/requirement proof requests
            List<PaymentRequestModel> ownerPendingReqs = supportService.getPendingRequirementRequestsForOwner(uid);
            if (ownerPendingReqs != null) {
                for (PaymentRequestModel pr : ownerPendingReqs) {
                    if (clearedAt == null || (pr.getCreatedAt() != null && pr.getCreatedAt().isAfter(clearedAt))) {
                        toCheckCount++;
                    }
                }
            }

            // 2. Teacher: ungraded student submissions for assignments + ungraded question answers + manual quizzes waiting reveal
            if (clearedAt == null) {
                toCheckCount += assignmentService.getPendingGradingCount(uid);
            } else {
                for (com.classroom.model.AssignmentSubmissionModel sub : assignmentService.getUngradedSubmissionsForTeacher(uid)) {
                    if (sub.getSubmittedAt() != null && sub.getSubmittedAt().isAfter(clearedAt)) {
                        toCheckCount++;
                    }
                }
            }
            List<ClassworkResponseModel> ungradedQuestions = assignmentService.getUngradedQuestionResponsesForTeacher(uid);
            if (ungradedQuestions != null) {
                for (ClassworkResponseModel qr : ungradedQuestions) {
                    if (clearedAt == null || (qr.getSubmittedAt() != null && qr.getSubmittedAt().isAfter(clearedAt))) {
                        toCheckCount++;
                    }
                }
            }
            List<ClassworkItemModel> manualQuizzes = assignmentService.getPendingManualQuizzesForTeacher(uid);
            if (manualQuizzes != null) {
                for (ClassworkItemModel mq : manualQuizzes) {
                    if (clearedAt == null || (mq.getCreatedAt() != null && mq.getCreatedAt().isAfter(clearedAt))) {
                        toCheckCount++;
                    }
                }
            }

            // 3. Student: near-deadline unsubmitted assignments & quizzes/questions
            List<AssignmentModel> nearDue = assignmentService.getNearDeadlineAssignmentsForStudent(uid);
            if (nearDue != null) {
                for (AssignmentModel asg : nearDue) {
                    if (clearedAt == null || (asg.getCreatedAt() != null && asg.getCreatedAt().isAfter(clearedAt))) {
                        toCheckCount++;
                    }
                }
            }
            List<ClassworkItemModel> nearDueClasswork = assignmentService.getNearDeadlineClassworkForStudent(uid);
            if (nearDueClasswork != null) {
                for (ClassworkItemModel cw : nearDueClasswork) {
                    if (clearedAt == null || (cw.getCreatedAt() != null && cw.getCreatedAt().isAfter(clearedAt))) {
                        toCheckCount++;
                    }
                }
            }

            // 4. Student: rejected requirements needing refund action or declined payments
            List<PaymentRequestModel> myReqs = supportService.getStudentPaymentRequests(uid);
            if (myReqs != null) {
                for (PaymentRequestModel pr : myReqs) {
                    if (clearedAt != null && (pr.getCreatedAt() == null || !pr.getCreatedAt().isAfter(clearedAt))) {
                        continue;
                    }
                    boolean needsRefundAction = "REJECTED".equalsIgnoreCase(pr.getRequirementStatus())
                            && pr.getAmount() != null && pr.getAmount() > 0
                            && !"REFUNDED".equalsIgnoreCase(pr.getStatus());
                    boolean needsResubmit = "DECLINED".equalsIgnoreCase(pr.getStatus());
                    if (needsRefundAction || needsResubmit) {
                        toCheckCount++;
                    }
                }
            }

            // 5. Banned classroom moderation notices for this user
            List<com.classroom.model.ClassroomModel> bannedCls = supportService.getBannedClassroomsForUser(uid);
            if (bannedCls != null) {
                for (com.classroom.model.ClassroomModel bc : bannedCls) {
                    if (clearedAt == null || (bc.getUpdatedAt() != null && bc.getUpdatedAt().isAfter(clearedAt))) {
                        toCheckCount++;
                    }
                }
            }

            // 6. Admin: pending payments, refunds, withdrawals, taxonomy requests, critical 10+ reports
            if (currentUser.getRole() == Role.ADMIN && clearedAt == null) {
                toCheckCount += supportService.countAdminPendingActionItems();
            }

            request.setAttribute("toCheckCount", toCheckCount);
        } catch (RuntimeException ignored) {
            request.setAttribute("unreadNotificationCount", 0L);
            request.setAttribute("toCheckCount", 0L);
        }
    }

}

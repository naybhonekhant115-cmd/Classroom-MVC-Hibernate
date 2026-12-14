package com.classroom.service;

import java.util.List;

import com.classroom.model.ClassroomModel;
import com.classroom.model.DirectMessageModel;
import com.classroom.model.NotificationModel;
import com.classroom.model.PaymentRequestModel;
import com.classroom.model.SupportMessageModel;
import com.classroom.model.TaxonomyModel;
import com.classroom.model.TaxonomyRequestModel;
import com.classroom.model.UserModel;
import com.classroom.model.WithdrawalRequestModel;

public interface SupportService {

    // Admin User & Classroom Ban / Unban with Reason & Custom Message
    void setUserBanStatus(String targetUserId, boolean banned, String banReason, String banMessage);

    void setClassroomBanStatus(String classroomId, boolean banned, String banReason, String banMessage);

    List<ClassroomModel> getAllClassroomsForAdmin();

    List<ClassroomModel> getBannedClassroomsForUser(String userId);

    // Paid & Requirement Classroom Enrollment Requests
    PaymentRequestModel submitClassroomPaymentRequest(
            String classroomId,
            String studentId,
            String paymentMethod,
            String walletAccountName,
            String transactionLastSix,
            String requirementProofText,
            String requirementProofFileName,
            String requirementProofFileUrl);

    PaymentRequestModel getLatestPaymentRequest(String classroomId, String studentId);

    List<PaymentRequestModel> getAllPaymentRequests();

    List<PaymentRequestModel> getStudentPaymentRequests(String studentId);

    List<PaymentRequestModel> getClassroomEnrollmentRequests(String classroomId);

    void reviewRequirementRequest(String requestId, String ownerTeacherId, boolean approve, String rejectReason);

    void submitRefundPaymentInfo(String requestId, String studentId, String refundAccountInfo);

    void confirmPaymentRequest(String paymentRequestId, String adminNote);

    void declinePaymentRequest(String paymentRequestId, String declineReason, String adminNote);

    void markPaymentRefunded(String paymentRequestId, String adminNote);

    // Peer-to-Peer Direct Messaging (Everyone <-> Everyone with Photo/File Support)
    void sendDirectMessage(String senderId, String receiverId, String content, String fileName, String fileUrl, String fileType);

    List<DirectMessageModel> getDirectMessagesBetween(String userAId, String userBId);

    List<UserModel> getDirectMessagePartners(String userId);

    List<UserModel> getMessageableContacts(String userId);

    // Categories & Tags Management
    void ensureDefaultCategoriesAndTags();

    List<TaxonomyModel> getCategories();

    List<TaxonomyModel> getTags();

    void createTaxonomyItem(String name, String type);

    void deleteTaxonomyItem(String id);

    // Custom Category & Tag Requests (User -> Admin)
    void submitTaxonomyRequest(String userId, String name, String type, String note);

    List<TaxonomyRequestModel> getAllTaxonomyRequests();

    List<TaxonomyRequestModel> getUserTaxonomyRequests(String userId);

    void reviewTaxonomyRequest(String requestId, boolean accept, String adminNote);

    // User <-> Admin Support Messaging
    void sendSupportMessage(String threadUserId, String senderId, boolean fromAdmin, String content);

    List<SupportMessageModel> getMessagesForThread(String threadUserId);

    List<UserModel> getSupportThreadUsers();

    // Teacher Earnings & Withdrawal Requests
    List<PaymentRequestModel> getTeacherConfirmedEarnings(String teacherId);

    WithdrawalRequestModel submitWithdrawalRequest(String teacherId, Long requestedAmount, String paymentMethod,
            String accountName, String accountNumber, String notes);

    List<WithdrawalRequestModel> getTeacherWithdrawals(String teacherId);

    List<WithdrawalRequestModel> getAllWithdrawals();

    void reviewWithdrawalRequest(String withdrawalId, String adminId, boolean approve, String adminRemarks);

    // "To Check" Pending Requirement Proofs for Classroom Owner Teachers
    List<PaymentRequestModel> getPendingRequirementRequestsForOwner(String ownerTeacherId);

    // Notifications
    void createNotification(String userId, String type, String title, String message, String linkUrl);

    void notifyAdmins(String type, String title, String message, String linkUrl);

    List<NotificationModel> getUserNotifications(String userId, int limit);

    long getUnreadNotificationCount(String userId);

    NotificationModel getNotificationById(String notificationId);

    void markNotificationRead(String notificationId, String userId);

    void markAllNotificationsRead(String userId);

    void clearUserNotifications(String userId);

    long countAdminPendingActionItems();

}

package com.classroom.repository;

import java.util.List;

import com.classroom.entity.ClassroomEntity;
import com.classroom.entity.DirectMessageEntity;
import com.classroom.entity.NotificationEntity;
import com.classroom.entity.PaymentRequestEntity;
import com.classroom.entity.SupportMessageEntity;
import com.classroom.entity.TaxonomyEntity;
import com.classroom.entity.TaxonomyRequestEntity;
import com.classroom.entity.UserEntity;
import com.classroom.entity.WithdrawalRequestEntity;

public interface SupportRepository {

    // Classrooms for Admin Management (including private, archived, and banned)
    List<ClassroomEntity> getAllClassroomsForAdmin();

    List<ClassroomEntity> getBannedClassroomsForUser(String userId);

    int makeOwnerClassroomsPrivate(String ownerId);

    int makeAuthorPublicPostsPrivate(String authorId);

    // Paid & Requirement Classroom Enrollment Requests
    String savePaymentRequest(PaymentRequestEntity entity);

    PaymentRequestEntity getPaymentRequestById(String id);

    PaymentRequestEntity getLatestPaymentRequest(String classroomId, String studentId);

    List<PaymentRequestEntity> getAllPaymentRequests();

    List<PaymentRequestEntity> getPaymentRequestsByStudent(String studentId);

    List<PaymentRequestEntity> getPaymentRequestsByClassroom(String classroomId);

    void updatePaymentRequest(PaymentRequestEntity entity);

    // Direct Messages (Peer-to-Peer: Teachers <-> Students & Everyone <-> Everyone)
    String saveDirectMessage(DirectMessageEntity entity);

    List<DirectMessageEntity> getDirectMessagesBetween(String userAId, String userBId);

    List<UserEntity> getDirectMessagePartners(String userId);

    List<UserEntity> getClassmatesAndCoTeachers(String userId);

    // Taxonomy (Categories & Tags)
    String saveTaxonomy(TaxonomyEntity entity);

    List<TaxonomyEntity> getTaxonomyByType(String type);

    TaxonomyEntity getTaxonomyByNameAndType(String name, String type);

    void deleteTaxonomy(String id);

    // Taxonomy Requests (User asks Admin for custom category or tag)
    String saveTaxonomyRequest(TaxonomyRequestEntity entity);

    TaxonomyRequestEntity getTaxonomyRequestById(String id);

    List<TaxonomyRequestEntity> getAllTaxonomyRequests();

    List<TaxonomyRequestEntity> getTaxonomyRequestsByUser(String userId);

    void updateTaxonomyRequest(TaxonomyRequestEntity entity);

    // Support Chat Threads & Messages
    String saveSupportMessage(SupportMessageEntity entity);

    List<SupportMessageEntity> getMessagesByThreadUser(String threadUserId);

    List<UserEntity> getDistinctSupportThreadUsers();

    // Teacher Earnings & Withdrawal Requests
    List<PaymentRequestEntity> getConfirmedPaymentsByTeacher(String teacherId);

    String saveWithdrawalRequest(WithdrawalRequestEntity entity);

    WithdrawalRequestEntity getWithdrawalRequestById(String id);

    List<WithdrawalRequestEntity> getWithdrawalRequestsByTeacher(String teacherId);

    List<WithdrawalRequestEntity> getAllWithdrawalRequests();

    void updateWithdrawalRequest(WithdrawalRequestEntity entity);

    // Pending Requirement Proofs for Classroom Owner Teachers ("To Check")
    List<PaymentRequestEntity> getPendingRequirementRequestsByOwner(String ownerTeacherId);

    // User Notifications
    String saveNotification(NotificationEntity entity);

    NotificationEntity getNotificationById(String id);

    List<NotificationEntity> getNotificationsByUser(String userId, int limit);

    long countUnreadNotifications(String userId);

    void markNotificationRead(String notificationId, String userId);

    void markAllNotificationsRead(String userId);

    void clearUserNotifications(String userId);

    long countAdminPendingActionItems();

}

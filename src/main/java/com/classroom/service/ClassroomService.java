package com.classroom.service;

import java.util.List;

import com.classroom.model.ClassroomMemberModel;
import com.classroom.model.ClassroomModel;
import com.classroom.model.ClassroomRole;

public interface ClassroomService {

    String generateNewClassCode();

    String createClassroom(ClassroomModel model, String ownerId);

    ClassroomModel joinClassroomByCode(String classCode, String userId);

    ClassroomModel joinClassroomByInviteHash(String inviteHash, String userId);

    ClassroomModel getClassroomByInviteHash(String inviteHash);

    String ensureInviteHash(String classroomId);

    ClassroomModel getClassroomMembership(String classroomId, String userId);

    ClassroomModel getClassroomForUser(String classroomId, String userId);

    List<ClassroomModel> getUserClassroomsByRole(String userId, ClassroomRole role);

    List<ClassroomModel> getAllPublicClassrooms();

    List<ClassroomModel> searchPublicClassrooms(String query);

    ClassroomModel getPublicClassroomOverview(String classroomId, String currentUserId);

    ClassroomModel getClassroomForCheckout(String classroomId, String currentUserId);

    ClassroomModel enrollInPublicClassroom(String classroomId, String userId);

    ClassroomModel processPaidClassroomEnrollment(String classroomId, String userId, String paymentMethod, String paymentReference);
    
    // Rotate or customize the class code (Teacher only)
    String regenerateOrChangeClassCode(String classroomId, String userId, String customNewCode);

    // Archive / Restore Classroom (Teacher only)
    void setClassroomArchived(String classroomId, String userId, boolean archived);

    List<ClassroomModel> getArchivedClassrooms(String userId);

    // Classroom People & Settings
    List<ClassroomMemberModel> getClassroomMembers(String classroomId);

    void removeMemberFromClassroom(String classroomId, String requesterId, String memberId);

    void promoteStudentsToTeachers(String classroomId, String requesterId, List<String> memberIds);

    void revokeTeacherRole(String classroomId, String ownerTeacherId, String memberId);

    void markStudentsCompleted(String classroomId, String ownerTeacherId, List<String> memberIds);

    List<ClassroomMemberModel> getCompletedCertificatesByUser(String userId);

    ClassroomMemberModel getCertificateByCode(String certificateCode);

    void toggleCertificateVisibility(String memberId, String userId, boolean isPublic);

    void submitClassroomReview(String classroomId, String studentId, Integer rating, String feedback);

    List<ClassroomMemberModel> getClassroomReviews(String classroomId);

    void updateClassroomDetails(String classroomId, String userId, String className, String description, String category, String visibility, String pricingType, Long tuitionFee, String coverPhoto, boolean removeCoverPhoto, Boolean requirementEnabled, String requirementDescription, Boolean enrollLimitEnabled, Integer maxStudents, Boolean enrollDurationEnabled, java.time.LocalDateTime enrollDeadline);

    void leaveClassroom(String classroomId, String userId);

}
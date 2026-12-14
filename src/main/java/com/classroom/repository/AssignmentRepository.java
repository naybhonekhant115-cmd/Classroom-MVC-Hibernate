package com.classroom.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import com.classroom.entity.AssignmentEntity;
import com.classroom.entity.AssignmentMaterialEntity;
import com.classroom.entity.AssignmentSubmissionEntity;
import com.classroom.entity.ClassroomMaterialEntity;
import com.classroom.entity.ClassworkItemEntity;
import com.classroom.entity.ClassworkResponseEntity;
import com.classroom.entity.CommentEntity;
import com.classroom.entity.PostEntity;
import com.classroom.entity.PostMaterialEntity;
import com.classroom.entity.PostReportEntity;
import com.classroom.entity.PostVoteEntity;
import com.classroom.model.CommentTargetType;
import com.classroom.model.StudentRankModel;

public interface AssignmentRepository {

    // Classroom Materials
    String saveClassroomMaterial(ClassroomMaterialEntity material);

    ClassroomMaterialEntity getClassroomMaterialById(String materialId);

    void updateClassroomMaterial(ClassroomMaterialEntity material);

    void deleteClassroomMaterial(ClassroomMaterialEntity material);

    List<ClassroomMaterialEntity> getMaterialsByClassroom(String classroomId);

    // Classroom Stream Posts
    String savePost(PostEntity post);

    PostEntity getPostById(String postId);

    List<PostEntity> getPostsByClassroom(String classroomId);

    List<PostEntity> getPublicCommunityPosts();

    List<PostEntity> getPublicCommunityPostsByAuthor(String authorId);

    List<PostEntity> getDraftPostsByUser(String userId);

    int publishDueScheduledPosts(LocalDateTime now);

    List<PostEntity> getArchivedPostsByUser(String userId);

    void updatePost(PostEntity post);

    void deletePost(PostEntity post);

    // Assignments
    String saveAssignment(AssignmentEntity assignment);

    AssignmentEntity getAssignmentById(String assignmentId);

    List<AssignmentEntity> getAssignmentsByClassroom(String classroomId);

    List<AssignmentEntity> getArchivedAssignmentsByUser(String userId);

    void updateAssignment(AssignmentEntity assignment);

    void deleteAssignment(AssignmentEntity assignment);

    // Student Submissions & Grading
    String saveOrUpdateSubmission(AssignmentSubmissionEntity submission);

    AssignmentSubmissionEntity getSubmissionById(String submissionId);

    AssignmentSubmissionEntity getSubmissionByAssignmentAndStudent(String assignmentId, String studentId);

    List<AssignmentSubmissionEntity> getSubmissionsByAssignment(String assignmentId);

    List<AssignmentSubmissionEntity> getSubmissionsByClassroom(String classroomId);

    List<AssignmentSubmissionEntity> getUngradedSubmissionsForTeacher(String teacherId);

    // Quizzes & Questions (Classwork Items & Responses)
    String saveClassworkItem(ClassworkItemEntity item);

    ClassworkItemEntity getClassworkItemById(String itemId);

    List<ClassworkItemEntity> getClassworkItemsByClassroom(String classroomId, String itemType);

    void updateClassworkItem(ClassworkItemEntity item);

    void deleteClassworkItem(ClassworkItemEntity item);

    String saveOrUpdateClassworkResponse(ClassworkResponseEntity response);

    ClassworkResponseEntity getClassworkResponseById(String responseId);

    ClassworkResponseEntity getClassworkResponseByItemAndStudent(String itemId, String studentId);

    List<ClassworkResponseEntity> getClassworkResponsesByItem(String itemId);

    Map<String, Long> countClassworkResponsesByItemIds(Collection<String> itemIds);

    List<StudentRankModel> getClassworkLeaderboard(String classroomId);

    // Direct 1-query To-Check queries (zero N+1 loops)
    List<AssignmentEntity> getNearDeadlineUnsubmittedAssignmentsForStudent(String studentId, LocalDateTime now, LocalDateTime threshold);

    List<AssignmentEntity> getRecentUnsubmittedAssignmentsForStudent(String studentId, LocalDateTime cutoff);

    List<ClassroomMaterialEntity> getRecentMaterialsForStudent(String studentId, LocalDateTime cutoff);

    List<ClassworkResponseEntity> getUngradedQuestionResponsesForTeacher(String teacherId);

    List<ClassworkItemEntity> getPendingManualQuizzesForTeacher(String teacherId);

    List<ClassworkItemEntity> getNearDeadlineUnsubmittedClassworkForStudent(String studentId, LocalDateTime now, LocalDateTime threshold);

    List<ClassworkItemEntity> getRecentUnsubmittedClassworkForStudent(String studentId, LocalDateTime now, LocalDateTime cutoff);
    
    // Materials
    String savePostMaterial(PostMaterialEntity material);

    String saveAssignmentMaterial(AssignmentMaterialEntity material);

    // Comments
    String saveComment(CommentEntity comment);

    CommentEntity getCommentById(String commentId);

    void deleteComment(CommentEntity comment);

    List<CommentEntity> getCommentsByTarget(CommentTargetType targetType, String targetId);

    List<CommentEntity> getCommentsByTargetIds(CommentTargetType targetType, Collection<String> targetIds);

    // Leaderboard
    List<StudentRankModel> getClassroomLeaderboard(String classroomId);

    // Dashboard metrics
    long countPendingGradingForTeacher(String teacherId);

    long countActiveAssignmentsForStudent(String studentId);

    // Post Votes (Upvotes / Downvotes) & Post Reports
    PostVoteEntity getPostVote(String postId, String userId);

    List<PostVoteEntity> getVotesByPost(String postId);

    List<PostVoteEntity> getVotesByPostIds(Collection<String> postIds);

    void saveOrUpdatePostVote(PostVoteEntity vote);

    void deletePostVote(PostVoteEntity vote);

    PostReportEntity getPostReport(String postId, String reporterId);

    List<PostReportEntity> getReportsByPost(String postId);

    List<PostReportEntity> getReportsByPostIds(Collection<String> postIds);

    List<PostEntity> getReportedPostsForAdmin();

    void saveOrUpdatePostReport(PostReportEntity report);

    void clearPostReports(String postId);

    // To-Do (Student) & To-Review (Teacher) batch queries
    List<AssignmentEntity> getActiveAssignmentsForStudent(String studentId, String classroomIdFilter);

    List<AssignmentSubmissionEntity> getSubmissionsByStudent(String studentId);

    List<ClassworkItemEntity> getActiveClassworkForStudent(String studentId, String classroomIdFilter);

    List<ClassworkResponseEntity> getClassworkResponsesByStudent(String studentId);

    List<AssignmentEntity> getActiveAssignmentsForTeacher(String teacherId, String classroomIdFilter);

    Map<String, long[]> countAssignmentSubmissionsStats(Collection<String> assignmentIds);

    List<ClassworkItemEntity> getActiveClassworkForTeacher(String teacherId, String classroomIdFilter);

    Map<String, long[]> countClassworkResponseStats(Collection<String> itemIds);

}
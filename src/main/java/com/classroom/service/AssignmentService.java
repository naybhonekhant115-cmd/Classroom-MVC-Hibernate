package com.classroom.service;

import java.time.LocalDateTime;
import java.util.List;

import com.classroom.model.AssignmentModel;
import com.classroom.model.AssignmentSubmissionModel;
import com.classroom.model.ClassroomMaterialModel;
import com.classroom.model.ClassroomRole;
import com.classroom.model.ClassworkItemModel;
import com.classroom.model.ClassworkResponseModel;
import com.classroom.model.CommentTargetType;
import com.classroom.model.PostModel;
import com.classroom.model.PostStatus;
import com.classroom.model.PostVisibility;
import com.classroom.model.StudentRankModel;
import com.classroom.model.ToDoItemModel;
import com.classroom.model.ToReviewItemModel;

public interface AssignmentService {

    // Classroom Learning Materials
    String uploadClassroomMaterial(String classroomId, String teacherId, String title, String description,
                                   String fileName, String fileUrl, String fileType);

    String uploadClassroomMaterial(String classroomId, String teacherId, String title, String description,
                                   List<String> assignedStudentIds,
                                   String fileName, String fileUrl, String fileType);

    List<ClassroomMaterialModel> getClassroomMaterials(String classroomId);

    List<ClassroomMaterialModel> getClassroomMaterialsForUser(String classroomId, String userId, ClassroomRole role);

    void updateMaterialAudience(String materialId, String teacherId, List<String> assignedStudentIds);

    void deleteClassroomMaterial(String materialId, String teacherId);

    // Classroom Stream Posts + Optional Post Material
    String createClassroomPost(String classroomId, String authorId, String title, String content,
                               String fileName, String fileUrl, String fileType);

    String createClassroomPost(String classroomId, String authorId, String title, String content,
                               PostStatus status, LocalDateTime scheduledAt,
                               String fileName, String fileUrl, String fileType);

    List<PostModel> getClassroomPosts(String classroomId);

    // Global Community Feed & User Drafts
    String createCommunityPost(String authorId, String title, String content,
                               PostVisibility visibility, PostStatus status,
                               String taggedClassroomId, String customTag,
                               String fileName, String fileUrl, String fileType);

    List<PostModel> getPublicCommunityPosts(String query);

    List<PostModel> getPublicCommunityPosts(String query, String sortMode, String currentUserId);

    List<PostModel> getPublicCommunityPosts(String query, String tagFilter, String sortMode, String currentUserId);

    List<PostModel> getPublicCommunityPostsByAuthor(String authorId, String currentUserId);

    void votePost(String postId, String userId, int voteValue);

    long reportPost(String postId, String reporterId, String reason, String details);

    List<PostModel> getReportedPostsForAdmin();

    void dismissPostReports(String postId);

    List<PostModel> getUserDraftPosts(String userId);

    void publishPost(String postId, String userId);

    void setPostArchived(String postId, String userId, boolean archived);

    void deletePost(String postId, String userId);

    // Assignments + Optional Assignment Material
    String createAssignment(String classroomId, String teacherId, String title, String description,
                            Integer maxScore, LocalDateTime dueDate,
                            String fileName, String fileUrl, String fileType);

    String createAssignment(String classroomId, String teacherId, String title, String description,
                            Integer maxScore, LocalDateTime dueDate, List<String> assignedStudentIds,
                            String fileName, String fileUrl, String fileType);

    String createAssignment(String classroomId, String teacherId, String title, String description,
                            Integer maxScore, LocalDateTime dueDate, boolean allowLateSubmission,
                            List<String> assignedStudentIds,
                            String fileName, String fileUrl, String fileType);

    String addMaterialToAssignment(String assignmentId, String fileName, String fileUrl, String fileType);

    void updateAssignmentAudience(String assignmentId, String teacherId, List<String> assignedStudentIds);

    void updateAssignmentDueDate(String assignmentId, String teacherId, LocalDateTime dueDate, Boolean allowLateSubmission);

    AssignmentModel getAssignmentById(String assignmentId);

    List<AssignmentModel> getAssignmentsByClassroom(String classroomId);

    List<AssignmentModel> getAssignmentsByClassroomForUser(String classroomId, String userId, com.classroom.model.ClassroomRole role);

    void setAssignmentArchived(String assignmentId, String userId, boolean archived);

    void deleteAssignment(String assignmentId, String userId);

    // Archive listing
    List<PostModel> getArchivedPosts(String userId);

    List<AssignmentModel> getArchivedAssignments(String userId);

    // Student Submission & Teacher Grading
    void submitAssignment(String assignmentId, String studentId, String submissionText, String fileName, String fileUrl);

    void gradeSubmission(String submissionId, String teacherId, Integer score, String feedback);

    AssignmentSubmissionModel getStudentSubmission(String assignmentId, String studentId);

    List<AssignmentSubmissionModel> getSubmissionsForAssignment(String assignmentId);

    List<AssignmentSubmissionModel> getUngradedSubmissionsForTeacher(String teacherId);

    // Student "To Check": Near-Deadline Assignments, Newly Posted Assignments & Recent Materials
    List<AssignmentModel> getNearDeadlineAssignmentsForStudent(String studentId);

    List<AssignmentModel> getRecentAssignmentsForStudent(String studentId);

    List<ClassroomMaterialModel> getRecentMaterialsForStudent(String studentId);

    // Comments (POST, ASSIGNMENT, CLASSROOM_MATERIAL)
    String addComment(String authorId, CommentTargetType targetType, String targetId, String content);

    void deleteComment(String commentId, String userId);

    // Classroom Student Leaderboard
    List<StudentRankModel> getClassroomLeaderboard(String classroomId);

    // Dashboard summary counts
    long getPendingGradingCount(String teacherId);

    long getEnrolledActiveAssignmentCount(String studentId);

    // Quizzes & Questions (Classwork Items)
    String createQuiz(String classroomId, String teacherId, String title, String description,
                      List<String> options, Integer correctOptionIndex, Integer maxScore,
                      String revealType, LocalDateTime dueDate, List<String> assignedStudentIds,
                      String fileName, String fileUrl, String fileType);

    String createQuestion(String classroomId, String teacherId, String title, String description,
                          Integer maxScore, LocalDateTime dueDate, List<String> assignedStudentIds,
                          String fileName, String fileUrl, String fileType);

    List<ClassworkItemModel> getClassworkItemsForUser(String classroomId, String itemType, String userId, ClassroomRole role);

    ClassworkItemModel getClassworkItemById(String itemId);

    void submitQuizAnswer(String itemId, String studentId, Integer selectedOptionIndex);

    void revealQuizResults(String itemId, String teacherId);

    void submitQuestionAnswer(String itemId, String studentId, String answerText);

    void gradeQuestionResponse(String responseId, String teacherId, Integer score, String feedback);

    void deleteClassworkItem(String itemId, String userId);

    void updateClassworkAudience(String itemId, String teacherId, List<String> assignedStudentIds);

    void updateClassworkDueDate(String itemId, String teacherId, LocalDateTime dueDate);

    ClassworkResponseModel getStudentClassworkResponse(String itemId, String studentId);

    List<ClassworkResponseModel> getClassworkResponses(String itemId);

    // To Check: Quizzes & Questions for Teachers and Students
    List<ClassworkResponseModel> getUngradedQuestionResponsesForTeacher(String teacherId);

    List<ClassworkItemModel> getPendingManualQuizzesForTeacher(String teacherId);

    List<ClassworkItemModel> getNearDeadlineClassworkForStudent(String studentId);

    List<ClassworkItemModel> getRecentClassworkForStudent(String studentId);

    // To-Do (Student: ASSIGNED / MISSING / DONE) & To-Review (Teacher: TO_REVIEW / REVIEWED)
    List<ToDoItemModel> getToDoItemsForStudent(String studentId, String classroomIdFilter);

    List<ToReviewItemModel> getToReviewItemsForTeacher(String teacherId, String classroomIdFilter);

}
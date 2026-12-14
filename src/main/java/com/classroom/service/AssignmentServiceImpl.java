package com.classroom.service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.entity.AssignmentEntity;
import com.classroom.entity.AssignmentMaterialEntity;
import com.classroom.entity.AssignmentSubmissionEntity;
import com.classroom.entity.ClassroomEntity;
import com.classroom.entity.ClassroomMaterialEntity;
import com.classroom.entity.ClassroomMemberEntity;
import com.classroom.entity.ClassworkItemEntity;
import com.classroom.entity.ClassworkResponseEntity;
import com.classroom.entity.CommentEntity;
import com.classroom.entity.PostEntity;
import com.classroom.entity.PostMaterialEntity;
import com.classroom.entity.PostReportEntity;
import com.classroom.entity.PostVoteEntity;
import com.classroom.entity.UserEntity;
import com.classroom.mapper.AssignmentMapper;
import com.classroom.mapper.CommentMapper;
import com.classroom.mapper.PostMapper;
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
import com.classroom.model.SubmissionStatus;
import com.classroom.model.ToDoItemModel;
import com.classroom.model.ToReviewItemModel;
import com.classroom.repository.AssignmentRepository;
import com.classroom.repository.ClassroomRepository;
import com.classroom.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class AssignmentServiceImpl implements AssignmentService {

    private final AssignmentRepository assignmentRepo;
    private final ClassroomRepository classroomRepo;
    private final UserRepository userRepo;
    private final SupportService supportService;

    @Transactional
    @Override
    public String uploadClassroomMaterial(
            String classroomId,
            String teacherId,
            String title,
            String description,
            String fileName,
            String fileUrl,
            String fileType) {
        return uploadClassroomMaterial(classroomId, teacherId, title, description, null, fileName, fileUrl, fileType);
    }

    @Transactional
    @Override
    public String uploadClassroomMaterial(
            String classroomId,
            String teacherId,
            String title,
            String description,
            List<String> assignedStudentIds,
            String fileName,
            String fileUrl,
            String fileType) {

        ClassroomMemberEntity member = classroomRepo.getMember(classroomId, teacherId);
        if (member == null || member.getRole() != ClassroomRole.TEACHER) {
            throw new RuntimeException("Only a Teacher can upload classroom learning materials!");
        }
        ClassroomEntity classroom = member.getClassroom();
        ClassroomMaterialEntity mat = AssignmentMapper.toClassroomMaterialEntity(
                classroom, title, description, fileName, fileUrl, fileType);
        String normalized = normalizeAssignedStudents(assignedStudentIds);
        mat.setAssignedStudentIds(normalized);
        String matId = assignmentRepo.saveClassroomMaterial(mat);
        List<ClassroomMemberEntity> members = classroomRepo.getMembersByClassroom(classroomId);
        if (members != null) {
            for (ClassroomMemberEntity m : members) {
                if (m.getRole() == ClassroomRole.STUDENT && m.getUser() != null
                        && isCsvStudentVisible(normalized, m.getUser().getId())) {
                    supportService.createNotification(
                            m.getUser().getId(),
                            "MATERIAL",
                            "New Material in " + classroom.getClassName(),
                            title != null ? title : fileName,
                            "/classrooms/" + classroomId + "/materials");
                }
            }
        }
        return matId;
    }

    @Transactional(readOnly = true)
    @Override
    public List<ClassroomMaterialModel> getClassroomMaterials(String classroomId) {
        return enrichMaterialComments(AssignmentMapper.toClassroomMaterialModelList(
                assignmentRepo.getMaterialsByClassroom(classroomId)));
    }

    @Transactional(readOnly = true)
    @Override
    public List<ClassroomMaterialModel> getClassroomMaterialsForUser(String classroomId, String userId, ClassroomRole role) {
        if (role == ClassroomRole.TEACHER) {
            return getClassroomMaterials(classroomId);
        }
        List<ClassroomMaterialModel> visible = new ArrayList<>();
        for (ClassroomMaterialEntity entity : assignmentRepo.getMaterialsByClassroom(classroomId)) {
            if (isCsvStudentVisible(entity.getAssignedStudentIds(), userId)) {
                visible.add(AssignmentMapper.toClassroomMaterialModel(entity));
            }
        }
        return enrichMaterialComments(visible);
    }

    private List<ClassroomMaterialModel> enrichMaterialComments(List<ClassroomMaterialModel> materials) {
        if (!materials.isEmpty()) {
            List<String> matIds = new ArrayList<>(materials.size());
            for (ClassroomMaterialModel mat : materials) {
                matIds.add(mat.getId());
            }
            Map<String, List<CommentEntity>> commentsByMat = new HashMap<>();
            for (CommentEntity c : assignmentRepo.getCommentsByTargetIds(CommentTargetType.CLASSROOM_MATERIAL, matIds)) {
                commentsByMat.computeIfAbsent(c.getTargetId(), k -> new ArrayList<>()).add(c);
            }
            for (ClassroomMaterialModel mat : materials) {
                mat.setComments(CommentMapper.toCommentModelList(
                        commentsByMat.getOrDefault(mat.getId(), Collections.emptyList())));
            }
        }
        return materials;
    }

    @Transactional
    @Override
    public void updateMaterialAudience(String materialId, String teacherId, List<String> assignedStudentIds) {
        ClassroomMaterialEntity mat = assignmentRepo.getClassroomMaterialById(materialId);
        if (mat == null) {
            throw new RuntimeException("No Material Found!");
        }
        ClassroomMemberEntity member = classroomRepo.getMember(mat.getClassroom().getId(), teacherId);
        if (member == null || member.getRole() != ClassroomRole.TEACHER) {
            throw new RuntimeException("Only a Teacher in this classroom can update material visibility.");
        }
        mat.setAssignedStudentIds(normalizeAssignedStudents(assignedStudentIds));
        assignmentRepo.updateClassroomMaterial(mat);
    }

    @Transactional
    @Override
    public void deleteClassroomMaterial(String materialId, String teacherId) {
        ClassroomMaterialEntity mat = assignmentRepo.getClassroomMaterialById(materialId);
        if (mat == null) {
            throw new RuntimeException("No Material Found!");
        }
        ClassroomMemberEntity member = classroomRepo.getMember(mat.getClassroom().getId(), teacherId);
        if (member == null || member.getRole() != ClassroomRole.TEACHER) {
            throw new RuntimeException("Only a Teacher in this classroom can delete materials.");
        }
        assignmentRepo.deleteClassroomMaterial(mat);
    }

    @Transactional
    @Override
    public String createClassroomPost(
            String classroomId,
            String authorId,
            String title,
            String content,
            String fileName,
            String fileUrl,
            String fileType) {
        return createClassroomPost(classroomId, authorId, title, content, PostStatus.PUBLISHED, null, fileName, fileUrl, fileType);
    }

    @Transactional
    @Override
    public String createClassroomPost(
            String classroomId,
            String authorId,
            String title,
            String content,
            PostStatus status,
            LocalDateTime scheduledAt,
            String fileName,
            String fileUrl,
            String fileType) {

        ClassroomEntity classroom = classroomRepo.getById(classroomId);
        if (classroom == null || Boolean.TRUE.equals(classroom.getArchived()) || Boolean.TRUE.equals(classroom.getBanned())) {
            throw new RuntimeException("Classroom is unavailable.");
        }
        ClassroomMemberEntity member = classroomRepo.getMember(classroomId, authorId);
        if (member == null || member.getRole() != ClassroomRole.TEACHER) {
            throw new RuntimeException("Only classroom teachers can publish announcements.");
        }
        PostStatus finalStatus = status != null ? status : PostStatus.PUBLISHED;
        if (finalStatus == PostStatus.SCHEDULED) {
            if (scheduledAt == null || !scheduledAt.isAfter(LocalDateTime.now())) {
                throw new RuntimeException("Please select a future date and time to schedule this announcement.");
            }
        }
        UserEntity author = userRepo.getById(authorId);
        PostEntity post = PostMapper.toClassroomPostEntity(title, content, author, classroom);
        post.setStatus(finalStatus);
        if (finalStatus == PostStatus.SCHEDULED) {
            post.setScheduledAt(scheduledAt);
        }
        String postId = assignmentRepo.savePost(post);

        if (fileName != null && !fileName.isEmpty() && fileUrl != null && !fileUrl.isEmpty()) {
            PostMaterialEntity mat = PostMapper.toPostMaterialEntity(post, fileName.trim(), fileUrl.trim(), fileType);
            assignmentRepo.savePostMaterial(mat);
        }
        return postId;
    }

    // Reddit's canonical epoch (1134228003 = Dec 8, 2005 7:46:43 AM UTC)
    private static final long REDDIT_EPOCH_SECONDS = 1134228003L;
    private static final int REPORT_WARNING_THRESHOLD = 10;

    /**
     * Reddit's Hot ranking algorithm incorporating Upvotes, Downvotes, and Comment engagement:
     *   s = (upvotes - downvotes) + commentsCount
     *   order = log10(max(|s|, 1))
     *   sign = 1 if s > 0, -1 if s < 0, 0 if s == 0
     *   seconds = createdEpochSeconds - 1134228003
     *   hot = round(sign * order + seconds / 45000.0, 7)
     */
    private double computeRedditHotScore(long upvotes, long downvotes, int commentsCount, LocalDateTime createdAt) {
        long s = (upvotes - downvotes) + commentsCount;
        double order = Math.log10(Math.max(Math.abs(s), 1L));
        int sign = Long.compare(s, 0L);
        long createdEpoch = (createdAt != null ? createdAt : LocalDateTime.now()).toEpochSecond(ZoneOffset.UTC);
        long seconds = createdEpoch - REDDIT_EPOCH_SECONDS;
        return (sign * order) + (seconds / 45000.0);
    }

    private void populatePostMetricsBatch(List<PostModel> posts, String currentUserId, boolean includeReportsList) {
        if (posts == null || posts.isEmpty()) {
            return;
        }
        List<String> postIds = new ArrayList<>(posts.size());
        for (PostModel p : posts) {
            postIds.add(p.getId());
        }

        Map<String, List<CommentEntity>> commentsByPost = new HashMap<>();
        for (CommentEntity c : assignmentRepo.getCommentsByTargetIds(CommentTargetType.POST, postIds)) {
            commentsByPost.computeIfAbsent(c.getTargetId(), k -> new ArrayList<>()).add(c);
        }

        Map<String, List<PostVoteEntity>> votesByPost = new HashMap<>();
        for (PostVoteEntity v : assignmentRepo.getVotesByPostIds(postIds)) {
            if (v.getPost() != null) {
                votesByPost.computeIfAbsent(v.getPost().getId(), k -> new ArrayList<>()).add(v);
            }
        }

        Map<String, List<PostReportEntity>> reportsByPost = new HashMap<>();
        for (PostReportEntity r : assignmentRepo.getReportsByPostIds(postIds)) {
            if (r.getPost() != null) {
                reportsByPost.computeIfAbsent(r.getPost().getId(), k -> new ArrayList<>()).add(r);
            }
        }

        for (PostModel post : posts) {
            post.setComments(CommentMapper.toCommentModelList(
                    commentsByPost.getOrDefault(post.getId(), Collections.emptyList())));

            List<PostVoteEntity> votes = votesByPost.getOrDefault(post.getId(), Collections.emptyList());
            long ups = 0;
            long downs = 0;
            int myVote = 0;
            for (PostVoteEntity v : votes) {
                if (v.getVoteValue() != null && v.getVoteValue() > 0) {
                    ups++;
                } else if (v.getVoteValue() != null && v.getVoteValue() < 0) {
                    downs++;
                }
                if (currentUserId != null && v.getUser() != null && currentUserId.equals(v.getUser().getId())) {
                    myVote = v.getVoteValue() != null ? v.getVoteValue() : 0;
                }
            }
            post.setUpvoteCount(ups);
            post.setDownvoteCount(downs);
            post.setNetScore(ups - downs);
            post.setCurrentUserVote(myVote);

            List<PostReportEntity> reports = reportsByPost.getOrDefault(post.getId(), Collections.emptyList());
            long rCount = reports.size();
            post.setReportCount(rCount);
            post.setHighReportWarning(rCount >= REPORT_WARNING_THRESHOLD);
            if (currentUserId != null) {
                for (PostReportEntity r : reports) {
                    if (r.getReporter() != null && currentUserId.equals(r.getReporter().getId())) {
                        post.setReportedByCurrentUser(true);
                        break;
                    }
                }
            }
            if (includeReportsList) {
                post.setReports(PostMapper.toPostReportModelList(reports));
            }

            int cmtCount = post.getComments() != null ? post.getComments().size() : 0;
            post.setHotScore(computeRedditHotScore(ups, downs, cmtCount, post.getCreatedAt()));
        }
    }

    @Transactional
    @Override
    public List<PostModel> getClassroomPosts(String classroomId) {
        assignmentRepo.publishDueScheduledPosts(LocalDateTime.now());
        List<PostModel> posts = PostMapper.toPostModelList(assignmentRepo.getPostsByClassroom(classroomId));
        populatePostMetricsBatch(posts, null, false);
        return posts;
    }

    @Transactional
    @Override
    public String createCommunityPost(
            String authorId,
            String title,
            String content,
            PostVisibility visibility,
            PostStatus status,
            String taggedClassroomId,
            String customTag,
            String fileName,
            String fileUrl,
            String fileType) {

        UserEntity author = userRepo.getById(authorId);
        ClassroomEntity taggedClassroom = null;
        String taggedRole = null;
        if (taggedClassroomId != null && !taggedClassroomId.trim().isEmpty()) {
            taggedClassroom = classroomRepo.getByIdWithOwner(taggedClassroomId.trim());
            if (taggedClassroom != null) {
                ClassroomMemberEntity member = classroomRepo.getMember(taggedClassroom.getId(), authorId);
                if (member != null && member.getRole() != null) {
                    taggedRole = member.getRole().name();
                } else {
                    taggedRole = "NOT_JOINED";
                }
            }
        }
        PostEntity post = PostMapper.toCommunityPostEntity(
                title, content, author, visibility, status, taggedClassroom, taggedRole, customTag);
        String postId = assignmentRepo.savePost(post);

        if (fileName != null && !fileName.isEmpty() && fileUrl != null && !fileUrl.isEmpty()) {
            PostMaterialEntity mat = PostMapper.toPostMaterialEntity(post, fileName.trim(), fileUrl.trim(), fileType);
            assignmentRepo.savePostMaterial(mat);
        }
        return postId;
    }

    @Transactional(readOnly = true)
    @Override
    public List<PostModel> getPublicCommunityPosts(String query) {
        return getPublicCommunityPosts(query, "hot", null);
    }

    @Transactional(readOnly = true)
    @Override
    public List<PostModel> getPublicCommunityPosts(String query, String sortMode, String currentUserId) {
        return getPublicCommunityPosts(query, null, sortMode, currentUserId);
    }

    @Transactional(readOnly = true)
    @Override
    public List<PostModel> getPublicCommunityPosts(String query, String tagFilter, String sortMode, String currentUserId) {
        List<PostModel> all = PostMapper.toPostModelList(assignmentRepo.getPublicCommunityPosts());
        String q = (query != null) ? query.trim().toLowerCase() : "";
        String tf = (tagFilter != null) ? tagFilter.trim().toLowerCase() : "";
        List<PostModel> filtered = new ArrayList<>();
        for (PostModel post : all) {
            if (!tf.isEmpty()) {
                boolean matchedTag = false;
                if (post.getCustomTag() != null) {
                    for (String t : post.getCustomTag().split(",")) {
                        if (t.trim().equalsIgnoreCase(tf)) {
                            matchedTag = true;
                            break;
                        }
                    }
                }
                if (!matchedTag) {
                    continue;
                }
            }
            if (!q.isEmpty()) {
                String cleanQ = q.startsWith("#") ? q.substring(1).trim() : q;
                String hay = ((post.getTitle() != null ? post.getTitle() : "") + " "
                        + (post.getContent() != null ? post.getContent() : "") + " "
                        + (post.getAuthorName() != null ? post.getAuthorName() : "") + " "
                        + (post.getTaggedClassroomName() != null ? post.getTaggedClassroomName() : "") + " "
                        + (post.getCustomTag() != null ? post.getCustomTag() : "")).toLowerCase();
                if (!hay.contains(cleanQ)) {
                    continue;
                }
            }
            filtered.add(post);
        }
        populatePostMetricsBatch(filtered, currentUserId, false);

        String mode = (sortMode != null && !sortMode.trim().isEmpty()) ? sortMode.trim().toLowerCase() : "hot";
        if ("new".equals(mode) || "newest".equals(mode)) {
            filtered.sort((a, b) -> {
                LocalDateTime ca = a.getCreatedAt() != null ? a.getCreatedAt() : LocalDateTime.MIN;
                LocalDateTime cb = b.getCreatedAt() != null ? b.getCreatedAt() : LocalDateTime.MIN;
                return cb.compareTo(ca);
            });
        } else if ("top".equals(mode)) {
            filtered.sort((a, b) -> {
                int cmp = Long.compare(b.getNetScore(), a.getNetScore());
                if (cmp != 0) {
                    return cmp;
                }
                return Double.compare(b.getHotScore(), a.getHotScore());
            });
        } else {
            // Default: Reddit's Hot ranking algorithm (upvotes - downvotes + comments + time decay)
            filtered.sort((a, b) -> Double.compare(b.getHotScore(), a.getHotScore()));
        }
        return filtered;
    }

    @Transactional(readOnly = true)
    @Override
    public List<PostModel> getPublicCommunityPostsByAuthor(String authorId, String currentUserId) {
        if (authorId == null || authorId.trim().isEmpty()) {
            return new ArrayList<>();
        }
        List<PostModel> result = PostMapper.toPostModelList(
                assignmentRepo.getPublicCommunityPostsByAuthor(authorId.trim()));
        populatePostMetricsBatch(result, currentUserId, false);
        result.sort((a, b) -> {
            LocalDateTime ca = a.getCreatedAt() != null ? a.getCreatedAt() : LocalDateTime.MIN;
            LocalDateTime cb = b.getCreatedAt() != null ? b.getCreatedAt() : LocalDateTime.MIN;
            return cb.compareTo(ca);
        });
        return result;
    }

    @Transactional
    @Override
    public void votePost(String postId, String userId, int voteValue) {
        PostEntity post = assignmentRepo.getPostById(postId);
        if (post == null) {
            return;
        }
        int normalized = voteValue >= 0 ? 1 : -1;
        PostVoteEntity existing = assignmentRepo.getPostVote(postId, userId);
        if (existing != null) {
            if (existing.getVoteValue() != null && existing.getVoteValue() == normalized) {
                // Clicking the same active vote button toggles it off
                assignmentRepo.deletePostVote(existing);
            } else {
                existing.setVoteValue(normalized);
                assignmentRepo.saveOrUpdatePostVote(existing);
            }
        } else {
            UserEntity user = userRepo.getById(userId);
            PostVoteEntity vote = new PostVoteEntity();
            vote.setId(UUID.randomUUID().toString());
            vote.setPost(post);
            vote.setUser(user);
            vote.setVoteValue(normalized);
            assignmentRepo.saveOrUpdatePostVote(vote);
        }
    }

    @Transactional
    @Override
    public long reportPost(String postId, String reporterId, String reason, String details) {
        PostEntity post = assignmentRepo.getPostById(postId);
        if (post == null) {
            return 0L;
        }
        String cleanReason = (reason != null && !reason.trim().isEmpty()) ? reason.trim() : "Community Guidelines Violation";
        String cleanDetails = (details != null && !details.trim().isEmpty()) ? details.trim() : null;

        PostReportEntity existing = assignmentRepo.getPostReport(postId, reporterId);
        if (existing != null) {
            existing.setReason(cleanReason);
            existing.setDetails(cleanDetails);
            assignmentRepo.saveOrUpdatePostReport(existing);
        } else {
            UserEntity reporter = userRepo.getById(reporterId);
            PostReportEntity report = new PostReportEntity();
            report.setId(UUID.randomUUID().toString());
            report.setPost(post);
            report.setReporter(reporter);
            report.setReason(cleanReason);
            report.setDetails(cleanDetails);
            assignmentRepo.saveOrUpdatePostReport(report);
        }
        List<PostReportEntity> allReports = assignmentRepo.getReportsByPost(postId);
        long reportCount = allReports != null ? allReports.size() : 1L;
        if (existing == null && (reportCount == 1L || reportCount == 10L)) {
            supportService.notifyAdmins(
                    "REPORT",
                    reportCount >= 10L ? "Critical: Post Reported 10+ Times" : "New Post Report",
                    "\"" + post.getTitle() + "\" was reported (" + cleanReason + "). Total reports: " + reportCount + ".",
                    "/control-hub?tab=reports");
        }
        return reportCount;
    }

    @Transactional(readOnly = true)
    @Override
    public List<PostModel> getReportedPostsForAdmin() {
        List<PostModel> posts = PostMapper.toPostModelList(assignmentRepo.getReportedPostsForAdmin());
        populatePostMetricsBatch(posts, null, true);
        posts.sort((a, b) -> Long.compare(b.getReportCount(), a.getReportCount()));
        return posts;
    }

    @Transactional
    @Override
    public void dismissPostReports(String postId) {
        assignmentRepo.clearPostReports(postId);
    }

    @Transactional
    @Override
    public List<PostModel> getUserDraftPosts(String userId) {
        assignmentRepo.publishDueScheduledPosts(LocalDateTime.now());
        return PostMapper.toPostModelList(assignmentRepo.getDraftPostsByUser(userId));
    }

    @Transactional
    @Override
    public void publishPost(String postId, String userId) {
        PostEntity post = assignmentRepo.getPostById(postId);
        if (post == null) {
            throw new RuntimeException("No Post Found!");
        }
        verifyPostManagePermission(post, userId);
        post.setStatus(PostStatus.PUBLISHED);
        assignmentRepo.updatePost(post);
    }

    @Transactional
    @Override
    public String createAssignment(
            String classroomId,
            String teacherId,
            String title,
            String description,
            Integer maxScore,
            LocalDateTime dueDate,
            String fileName,
            String fileUrl,
            String fileType) {
        return createAssignment(classroomId, teacherId, title, description, maxScore, dueDate, null, fileName, fileUrl, fileType);
    }

    @Transactional
    @Override
    public String createAssignment(
            String classroomId,
            String teacherId,
            String title,
            String description,
            Integer maxScore,
            LocalDateTime dueDate,
            List<String> assignedStudentIds,
            String fileName,
            String fileUrl,
            String fileType) {
        return createAssignment(classroomId, teacherId, title, description, maxScore, dueDate, true, assignedStudentIds, fileName, fileUrl, fileType);
    }

    @Transactional
    @Override
    public String createAssignment(
            String classroomId,
            String teacherId,
            String title,
            String description,
            Integer maxScore,
            LocalDateTime dueDate,
            boolean allowLateSubmission,
            List<String> assignedStudentIds,
            String fileName,
            String fileUrl,
            String fileType) {

        ClassroomMemberEntity member = classroomRepo.getMember(classroomId, teacherId);
        if (member == null || member.getRole() != ClassroomRole.TEACHER) {
            throw new RuntimeException("Only a Teacher can create assignments in this classroom!");
        }
        if (dueDate != null && dueDate.isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Assignment due date cannot be in the past.");
        }

        ClassroomEntity classroom = member.getClassroom();
        UserEntity creator = userRepo.getById(teacherId);
        AssignmentEntity entity = AssignmentMapper.toAssignmentEntity(title, description, maxScore, dueDate, classroom, creator);
        entity.setAllowLateSubmission(allowLateSubmission);

        List<String> cleanStudentIds = new ArrayList<>();
        if (assignedStudentIds != null) {
            for (String sid : assignedStudentIds) {
                if (sid != null && !sid.trim().isEmpty() && !cleanStudentIds.contains(sid.trim())) {
                    cleanStudentIds.add(sid.trim());
                }
            }
        }
        if (!cleanStudentIds.isEmpty()) {
            entity.setAssignedStudentIds(String.join(",", cleanStudentIds));
        }
        String assignmentId = assignmentRepo.saveAssignment(entity);

        if (fileName != null && !fileName.isEmpty() && fileUrl != null && !fileUrl.isEmpty()) {
            AssignmentMaterialEntity mat = AssignmentMapper.toAssignmentMaterialEntity(entity, fileName.trim(), fileUrl.trim(), fileType);
            assignmentRepo.saveAssignmentMaterial(mat);
        }

        // Notify assigned students (or all enrolled students if assigned to everyone)
        List<ClassroomMemberEntity> members = classroomRepo.getMembersByClassroom(classroomId);
        if (members != null) {
            for (ClassroomMemberEntity m : members) {
                if (m.getRole() == ClassroomRole.STUDENT && m.getUser() != null) {
                    if (cleanStudentIds.isEmpty() || cleanStudentIds.contains(m.getUser().getId())) {
                        supportService.createNotification(
                                m.getUser().getId(),
                                "ASSIGNMENT",
                                "New Assignment: " + title,
                                "Posted in \"" + classroom.getClassName() + "\"" + (dueDate != null ? " (Due " + dueDate + ")" : ""),
                                "/classrooms/" + classroomId + "/assignments/" + assignmentId);
                    }
                }
            }
        }
        return assignmentId;
    }

    @Transactional
    @Override
    public String addMaterialToAssignment(String assignmentId, String fileName, String fileUrl, String fileType) {
        AssignmentEntity assignment = assignmentRepo.getAssignmentById(assignmentId);
        if (assignment == null) {
            throw new RuntimeException("No Assignment Found!");
        }
        AssignmentMaterialEntity mat = AssignmentMapper.toAssignmentMaterialEntity(assignment, fileName.trim(), fileUrl.trim(), fileType);
        return assignmentRepo.saveAssignmentMaterial(mat);
    }

    @Transactional(readOnly = true)
    @Override
    public AssignmentModel getAssignmentById(String assignmentId) {
        AssignmentModel model = AssignmentMapper.toAssignmentModel(assignmentRepo.getAssignmentById(assignmentId));
        if (model != null) {
            model.setComments(CommentMapper.toCommentModelList(
                    assignmentRepo.getCommentsByTarget(CommentTargetType.ASSIGNMENT, model.getId())));
        }
        return model;
    }

    @Transactional(readOnly = true)
    @Override
    public List<AssignmentModel> getAssignmentsByClassroom(String classroomId) {
        List<AssignmentModel> models = AssignmentMapper.toAssignmentModelList(assignmentRepo.getAssignmentsByClassroom(classroomId));
        attachAssignmentCommentsBatch(models);
        return models;
    }

    private void attachAssignmentCommentsBatch(List<AssignmentModel> models) {
        if (models == null || models.isEmpty()) {
            return;
        }
        List<String> asgIds = new ArrayList<>(models.size());
        for (AssignmentModel m : models) {
            asgIds.add(m.getId());
        }
        Map<String, List<CommentEntity>> commentsByAsg = new HashMap<>();
        for (CommentEntity c : assignmentRepo.getCommentsByTargetIds(CommentTargetType.ASSIGNMENT, asgIds)) {
            commentsByAsg.computeIfAbsent(c.getTargetId(), k -> new ArrayList<>()).add(c);
        }
        for (AssignmentModel m : models) {
            m.setComments(CommentMapper.toCommentModelList(
                    commentsByAsg.getOrDefault(m.getId(), Collections.emptyList())));
        }
    }

    private boolean isAssignmentVisibleToStudent(AssignmentEntity asg, String studentId) {
        if (asg.getAssignedStudentIds() == null || asg.getAssignedStudentIds().trim().isEmpty()) {
            return true;
        }
        if (studentId == null) {
            return false;
        }
        for (String sid : asg.getAssignedStudentIds().split(",")) {
            if (studentId.equals(sid.trim())) {
                return true;
            }
        }
        return false;
    }

    @Transactional(readOnly = true)
    @Override
    public List<AssignmentModel> getAssignmentsByClassroomForUser(String classroomId, String userId, ClassroomRole role) {
        if (role == ClassroomRole.TEACHER) {
            return getAssignmentsByClassroom(classroomId);
        }
        List<AssignmentEntity> entities = assignmentRepo.getAssignmentsByClassroom(classroomId);
        List<AssignmentModel> models = new ArrayList<>();
        for (AssignmentEntity e : entities) {
            if (isAssignmentVisibleToStudent(e, userId)) {
                models.add(AssignmentMapper.toAssignmentModel(e));
            }
        }
        attachAssignmentCommentsBatch(models);
        return models;
    }

    @Transactional
    @Override
    public void submitAssignment(String assignmentId, String studentId, String submissionText, String fileName, String fileUrl) {
        AssignmentEntity assignment = assignmentRepo.getAssignmentById(assignmentId);
        if (assignment == null || Boolean.TRUE.equals(assignment.getArchived())) {
            throw new RuntimeException("No Assignment Found!");
        }
        requireActiveStudentMembership(assignment.getClassroom(), studentId);
        if (!isAssignmentVisibleToStudent(assignment, studentId)) {
            throw new RuntimeException("This assignment is not assigned to you.");
        }
        boolean allowLate = assignment.getAllowLateSubmission() == null || Boolean.TRUE.equals(assignment.getAllowLateSubmission());
        boolean isLate = assignment.getDueDate() != null && LocalDateTime.now().isAfter(assignment.getDueDate());
        if (isLate && !allowLate) {
            throw new RuntimeException("The due date has passed and late submissions are not allowed for this assignment.");
        }
        if ((submissionText == null || submissionText.trim().isEmpty()) && (fileUrl == null || fileUrl.trim().isEmpty())) {
            throw new RuntimeException("Please write an answer or attach a file before submitting.");
        }

        UserEntity student = userRepo.getById(studentId);
        AssignmentSubmissionEntity submission = assignmentRepo.getSubmissionByAssignmentAndStudent(assignmentId, studentId);
        if (submission != null && submission.getStatus() == SubmissionStatus.GRADED) {
            throw new RuntimeException("This assignment has already been graded and cannot be resubmitted.");
        }
        if (submission == null) {
            submission = new AssignmentSubmissionEntity();
            submission.setId(UUID.randomUUID().toString());
            submission.setAssignment(assignment);
            submission.setStudent(student);
        }

        submission.setSubmissionText(submissionText);
        if (fileName != null && !fileName.isEmpty()) {
            submission.setFileName(fileName.trim());
        }
        if (fileUrl != null && !fileUrl.isEmpty()) {
            submission.setFileUrl(fileUrl.trim());
        }

        submission.setStatus(isLate ? SubmissionStatus.LATE : SubmissionStatus.SUBMITTED);

        assignmentRepo.saveOrUpdateSubmission(submission);
        if (assignment.getCreatedBy() != null && !assignment.getCreatedBy().getId().equals(studentId)) {
            String cid = assignment.getClassroom() != null ? assignment.getClassroom().getId() : "";
            supportService.createNotification(
                    assignment.getCreatedBy().getId(),
                    "SUBMISSION",
                    "New Submission: " + assignment.getTitle(),
                    student.getUserName() + " submitted work for \"" + assignment.getTitle() + "\".",
                    "/classrooms/" + cid + "/assignments/" + assignment.getId());
        }
    }

    @Transactional
    @Override
    public void gradeSubmission(String submissionId, String teacherId, Integer score, String feedback) {
        AssignmentSubmissionEntity submission = assignmentRepo.getSubmissionById(submissionId);
        if (submission == null) {
            throw new RuntimeException("Submission not found!");
        }
        if (submission.getStatus() == SubmissionStatus.GRADED) {
            throw new RuntimeException("This submission has already been graded and cannot be graded again.");
        }
        AssignmentEntity assignment = submission.getAssignment();
        if (assignment == null || assignment.getCreatedBy() == null || !assignment.getCreatedBy().getId().equals(teacherId)) {
            throw new RuntimeException("Only the teacher who created this assignment can grade student submissions!");
        }
        if (assignment.getClassroom() != null) {
            ClassroomMemberEntity graderMember = classroomRepo.getMember(assignment.getClassroom().getId(), teacherId);
            if (graderMember == null || graderMember.getRole() != ClassroomRole.TEACHER) {
                throw new RuntimeException("You no longer have Teacher permissions in this classroom.");
            }
        }
        int maxAsgScore = assignment.getMaxScore() != null ? assignment.getMaxScore() : 100;
        if (score == null || score < 0 || score > maxAsgScore) {
            throw new RuntimeException("Score must be between 0 and " + maxAsgScore + ".");
        }
        UserEntity teacher = userRepo.getById(teacherId);

        submission.setScore(score);
        submission.setFeedback(feedback);
        submission.setStatus(SubmissionStatus.GRADED);
        submission.setGradedBy(teacher);
        submission.setGradedAt(LocalDateTime.now());

        assignmentRepo.saveOrUpdateSubmission(submission);
        if (submission.getStudent() != null) {
            String cid = assignment.getClassroom() != null ? assignment.getClassroom().getId() : "";
            supportService.createNotification(
                    submission.getStudent().getId(),
                    "GRADE",
                    "Assignment Graded: " + assignment.getTitle(),
                    "You scored " + score + " / " + (assignment.getMaxScore() != null ? assignment.getMaxScore() : 100) + " pts.",
                    "/classrooms/" + cid + "/assignments/" + assignment.getId());
        }
    }

    @Transactional(readOnly = true)
    @Override
    public AssignmentSubmissionModel getStudentSubmission(String assignmentId, String studentId) {
        return AssignmentMapper.toSubmissionModel(
                assignmentRepo.getSubmissionByAssignmentAndStudent(assignmentId, studentId));
    }

    @Transactional(readOnly = true)
    @Override
    public List<AssignmentSubmissionModel> getSubmissionsForAssignment(String assignmentId) {
        return AssignmentMapper.toSubmissionModelList(
                assignmentRepo.getSubmissionsByAssignment(assignmentId));
    }

    @Transactional(readOnly = true)
    @Override
    public List<AssignmentSubmissionModel> getUngradedSubmissionsForTeacher(String teacherId) {
        return AssignmentMapper.toSubmissionModelList(
                assignmentRepo.getUngradedSubmissionsForTeacher(teacherId));
    }

    @Transactional(readOnly = true)
    @Override
    public List<AssignmentModel> getNearDeadlineAssignmentsForStudent(String studentId) {
        List<AssignmentModel> result = new ArrayList<>();
        if (studentId == null) {
            return result;
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime threshold = now.plusHours(72);
        for (AssignmentEntity asg : assignmentRepo.getNearDeadlineUnsubmittedAssignmentsForStudent(studentId, now, threshold)) {
            if (isAssignmentVisibleToStudent(asg, studentId)) {
                result.add(AssignmentMapper.toAssignmentModel(asg));
            }
        }
        result.sort(Comparator.comparing(AssignmentModel::getDueDate));
        return result;
    }

    @Transactional(readOnly = true)
    @Override
    public List<AssignmentModel> getRecentAssignmentsForStudent(String studentId) {
        List<AssignmentModel> result = new ArrayList<>();
        if (studentId == null) {
            return result;
        }
        LocalDateTime cutoff = LocalDateTime.now().minusDays(7);
        for (AssignmentEntity asg : assignmentRepo.getRecentUnsubmittedAssignmentsForStudent(studentId, cutoff)) {
            if (isAssignmentVisibleToStudent(asg, studentId)) {
                result.add(AssignmentMapper.toAssignmentModel(asg));
            }
        }
        result.sort((a, b) -> {
            LocalDateTime ca = a.getCreatedAt() != null ? a.getCreatedAt() : LocalDateTime.MIN;
            LocalDateTime cb = b.getCreatedAt() != null ? b.getCreatedAt() : LocalDateTime.MIN;
            return cb.compareTo(ca);
        });
        return result;
    }

    @Transactional(readOnly = true)
    @Override
    public List<ClassroomMaterialModel> getRecentMaterialsForStudent(String studentId) {
        List<ClassroomMaterialModel> result = new ArrayList<>();
        if (studentId == null) {
            return result;
        }
        LocalDateTime cutoff = LocalDateTime.now().minusDays(7);
        for (ClassroomMaterialEntity mat : assignmentRepo.getRecentMaterialsForStudent(studentId, cutoff)) {
            if (!isCsvStudentVisible(mat.getAssignedStudentIds(), studentId)) {
                continue;
            }
            ClassroomMaterialModel model = AssignmentMapper.toClassroomMaterialModel(mat);
            if (model != null) {
                result.add(model);
            }
        }
        result.sort((a, b) -> {
            LocalDateTime ca = a.getUploadedAt() != null ? a.getUploadedAt() : LocalDateTime.MIN;
            LocalDateTime cb = b.getUploadedAt() != null ? b.getUploadedAt() : LocalDateTime.MIN;
            return cb.compareTo(ca);
        });
        return result;
    }

    @Transactional
    @Override
    public String addComment(String authorId, CommentTargetType targetType, String targetId, String content) {
        UserEntity author = userRepo.getById(authorId);
        CommentEntity comment = CommentMapper.toCommentEntity(author, targetType, targetId, content);
        String commentId = assignmentRepo.saveComment(comment);
        notifyCommentParticipants(author, targetType, targetId, content);
        return commentId;
    }

    @Transactional
    @Override
    public void deleteComment(String commentId, String userId) {
        CommentEntity comment = assignmentRepo.getCommentById(commentId);
        if (comment == null) {
            throw new RuntimeException("Comment not found.");
        }
        if (comment.getAuthor() == null || !comment.getAuthor().getId().equals(userId)) {
            throw new RuntimeException("You can only delete your own comments.");
        }
        assignmentRepo.deleteComment(comment);
    }

    private void notifyCommentParticipants(UserEntity author, CommentTargetType targetType, String targetId, String content) {
        if (targetType == null || targetId == null) {
            return;
        }
        String authorId = author != null ? author.getId() : null;
        String authorName = (author != null && author.getUserName() != null && !author.getUserName().trim().isEmpty())
                ? author.getUserName().trim()
                : "Someone";
        java.util.Set<String> recipientIds = new java.util.LinkedHashSet<>();
        String title = "New comment";
        String linkUrl = "/dashboard";

        if (targetType == CommentTargetType.ASSIGNMENT) {
            AssignmentEntity asg = assignmentRepo.getAssignmentById(targetId);
            if (asg == null) {
                return;
            }
            if (asg.getCreatedBy() != null) {
                recipientIds.add(asg.getCreatedBy().getId());
            } else if (asg.getClassroom() != null) {
                List<ClassroomMemberEntity> members = classroomRepo.getMembersByClassroom(asg.getClassroom().getId());
                if (members != null) {
                    for (ClassroomMemberEntity m : members) {
                        if (m.getRole() == ClassroomRole.TEACHER && m.getUser() != null) {
                            recipientIds.add(m.getUser().getId());
                        }
                    }
                }
            }
            String clsId = asg.getClassroom() != null ? asg.getClassroom().getId() : null;
            linkUrl = clsId != null ? "/classrooms/" + clsId + "/assignments/" + targetId : "/dashboard";
            title = "New comment on assignment: " + (asg.getTitle() != null ? asg.getTitle() : "Assignment");
        } else if (targetType == CommentTargetType.CLASSROOM_MATERIAL) {
            ClassroomMaterialEntity mat = assignmentRepo.getClassroomMaterialById(targetId);
            if (mat == null) {
                return;
            }
            if (mat.getClassroom() != null) {
                List<ClassroomMemberEntity> members = classroomRepo.getMembersByClassroom(mat.getClassroom().getId());
                if (members != null) {
                    for (ClassroomMemberEntity m : members) {
                        if (m.getRole() == ClassroomRole.TEACHER && m.getUser() != null) {
                            recipientIds.add(m.getUser().getId());
                        }
                    }
                }
                linkUrl = "/classrooms/" + mat.getClassroom().getId() + "/materials";
            }
            title = "New comment on material: " + (mat.getTitle() != null ? mat.getTitle() : "Material");
        } else if (targetType == CommentTargetType.POST) {
            PostEntity post = assignmentRepo.getPostById(targetId);
            if (post == null) {
                return;
            }
            if (post.getAuthor() != null) {
                recipientIds.add(post.getAuthor().getId());
            }
            String clsId = post.getClassroom() != null ? post.getClassroom().getId() : null;
            linkUrl = (clsId != null && post.getVisibility() != PostVisibility.PUBLIC)
                    ? "/classrooms/" + clsId + "/stream"
                    : "/community";
            title = "New comment on post"
                    + (post.getTitle() != null && !post.getTitle().trim().isEmpty() ? ": " + post.getTitle() : "");
        }

        List<CommentEntity> existingComments = assignmentRepo.getCommentsByTargetIds(
                targetType, java.util.Collections.singletonList(targetId));
        if (existingComments != null) {
            for (CommentEntity c : existingComments) {
                if (c.getAuthor() != null && c.getAuthor().getId() != null) {
                    recipientIds.add(c.getAuthor().getId());
                }
            }
        }

        if (authorId != null) {
            recipientIds.remove(authorId);
        }
        if (recipientIds.isEmpty()) {
            return;
        }

        String preview = content != null ? content.trim() : "";
        if (preview.length() > 120) {
            preview = preview.substring(0, 117) + "...";
        }
        String message = authorName + " commented: \"" + preview + "\"";
        for (String rid : recipientIds) {
            supportService.createNotification(rid, "COMMENT", title, message, linkUrl);
        }
    }

    @Transactional
    @Override
    public List<StudentRankModel> getClassroomLeaderboard(String classroomId) {
        // Ensure any AFTER_DUE quizzes whose deadline has passed have finalized scores
        List<ClassworkItemEntity> classworkItems = assignmentRepo.getClassworkItemsByClassroom(classroomId, null);
        if (classworkItems != null) {
            for (ClassworkItemEntity cw : classworkItems) {
                finalizeAfterDueQuizIfNeeded(cw);
            }
        }

        // Seed exclusively from active enrolled STUDENT members so removed users or promoted teachers are excluded
        List<ClassroomMemberEntity> members = classroomRepo.getMembersByClassroom(classroomId);
        Map<String, StudentRankModel> byStudent = new LinkedHashMap<>();
        for (ClassroomMemberEntity member : members) {
            if (member.getRole() == ClassroomRole.STUDENT && member.getUser() != null) {
                String uid = member.getUser().getId();
                byStudent.put(uid, new StudentRankModel(uid, member.getUser().getUserName(), 0L, 0L));
            }
        }

        List<StudentRankModel> gradedRanks = assignmentRepo.getClassroomLeaderboard(classroomId);
        for (StudentRankModel rankModel : gradedRanks) {
            if (byStudent.containsKey(rankModel.getStudentId())) {
                byStudent.put(rankModel.getStudentId(), rankModel);
            }
        }

        // Add graded Quiz & Question scores into student totals (single aggregate query)
        for (StudentRankModel cwRank : assignmentRepo.getClassworkLeaderboard(classroomId)) {
            StudentRankModel sr = byStudent.get(cwRank.getStudentId());
            if (sr != null) {
                sr.setTotalScore(sr.getTotalScore() + cwRank.getTotalScore());
                sr.setGradedCount(sr.getGradedCount() + cwRank.getGradedCount());
            }
        }

        List<StudentRankModel> combined = new ArrayList<>(byStudent.values());
        combined.sort((a, b) -> {
            long sa = a.getTotalScore();
            long sb = b.getTotalScore();
            if (sa != sb) {
                return Long.compare(sb, sa);
            }
            String na = a.getStudentName() != null ? a.getStudentName().toLowerCase() : "";
            String nb = b.getStudentName() != null ? b.getStudentName().toLowerCase() : "";
            return na.compareTo(nb);
        });

        for (int i = 0; i < combined.size(); i++) {
            combined.get(i).setRank(i + 1);
        }
        return combined;
    }

    @Transactional
    @Override
    public void setPostArchived(String postId, String userId, boolean archived) {
        PostEntity post = assignmentRepo.getPostById(postId);
        if (post == null) {
            throw new RuntimeException("No Post Found!");
        }
        verifyPostManagePermission(post, userId);
        post.setStatus(archived ? PostStatus.ARCHIVED : PostStatus.PUBLISHED);
        assignmentRepo.updatePost(post);
    }

    @Transactional
    @Override
    public void deletePost(String postId, String userId) {
        PostEntity post = assignmentRepo.getPostById(postId);
        if (post == null) {
            throw new RuntimeException("No Post Found!");
        }
        verifyPostManagePermission(post, userId);
        assignmentRepo.deletePost(post);
    }

    @Transactional
    @Override
    public void setAssignmentArchived(String assignmentId, String userId, boolean archived) {
        AssignmentEntity assignment = assignmentRepo.getAssignmentById(assignmentId);
        if (assignment == null) {
            throw new RuntimeException("No Assignment Found!");
        }
        verifyAssignmentManagePermission(assignment, userId);
        assignment.setArchived(archived);
        assignmentRepo.updateAssignment(assignment);
    }

    @Transactional
    @Override
    public void deleteAssignment(String assignmentId, String userId) {
        AssignmentEntity assignment = assignmentRepo.getAssignmentById(assignmentId);
        if (assignment == null) {
            throw new RuntimeException("No Assignment Found!");
        }
        verifyAssignmentManagePermission(assignment, userId);
        assignmentRepo.deleteAssignment(assignment);
    }

    @Transactional(readOnly = true)
    @Override
    public List<PostModel> getArchivedPosts(String userId) {
        return PostMapper.toPostModelList(assignmentRepo.getArchivedPostsByUser(userId));
    }

    @Transactional(readOnly = true)
    @Override
    public List<AssignmentModel> getArchivedAssignments(String userId) {
        return AssignmentMapper.toAssignmentModelList(assignmentRepo.getArchivedAssignmentsByUser(userId));
    }

    private void verifyPostManagePermission(PostEntity post, String userId) {
        UserEntity requester = userRepo.getById(userId);
        boolean isAdmin = requester != null && requester.getRole() == com.classroom.model.Role.ADMIN;
        boolean isAuthor = post.getAuthor() != null && post.getAuthor().getId().equals(userId);
        boolean isTeacher = false;
        if (!isAuthor && !isAdmin && post.getClassroom() != null) {
            ClassroomMemberEntity member = classroomRepo.getMember(post.getClassroom().getId(), userId);
            isTeacher = member != null && member.getRole() == ClassroomRole.TEACHER;
        }
        if (!isAuthor && !isTeacher && !isAdmin) {
            throw new RuntimeException("You do not have permission to modify this post!");
        }
    }

    private void verifyAssignmentManagePermission(AssignmentEntity assignment, String userId) {
        boolean isTeacher = false;
        if (assignment.getClassroom() != null) {
            ClassroomMemberEntity member = classroomRepo.getMember(assignment.getClassroom().getId(), userId);
            isTeacher = member != null && member.getRole() == ClassroomRole.TEACHER;
        }
        if (!isTeacher) {
            throw new RuntimeException("Only a Teacher can edit or manage assignments!");
        }
        if (assignment.getCreatedBy() != null && !assignment.getCreatedBy().getId().equals(userId)) {
            throw new RuntimeException("Only the teacher who created this assignment can edit or manage it.");
        }
    }

    @Transactional(readOnly = true)
    @Override
    public long getPendingGradingCount(String teacherId) {
        return assignmentRepo.countPendingGradingForTeacher(teacherId);
    }

    @Transactional(readOnly = true)
    @Override
    public long getEnrolledActiveAssignmentCount(String studentId) {
        return assignmentRepo.countActiveAssignmentsForStudent(studentId);
    }

    // =========================================================================
    // Quizzes & Questions (Classwork Items)
    // =========================================================================

    private boolean isClassworkVisibleToStudent(ClassworkItemEntity item, String studentId) {
        if (item == null) {
            return false;
        }
        String assigned = item.getAssignedStudentIds();
        if (assigned == null || assigned.trim().isEmpty()) {
            return true;
        }
        if (studentId == null) {
            return false;
        }
        for (String sid : assigned.split(",")) {
            if (sid.trim().equals(studentId)) {
                return true;
            }
        }
        return false;
    }

    @Transactional
    @Override
    public void updateAssignmentAudience(String assignmentId, String teacherId, List<String> assignedStudentIds) {
        AssignmentEntity assignment = assignmentRepo.getAssignmentById(assignmentId);
        if (assignment == null || Boolean.TRUE.equals(assignment.getArchived())) {
            throw new RuntimeException("No Assignment Found!");
        }
        verifyAssignmentManagePermission(assignment, teacherId);
        assignment.setAssignedStudentIds(normalizeAssignedStudents(assignedStudentIds));
        assignmentRepo.updateAssignment(assignment);
    }

    @Transactional
    @Override
    public void updateClassworkAudience(String itemId, String teacherId, List<String> assignedStudentIds) {
        ClassworkItemEntity item = assignmentRepo.getClassworkItemById(itemId);
        if (item == null || Boolean.TRUE.equals(item.getArchived())) {
            throw new RuntimeException("No Classwork Item Found!");
        }
        verifyClassworkManagePermission(item, teacherId);
        item.setAssignedStudentIds(normalizeAssignedStudents(assignedStudentIds));
        assignmentRepo.updateClassworkItem(item);
    }

    @Transactional
    @Override
    public void updateAssignmentDueDate(String assignmentId, String teacherId, LocalDateTime dueDate, Boolean allowLateSubmission) {
        AssignmentEntity assignment = assignmentRepo.getAssignmentById(assignmentId);
        if (assignment == null || Boolean.TRUE.equals(assignment.getArchived())) {
            throw new RuntimeException("No Assignment Found!");
        }
        verifyAssignmentManagePermission(assignment, teacherId);
        if (dueDate != null && dueDate.isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Due date cannot be in the past. Please choose a future date and time.");
        }
        assignment.setDueDate(dueDate);
        if (allowLateSubmission != null) {
            assignment.setAllowLateSubmission(allowLateSubmission);
        }
        assignmentRepo.updateAssignment(assignment);
    }

    @Transactional
    @Override
    public void updateClassworkDueDate(String itemId, String teacherId, LocalDateTime dueDate) {
        ClassworkItemEntity item = assignmentRepo.getClassworkItemById(itemId);
        if (item == null || Boolean.TRUE.equals(item.getArchived())) {
            throw new RuntimeException("No Classwork Item Found!");
        }
        verifyClassworkManagePermission(item, teacherId);
        if (dueDate != null && dueDate.isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Due date cannot be in the past. Please choose a future date and time.");
        }
        item.setDueDate(dueDate);
        assignmentRepo.updateClassworkItem(item);
    }

    private boolean isCsvStudentVisible(String assigned, String studentId) {
        if (assigned == null || assigned.trim().isEmpty()) {
            return true;
        }
        if (studentId == null) {
            return false;
        }
        for (String sid : assigned.split(",")) {
            if (sid.trim().equals(studentId)) {
                return true;
            }
        }
        return false;
    }

    private String normalizeAssignedStudents(List<String> assignedStudentIds) {
        if (assignedStudentIds == null || assignedStudentIds.isEmpty()) {
            return null;
        }
        List<String> clean = new ArrayList<>();
        for (String sid : assignedStudentIds) {
            if (sid != null && !sid.trim().isEmpty() && !clean.contains(sid.trim())) {
                clean.add(sid.trim());
            }
        }
        return clean.isEmpty() ? null : String.join(",", clean);
    }

    private void finalizeAfterDueQuizIfNeeded(ClassworkItemEntity item) {
        if (item == null || !"QUIZ".equalsIgnoreCase(item.getItemType())) {
            return;
        }
        if (!"AFTER_DUE".equalsIgnoreCase(item.getRevealType())) {
            return;
        }
        if (Boolean.TRUE.equals(item.getAnswerRevealed())) {
            return;
        }
        if (item.getDueDate() == null || !LocalDateTime.now().isAfter(item.getDueDate())) {
            return;
        }
        int maxPts = item.getMaxScore() != null ? item.getMaxScore() : 10;
        Integer correctIdx = item.getCorrectOptionIndex();
        List<ClassworkResponseEntity> responses = assignmentRepo.getClassworkResponsesByItem(item.getId());
        if (responses != null) {
            for (ClassworkResponseEntity resp : responses) {
                if (!Boolean.TRUE.equals(resp.getGraded())) {
                    boolean right = correctIdx != null && correctIdx.equals(resp.getSelectedOptionIndex());
                    resp.setScore(right ? maxPts : 0);
                    resp.setGraded(true);
                    resp.setGradedAt(LocalDateTime.now());
                    assignmentRepo.saveOrUpdateClassworkResponse(resp);
                    if (resp.getStudent() != null && item.getClassroom() != null) {
                        supportService.createNotification(
                                resp.getStudent().getId(),
                                "CLASSWORK",
                                "Quiz Results Revealed: " + item.getTitle(),
                                "Due date reached. Your score: " + resp.getScore() + " / " + maxPts + " pts.",
                                "/classrooms/" + item.getClassroom().getId() + "/quizzes/" + item.getId());
                    }
                }
            }
        }
        item.setAnswerRevealed(true);
        assignmentRepo.updateClassworkItem(item);
    }

    @Transactional
    @Override
    public String createQuiz(String classroomId, String teacherId, String title, String description,
                             List<String> options, Integer correctOptionIndex, Integer maxScore,
                             String revealType, LocalDateTime dueDate, List<String> assignedStudentIds,
                             String fileName, String fileUrl, String fileType) {
        ClassroomEntity classroom = classroomRepo.getById(classroomId);
        if (classroom == null) {
            throw new RuntimeException("No Classroom Found!");
        }
        UserEntity teacher = userRepo.getById(teacherId);
        if (teacher == null) {
            throw new RuntimeException("Teacher account not found!");
        }
        ClassroomMemberEntity member = classroomRepo.getMember(classroomId, teacherId);
        if (member == null || member.getRole() != ClassroomRole.TEACHER) {
            throw new RuntimeException("Only classroom teachers can create quizzes.");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new RuntimeException("Quiz title / question is required.");
        }
        List<String> cleanOptions = new ArrayList<>();
        int requestedCorrect = (correctOptionIndex != null) ? correctOptionIndex : 0;
        int safeCorrect = -1;
        if (options != null) {
            for (int i = 0; i < options.size(); i++) {
                String o = options.get(i);
                if (o != null && !o.trim().isEmpty()) {
                    if (i == requestedCorrect) {
                        safeCorrect = cleanOptions.size();
                    }
                    cleanOptions.add(o.trim());
                }
            }
        }
        if (cleanOptions.size() < 2) {
            throw new RuntimeException("Please add at least 2 answer options for the quiz.");
        }
        if (safeCorrect < 0) {
            throw new RuntimeException("Please mark one non-empty option as the right answer.");
        }
        if (dueDate != null && dueDate.isBefore(LocalDateTime.now().minusMinutes(1))) {
            throw new RuntimeException("Due date cannot be in the past.");
        }
        String normReveal = "IMMEDIATE";
        if (revealType != null) {
            String rt = revealType.trim().toUpperCase();
            if ("MANUAL".equals(rt) || "AFTER_DUE".equals(rt) || "IMMEDIATE".equals(rt)) {
                normReveal = rt;
            }
        }
        if ("AFTER_DUE".equals(normReveal) && dueDate == null) {
            throw new RuntimeException("Please set a due date when selecting 'Reveal When Due'.");
        }
        int pts = (maxScore != null && maxScore > 0) ? maxScore : 10;

        ClassworkItemEntity entity = new ClassworkItemEntity();
        entity.setId(UUID.randomUUID().toString());
        entity.setClassroom(classroom);
        entity.setCreatedBy(teacher);
        entity.setItemType("QUIZ");
        entity.setTitle(title.trim());
        entity.setDescription(description != null ? description.trim() : null);
        entity.setOptionsData(AssignmentMapper.encodeOptions(cleanOptions));
        entity.setCorrectOptionIndex(safeCorrect);
        entity.setMaxScore(pts);
        entity.setRevealType(normReveal);
        entity.setAnswerRevealed("IMMEDIATE".equals(normReveal));
        entity.setDueDate(dueDate);
        entity.setAssignedStudentIds(normalizeAssignedStudents(assignedStudentIds));
        entity.setFileName(fileName);
        entity.setFileUrl(fileUrl);
        entity.setFileType(fileType);
        entity.setArchived(false);

        String itemId = assignmentRepo.saveClassworkItem(entity);

        // Notify targeted students
        List<ClassroomMemberEntity> members = classroomRepo.getMembersByClassroom(classroomId);
        if (members != null) {
            for (ClassroomMemberEntity m : members) {
                if (m.getRole() == ClassroomRole.STUDENT && m.getUser() != null
                        && isClassworkVisibleToStudent(entity, m.getUser().getId())) {
                    supportService.createNotification(
                            m.getUser().getId(),
                            "CLASSWORK",
                            "New Quiz in " + classroom.getClassName(),
                            teacher.getUserName() + " posted a quiz: " + entity.getTitle() + " (" + pts + " pts).",
                            "/classrooms/" + classroomId + "/quizzes/" + itemId);
                }
            }
        }
        return itemId;
    }

    @Transactional
    @Override
    public String createQuestion(String classroomId, String teacherId, String title, String description,
                                 Integer maxScore, LocalDateTime dueDate, List<String> assignedStudentIds,
                                 String fileName, String fileUrl, String fileType) {
        ClassroomEntity classroom = classroomRepo.getById(classroomId);
        if (classroom == null) {
            throw new RuntimeException("No Classroom Found!");
        }
        UserEntity teacher = userRepo.getById(teacherId);
        if (teacher == null) {
            throw new RuntimeException("Teacher account not found!");
        }
        ClassroomMemberEntity member = classroomRepo.getMember(classroomId, teacherId);
        if (member == null || member.getRole() != ClassroomRole.TEACHER) {
            throw new RuntimeException("Only classroom teachers can create questions.");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new RuntimeException("Question title is required.");
        }
        if (dueDate != null && dueDate.isBefore(LocalDateTime.now().minusMinutes(1))) {
            throw new RuntimeException("Due date cannot be in the past.");
        }
        int pts = (maxScore != null && maxScore > 0) ? maxScore : 10;

        ClassworkItemEntity entity = new ClassworkItemEntity();
        entity.setId(UUID.randomUUID().toString());
        entity.setClassroom(classroom);
        entity.setCreatedBy(teacher);
        entity.setItemType("QUESTION");
        entity.setTitle(title.trim());
        entity.setDescription(description != null ? description.trim() : null);
        entity.setMaxScore(pts);
        entity.setRevealType("MANUAL");
        entity.setAnswerRevealed(false);
        entity.setDueDate(dueDate);
        entity.setAssignedStudentIds(normalizeAssignedStudents(assignedStudentIds));
        entity.setFileName(fileName);
        entity.setFileUrl(fileUrl);
        entity.setFileType(fileType);
        entity.setArchived(false);

        String itemId = assignmentRepo.saveClassworkItem(entity);

        List<ClassroomMemberEntity> members = classroomRepo.getMembersByClassroom(classroomId);
        if (members != null) {
            for (ClassroomMemberEntity m : members) {
                if (m.getRole() == ClassroomRole.STUDENT && m.getUser() != null
                        && isClassworkVisibleToStudent(entity, m.getUser().getId())) {
                    supportService.createNotification(
                            m.getUser().getId(),
                            "CLASSWORK",
                            "New Question in " + classroom.getClassName(),
                            teacher.getUserName() + " posted a question: " + entity.getTitle() + " (" + pts + " pts).",
                            "/classrooms/" + classroomId + "/questions/" + itemId);
                }
            }
        }
        return itemId;
    }

    @Transactional
    @Override
    public List<ClassworkItemModel> getClassworkItemsForUser(String classroomId, String itemType, String userId, ClassroomRole role) {
        List<ClassworkItemEntity> entities = assignmentRepo.getClassworkItemsByClassroom(classroomId, itemType);
        List<ClassworkItemModel> models = new ArrayList<>();
        if (entities == null || entities.isEmpty()) {
            return models;
        }
        List<String> itemIds = new ArrayList<>();
        for (ClassworkItemEntity e : entities) {
            finalizeAfterDueQuizIfNeeded(e);
            if (role == ClassroomRole.STUDENT && !isClassworkVisibleToStudent(e, userId)) {
                continue;
            }
            ClassworkItemModel model = AssignmentMapper.toClassworkItemModel(e);
            if (model != null) {
                models.add(model);
                itemIds.add(model.getId());
            }
        }
        if (!itemIds.isEmpty()) {
            Map<String, Long> countMap = assignmentRepo.countClassworkResponsesByItemIds(itemIds);
            for (ClassworkItemModel m : models) {
                m.setResponseCount(countMap.getOrDefault(m.getId(), 0L));
            }
        }
        return models;
    }

    @Transactional
    @Override
    public ClassworkItemModel getClassworkItemById(String itemId) {
        ClassworkItemEntity entity = assignmentRepo.getClassworkItemById(itemId);
        if (entity == null) {
            return null;
        }
        finalizeAfterDueQuizIfNeeded(entity);
        ClassworkItemModel model = AssignmentMapper.toClassworkItemModel(entity);
        if (model != null) {
            Map<String, Long> countMap = assignmentRepo.countClassworkResponsesByItemIds(
                    Collections.singletonList(entity.getId()));
            model.setResponseCount(countMap.getOrDefault(entity.getId(), 0L));
        }
        return model;
    }

    @Transactional
    @Override
    public void submitQuizAnswer(String itemId, String studentId, Integer selectedOptionIndex) {
        ClassworkItemEntity item = assignmentRepo.getClassworkItemById(itemId);
        if (item == null || !"QUIZ".equalsIgnoreCase(item.getItemType())) {
            throw new RuntimeException("Quiz not found.");
        }
        finalizeAfterDueQuizIfNeeded(item);
        if (Boolean.TRUE.equals(item.getArchived())) {
            throw new RuntimeException("Quiz not found.");
        }
        requireActiveStudentMembership(item.getClassroom(), studentId);
        if (!isClassworkVisibleToStudent(item, studentId)) {
            throw new RuntimeException("This quiz is not assigned to you.");
        }
        if (selectedOptionIndex == null) {
            throw new RuntimeException("Please select an answer option.");
        }
        List<String> opts = AssignmentMapper.parseOptions(item.getOptionsData());
        if (selectedOptionIndex < 0 || selectedOptionIndex >= opts.size()) {
            throw new RuntimeException("Invalid quiz option selected.");
        }
        if (!"IMMEDIATE".equalsIgnoreCase(item.getRevealType()) && Boolean.TRUE.equals(item.getAnswerRevealed())) {
            throw new RuntimeException("This quiz has already been revealed and is closed for new answers.");
        }
        if (item.getDueDate() != null && LocalDateTime.now().isAfter(item.getDueDate())) {
            throw new RuntimeException("The due date for this quiz has passed.");
        }
        ClassworkResponseEntity existing = assignmentRepo.getClassworkResponseByItemAndStudent(itemId, studentId);
        if (existing != null) {
            throw new RuntimeException("You have already submitted your answer for this quiz.");
        }
        UserEntity student = userRepo.getById(studentId);
        if (student == null) {
            throw new RuntimeException("Student account not found.");
        }

        ClassworkResponseEntity resp = new ClassworkResponseEntity();
        resp.setId(UUID.randomUUID().toString());
        resp.setItem(item);
        resp.setStudent(student);
        resp.setSelectedOptionIndex(selectedOptionIndex);
        resp.setSubmittedAt(LocalDateTime.now());

        if ("IMMEDIATE".equalsIgnoreCase(item.getRevealType())) {
            int maxPts = item.getMaxScore() != null ? item.getMaxScore() : 10;
            boolean right = item.getCorrectOptionIndex() != null && item.getCorrectOptionIndex().equals(selectedOptionIndex);
            resp.setScore(right ? maxPts : 0);
            resp.setGraded(true);
            resp.setGradedAt(LocalDateTime.now());
        } else {
            resp.setGraded(false);
        }

        assignmentRepo.saveOrUpdateClassworkResponse(resp);

        if (item.getCreatedBy() != null && item.getClassroom() != null) {
            supportService.createNotification(
                    item.getCreatedBy().getId(),
                    "CLASSWORK",
                    "Quiz Response: " + item.getTitle(),
                    student.getUserName() + " answered the quiz \"" + item.getTitle() + "\".",
                    "/classrooms/" + item.getClassroom().getId() + "/quizzes/" + item.getId());
        }
    }

    @Transactional
    @Override
    public void revealQuizResults(String itemId, String teacherId) {
        ClassworkItemEntity item = assignmentRepo.getClassworkItemById(itemId);
        if (item == null || !"QUIZ".equalsIgnoreCase(item.getItemType())) {
            throw new RuntimeException("Quiz not found.");
        }
        verifyClassworkManagePermission(item, teacherId);
        if (!"MANUAL".equalsIgnoreCase(item.getRevealType())) {
            throw new RuntimeException("Only 'Teacher Reveal' quizzes can be revealed manually.");
        }
        if (Boolean.TRUE.equals(item.getAnswerRevealed())) {
            return;
        }
        UserEntity teacher = userRepo.getById(teacherId);
        int maxPts = item.getMaxScore() != null ? item.getMaxScore() : 10;
        Integer correctIdx = item.getCorrectOptionIndex();
        List<ClassworkResponseEntity> responses = assignmentRepo.getClassworkResponsesByItem(item.getId());
        if (responses != null) {
            for (ClassworkResponseEntity resp : responses) {
                boolean right = correctIdx != null && correctIdx.equals(resp.getSelectedOptionIndex());
                resp.setScore(right ? maxPts : 0);
                resp.setGraded(true);
                resp.setGradedBy(teacher);
                resp.setGradedAt(LocalDateTime.now());
                assignmentRepo.saveOrUpdateClassworkResponse(resp);
                if (resp.getStudent() != null && item.getClassroom() != null) {
                    supportService.createNotification(
                            resp.getStudent().getId(),
                            "CLASSWORK",
                            "Quiz Results Revealed: " + item.getTitle(),
                            "Your teacher revealed the answer. Score: " + resp.getScore() + " / " + maxPts + " pts.",
                            "/classrooms/" + item.getClassroom().getId() + "/quizzes/" + item.getId());
                }
            }
        }
        item.setAnswerRevealed(true);
        assignmentRepo.updateClassworkItem(item);
    }

    @Transactional
    @Override
    public void submitQuestionAnswer(String itemId, String studentId, String answerText) {
        ClassworkItemEntity item = assignmentRepo.getClassworkItemById(itemId);
        if (item == null || !"QUESTION".equalsIgnoreCase(item.getItemType()) || Boolean.TRUE.equals(item.getArchived())) {
            throw new RuntimeException("Question not found.");
        }
        requireActiveStudentMembership(item.getClassroom(), studentId);
        if (!isClassworkVisibleToStudent(item, studentId)) {
            throw new RuntimeException("This question is not assigned to you.");
        }
        if (answerText == null || answerText.trim().isEmpty()) {
            throw new RuntimeException("Please write your answer before submitting.");
        }
        if (item.getDueDate() != null && LocalDateTime.now().isAfter(item.getDueDate())) {
            throw new RuntimeException("The due date for this question has passed.");
        }
        ClassworkResponseEntity resp = assignmentRepo.getClassworkResponseByItemAndStudent(itemId, studentId);
        if (resp != null && Boolean.TRUE.equals(resp.getGraded())) {
            throw new RuntimeException("Your answer has already been graded and cannot be modified.");
        }
        UserEntity student = userRepo.getById(studentId);
        if (student == null) {
            throw new RuntimeException("Student account not found.");
        }
        if (resp == null) {
            resp = new ClassworkResponseEntity();
            resp.setId(UUID.randomUUID().toString());
            resp.setItem(item);
            resp.setStudent(student);
            resp.setGraded(false);
        }
        resp.setAnswerText(answerText.trim());
        resp.setSubmittedAt(LocalDateTime.now());
        assignmentRepo.saveOrUpdateClassworkResponse(resp);

        if (item.getCreatedBy() != null && item.getClassroom() != null) {
            supportService.createNotification(
                    item.getCreatedBy().getId(),
                    "CLASSWORK",
                    "Question Answered: " + item.getTitle(),
                    student.getUserName() + " submitted an answer to \"" + item.getTitle() + "\".",
                    "/classrooms/" + item.getClassroom().getId() + "/questions/" + item.getId());
        }
    }

    @Transactional
    @Override
    public void gradeQuestionResponse(String responseId, String teacherId, Integer score, String feedback) {
        ClassworkResponseEntity resp = assignmentRepo.getClassworkResponseById(responseId);
        if (resp == null || resp.getItem() == null) {
            throw new RuntimeException("Student response not found.");
        }
        ClassworkItemEntity item = resp.getItem();
        if (!"QUESTION".equalsIgnoreCase(item.getItemType())) {
            throw new RuntimeException("Only Question responses can be manually graded.");
        }
        verifyClassworkManagePermission(item, teacherId);
        if (Boolean.TRUE.equals(resp.getGraded())) {
            throw new RuntimeException("This student's answer has already been graded.");
        }
        int maxPts = item.getMaxScore() != null ? item.getMaxScore() : 10;
        if (score == null || score < 0 || score > maxPts) {
            throw new RuntimeException("Score must be between 0 and " + maxPts + ".");
        }
        UserEntity teacher = userRepo.getById(teacherId);
        resp.setScore(score);
        resp.setFeedback(feedback != null ? feedback.trim() : null);
        resp.setGraded(true);
        resp.setGradedBy(teacher);
        resp.setGradedAt(LocalDateTime.now());
        assignmentRepo.saveOrUpdateClassworkResponse(resp);

        if (resp.getStudent() != null && item.getClassroom() != null) {
            supportService.createNotification(
                    resp.getStudent().getId(),
                    "GRADE",
                    "Question Graded: " + item.getTitle(),
                    "You received " + score + " / " + maxPts + " pts on \"" + item.getTitle() + "\".",
                    "/classrooms/" + item.getClassroom().getId() + "/questions/" + item.getId());
        }
    }

    @Transactional
    @Override
    public void deleteClassworkItem(String itemId, String userId) {
        ClassworkItemEntity item = assignmentRepo.getClassworkItemById(itemId);
        if (item == null) {
            throw new RuntimeException("Classwork item not found.");
        }
        verifyClassworkManagePermission(item, userId);
        assignmentRepo.deleteClassworkItem(item);
    }

    @Transactional
    @Override
    public ClassworkResponseModel getStudentClassworkResponse(String itemId, String studentId) {
        ClassworkItemEntity item = assignmentRepo.getClassworkItemById(itemId);
        if (item != null) {
            finalizeAfterDueQuizIfNeeded(item);
        }
        return AssignmentMapper.toClassworkResponseModel(
                assignmentRepo.getClassworkResponseByItemAndStudent(itemId, studentId));
    }

    @Transactional
    @Override
    public List<ClassworkResponseModel> getClassworkResponses(String itemId) {
        ClassworkItemEntity item = assignmentRepo.getClassworkItemById(itemId);
        if (item != null) {
            finalizeAfterDueQuizIfNeeded(item);
        }
        return AssignmentMapper.toClassworkResponseModelList(
                assignmentRepo.getClassworkResponsesByItem(itemId));
    }

    @Transactional(readOnly = true)
    @Override
    public List<ClassworkResponseModel> getUngradedQuestionResponsesForTeacher(String teacherId) {
        List<ClassworkResponseModel> result = new ArrayList<>();
        if (teacherId == null) {
            return result;
        }
        for (ClassworkResponseEntity resp : assignmentRepo.getUngradedQuestionResponsesForTeacher(teacherId)) {
            ClassworkResponseModel model = AssignmentMapper.toClassworkResponseModel(resp);
            if (model != null) {
                result.add(model);
            }
        }
        result.sort((a, b) -> {
            LocalDateTime ta = a.getSubmittedAt() != null ? a.getSubmittedAt() : LocalDateTime.MIN;
            LocalDateTime tb = b.getSubmittedAt() != null ? b.getSubmittedAt() : LocalDateTime.MIN;
            return tb.compareTo(ta);
        });
        return result;
    }

    @Transactional(readOnly = true)
    @Override
    public List<ClassworkItemModel> getPendingManualQuizzesForTeacher(String teacherId) {
        List<ClassworkItemModel> result = new ArrayList<>();
        if (teacherId == null) {
            return result;
        }
        List<String> quizIds = new ArrayList<>();
        for (ClassworkItemEntity qz : assignmentRepo.getPendingManualQuizzesForTeacher(teacherId)) {
            ClassworkItemModel model = AssignmentMapper.toClassworkItemModel(qz);
            if (model != null) {
                result.add(model);
                quizIds.add(model.getId());
            }
        }
        if (!quizIds.isEmpty()) {
            Map<String, Long> countMap = assignmentRepo.countClassworkResponsesByItemIds(quizIds);
            for (ClassworkItemModel m : result) {
                m.setResponseCount(countMap.getOrDefault(m.getId(), 0L));
            }
        }
        result.sort((a, b) -> {
            LocalDateTime ta = a.getCreatedAt() != null ? a.getCreatedAt() : LocalDateTime.MIN;
            LocalDateTime tb = b.getCreatedAt() != null ? b.getCreatedAt() : LocalDateTime.MIN;
            return tb.compareTo(ta);
        });
        return result;
    }

    @Transactional(readOnly = true)
    @Override
    public List<ClassworkItemModel> getNearDeadlineClassworkForStudent(String studentId) {
        List<ClassworkItemModel> result = new ArrayList<>();
        if (studentId == null) {
            return result;
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime threshold = now.plusHours(72);
        for (ClassworkItemEntity cw : assignmentRepo.getNearDeadlineUnsubmittedClassworkForStudent(studentId, now, threshold)) {
            if (!isClassworkVisibleToStudent(cw, studentId)) {
                continue;
            }
            ClassworkItemModel model = AssignmentMapper.toClassworkItemModel(cw);
            if (model != null) {
                result.add(model);
            }
        }
        result.sort(Comparator.comparing(ClassworkItemModel::getDueDate));
        return result;
    }

    @Transactional(readOnly = true)
    @Override
    public List<ClassworkItemModel> getRecentClassworkForStudent(String studentId) {
        List<ClassworkItemModel> result = new ArrayList<>();
        if (studentId == null) {
            return result;
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime cutoff = now.minusDays(7);
        for (ClassworkItemEntity cw : assignmentRepo.getRecentUnsubmittedClassworkForStudent(studentId, now, cutoff)) {
            if (!isClassworkVisibleToStudent(cw, studentId)) {
                continue;
            }
            ClassworkItemModel model = AssignmentMapper.toClassworkItemModel(cw);
            if (model != null) {
                result.add(model);
            }
        }
        result.sort((a, b) -> {
            LocalDateTime ca = a.getCreatedAt() != null ? a.getCreatedAt() : LocalDateTime.MIN;
            LocalDateTime cb = b.getCreatedAt() != null ? b.getCreatedAt() : LocalDateTime.MIN;
            return cb.compareTo(ca);
        });
        return result;
    }

    private void verifyClassworkManagePermission(ClassworkItemEntity item, String userId) {
        boolean isTeacher = false;
        if (item.getClassroom() != null) {
            ClassroomMemberEntity member = classroomRepo.getMember(item.getClassroom().getId(), userId);
            isTeacher = member != null && member.getRole() == ClassroomRole.TEACHER;
        }
        if (!isTeacher) {
            throw new RuntimeException("Only a classroom Teacher can manage this item.");
        }
        if (item.getCreatedBy() != null && !item.getCreatedBy().getId().equals(userId)) {
            throw new RuntimeException("Only the teacher who created this item can edit or manage it.");
        }
    }

    private void requireActiveStudentMembership(ClassroomEntity classroom, String studentId) {
        if (classroom == null) {
            throw new RuntimeException("Classroom not found.");
        }
        if (Boolean.TRUE.equals(classroom.getArchived()) || Boolean.TRUE.equals(classroom.getBanned())) {
            throw new RuntimeException("This classroom is not accepting submissions right now.");
        }
        ClassroomMemberEntity member = classroomRepo.getMember(classroom.getId(), studentId);
        if (member == null || member.getRole() != ClassroomRole.STUDENT) {
            throw new RuntimeException("Only enrolled students of this classroom can submit answers.");
        }
    }

    @Transactional
    @Override
    public List<ToDoItemModel> getToDoItemsForStudent(String studentId, String classroomIdFilter) {
        List<ToDoItemModel> result = new ArrayList<>();
        if (studentId == null) {
            return result;
        }
        LocalDateTime now = LocalDateTime.now();
        java.time.format.DateTimeFormatter isoFmt = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

        // 1. Batch-load student's existing submissions & classwork responses
        Map<String, AssignmentSubmissionEntity> subByAsg = new HashMap<>();
        for (AssignmentSubmissionEntity s : assignmentRepo.getSubmissionsByStudent(studentId)) {
            if (s.getAssignment() != null) {
                subByAsg.put(s.getAssignment().getId(), s);
            }
        }
        Map<String, ClassworkResponseEntity> respByCw = new HashMap<>();
        for (ClassworkResponseEntity r : assignmentRepo.getClassworkResponsesByStudent(studentId)) {
            if (r.getItem() != null) {
                respByCw.put(r.getItem().getId(), r);
            }
        }

        // 2. Assignments
        for (AssignmentEntity asg : assignmentRepo.getActiveAssignmentsForStudent(studentId, classroomIdFilter)) {
            if (!isAssignmentVisibleToStudent(asg, studentId)) {
                continue;
            }
            ToDoItemModel m = new ToDoItemModel();
            m.setId(asg.getId());
            m.setItemType("ASSIGNMENT");
            m.setTitle(asg.getTitle());
            if (asg.getClassroom() != null) {
                m.setClassroomId(asg.getClassroom().getId());
                m.setClassroomName(asg.getClassroom().getClassName());
            }
            if (asg.getCreatedBy() != null) {
                m.setTeacherName(asg.getCreatedBy().getUserName());
            }
            m.setMaxScore(asg.getMaxScore() != null ? asg.getMaxScore() : 100);
            m.setDueDate(asg.getDueDate());
            if (asg.getDueDate() != null) {
                m.setDueDateIso(asg.getDueDate().format(isoFmt));
            }
            m.setCreatedAt(asg.getCreatedAt());
            m.setLinkUrl("/classrooms/" + m.getClassroomId() + "/assignments/" + asg.getId());

            AssignmentSubmissionEntity sub = subByAsg.get(asg.getId());
            if (sub != null) {
                m.setStatus("DONE");
                m.setSubmittedAt(sub.getSubmittedAt());
                m.setGraded(sub.getStatus() == SubmissionStatus.GRADED);
                m.setScore(sub.getScore());
                m.setResultsVisible(m.isGraded());
            } else if (asg.getDueDate() != null && now.isAfter(asg.getDueDate())) {
                m.setStatus("MISSING");
            } else {
                m.setStatus("ASSIGNED");
            }
            result.add(m);
        }

        // 3. Quizzes & Questions
        for (ClassworkItemEntity cw : assignmentRepo.getActiveClassworkForStudent(studentId, classroomIdFilter)) {
            finalizeAfterDueQuizIfNeeded(cw);
            if (!isClassworkVisibleToStudent(cw, studentId)) {
                continue;
            }
            ToDoItemModel m = new ToDoItemModel();
            m.setId(cw.getId());
            m.setItemType(cw.getItemType());
            m.setTitle(cw.getTitle());
            if (cw.getClassroom() != null) {
                m.setClassroomId(cw.getClassroom().getId());
                m.setClassroomName(cw.getClassroom().getClassName());
            }
            if (cw.getCreatedBy() != null) {
                m.setTeacherName(cw.getCreatedBy().getUserName());
            }
            m.setMaxScore(cw.getMaxScore() != null ? cw.getMaxScore() : 10);
            m.setDueDate(cw.getDueDate());
            if (cw.getDueDate() != null) {
                m.setDueDateIso(cw.getDueDate().format(isoFmt));
            }
            m.setCreatedAt(cw.getCreatedAt());
            String seg = "QUIZ".equalsIgnoreCase(cw.getItemType()) ? "quizzes" : "questions";
            m.setLinkUrl("/classrooms/" + m.getClassroomId() + "/" + seg + "/" + cw.getId());

            ClassworkResponseEntity resp = respByCw.get(cw.getId());
            if (resp != null) {
                m.setStatus("DONE");
                m.setSubmittedAt(resp.getSubmittedAt());
                m.setGraded(Boolean.TRUE.equals(resp.getGraded()));
                boolean visible = !"QUIZ".equalsIgnoreCase(cw.getItemType())
                        || "IMMEDIATE".equalsIgnoreCase(cw.getRevealType())
                        || Boolean.TRUE.equals(cw.getAnswerRevealed())
                        || (cw.getDueDate() != null && now.isAfter(cw.getDueDate()));
                m.setResultsVisible(visible);
                if (visible) {
                    m.setScore(resp.getScore());
                }
            } else if ((cw.getDueDate() != null && now.isAfter(cw.getDueDate()))
                    || ("QUIZ".equalsIgnoreCase(cw.getItemType()) && "MANUAL".equalsIgnoreCase(cw.getRevealType()) && Boolean.TRUE.equals(cw.getAnswerRevealed()))) {
                m.setStatus("MISSING");
            } else {
                m.setStatus("ASSIGNED");
            }
            result.add(m);
        }

        result.sort((a, b) -> {
            LocalDateTime ca = a.getCreatedAt() != null ? a.getCreatedAt() : LocalDateTime.MIN;
            LocalDateTime cb = b.getCreatedAt() != null ? b.getCreatedAt() : LocalDateTime.MIN;
            return cb.compareTo(ca);
        });
        return result;
    }

    @Transactional
    @Override
    public List<ToReviewItemModel> getToReviewItemsForTeacher(String teacherId, String classroomIdFilter) {
        List<ToReviewItemModel> result = new ArrayList<>();
        if (teacherId == null) {
            return result;
        }
        java.time.format.DateTimeFormatter isoFmt = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

        List<AssignmentEntity> assignments = assignmentRepo.getActiveAssignmentsForTeacher(teacherId, classroomIdFilter);
        List<ClassworkItemEntity> classworkItems = assignmentRepo.getActiveClassworkForTeacher(teacherId, classroomIdFilter);

        List<String> asgIds = new ArrayList<>();
        List<String> classroomIds = new ArrayList<>();
        for (AssignmentEntity a : assignments) {
            asgIds.add(a.getId());
            if (a.getClassroom() != null && !classroomIds.contains(a.getClassroom().getId())) {
                classroomIds.add(a.getClassroom().getId());
            }
        }
        List<String> cwIds = new ArrayList<>();
        for (ClassworkItemEntity cw : classworkItems) {
            finalizeAfterDueQuizIfNeeded(cw);
            cwIds.add(cw.getId());
            if (cw.getClassroom() != null && !classroomIds.contains(cw.getClassroom().getId())) {
                classroomIds.add(cw.getClassroom().getId());
            }
        }

        Map<String, long[]> asgStats = assignmentRepo.countAssignmentSubmissionsStats(asgIds);
        Map<String, long[]> cwStats = assignmentRepo.countClassworkResponseStats(cwIds);
        Map<String, Long> studentCountsByCls = classroomRepo.countStudentsByClassroomIds(classroomIds);

        for (AssignmentEntity a : assignments) {
            ToReviewItemModel m = new ToReviewItemModel();
            m.setId(a.getId());
            m.setItemType("ASSIGNMENT");
            m.setTitle(a.getTitle());
            if (a.getClassroom() != null) {
                m.setClassroomId(a.getClassroom().getId());
                m.setClassroomName(a.getClassroom().getClassName());
            }
            m.setMaxScore(a.getMaxScore() != null ? a.getMaxScore() : 100);
            m.setDueDate(a.getDueDate());
            if (a.getDueDate() != null) {
                m.setDueDateIso(a.getDueDate().format(isoFmt));
            }
            m.setCreatedAt(a.getCreatedAt());
            m.setLinkUrl("/classrooms/" + m.getClassroomId() + "/assignments/" + a.getId());

            long[] st = asgStats.get(a.getId());
            long turnedIn = st != null ? st[0] : 0L;
            long graded = st != null ? st[1] : 0L;
            long pending = Math.max(0L, turnedIn - graded);
            long assigned = (a.getAssignedStudentIds() != null && !a.getAssignedStudentIds().trim().isEmpty())
                    ? a.getAssignedStudentIds().split(",").length
                    : studentCountsByCls.getOrDefault(m.getClassroomId(), 0L);

            m.setTurnedInCount(turnedIn);
            m.setGradedCount(graded);
            m.setPendingCount(pending);
            m.setAssignedCount(assigned);
            m.setStatus((turnedIn > 0 && pending == 0) ? "REVIEWED" : "TO_REVIEW");
            result.add(m);
        }

        for (ClassworkItemEntity cw : classworkItems) {
            ToReviewItemModel m = new ToReviewItemModel();
            m.setId(cw.getId());
            m.setItemType(cw.getItemType());
            m.setTitle(cw.getTitle());
            if (cw.getClassroom() != null) {
                m.setClassroomId(cw.getClassroom().getId());
                m.setClassroomName(cw.getClassroom().getClassName());
            }
            m.setRevealType(cw.getRevealType());
            m.setAnswerRevealed(Boolean.TRUE.equals(cw.getAnswerRevealed()));
            m.setMaxScore(cw.getMaxScore() != null ? cw.getMaxScore() : 10);
            m.setDueDate(cw.getDueDate());
            if (cw.getDueDate() != null) {
                m.setDueDateIso(cw.getDueDate().format(isoFmt));
            }
            m.setCreatedAt(cw.getCreatedAt());
            String seg = "QUIZ".equalsIgnoreCase(cw.getItemType()) ? "quizzes" : "questions";
            m.setLinkUrl("/classrooms/" + m.getClassroomId() + "/" + seg + "/" + cw.getId());

            long[] st = cwStats.get(cw.getId());
            long turnedIn = st != null ? st[0] : 0L;
            long graded = st != null ? st[1] : 0L;
            long pending = Math.max(0L, turnedIn - graded);
            long assigned = (cw.getAssignedStudentIds() != null && !cw.getAssignedStudentIds().trim().isEmpty())
                    ? cw.getAssignedStudentIds().split(",").length
                    : studentCountsByCls.getOrDefault(m.getClassroomId(), 0L);

            m.setTurnedInCount(turnedIn);
            m.setGradedCount(graded);
            m.setPendingCount(pending);
            m.setAssignedCount(assigned);
            m.setStatus((turnedIn > 0 && pending == 0) ? "REVIEWED" : "TO_REVIEW");
            result.add(m);
        }

        result.sort((a, b) -> {
            LocalDateTime ca = a.getCreatedAt() != null ? a.getCreatedAt() : LocalDateTime.MIN;
            LocalDateTime cb = b.getCreatedAt() != null ? b.getCreatedAt() : LocalDateTime.MIN;
            return cb.compareTo(ca);
        });
        return result;
    }

}
package com.classroom.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.annotations.QueryHints;
import org.springframework.stereotype.Repository;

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
import com.classroom.model.ClassroomRole;
import com.classroom.model.CommentTargetType;
import com.classroom.model.PostStatus;
import com.classroom.model.PostVisibility;
import com.classroom.model.StudentRankModel;
import com.classroom.model.SubmissionStatus;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class AssignmentRepositoryImpl implements AssignmentRepository {

    private final SessionFactory factory;

    public Session getSession() {
        return factory.getCurrentSession();
    }

    @Override
    public String saveClassroomMaterial(ClassroomMaterialEntity material) {
        return (String) getSession().save(material);
    }

    @Override
    public ClassroomMaterialEntity getClassroomMaterialById(String materialId) {
        return getSession()
                .createQuery("from ClassroomMaterialEntity m join fetch m.classroom where m.id = :mid", ClassroomMaterialEntity.class)
                .setParameter("mid", materialId)
                .uniqueResult();
    }

    @Override
    public void updateClassroomMaterial(ClassroomMaterialEntity material) {
        getSession().update(material);
    }

    @Override
    public void deleteClassroomMaterial(ClassroomMaterialEntity material) {
        if (material != null) {
            getSession()
                    .createQuery("delete from CommentEntity c where c.targetType = :type and c.targetId = :tid")
                    .setParameter("type", CommentTargetType.CLASSROOM_MATERIAL)
                    .setParameter("tid", material.getId())
                    .executeUpdate();
            getSession().delete(material);
        }
    }

    @Override
    public List<ClassroomMaterialEntity> getMaterialsByClassroom(String classroomId) {
        return getSession()
                .createQuery("from ClassroomMaterialEntity m join fetch m.classroom where m.classroom.id = :cid order by m.uploadedAt desc", ClassroomMaterialEntity.class)
                .setParameter("cid", classroomId)
                .getResultList();
    }

    @Override
    public String savePost(PostEntity post) {
        return (String) getSession().save(post);
    }

    @Override
    public PostEntity getPostById(String postId) {
        return getSession()
                .createQuery("select distinct p from PostEntity p join fetch p.author left join fetch p.classroom left join fetch p.taggedClassroom left join fetch p.materials where p.id = :pid", PostEntity.class)
                .setHint(QueryHints.PASS_DISTINCT_THROUGH, false)
                .setParameter("pid", postId)
                .uniqueResult();
    }

    @Override
    public List<PostEntity> getPostsByClassroom(String classroomId) {
        return getSession()
                .createQuery("select distinct p from PostEntity p join fetch p.author left join fetch p.classroom left join fetch p.materials where p.classroom.id = :cid and p.status = :published order by p.createdAt desc", PostEntity.class)
                .setHint(QueryHints.PASS_DISTINCT_THROUGH, false)
                .setParameter("cid", classroomId)
                .setParameter("published", PostStatus.PUBLISHED)
                .getResultList();
    }

    @Override
    public List<PostEntity> getPublicCommunityPosts() {
        return getSession()
                .createQuery(
                        "select distinct p from PostEntity p join fetch p.author left join fetch p.taggedClassroom left join fetch p.materials " +
                        "where p.classroom is null and p.status = :published and p.visibility = :publicVis " +
                        "and (p.author.banned is null or p.author.banned = false) " +
                        "order by p.createdAt desc",
                        PostEntity.class)
                .setHint(QueryHints.PASS_DISTINCT_THROUGH, false)
                .setParameter("published", PostStatus.PUBLISHED)
                .setParameter("publicVis", PostVisibility.PUBLIC)
                .getResultList();
    }

    @Override
    public List<PostEntity> getPublicCommunityPostsByAuthor(String authorId) {
        return getSession()
                .createQuery(
                        "select distinct p from PostEntity p join fetch p.author left join fetch p.taggedClassroom left join fetch p.materials " +
                        "where p.classroom is null and p.author.id = :aid and p.status = :published and p.visibility = :publicVis " +
                        "and (p.author.banned is null or p.author.banned = false) " +
                        "order by p.createdAt desc",
                        PostEntity.class)
                .setHint(QueryHints.PASS_DISTINCT_THROUGH, false)
                .setParameter("aid", authorId)
                .setParameter("published", PostStatus.PUBLISHED)
                .setParameter("publicVis", PostVisibility.PUBLIC)
                .getResultList();
    }

    @Override
    public List<PostEntity> getDraftPostsByUser(String userId) {
        return getSession()
                .createQuery(
                        "select distinct p from PostEntity p join fetch p.author left join fetch p.classroom left join fetch p.taggedClassroom left join fetch p.materials " +
                        "where p.author.id = :uid and (p.status = :draft or p.status = :scheduled) " +
                        "order by p.updatedAt desc",
                        PostEntity.class)
                .setHint(QueryHints.PASS_DISTINCT_THROUGH, false)
                .setParameter("uid", userId)
                .setParameter("draft", PostStatus.DRAFT)
                .setParameter("scheduled", PostStatus.SCHEDULED)
                .getResultList();
    }

    @Override
    public int publishDueScheduledPosts(LocalDateTime now) {
        return getSession()
                .createQuery("update PostEntity p set p.status = :published where p.status = :scheduled and p.scheduledAt is not null and p.scheduledAt <= :now")
                .setParameter("published", PostStatus.PUBLISHED)
                .setParameter("scheduled", PostStatus.SCHEDULED)
                .setParameter("now", now)
                .executeUpdate();
    }

    @Override
    public List<PostEntity> getArchivedPostsByUser(String userId) {
        return getSession()
                .createQuery(
                        "select distinct p from PostEntity p " +
                        "join fetch p.author " +
                        "left join fetch p.classroom c " +
                        "left join fetch p.taggedClassroom " +
                        "left join fetch p.materials " +
                        "where p.status = :archived and (" +
                        "  p.author.id = :uid or " +
                        "  c.id in (select m.classroom.id from ClassroomMemberEntity m where m.user.id = :uid and m.role = :teacherRole)" +
                        ") order by p.updatedAt desc",
                        PostEntity.class)
                .setHint(QueryHints.PASS_DISTINCT_THROUGH, false)
                .setParameter("archived", PostStatus.ARCHIVED)
                .setParameter("uid", userId)
                .setParameter("teacherRole", ClassroomRole.TEACHER)
                .getResultList();
    }

    @Override
    public void updatePost(PostEntity post) {
        getSession().update(post);
    }

    @Override
    public void deletePost(PostEntity post) {
        getSession()
                .createQuery("delete from CommentEntity c where c.targetType = :type and c.targetId = :tid")
                .setParameter("type", CommentTargetType.POST)
                .setParameter("tid", post.getId())
                .executeUpdate();
        getSession()
                .createQuery("delete from PostVoteEntity v where v.post.id = :pid")
                .setParameter("pid", post.getId())
                .executeUpdate();
        getSession()
                .createQuery("delete from PostReportEntity r where r.post.id = :pid")
                .setParameter("pid", post.getId())
                .executeUpdate();
        getSession().delete(post);
    }

    @Override
    public String saveAssignment(AssignmentEntity assignment) {
        return (String) getSession().save(assignment);
    }

    @Override
    public AssignmentEntity getAssignmentById(String assignmentId) {
        return getSession()
                .createQuery("select distinct a from AssignmentEntity a join fetch a.classroom join fetch a.createdBy left join fetch a.materials where a.id = :aid", AssignmentEntity.class)
                .setHint(QueryHints.PASS_DISTINCT_THROUGH, false)
                .setParameter("aid", assignmentId)
                .uniqueResult();
    }

    @Override
    public List<AssignmentEntity> getAssignmentsByClassroom(String classroomId) {
        return getSession()
                .createQuery("select distinct a from AssignmentEntity a join fetch a.classroom join fetch a.createdBy left join fetch a.materials where a.classroom.id = :cid and (a.archived is null or a.archived = false) order by a.createdAt desc", AssignmentEntity.class)
                .setHint(QueryHints.PASS_DISTINCT_THROUGH, false)
                .setParameter("cid", classroomId)
                .getResultList();
    }

    @Override
    public List<AssignmentEntity> getArchivedAssignmentsByUser(String userId) {
        return getSession()
                .createQuery(
                        "select distinct a from AssignmentEntity a " +
                        "join fetch a.classroom c " +
                        "join fetch a.createdBy " +
                        "left join fetch a.materials " +
                        "where a.archived = true and (" +
                        "  a.createdBy.id = :uid or " +
                        "  c.id in (select m.classroom.id from ClassroomMemberEntity m where m.user.id = :uid and m.role = :teacherRole)" +
                        ") order by a.updatedAt desc",
                        AssignmentEntity.class)
                .setHint(QueryHints.PASS_DISTINCT_THROUGH, false)
                .setParameter("uid", userId)
                .setParameter("teacherRole", ClassroomRole.TEACHER)
                .getResultList();
    }

    @Override
    public void updateAssignment(AssignmentEntity assignment) {
        getSession().update(assignment);
    }

    @Override
    public void deleteAssignment(AssignmentEntity assignment) {
        getSession()
                .createQuery("delete from AssignmentSubmissionEntity s where s.assignment.id = :aid")
                .setParameter("aid", assignment.getId())
                .executeUpdate();
        getSession()
                .createQuery("delete from CommentEntity c where c.targetType = :type and c.targetId = :tid")
                .setParameter("type", CommentTargetType.ASSIGNMENT)
                .setParameter("tid", assignment.getId())
                .executeUpdate();
        getSession().delete(assignment);
    }

    @Override
    public String saveOrUpdateSubmission(AssignmentSubmissionEntity submission) {
        getSession().saveOrUpdate(submission);
        return submission.getId();
    }

    @Override
    public AssignmentSubmissionEntity getSubmissionById(String submissionId) {
        AssignmentSubmissionEntity obj = getSession()
                .createQuery(
                        "from AssignmentSubmissionEntity s " +
                        "join fetch s.assignment a " +
                        "join fetch a.classroom " +
                        "join fetch a.createdBy " +
                        "join fetch s.student " +
                        "left join fetch s.gradedBy " +
                        "where s.id = :sid",
                        AssignmentSubmissionEntity.class)
                .setParameter("sid", submissionId)
                .uniqueResult();
        if (obj == null) {
            throw new RuntimeException("No Submission Found!");
        }
        return obj;
    }

    @Override
    public AssignmentSubmissionEntity getSubmissionByAssignmentAndStudent(String assignmentId, String studentId) {
        return getSession()
                .createQuery("from AssignmentSubmissionEntity s join fetch s.assignment a join fetch a.classroom join fetch s.student left join fetch s.gradedBy where a.id = :aid and s.student.id = :sid", AssignmentSubmissionEntity.class)
                .setParameter("aid", assignmentId)
                .setParameter("sid", studentId)
                .uniqueResult();
    }

    @Override
    public List<AssignmentSubmissionEntity> getSubmissionsByAssignment(String assignmentId) {
        return getSession()
                .createQuery("from AssignmentSubmissionEntity s join fetch s.assignment a join fetch a.classroom join fetch s.student left join fetch s.gradedBy where a.id = :aid order by s.submittedAt desc", AssignmentSubmissionEntity.class)
                .setParameter("aid", assignmentId)
                .getResultList();
    }

    @Override
    public List<AssignmentSubmissionEntity> getSubmissionsByClassroom(String classroomId) {
        return getSession()
                .createQuery(
                        "from AssignmentSubmissionEntity s " +
                        "join fetch s.assignment a " +
                        "join fetch s.student " +
                        "where a.classroom.id = :cid and (a.archived is null or a.archived = false)",
                        AssignmentSubmissionEntity.class)
                .setParameter("cid", classroomId)
                .getResultList();
    }
    
    @Override
    public String savePostMaterial(PostMaterialEntity material) {
        return (String) getSession().save(material);
    }

    @Override
    public String saveAssignmentMaterial(AssignmentMaterialEntity material) {
        return (String) getSession().save(material);
    }

    @Override
    public String saveComment(CommentEntity comment) {
        return (String) getSession().save(comment);
    }

    @Override
    public CommentEntity getCommentById(String commentId) {
        return getSession().get(CommentEntity.class, commentId);
    }

    @Override
    public void deleteComment(CommentEntity comment) {
        if (comment != null) {
            getSession().delete(comment);
        }
    }

    @Override
    public List<CommentEntity> getCommentsByTarget(CommentTargetType targetType, String targetId) {
        return getSession()
                .createQuery("from CommentEntity c join fetch c.author where c.targetType = :type and c.targetId = :tid order by c.createdAt asc", CommentEntity.class)
                .setParameter("type", targetType)
                .setParameter("tid", targetId)
                .getResultList();
    }

    @Override
    public List<CommentEntity> getCommentsByTargetIds(CommentTargetType targetType, Collection<String> targetIds) {
        if (targetIds == null || targetIds.isEmpty()) {
            return Collections.emptyList();
        }
        return getSession()
                .createQuery("from CommentEntity c join fetch c.author where c.targetType = :type and c.targetId in (:tids) order by c.createdAt asc", CommentEntity.class)
                .setParameter("type", targetType)
                .setParameterList("tids", targetIds)
                .getResultList();
    }

    @Override
    public List<StudentRankModel> getClassroomLeaderboard(String classroomId) {
        return getSession()
                .createQuery(
                        "select new com.classroom.model.StudentRankModel(" +
                        "  s.student.id, s.student.userName, coalesce(sum(s.score), 0L), count(s.id)" +
                        ") " +
                        "from AssignmentSubmissionEntity s " +
                        "where s.assignment.classroom.id = :cid " +
                        "  and (s.assignment.archived is null or s.assignment.archived = false) " +
                        "  and s.status = :status " +
                        "group by s.student.id, s.student.userName " +
                        "order by coalesce(sum(s.score), 0L) desc, count(s.id) desc, s.student.userName asc",
                        StudentRankModel.class)
                .setParameter("cid", classroomId)
                .setParameter("status", SubmissionStatus.GRADED)
                .getResultList();
    }

    @Override
    public long countPendingGradingForTeacher(String teacherId) {
        Long count = getSession()
                .createQuery(
                        "select count(s.id) from AssignmentSubmissionEntity s " +
                        "where s.status <> :graded " +
                        "and (s.assignment.archived is null or s.assignment.archived = false) " +
                        "and (s.assignment.classroom.archived is null or s.assignment.classroom.archived = false) " +
                        "and (s.assignment.classroom.banned is null or s.assignment.classroom.banned = false) " +
                        "and s.assignment.createdBy.id = :tid",
                        Long.class)
                .setParameter("graded", SubmissionStatus.GRADED)
                .setParameter("tid", teacherId)
                .uniqueResult();
        return count != null ? count : 0L;
    }

    @Override
    public long countActiveAssignmentsForStudent(String studentId) {
        Long count = getSession()
                .createQuery(
                        "select count(a.id) from AssignmentEntity a " +
                        "where (a.archived is null or a.archived = false) " +
                        "and (a.classroom.archived is null or a.classroom.archived = false) " +
                        "and (a.classroom.banned is null or a.classroom.banned = false) " +
                        "and a.classroom.id in (" +
                        "  select m.classroom.id from ClassroomMemberEntity m where m.user.id = :sid and m.role = :studentRole" +
                        ")",
                        Long.class)
                .setParameter("sid", studentId)
                .setParameter("studentRole", ClassroomRole.STUDENT)
                .uniqueResult();
        return count != null ? count : 0L;
    }

    @Override
    public PostVoteEntity getPostVote(String postId, String userId) {
        return getSession()
                .createQuery("from PostVoteEntity v where v.post.id = :pid and v.user.id = :uid", PostVoteEntity.class)
                .setParameter("pid", postId)
                .setParameter("uid", userId)
                .uniqueResult();
    }

    @Override
    public List<PostVoteEntity> getVotesByPost(String postId) {
        return getSession()
                .createQuery("from PostVoteEntity v join fetch v.user where v.post.id = :pid", PostVoteEntity.class)
                .setParameter("pid", postId)
                .getResultList();
    }

    @Override
    public List<PostVoteEntity> getVotesByPostIds(Collection<String> postIds) {
        if (postIds == null || postIds.isEmpty()) {
            return Collections.emptyList();
        }
        return getSession()
                .createQuery("from PostVoteEntity v join fetch v.user join fetch v.post where v.post.id in (:pids)", PostVoteEntity.class)
                .setParameterList("pids", postIds)
                .getResultList();
    }

    @Override
    public void saveOrUpdatePostVote(PostVoteEntity vote) {
        getSession().saveOrUpdate(vote);
    }

    @Override
    public void deletePostVote(PostVoteEntity vote) {
        getSession().delete(vote);
    }

    @Override
    public PostReportEntity getPostReport(String postId, String reporterId) {
        return getSession()
                .createQuery("from PostReportEntity r where r.post.id = :pid and r.reporter.id = :uid", PostReportEntity.class)
                .setParameter("pid", postId)
                .setParameter("uid", reporterId)
                .uniqueResult();
    }

    @Override
    public List<PostReportEntity> getReportsByPost(String postId) {
        return getSession()
                .createQuery("from PostReportEntity r join fetch r.post join fetch r.reporter where r.post.id = :pid order by r.createdAt desc", PostReportEntity.class)
                .setParameter("pid", postId)
                .getResultList();
    }

    @Override
    public List<PostReportEntity> getReportsByPostIds(Collection<String> postIds) {
        if (postIds == null || postIds.isEmpty()) {
            return Collections.emptyList();
        }
        return getSession()
                .createQuery("from PostReportEntity r join fetch r.post join fetch r.reporter where r.post.id in (:pids) order by r.createdAt desc", PostReportEntity.class)
                .setParameterList("pids", postIds)
                .getResultList();
    }

    @Override
    public List<PostEntity> getReportedPostsForAdmin() {
        return getSession()
                .createQuery(
                        "select distinct p from PostEntity p join fetch p.author left join fetch p.classroom left join fetch p.taggedClassroom left join fetch p.materials " +
                        "where p.id in (select r.post.id from PostReportEntity r) order by p.createdAt desc",
                        PostEntity.class)
                .setHint(QueryHints.PASS_DISTINCT_THROUGH, false)
                .getResultList();
    }

    @Override
    public void saveOrUpdatePostReport(PostReportEntity report) {
        getSession().saveOrUpdate(report);
    }

    @Override
    public void clearPostReports(String postId) {
        getSession()
                .createQuery("delete from PostReportEntity r where r.post.id = :pid")
                .setParameter("pid", postId)
                .executeUpdate();
    }

    @Override
    public List<AssignmentSubmissionEntity> getUngradedSubmissionsForTeacher(String teacherId) {
        return getSession()
                .createQuery(
                        "from AssignmentSubmissionEntity s " +
                        "join fetch s.assignment a " +
                        "join fetch a.classroom c " +
                        "join fetch s.student " +
                        "left join fetch s.gradedBy " +
                        "where a.createdBy.id = :tid and s.status <> com.classroom.model.SubmissionStatus.GRADED " +
                        "and (a.archived is null or a.archived = false) " +
                        "and (c.archived is null or c.archived = false) " +
                        "and (c.banned is null or c.banned = false) " +
                        "order by s.submittedAt desc",
                        AssignmentSubmissionEntity.class)
                .setParameter("tid", teacherId)
                .getResultList();
    }

    @Override
    public String saveClassworkItem(ClassworkItemEntity item) {
        return (String) getSession().save(item);
    }

    @Override
    public ClassworkItemEntity getClassworkItemById(String itemId) {
        return getSession()
                .createQuery("from ClassworkItemEntity c join fetch c.classroom join fetch c.createdBy where c.id = :id", ClassworkItemEntity.class)
                .setParameter("id", itemId)
                .uniqueResult();
    }

    @Override
    public List<ClassworkItemEntity> getClassworkItemsByClassroom(String classroomId, String itemType) {
        if (itemType != null && !itemType.trim().isEmpty()) {
            return getSession()
                    .createQuery(
                            "from ClassworkItemEntity c join fetch c.classroom join fetch c.createdBy " +
                            "where c.classroom.id = :cid and c.itemType = :itype and (c.archived is null or c.archived = false) " +
                            "order by c.createdAt desc",
                            ClassworkItemEntity.class)
                    .setParameter("cid", classroomId)
                    .setParameter("itype", itemType.trim().toUpperCase())
                    .getResultList();
        }
        return getSession()
                .createQuery(
                        "from ClassworkItemEntity c join fetch c.classroom join fetch c.createdBy " +
                        "where c.classroom.id = :cid and (c.archived is null or c.archived = false) " +
                        "order by c.createdAt desc",
                        ClassworkItemEntity.class)
                .setParameter("cid", classroomId)
                .getResultList();
    }

    @Override
    public void updateClassworkItem(ClassworkItemEntity item) {
        getSession().update(item);
    }

    @Override
    public void deleteClassworkItem(ClassworkItemEntity item) {
        getSession()
                .createQuery("delete from ClassworkResponseEntity r where r.item.id = :iid")
                .setParameter("iid", item.getId())
                .executeUpdate();
        getSession().delete(item);
    }

    @Override
    public String saveOrUpdateClassworkResponse(ClassworkResponseEntity response) {
        getSession().saveOrUpdate(response);
        return response.getId();
    }

    @Override
    public ClassworkResponseEntity getClassworkResponseById(String responseId) {
        return getSession()
                .createQuery("from ClassworkResponseEntity r join fetch r.item i join fetch i.classroom join fetch i.createdBy join fetch r.student left join fetch r.gradedBy where r.id = :rid", ClassworkResponseEntity.class)
                .setParameter("rid", responseId)
                .uniqueResult();
    }

    @Override
    public ClassworkResponseEntity getClassworkResponseByItemAndStudent(String itemId, String studentId) {
        return getSession()
                .createQuery("from ClassworkResponseEntity r join fetch r.item i join fetch i.classroom join fetch r.student left join fetch r.gradedBy where i.id = :iid and r.student.id = :sid", ClassworkResponseEntity.class)
                .setParameter("iid", itemId)
                .setParameter("sid", studentId)
                .uniqueResult();
    }

    @Override
    public List<ClassworkResponseEntity> getClassworkResponsesByItem(String itemId) {
        return getSession()
                .createQuery("from ClassworkResponseEntity r join fetch r.item i join fetch i.classroom join fetch r.student left join fetch r.gradedBy where i.id = :iid order by r.submittedAt desc", ClassworkResponseEntity.class)
                .setParameter("iid", itemId)
                .getResultList();
    }

    @Override
    public Map<String, Long> countClassworkResponsesByItemIds(Collection<String> itemIds) {
        if (itemIds == null || itemIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Object[]> rows = getSession()
                .createQuery("select r.item.id, count(r.id) from ClassworkResponseEntity r where r.item.id in (:iids) group by r.item.id", Object[].class)
                .setParameterList("iids", itemIds)
                .getResultList();
        Map<String, Long> map = new HashMap<>();
        for (Object[] row : rows) {
            map.put((String) row[0], ((Number) row[1]).longValue());
        }
        return map;
    }

    @Override
    public List<StudentRankModel> getClassworkLeaderboard(String classroomId) {
        return getSession()
                .createQuery(
                        "select new com.classroom.model.StudentRankModel(" +
                        "  r.student.id, r.student.userName, coalesce(sum(r.score), 0L), count(r.id)" +
                        ") " +
                        "from ClassworkResponseEntity r " +
                        "where r.item.classroom.id = :cid " +
                        "  and (r.item.archived is null or r.item.archived = false) " +
                        "  and r.graded = true and r.score is not null " +
                        "group by r.student.id, r.student.userName",
                        StudentRankModel.class)
                .setParameter("cid", classroomId)
                .getResultList();
    }

    @Override
    public List<AssignmentEntity> getNearDeadlineUnsubmittedAssignmentsForStudent(String studentId, LocalDateTime now, LocalDateTime threshold) {
        return getSession()
                .createQuery(
                        "select distinct a from AssignmentEntity a " +
                        "join fetch a.classroom c " +
                        "join fetch a.createdBy " +
                        "left join fetch a.materials " +
                        "where (a.archived is null or a.archived = false) " +
                        "  and (c.archived is null or c.archived = false) " +
                        "  and (c.banned is null or c.banned = false) " +
                        "  and a.dueDate is not null and a.dueDate > :now and a.dueDate <= :threshold " +
                        "  and c.id in (select m.classroom.id from ClassroomMemberEntity m where m.user.id = :sid and m.role = :studentRole) " +
                        "  and not exists (select s.id from AssignmentSubmissionEntity s where s.assignment.id = a.id and s.student.id = :sid) " +
                        "order by a.dueDate asc",
                        AssignmentEntity.class)
                .setHint(QueryHints.PASS_DISTINCT_THROUGH, false)
                .setParameter("now", now)
                .setParameter("threshold", threshold)
                .setParameter("sid", studentId)
                .setParameter("studentRole", ClassroomRole.STUDENT)
                .getResultList();
    }

    @Override
    public List<AssignmentEntity> getRecentUnsubmittedAssignmentsForStudent(String studentId, LocalDateTime cutoff) {
        return getSession()
                .createQuery(
                        "select distinct a from AssignmentEntity a " +
                        "join fetch a.classroom c " +
                        "join fetch a.createdBy " +
                        "left join fetch a.materials " +
                        "where (a.archived is null or a.archived = false) " +
                        "  and (c.archived is null or c.archived = false) " +
                        "  and (c.banned is null or c.banned = false) " +
                        "  and a.createdAt > :cutoff " +
                        "  and c.id in (select m.classroom.id from ClassroomMemberEntity m where m.user.id = :sid and m.role = :studentRole) " +
                        "  and not exists (select s.id from AssignmentSubmissionEntity s where s.assignment.id = a.id and s.student.id = :sid) " +
                        "order by a.createdAt desc",
                        AssignmentEntity.class)
                .setHint(QueryHints.PASS_DISTINCT_THROUGH, false)
                .setParameter("cutoff", cutoff)
                .setParameter("sid", studentId)
                .setParameter("studentRole", ClassroomRole.STUDENT)
                .getResultList();
    }

    @Override
    public List<ClassroomMaterialEntity> getRecentMaterialsForStudent(String studentId, LocalDateTime cutoff) {
        return getSession()
                .createQuery(
                        "from ClassroomMaterialEntity mat " +
                        "join fetch mat.classroom c " +
                        "where (c.archived is null or c.archived = false) " +
                        "  and (c.banned is null or c.banned = false) " +
                        "  and mat.uploadedAt > :cutoff " +
                        "  and c.id in (select m.classroom.id from ClassroomMemberEntity m where m.user.id = :sid and m.role = :studentRole) " +
                        "order by mat.uploadedAt desc",
                        ClassroomMaterialEntity.class)
                .setParameter("cutoff", cutoff)
                .setParameter("sid", studentId)
                .setParameter("studentRole", ClassroomRole.STUDENT)
                .getResultList();
    }

    @Override
    public List<ClassworkResponseEntity> getUngradedQuestionResponsesForTeacher(String teacherId) {
        return getSession()
                .createQuery(
                        "from ClassworkResponseEntity r " +
                        "join fetch r.item i " +
                        "join fetch i.classroom c " +
                        "join fetch r.student " +
                        "left join fetch r.gradedBy " +
                        "where i.itemType = 'QUESTION' " +
                        "  and (i.archived is null or i.archived = false) " +
                        "  and (c.archived is null or c.archived = false) " +
                        "  and (c.banned is null or c.banned = false) " +
                        "  and (r.graded is null or r.graded = false) " +
                        "  and c.id in (select m.classroom.id from ClassroomMemberEntity m where m.user.id = :tid and m.role = :teacherRole) " +
                        "order by r.submittedAt desc",
                        ClassworkResponseEntity.class)
                .setParameter("tid", teacherId)
                .setParameter("teacherRole", ClassroomRole.TEACHER)
                .getResultList();
    }

    @Override
    public List<ClassworkItemEntity> getPendingManualQuizzesForTeacher(String teacherId) {
        return getSession()
                .createQuery(
                        "from ClassworkItemEntity i " +
                        "join fetch i.classroom c " +
                        "join fetch i.createdBy " +
                        "where i.itemType = 'QUIZ' " +
                        "  and i.revealType = 'MANUAL' " +
                        "  and (i.answerRevealed is null or i.answerRevealed = false) " +
                        "  and (i.archived is null or i.archived = false) " +
                        "  and (c.archived is null or c.archived = false) " +
                        "  and (c.banned is null or c.banned = false) " +
                        "  and c.id in (select m.classroom.id from ClassroomMemberEntity m where m.user.id = :tid and m.role = :teacherRole) " +
                        "  and exists (select r.id from ClassworkResponseEntity r where r.item.id = i.id) " +
                        "order by i.createdAt desc",
                        ClassworkItemEntity.class)
                .setParameter("tid", teacherId)
                .setParameter("teacherRole", ClassroomRole.TEACHER)
                .getResultList();
    }

    @Override
    public List<ClassworkItemEntity> getNearDeadlineUnsubmittedClassworkForStudent(String studentId, LocalDateTime now, LocalDateTime threshold) {
        return getSession()
                .createQuery(
                        "from ClassworkItemEntity cw " +
                        "join fetch cw.classroom c " +
                        "join fetch cw.createdBy " +
                        "where (cw.archived is null or cw.archived = false) " +
                        "  and (c.archived is null or c.archived = false) " +
                        "  and (c.banned is null or c.banned = false) " +
                        "  and cw.dueDate is not null and cw.dueDate > :now and cw.dueDate <= :threshold " +
                        "  and (cw.itemType <> 'QUIZ' or cw.revealType is null or cw.revealType <> 'MANUAL' or cw.answerRevealed is null or cw.answerRevealed = false) " +
                        "  and c.id in (select m.classroom.id from ClassroomMemberEntity m where m.user.id = :sid and m.role = :studentRole) " +
                        "  and not exists (select r.id from ClassworkResponseEntity r where r.item.id = cw.id and r.student.id = :sid) " +
                        "order by cw.dueDate asc",
                        ClassworkItemEntity.class)
                .setParameter("now", now)
                .setParameter("threshold", threshold)
                .setParameter("sid", studentId)
                .setParameter("studentRole", ClassroomRole.STUDENT)
                .getResultList();
    }

    @Override
    public List<ClassworkItemEntity> getRecentUnsubmittedClassworkForStudent(String studentId, LocalDateTime now, LocalDateTime cutoff) {
        return getSession()
                .createQuery(
                        "from ClassworkItemEntity cw " +
                        "join fetch cw.classroom c " +
                        "join fetch cw.createdBy " +
                        "where (cw.archived is null or cw.archived = false) " +
                        "  and (c.archived is null or c.archived = false) " +
                        "  and (c.banned is null or c.banned = false) " +
                        "  and cw.createdAt > :cutoff " +
                        "  and (cw.dueDate is null or cw.dueDate > :now) " +
                        "  and (cw.itemType <> 'QUIZ' or cw.revealType is null or cw.revealType <> 'MANUAL' or cw.answerRevealed is null or cw.answerRevealed = false) " +
                        "  and c.id in (select m.classroom.id from ClassroomMemberEntity m where m.user.id = :sid and m.role = :studentRole) " +
                        "  and not exists (select r.id from ClassworkResponseEntity r where r.item.id = cw.id and r.student.id = :sid) " +
                        "order by cw.createdAt desc",
                        ClassworkItemEntity.class)
                .setParameter("cutoff", cutoff)
                .setParameter("now", now)
                .setParameter("sid", studentId)
                .setParameter("studentRole", ClassroomRole.STUDENT)
                .getResultList();
    }

    @Override
    public List<AssignmentEntity> getActiveAssignmentsForStudent(String studentId, String classroomIdFilter) {
        StringBuilder hql = new StringBuilder(
                "select distinct a from AssignmentEntity a " +
                "join fetch a.classroom c " +
                "join fetch a.createdBy " +
                "where (a.archived is null or a.archived = false) " +
                "  and (c.archived is null or c.archived = false) " +
                "  and (c.banned is null or c.banned = false) " +
                "  and c.id in (select m.classroom.id from ClassroomMemberEntity m where m.user.id = :sid and m.role = :studentRole) ");
        if (classroomIdFilter != null && !classroomIdFilter.trim().isEmpty()) {
            hql.append("and c.id = :cid ");
        }
        hql.append("order by a.createdAt desc");
        org.hibernate.query.Query<AssignmentEntity> q = getSession()
                .createQuery(hql.toString(), AssignmentEntity.class)
                .setParameter("sid", studentId)
                .setParameter("studentRole", ClassroomRole.STUDENT);
        if (classroomIdFilter != null && !classroomIdFilter.trim().isEmpty()) {
            q.setParameter("cid", classroomIdFilter.trim());
        }
        return q.getResultList();
    }

    @Override
    public List<AssignmentSubmissionEntity> getSubmissionsByStudent(String studentId) {
        return getSession()
                .createQuery("from AssignmentSubmissionEntity s join fetch s.assignment where s.student.id = :sid", AssignmentSubmissionEntity.class)
                .setParameter("sid", studentId)
                .getResultList();
    }

    @Override
    public List<ClassworkItemEntity> getActiveClassworkForStudent(String studentId, String classroomIdFilter) {
        StringBuilder hql = new StringBuilder(
                "from ClassworkItemEntity cw " +
                "join fetch cw.classroom c " +
                "join fetch cw.createdBy " +
                "where (cw.archived is null or cw.archived = false) " +
                "  and (c.archived is null or c.archived = false) " +
                "  and (c.banned is null or c.banned = false) " +
                "  and c.id in (select m.classroom.id from ClassroomMemberEntity m where m.user.id = :sid and m.role = :studentRole) ");
        if (classroomIdFilter != null && !classroomIdFilter.trim().isEmpty()) {
            hql.append("and c.id = :cid ");
        }
        hql.append("order by cw.createdAt desc");
        org.hibernate.query.Query<ClassworkItemEntity> q = getSession()
                .createQuery(hql.toString(), ClassworkItemEntity.class)
                .setParameter("sid", studentId)
                .setParameter("studentRole", ClassroomRole.STUDENT);
        if (classroomIdFilter != null && !classroomIdFilter.trim().isEmpty()) {
            q.setParameter("cid", classroomIdFilter.trim());
        }
        return q.getResultList();
    }

    @Override
    public List<ClassworkResponseEntity> getClassworkResponsesByStudent(String studentId) {
        return getSession()
                .createQuery("from ClassworkResponseEntity r join fetch r.item where r.student.id = :sid", ClassworkResponseEntity.class)
                .setParameter("sid", studentId)
                .getResultList();
    }

    @Override
    public List<AssignmentEntity> getActiveAssignmentsForTeacher(String teacherId, String classroomIdFilter) {
        StringBuilder hql = new StringBuilder(
                "select distinct a from AssignmentEntity a " +
                "join fetch a.classroom c " +
                "join fetch a.createdBy " +
                "where (a.archived is null or a.archived = false) " +
                "  and (c.archived is null or c.archived = false) " +
                "  and (c.banned is null or c.banned = false) " +
                "  and c.id in (select m.classroom.id from ClassroomMemberEntity m where m.user.id = :tid and m.role = :teacherRole) ");
        if (classroomIdFilter != null && !classroomIdFilter.trim().isEmpty()) {
            hql.append("and c.id = :cid ");
        }
        hql.append("order by a.createdAt desc");
        org.hibernate.query.Query<AssignmentEntity> q = getSession()
                .createQuery(hql.toString(), AssignmentEntity.class)
                .setParameter("tid", teacherId)
                .setParameter("teacherRole", ClassroomRole.TEACHER);
        if (classroomIdFilter != null && !classroomIdFilter.trim().isEmpty()) {
            q.setParameter("cid", classroomIdFilter.trim());
        }
        return q.getResultList();
    }

    @Override
    public Map<String, long[]> countAssignmentSubmissionsStats(Collection<String> assignmentIds) {
        if (assignmentIds == null || assignmentIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Object[]> rows = getSession()
                .createQuery(
                        "select s.assignment.id, count(s.id), " +
                        "sum(case when s.status = com.classroom.model.SubmissionStatus.GRADED then 1 else 0 end) " +
                        "from AssignmentSubmissionEntity s where s.assignment.id in (:aids) group by s.assignment.id",
                        Object[].class)
                .setParameterList("aids", assignmentIds)
                .getResultList();
        Map<String, long[]> map = new HashMap<>();
        for (Object[] row : rows) {
            long total = ((Number) row[1]).longValue();
            long graded = row[2] != null ? ((Number) row[2]).longValue() : 0L;
            map.put((String) row[0], new long[] { total, graded });
        }
        return map;
    }

    @Override
    public List<ClassworkItemEntity> getActiveClassworkForTeacher(String teacherId, String classroomIdFilter) {
        StringBuilder hql = new StringBuilder(
                "from ClassworkItemEntity cw " +
                "join fetch cw.classroom c " +
                "join fetch cw.createdBy " +
                "where (cw.archived is null or cw.archived = false) " +
                "  and (c.archived is null or c.archived = false) " +
                "  and (c.banned is null or c.banned = false) " +
                "  and c.id in (select m.classroom.id from ClassroomMemberEntity m where m.user.id = :tid and m.role = :teacherRole) ");
        if (classroomIdFilter != null && !classroomIdFilter.trim().isEmpty()) {
            hql.append("and c.id = :cid ");
        }
        hql.append("order by cw.createdAt desc");
        org.hibernate.query.Query<ClassworkItemEntity> q = getSession()
                .createQuery(hql.toString(), ClassworkItemEntity.class)
                .setParameter("tid", teacherId)
                .setParameter("teacherRole", ClassroomRole.TEACHER);
        if (classroomIdFilter != null && !classroomIdFilter.trim().isEmpty()) {
            q.setParameter("cid", classroomIdFilter.trim());
        }
        return q.getResultList();
    }

    @Override
    public Map<String, long[]> countClassworkResponseStats(Collection<String> itemIds) {
        if (itemIds == null || itemIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Object[]> rows = getSession()
                .createQuery(
                        "select r.item.id, count(r.id), " +
                        "sum(case when r.graded = true then 1 else 0 end) " +
                        "from ClassworkResponseEntity r where r.item.id in (:iids) group by r.item.id",
                        Object[].class)
                .setParameterList("iids", itemIds)
                .getResultList();
        Map<String, long[]> map = new HashMap<>();
        for (Object[] row : rows) {
            long total = ((Number) row[1]).longValue();
            long graded = row[2] != null ? ((Number) row[2]).longValue() : 0L;
            map.put((String) row[0], new long[] { total, graded });
        }
        return map;
    }

}
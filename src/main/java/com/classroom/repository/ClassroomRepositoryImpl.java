package com.classroom.repository;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import com.classroom.entity.ClassroomEntity;
import com.classroom.entity.ClassroomMemberEntity;
import com.classroom.model.ClassroomRole;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ClassroomRepositoryImpl implements ClassroomRepository {

    private final SessionFactory factory;

    public Session getSession() {
        return factory.getCurrentSession();
    }

    @Override
    public String saveClassroom(ClassroomEntity entity) {
        return (String) getSession().save(entity);
    }

    @Override
    public ClassroomEntity getById(String id) {
        ClassroomEntity obj = getSession().get(ClassroomEntity.class, id);
        if (obj == null) {
            throw new RuntimeException("No Classroom Found!");
        }
        return obj;
    }

    @Override
    public ClassroomEntity getByIdWithOwner(String id) {
        return getSession()
                .createQuery("from ClassroomEntity c join fetch c.owner where c.id = :cid", ClassroomEntity.class)
                .setParameter("cid", id)
                .uniqueResult();
    }

    @Override
    public ClassroomEntity getByClassCode(String classCode) {
        if (classCode == null || classCode.trim().isEmpty()) {
            return null;
        }
        return getSession()
                .createQuery("from ClassroomEntity c join fetch c.owner where upper(c.classCode) = :code", ClassroomEntity.class)
                .setParameter("code", classCode.trim().toUpperCase())
                .setMaxResults(1)
                .uniqueResult();
    }

    @Override
    public ClassroomEntity getByInviteHash(String inviteHash) {
        if (inviteHash == null || inviteHash.trim().isEmpty()) {
            return null;
        }
        return getSession()
                .createQuery("from ClassroomEntity c join fetch c.owner where c.inviteHash = :hash", ClassroomEntity.class)
                .setParameter("hash", inviteHash.trim())
                .uniqueResult();
    }

    @Override
    public List<ClassroomEntity> getAllClassrooms() {
        return getSession()
                .createQuery(
                        "from ClassroomEntity c join fetch c.owner " +
                        "where (c.archived is null or c.archived = false) " +
                        "and (c.banned is null or c.banned = false) " +
                        "and (c.visibility is null or upper(c.visibility) = 'PUBLIC') " +
                        "order by c.createdAt desc",
                        ClassroomEntity.class)
                .getResultList();
    }

    @Override
    public List<ClassroomEntity> getArchivedClassroomsByUser(String userId) {
        return getSession()
                .createQuery(
                        "select distinct c from ClassroomEntity c " +
                        "join fetch c.owner " +
                        "where c.archived = true and (c.banned is null or c.banned = false) and (" +
                        "  c.owner.id = :uid or " +
                        "  c.id in (select m.classroom.id from ClassroomMemberEntity m where m.user.id = :uid)" +
                        ") order by c.updatedAt desc",
                        ClassroomEntity.class)
                .setParameter("uid", userId)
                .getResultList();
    }

    @Override
    public String updateClassroom(ClassroomEntity entity) {
        getSession().update(entity);
        return entity.getId();
    }

    @Override
    public void deleteClassroom(String id) {
        ClassroomEntity obj = getSession().get(ClassroomEntity.class, id);
        if (obj != null) {
            getSession().createQuery("delete from ClassworkResponseEntity r where r.item.id in (select i.id from ClassworkItemEntity i where i.classroom.id = :cid)")
                    .setParameter("cid", id).executeUpdate();
            getSession().createQuery("delete from ClassworkItemEntity i where i.classroom.id = :cid")
                    .setParameter("cid", id).executeUpdate();
            getSession().createQuery("delete from AssignmentSubmissionEntity s where s.assignment.id in (select a.id from AssignmentEntity a where a.classroom.id = :cid)")
                    .setParameter("cid", id).executeUpdate();
            getSession().createQuery("delete from AssignmentMaterialEntity am where am.assignment.id in (select a.id from AssignmentEntity a where a.classroom.id = :cid)")
                    .setParameter("cid", id).executeUpdate();
            getSession().createQuery("delete from AssignmentEntity a where a.classroom.id = :cid")
                    .setParameter("cid", id).executeUpdate();
            getSession().createQuery("delete from PostVoteEntity v where v.post.id in (select p.id from PostEntity p where p.classroom.id = :cid)")
                    .setParameter("cid", id).executeUpdate();
            getSession().createQuery("delete from PostReportEntity pr where pr.post.id in (select p.id from PostEntity p where p.classroom.id = :cid)")
                    .setParameter("cid", id).executeUpdate();
            getSession().createQuery("delete from PostMaterialEntity pm where pm.post.id in (select p.id from PostEntity p where p.classroom.id = :cid)")
                    .setParameter("cid", id).executeUpdate();
            getSession().createQuery("update PostEntity p set p.taggedClassroom = null where p.taggedClassroom.id = :cid")
                    .setParameter("cid", id).executeUpdate();
            getSession().createQuery("delete from PostEntity p where p.classroom.id = :cid")
                    .setParameter("cid", id).executeUpdate();
            getSession().createQuery("delete from PaymentRequestEntity pay where pay.classroom.id = :cid")
                    .setParameter("cid", id).executeUpdate();
            getSession().createQuery("delete from ClassroomMemberEntity m where m.classroom.id = :cid")
                    .setParameter("cid", id).executeUpdate();
            getSession().delete(obj);
        }
    }

    @Override
    public String saveMember(ClassroomMemberEntity member) {
        return (String) getSession().save(member);
    }

    @Override
    public ClassroomMemberEntity getMember(String classroomId, String userId) {
        return getSession()
                .createQuery("from ClassroomMemberEntity m join fetch m.classroom c join fetch c.owner where c.id = :cid and m.user.id = :uid", ClassroomMemberEntity.class)
                .setParameter("cid", classroomId)
                .setParameter("uid", userId)
                .uniqueResult();
    }

    @Override
    public ClassroomMemberEntity getMemberById(String memberId) {
        return getSession()
                .createQuery("from ClassroomMemberEntity m join fetch m.classroom c join fetch c.owner join fetch m.user where m.id = :mid", ClassroomMemberEntity.class)
                .setParameter("mid", memberId)
                .uniqueResult();
    }

    @Override
    public List<ClassroomMemberEntity> getMembersByUserAndRole(String userId, ClassroomRole role) {
        return getSession()
                .createQuery("from ClassroomMemberEntity m join fetch m.classroom c join fetch c.owner where m.user.id = :uid and m.role = :role and (c.banned is null or c.banned = false) order by coalesce(c.archived, false) asc, m.joinedAt desc", ClassroomMemberEntity.class)
                .setParameter("uid", userId)
                .setParameter("role", role)
                .getResultList();
    }

    @Override
    public List<ClassroomMemberEntity> getMembersByClassroom(String classroomId) {
        return getSession()
                .createQuery("from ClassroomMemberEntity m join fetch m.user join fetch m.classroom c join fetch c.owner where m.classroom.id = :cid order by m.role asc, m.joinedAt asc", ClassroomMemberEntity.class)
                .setParameter("cid", classroomId)
                .getResultList();
    }

    @Override
    public List<ClassroomMemberEntity> getCompletedMembershipsByUser(String userId) {
        return getSession()
                .createQuery(
                        "from ClassroomMemberEntity m join fetch m.user join fetch m.classroom c join fetch c.owner " +
                        "where m.user.id = :uid and m.completed = true order by m.completedAt desc",
                        ClassroomMemberEntity.class)
                .setParameter("uid", userId)
                .getResultList();
    }

    @Override
    public List<ClassroomMemberEntity> getReviewsByClassroom(String classroomId) {
        return getSession()
                .createQuery(
                        "from ClassroomMemberEntity m join fetch m.user join fetch m.classroom c join fetch c.owner " +
                        "where m.classroom.id = :cid and m.completed = true and m.rating is not null order by m.reviewedAt desc",
                        ClassroomMemberEntity.class)
                .setParameter("cid", classroomId)
                .getResultList();
    }

    @Override
    public ClassroomMemberEntity getMemberByCertificateCode(String certificateCode) {
        return getSession()
                .createQuery(
                        "from ClassroomMemberEntity m join fetch m.user join fetch m.classroom c join fetch c.owner " +
                        "where m.certificateCode = :code",
                        ClassroomMemberEntity.class)
                .setParameter("code", certificateCode.trim())
                .uniqueResult();
    }

    @Override
    public long countStudentsByClassroom(String classroomId) {
        Long count = getSession()
                .createQuery("select count(m.id) from ClassroomMemberEntity m where m.classroom.id = :cid and m.role = :role", Long.class)
                .setParameter("cid", classroomId)
                .setParameter("role", ClassroomRole.STUDENT)
                .uniqueResult();
        return count != null ? count : 0L;
    }

    @Override
    public Map<String, Long> countStudentsByClassroomIds(Collection<String> classroomIds) {
        if (classroomIds == null || classroomIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Object[]> rows = getSession()
                .createQuery(
                        "select m.classroom.id, count(m.id) from ClassroomMemberEntity m " +
                        "where m.classroom.id in (:cids) and m.role = :role group by m.classroom.id",
                        Object[].class)
                .setParameterList("cids", classroomIds)
                .setParameter("role", ClassroomRole.STUDENT)
                .getResultList();
        Map<String, Long> result = new HashMap<>();
        for (Object[] row : rows) {
            result.put((String) row[0], ((Number) row[1]).longValue());
        }
        return result;
    }

    @Override
    public Map<String, double[]> getReviewStatsByClassroomIds(Collection<String> classroomIds) {
        if (classroomIds == null || classroomIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Object[]> rows = getSession()
                .createQuery(
                        "select m.classroom.id, count(m.id), coalesce(avg(m.rating), 0.0) " +
                        "from ClassroomMemberEntity m " +
                        "where m.classroom.id in (:cids) and m.completed = true and m.rating is not null " +
                        "group by m.classroom.id",
                        Object[].class)
                .setParameterList("cids", classroomIds)
                .getResultList();
        Map<String, double[]> result = new HashMap<>();
        for (Object[] row : rows) {
            double count = ((Number) row[1]).doubleValue();
            double avg = ((Number) row[2]).doubleValue();
            result.put((String) row[0], new double[] { count, avg });
        }
        return result;
    }

    @Override
    public void deleteMember(ClassroomMemberEntity member) {
        getSession().delete(member);
    }

}
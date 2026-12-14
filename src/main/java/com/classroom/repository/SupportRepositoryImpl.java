package com.classroom.repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import com.classroom.entity.ClassroomEntity;
import com.classroom.entity.DirectMessageEntity;
import com.classroom.entity.NotificationEntity;
import com.classroom.entity.PaymentRequestEntity;
import com.classroom.entity.SupportMessageEntity;
import com.classroom.entity.TaxonomyEntity;
import com.classroom.entity.TaxonomyRequestEntity;
import com.classroom.entity.UserEntity;
import com.classroom.entity.WithdrawalRequestEntity;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class SupportRepositoryImpl implements SupportRepository {

    private final SessionFactory factory;

    public Session getSession() {
        return factory.getCurrentSession();
    }

    @Override
    public List<ClassroomEntity> getAllClassroomsForAdmin() {
        return getSession()
                .createQuery("from ClassroomEntity c join fetch c.owner order by c.createdAt desc", ClassroomEntity.class)
                .getResultList();
    }

    @Override
    public List<ClassroomEntity> getBannedClassroomsForUser(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return getSession()
                .createQuery(
                        "select distinct c from ClassroomEntity c join fetch c.owner " +
                        "where c.banned = true and (c.owner.id = :uid or exists (" +
                        "  select m.id from ClassroomMemberEntity m where m.classroom.id = c.id and m.user.id = :uid" +
                        ")) order by c.updatedAt desc",
                        ClassroomEntity.class)
                .setParameter("uid", userId)
                .getResultList();
    }

    @Override
    public int makeOwnerClassroomsPrivate(String ownerId) {
        if (ownerId == null || ownerId.trim().isEmpty()) {
            return 0;
        }
        return getSession()
                .createQuery("update ClassroomEntity c set c.visibility = 'PRIVATE' where c.owner.id = :oid")
                .setParameter("oid", ownerId)
                .executeUpdate();
    }

    @Override
    public int makeAuthorPublicPostsPrivate(String authorId) {
        if (authorId == null || authorId.trim().isEmpty()) {
            return 0;
        }
        return getSession()
                .createQuery("update PostEntity p set p.visibility = :priv where p.author.id = :aid and p.visibility = :pub")
                .setParameter("priv", com.classroom.model.PostVisibility.PRIVATE)
                .setParameter("aid", authorId)
                .setParameter("pub", com.classroom.model.PostVisibility.PUBLIC)
                .executeUpdate();
    }

    @Override
    public String savePaymentRequest(PaymentRequestEntity entity) {
        return (String) getSession().save(entity);
    }

    @Override
    public PaymentRequestEntity getPaymentRequestById(String id) {
        return getSession()
                .createQuery("from PaymentRequestEntity p join fetch p.classroom c join fetch c.owner join fetch p.student where p.id = :pid", PaymentRequestEntity.class)
                .setParameter("pid", id)
                .uniqueResult();
    }

    @Override
    public PaymentRequestEntity getLatestPaymentRequest(String classroomId, String studentId) {
        List<PaymentRequestEntity> list = getSession()
                .createQuery(
                        "from PaymentRequestEntity p join fetch p.classroom join fetch p.student " +
                        "where p.classroom.id = :cid and p.student.id = :sid order by p.createdAt desc",
                        PaymentRequestEntity.class)
                .setParameter("cid", classroomId)
                .setParameter("sid", studentId)
                .setMaxResults(1)
                .getResultList();
        return (list != null && !list.isEmpty()) ? list.get(0) : null;
    }

    @Override
    public List<PaymentRequestEntity> getAllPaymentRequests() {
        return getSession()
                .createQuery("from PaymentRequestEntity p join fetch p.classroom join fetch p.student order by p.createdAt desc", PaymentRequestEntity.class)
                .getResultList();
    }

    @Override
    public List<PaymentRequestEntity> getPaymentRequestsByStudent(String studentId) {
        return getSession()
                .createQuery("from PaymentRequestEntity p join fetch p.classroom join fetch p.student where p.student.id = :sid order by p.createdAt desc", PaymentRequestEntity.class)
                .setParameter("sid", studentId)
                .getResultList();
    }

    @Override
    public List<PaymentRequestEntity> getPaymentRequestsByClassroom(String classroomId) {
        return getSession()
                .createQuery("from PaymentRequestEntity p join fetch p.classroom join fetch p.student where p.classroom.id = :cid order by p.createdAt desc", PaymentRequestEntity.class)
                .setParameter("cid", classroomId)
                .getResultList();
    }

    @Override
    public void updatePaymentRequest(PaymentRequestEntity entity) {
        getSession().update(entity);
    }

    @Override
    public String saveDirectMessage(DirectMessageEntity entity) {
        return (String) getSession().save(entity);
    }

    @Override
    public List<DirectMessageEntity> getDirectMessagesBetween(String userAId, String userBId) {
        return getSession()
                .createQuery(
                        "from DirectMessageEntity m join fetch m.sender join fetch m.receiver " +
                        "where (m.sender.id = :ua and m.receiver.id = :ub) " +
                        "   or (m.sender.id = :ub and m.receiver.id = :ua) " +
                        "order by m.createdAt asc",
                        DirectMessageEntity.class)
                .setParameter("ua", userAId)
                .setParameter("ub", userBId)
                .getResultList();
    }

    @Override
    public List<UserEntity> getDirectMessagePartners(String userId) {
        Map<String, LocalDateTime> latestByPartner = new HashMap<>();

        List<Object[]> sentRows = getSession()
                .createQuery(
                        "select m.receiver.id, max(m.createdAt) from DirectMessageEntity m " +
                        "where m.sender.id = :uid group by m.receiver.id",
                        Object[].class)
                .setParameter("uid", userId)
                .getResultList();
        for (Object[] row : sentRows) {
            String pid = (String) row[0];
            LocalDateTime ts = (LocalDateTime) row[1];
            if (pid != null && !pid.equals(userId) && ts != null) {
                LocalDateTime prev = latestByPartner.get(pid);
                if (prev == null || ts.isAfter(prev)) {
                    latestByPartner.put(pid, ts);
                }
            }
        }

        List<Object[]> recvRows = getSession()
                .createQuery(
                        "select m.sender.id, max(m.createdAt) from DirectMessageEntity m " +
                        "where m.receiver.id = :uid group by m.sender.id",
                        Object[].class)
                .setParameter("uid", userId)
                .getResultList();
        for (Object[] row : recvRows) {
            String pid = (String) row[0];
            LocalDateTime ts = (LocalDateTime) row[1];
            if (pid != null && !pid.equals(userId) && ts != null) {
                LocalDateTime prev = latestByPartner.get(pid);
                if (prev == null || ts.isAfter(prev)) {
                    latestByPartner.put(pid, ts);
                }
            }
        }

        if (latestByPartner.isEmpty()) {
            return new ArrayList<>();
        }

        List<String> partnerIds = new ArrayList<>(latestByPartner.keySet());
        partnerIds.sort((a, b) -> latestByPartner.get(b).compareTo(latestByPartner.get(a)));

        List<UserEntity> users = getSession()
                .createQuery("from UserEntity u where u.id in (:ids)", UserEntity.class)
                .setParameterList("ids", partnerIds)
                .getResultList();
        Map<String, UserEntity> byId = new LinkedHashMap<>();
        for (UserEntity u : users) {
            byId.put(u.getId(), u);
        }
        List<UserEntity> ordered = new ArrayList<>();
        for (String pid : partnerIds) {
            UserEntity u = byId.get(pid);
            if (u != null) {
                ordered.add(u);
            }
        }
        return ordered;
    }

    @Override
    public String saveTaxonomy(TaxonomyEntity entity) {
        return (String) getSession().save(entity);
    }

    @Override
    public List<TaxonomyEntity> getTaxonomyByType(String type) {
        return getSession()
                .createQuery("from TaxonomyEntity t where upper(t.type) = :type order by t.name asc", TaxonomyEntity.class)
                .setParameter("type", type.trim().toUpperCase())
                .getResultList();
    }

    @Override
    public TaxonomyEntity getTaxonomyByNameAndType(String name, String type) {
        return getSession()
                .createQuery("from TaxonomyEntity t where lower(t.name) = :name and upper(t.type) = :type", TaxonomyEntity.class)
                .setParameter("name", name.trim().toLowerCase())
                .setParameter("type", type.trim().toUpperCase())
                .uniqueResult();
    }

    @Override
    public void deleteTaxonomy(String id) {
        TaxonomyEntity entity = getSession().get(TaxonomyEntity.class, id);
        if (entity != null) {
            getSession().delete(entity);
        }
    }

    @Override
    public String saveTaxonomyRequest(TaxonomyRequestEntity entity) {
        return (String) getSession().save(entity);
    }

    @Override
    public TaxonomyRequestEntity getTaxonomyRequestById(String id) {
        return getSession()
                .createQuery("from TaxonomyRequestEntity r join fetch r.requester where r.id = :rid", TaxonomyRequestEntity.class)
                .setParameter("rid", id)
                .uniqueResult();
    }

    @Override
    public List<TaxonomyRequestEntity> getAllTaxonomyRequests() {
        return getSession()
                .createQuery("from TaxonomyRequestEntity r join fetch r.requester order by r.createdAt desc", TaxonomyRequestEntity.class)
                .getResultList();
    }

    @Override
    public List<TaxonomyRequestEntity> getTaxonomyRequestsByUser(String userId) {
        return getSession()
                .createQuery("from TaxonomyRequestEntity r join fetch r.requester where r.requester.id = :uid order by r.createdAt desc", TaxonomyRequestEntity.class)
                .setParameter("uid", userId)
                .getResultList();
    }

    @Override
    public void updateTaxonomyRequest(TaxonomyRequestEntity entity) {
        getSession().update(entity);
    }

    @Override
    public String saveSupportMessage(SupportMessageEntity entity) {
        return (String) getSession().save(entity);
    }

    @Override
    public List<SupportMessageEntity> getMessagesByThreadUser(String threadUserId) {
        return getSession()
                .createQuery(
                        "from SupportMessageEntity m join fetch m.threadUser join fetch m.sender " +
                        "where m.threadUser.id = :uid order by m.createdAt asc",
                        SupportMessageEntity.class)
                .setParameter("uid", threadUserId)
                .getResultList();
    }

    @Override
    public List<UserEntity> getDistinctSupportThreadUsers() {
        return getSession()
                .createQuery(
                        "select distinct u from SupportMessageEntity m join m.threadUser u order by u.userName asc",
                        UserEntity.class)
                .getResultList();
    }

    @Override
    public List<UserEntity> getClassmatesAndCoTeachers(String userId) {
        return getSession()
                .createQuery(
                        "select distinct u from ClassroomMemberEntity m1, ClassroomMemberEntity m2 join m2.user u " +
                        "where m1.user.id = :uid " +
                        "  and m2.classroom.id = m1.classroom.id " +
                        "  and u.id <> :uid " +
                        "  and (m1.classroom.archived is null or m1.classroom.archived = false) " +
                        "  and (m1.classroom.banned is null or m1.classroom.banned = false) " +
                        "order by u.userName asc",
                        UserEntity.class)
                .setParameter("uid", userId)
                .getResultList();
    }

    @Override
    public List<PaymentRequestEntity> getConfirmedPaymentsByTeacher(String teacherId) {
        return getSession()
                .createQuery(
                        "from PaymentRequestEntity p join fetch p.classroom c join fetch p.student " +
                        "where c.owner.id = :tid and p.status = 'CONFIRMED' and p.amount > 0 " +
                        "order by p.updatedAt desc",
                        PaymentRequestEntity.class)
                .setParameter("tid", teacherId)
                .getResultList();
    }

    @Override
    public String saveWithdrawalRequest(WithdrawalRequestEntity entity) {
        return (String) getSession().save(entity);
    }

    @Override
    public WithdrawalRequestEntity getWithdrawalRequestById(String id) {
        return getSession()
                .createQuery("from WithdrawalRequestEntity w join fetch w.teacher where w.id = :wid", WithdrawalRequestEntity.class)
                .setParameter("wid", id)
                .uniqueResult();
    }

    @Override
    public List<WithdrawalRequestEntity> getWithdrawalRequestsByTeacher(String teacherId) {
        return getSession()
                .createQuery("from WithdrawalRequestEntity w join fetch w.teacher where w.teacher.id = :tid order by w.createdAt desc", WithdrawalRequestEntity.class)
                .setParameter("tid", teacherId)
                .getResultList();
    }

    @Override
    public List<WithdrawalRequestEntity> getAllWithdrawalRequests() {
        return getSession()
                .createQuery("from WithdrawalRequestEntity w join fetch w.teacher order by w.createdAt desc", WithdrawalRequestEntity.class)
                .getResultList();
    }

    @Override
    public void updateWithdrawalRequest(WithdrawalRequestEntity entity) {
        getSession().update(entity);
    }

    @Override
    public List<PaymentRequestEntity> getPendingRequirementRequestsByOwner(String ownerTeacherId) {
        return getSession()
                .createQuery(
                        "from PaymentRequestEntity p join fetch p.classroom c join fetch c.owner join fetch p.student " +
                        "where c.owner.id = :oid and p.requirementStatus = 'PENDING' " +
                        "and p.status not in ('DECLINED', 'REFUNDED') " +
                        "and (c.archived is null or c.archived = false) " +
                        "and (c.banned is null or c.banned = false) " +
                        "order by p.createdAt desc",
                        PaymentRequestEntity.class)
                .setParameter("oid", ownerTeacherId)
                .getResultList();
    }

    @Override
    public String saveNotification(NotificationEntity entity) {
        return (String) getSession().save(entity);
    }

    @Override
    public NotificationEntity getNotificationById(String id) {
        return getSession()
                .createQuery("from NotificationEntity n join fetch n.user where n.id = :nid", NotificationEntity.class)
                .setParameter("nid", id)
                .uniqueResult();
    }

    @Override
    public List<NotificationEntity> getNotificationsByUser(String userId, int limit) {
        return getSession()
                .createQuery("from NotificationEntity n join fetch n.user where n.user.id = :uid order by n.createdAt desc", NotificationEntity.class)
                .setParameter("uid", userId)
                .setMaxResults(limit > 0 ? limit : 20)
                .getResultList();
    }

    @Override
    public long countUnreadNotifications(String userId) {
        Long count = getSession()
                .createQuery("select count(n.id) from NotificationEntity n where n.user.id = :uid and (n.readFlag is null or n.readFlag = false)", Long.class)
                .setParameter("uid", userId)
                .uniqueResult();
        return count != null ? count : 0L;
    }

    @Override
    public void markNotificationRead(String notificationId, String userId) {
        getSession()
                .createQuery("update NotificationEntity n set n.readFlag = true where n.id = :nid and n.user.id = :uid")
                .setParameter("nid", notificationId)
                .setParameter("uid", userId)
                .executeUpdate();
    }

    @Override
    public void markAllNotificationsRead(String userId) {
        getSession()
                .createQuery("update NotificationEntity n set n.readFlag = true where n.user.id = :uid and (n.readFlag is null or n.readFlag = false)")
                .setParameter("uid", userId)
                .executeUpdate();
    }

    @Override
    public void clearUserNotifications(String userId) {
        getSession()
                .createQuery("delete from NotificationEntity n where n.user.id = :uid")
                .setParameter("uid", userId)
                .executeUpdate();
    }

    @Override
    public long countAdminPendingActionItems() {
        Long payCount = getSession()
                .createQuery(
                        "select count(p.id) from PaymentRequestEntity p " +
                        "where (p.status = 'PENDING' and (p.requirementStatus is null or p.requirementStatus <> 'PENDING')) or p.status = 'REFUND_REQUESTED'",
                        Long.class)
                .uniqueResult();
        Long withCount = getSession()
                .createQuery("select count(w.id) from WithdrawalRequestEntity w where w.status = 'PENDING'", Long.class)
                .uniqueResult();
        Long taxCount = getSession()
                .createQuery("select count(t.id) from TaxonomyRequestEntity t where t.status = 'PENDING'", Long.class)
                .uniqueResult();
        List<String> critPostIds = getSession()
                .createQuery("select r.post.id from PostReportEntity r group by r.post.id having count(r.id) >= 10", String.class)
                .getResultList();
        long critCount = critPostIds != null ? critPostIds.size() : 0L;
        return (payCount != null ? payCount : 0L)
                + (withCount != null ? withCount : 0L)
                + (taxCount != null ? taxCount : 0L)
                + critCount;
    }

}

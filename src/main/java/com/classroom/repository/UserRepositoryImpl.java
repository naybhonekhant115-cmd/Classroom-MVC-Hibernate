package com.classroom.repository;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import com.classroom.entity.UserEntity;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    private final SessionFactory factory;

    public Session getSession() {
        return factory.getCurrentSession();
    }

    @Override
    public String saveUser(UserEntity entity) {
        return (String) getSession().save(entity);
    }

    @Override
    public List<UserEntity> getAllUsers() {
        return getSession().createQuery("from UserEntity", UserEntity.class).getResultList();
    }

    @Override
    public List<UserEntity> getActiveAdmins() {
        return getSession()
                .createQuery("from UserEntity u where u.role = com.classroom.model.Role.ADMIN and (u.banned is null or u.banned = false)", UserEntity.class)
                .getResultList();
    }

    @Override
    public UserEntity getById(String id) {
        UserEntity obj = getSession().get(UserEntity.class, id);

        if (obj == null) {
            throw new RuntimeException("No User Found!");
        }

        return obj;
    }

    @Override
    public UserEntity getByEmail(String email) {
        return getSession()
                .createQuery("from UserEntity where email = :email", UserEntity.class)
                .setParameter("email", email)
                .uniqueResult();
    }

    @Override
    public String updateUser(UserEntity entity) {
        getSession().update(entity);
        return entity.getId();
    }

    @Override
    public void deleteUser(String id) {
        UserEntity obj = getSession().get(UserEntity.class, id);
        if (obj != null) {
            Long ownedCount = getSession()
                    .createQuery("select count(c.id) from ClassroomEntity c where c.owner.id = :uid", Long.class)
                    .setParameter("uid", id)
                    .uniqueResult();
            if (ownedCount != null && ownedCount > 0) {
                throw new RuntimeException("Cannot delete user while they still own active/archived classrooms.");
            }
            getSession().createQuery("update AssignmentSubmissionEntity s set s.gradedBy = null where s.gradedBy.id = :uid").setParameter("uid", id).executeUpdate();
            getSession().createQuery("update ClassworkResponseEntity r set r.gradedBy = null where r.gradedBy.id = :uid").setParameter("uid", id).executeUpdate();
            getSession().createQuery("delete from NotificationEntity n where n.user.id = :uid").setParameter("uid", id).executeUpdate();
            getSession().createQuery("delete from DirectMessageEntity d where d.sender.id = :uid or d.receiver.id = :uid").setParameter("uid", id).executeUpdate();
            getSession().createQuery("delete from SupportMessageEntity m where m.threadUser.id = :uid or m.sender.id = :uid").setParameter("uid", id).executeUpdate();
            getSession().createQuery("delete from TaxonomyRequestEntity t where t.requester.id = :uid").setParameter("uid", id).executeUpdate();
            getSession().createQuery("delete from PostVoteEntity v where v.user.id = :uid").setParameter("uid", id).executeUpdate();
            getSession().createQuery("delete from PostReportEntity pr where pr.reporter.id = :uid").setParameter("uid", id).executeUpdate();
            getSession().createQuery("delete from CommentEntity c where c.author.id = :uid").setParameter("uid", id).executeUpdate();
            getSession().createQuery("delete from ClassworkResponseEntity r where r.student.id = :uid").setParameter("uid", id).executeUpdate();
            getSession().createQuery("delete from AssignmentSubmissionEntity s where s.student.id = :uid").setParameter("uid", id).executeUpdate();
            getSession().createQuery("delete from ClassroomMemberEntity m where m.user.id = :uid").setParameter("uid", id).executeUpdate();
            getSession().createQuery("delete from PaymentRequestEntity p where p.student.id = :uid").setParameter("uid", id).executeUpdate();
            getSession().createQuery("delete from WithdrawalRequestEntity w where w.teacher.id = :uid").setParameter("uid", id).executeUpdate();
            getSession().delete(obj);
        }
    }

}
package com.classroom.repository;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import com.classroom.entity.EmailVerificationEntity;
import com.classroom.entity.PasswordResetEntity;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class OtpRepositoryImpl implements OtpRepository {

    private final SessionFactory factory;

    public Session getSession() {
        return factory.getCurrentSession();
    }

    @Override
    public void saveOrUpdateEmailVerification(EmailVerificationEntity entity) {
        getSession().saveOrUpdate(entity);
    }

    @Override
    public EmailVerificationEntity getEmailVerificationByEmail(String email) {
        return getSession().get(EmailVerificationEntity.class, email);
    }

    @Override
    public void deleteEmailVerification(String email) {
        EmailVerificationEntity obj = getSession().get(EmailVerificationEntity.class, email);
        if (obj != null) {
            getSession().delete(obj);
        }
    }

    @Override
    public void saveOrUpdatePasswordReset(PasswordResetEntity entity) {
        getSession().saveOrUpdate(entity);
    }

    @Override
    public PasswordResetEntity getPasswordResetByEmail(String email) {
        return getSession().get(PasswordResetEntity.class, email);
    }

    @Override
    public void deletePasswordReset(String email) {
        PasswordResetEntity obj = getSession().get(PasswordResetEntity.class, email);
        if (obj != null) {
            getSession().delete(obj);
        }
    }

}
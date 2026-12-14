package com.classroom.repository;

import com.classroom.entity.EmailVerificationEntity;
import com.classroom.entity.PasswordResetEntity;

public interface OtpRepository {

	void saveOrUpdateEmailVerification(EmailVerificationEntity entity);

	EmailVerificationEntity getEmailVerificationByEmail(String email);

	void deleteEmailVerification(String email);

	void saveOrUpdatePasswordReset(PasswordResetEntity entity);

	PasswordResetEntity getPasswordResetByEmail(String email);

	void deletePasswordReset(String email);

}
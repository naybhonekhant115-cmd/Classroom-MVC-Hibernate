package com.classroom.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.config.MailConfig;
import com.classroom.entity.EmailVerificationEntity;
import com.classroom.entity.PasswordResetEntity;
import com.classroom.entity.UserEntity;
import com.classroom.mapper.UserMapper;
import com.classroom.model.UserModel;
import com.classroom.model.usermanagement.ChangePasswordModel;
import com.classroom.model.usermanagement.RegisterModel;
import com.classroom.repository.OtpRepository;
import com.classroom.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class OtpServiceImpl implements OtpService {

	private static final int MAX_ATTEMPTS = 5;
	private static final int EXPIRY_MINUTES = 10;

	public static class OtpVerificationException extends RuntimeException {
		private static final long serialVersionUID = 1L;
		public OtpVerificationException(String message) {
			super(message);
		}
	}

	private final OtpRepository otpRepo;
	private final UserRepository userRepo;
	private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
	private final SecureRandom secureRandom = new SecureRandom();


	private String generateSixDigitOtp() {
		return String.format("%06d", secureRandom.nextInt(1_000_000));
	}

    private void sendOtpEmail(String toEmail, String subject, String heading, String description, String otpCode) {
        String html = MailConfig.buildOtpEmailHtml(heading, description, otpCode, EXPIRY_MINUTES);
        MailConfig.sendHtmlEmail(toEmail, subject, html);
    }

	@Transactional
	@Override
	public void initiateSignupOtp(RegisterModel registerModel) {
		if (!registerModel.getPassword().equals(registerModel.getConfirmPassword())) {
			throw new RuntimeException("Passwords do not match!");
		}
		if (userRepo.getByEmail(registerModel.getEmail()) != null) {
			throw new RuntimeException("Email is already registered!");
		}

		String otpCode = generateSixDigitOtp();

		EmailVerificationEntity entity = new EmailVerificationEntity();
		entity.setEmail(registerModel.getEmail());
		entity.setUserName(registerModel.getUserName());
		entity.setPassword(passwordEncoder.encode(registerModel.getPassword()));
		entity.setOtp(otpCode);
		entity.setExpiresAt(LocalDateTime.now().plusMinutes(EXPIRY_MINUTES));
		entity.setAttemptCount(0);

		otpRepo.saveOrUpdateEmailVerification(entity);
		sendOtpEmail(
			    entity.getEmail(),
			    "Global Classroom - Verify Your Account",
			    "Verify Your Email Address",
			    "Welcome to Global Classroom! Enter the verification code below to activate your account.",
			    otpCode
			);
	}

	@Transactional(noRollbackFor = OtpVerificationException.class)
	@Override
	public UserModel verifySignupOtp(String email, String otpCode) {
		EmailVerificationEntity verification = otpRepo.getEmailVerificationByEmail(email);
		if (verification == null) {
			throw new OtpVerificationException("No pending verification found for this email. Please sign up again.");
		}
		if (LocalDateTime.now().isAfter(verification.getExpiresAt())) {
			otpRepo.deleteEmailVerification(email);
			throw new OtpVerificationException("OTP has expired! Please request a new code.");
		}
		if (!verification.getOtp().equals(otpCode)) {
			int attempts = verification.getAttemptCount() + 1;
			if (attempts >= MAX_ATTEMPTS) {
				otpRepo.deleteEmailVerification(email);
				throw new OtpVerificationException("Too many failed OTP attempts! Please sign up again.");
			}
			verification.setAttemptCount(attempts);
			otpRepo.saveOrUpdateEmailVerification(verification);
			throw new OtpVerificationException("Invalid OTP code! (" + (MAX_ATTEMPTS - attempts) + " attempts remaining)");
		}

		// OTP is valid -> Create real user in 'users' table & delete temporary row
		UserEntity newUser = UserMapper.fromEmailVerification(verification);
		userRepo.saveUser(newUser);
		otpRepo.deleteEmailVerification(email);

		return UserMapper.toUserModel(newUser);
	}

	@Transactional
	@Override
	public void initiatePasswordChangeOtp(String userId, ChangePasswordModel passwordModel) {
		if (!passwordModel.getNewPassword().equals(passwordModel.getConfirmPassword())) {
			throw new RuntimeException("New password and confirm password do not match!");
		}

		UserEntity user = userRepo.getById(userId);
		if (!passwordEncoder.matches(passwordModel.getOldPassword(), user.getPassword())) {
			throw new RuntimeException("Current password is incorrect!");
		}

		String otpCode = generateSixDigitOtp();

		PasswordResetEntity resetEntity = new PasswordResetEntity();
		resetEntity.setEmail(user.getEmail());
		resetEntity.setOtp(otpCode);
		resetEntity.setNewPassword(passwordEncoder.encode(passwordModel.getNewPassword()));
		resetEntity.setExpiresAt(LocalDateTime.now().plusMinutes(EXPIRY_MINUTES));
		resetEntity.setAttemptCount(0);

		otpRepo.saveOrUpdatePasswordReset(resetEntity);
		sendOtpEmail(
			    user.getEmail(),
			    "Global Classroom - Confirm Password Change",
			    "Confirm Your Password Change",
			    "We received a request to change your Global Classroom password. Enter the code below to confirm.",
			    otpCode
			);
		}

	@Transactional(noRollbackFor = OtpVerificationException.class)
	@Override
	public void verifyPasswordChangeOtp(String email, String otpCode) {
		PasswordResetEntity resetEntity = otpRepo.getPasswordResetByEmail(email);
		if (resetEntity == null) {
			throw new OtpVerificationException("No pending password change found. Please try again.");
		}
		if (LocalDateTime.now().isAfter(resetEntity.getExpiresAt())) {
			otpRepo.deletePasswordReset(email);
			throw new OtpVerificationException("OTP has expired! Please request a new password change.");
		}
		if (!resetEntity.getOtp().equals(otpCode)) {
			int attempts = resetEntity.getAttemptCount() + 1;
			if (attempts >= MAX_ATTEMPTS) {
				otpRepo.deletePasswordReset(email);
				throw new OtpVerificationException("Too many failed OTP attempts! Password change cancelled.");
			}
			resetEntity.setAttemptCount(attempts);
			otpRepo.saveOrUpdatePasswordReset(resetEntity);
			throw new OtpVerificationException("Invalid OTP code! (" + (MAX_ATTEMPTS - attempts) + " attempts remaining)");
		}

		// OTP is valid -> Update user's password in 'users' table & delete temporary
		// row
		UserEntity user = userRepo.getByEmail(email);
		if (user == null) {
			throw new RuntimeException("No User Found!");
		}
		user.setPassword(resetEntity.getNewPassword());
		userRepo.updateUser(user);
		otpRepo.deletePasswordReset(email);
	}

	@Transactional
	@Override
	public void resendOtp(String email, String purpose) {
		String newOtp = generateSixDigitOtp();

		if ("CHANGE_PASSWORD".equalsIgnoreCase(purpose) || "FORGOT_PASSWORD".equalsIgnoreCase(purpose)) {
			PasswordResetEntity resetEntity = otpRepo.getPasswordResetByEmail(email);
			if (resetEntity == null) {
				throw new RuntimeException("No pending password reset found for this email.");
			}
			resetEntity.setOtp(newOtp);
			resetEntity.setExpiresAt(LocalDateTime.now().plusMinutes(EXPIRY_MINUTES));
			resetEntity.setAttemptCount(0);
			otpRepo.saveOrUpdatePasswordReset(resetEntity);
			boolean isForgot = "FORGOT_PASSWORD".equalsIgnoreCase(purpose);
			sendOtpEmail(
				    email,
				    isForgot ? "Global Classroom - New Password Reset OTP" : "Global Classroom - New Password Change OTP",
				    isForgot ? "Your New Password Reset Code" : "Your New Password Change Code",
				    isForgot
				        ? "Here is your newly requested verification code to reset your Global Classroom password."
				        : "Here is your newly requested verification code to confirm your password update.",
				    newOtp
				);
		} else {
			EmailVerificationEntity verification = otpRepo.getEmailVerificationByEmail(email);
			if (verification == null) {
				throw new RuntimeException("No pending sign-up found for this email.");
			}
			verification.setOtp(newOtp);
			verification.setExpiresAt(LocalDateTime.now().plusMinutes(EXPIRY_MINUTES));
			verification.setAttemptCount(0);
			otpRepo.saveOrUpdateEmailVerification(verification);
			sendOtpEmail(
				    email,
				    "Global Classroom - New Sign-Up OTP",
				    "Your New Sign-Up Verification Code",
				    "Here is your newly requested verification code to complete your Global Classroom registration.",
				    newOtp
				);
		}
	}

	@Transactional
	@Override
	public void initiateForgotPasswordOtp(String email) {
		String cleanEmail = email != null ? email.trim() : "";
		if (cleanEmail.isEmpty()) {
			throw new RuntimeException("Please enter your email address!");
		}
		UserEntity user = userRepo.getByEmail(cleanEmail);
		if (user == null) {
			throw new RuntimeException("No account found with that email address!");
		}

		String otpCode = generateSixDigitOtp();
		PasswordResetEntity resetEntity = new PasswordResetEntity();
		resetEntity.setEmail(user.getEmail());
		resetEntity.setOtp(otpCode);
		resetEntity.setNewPassword(null);
		resetEntity.setExpiresAt(LocalDateTime.now().plusMinutes(EXPIRY_MINUTES));
		resetEntity.setAttemptCount(0);

		otpRepo.saveOrUpdatePasswordReset(resetEntity);
		sendOtpEmail(
				user.getEmail(),
				"Global Classroom - Reset Your Password",
				"Password Reset Request",
				"We received a request to reset your Global Classroom password. Enter the verification code below to set a new password.",
				otpCode);
	}

	@Transactional(noRollbackFor = OtpVerificationException.class)
	@Override
	public void verifyForgotPasswordOtp(String email, String otpCode) {
		PasswordResetEntity resetEntity = otpRepo.getPasswordResetByEmail(email);
		if (resetEntity == null) {
			throw new OtpVerificationException("No pending password reset found. Please request a new code.");
		}
		if (LocalDateTime.now().isAfter(resetEntity.getExpiresAt())) {
			otpRepo.deletePasswordReset(email);
			throw new OtpVerificationException("OTP has expired! Please request a new password reset code.");
		}
		if (!resetEntity.getOtp().equals(otpCode)) {
			int attempts = resetEntity.getAttemptCount() + 1;
			if (attempts >= MAX_ATTEMPTS) {
				otpRepo.deletePasswordReset(email);
				throw new OtpVerificationException("Too many failed OTP attempts! Please request a new reset code.");
			}
			resetEntity.setAttemptCount(attempts);
			otpRepo.saveOrUpdatePasswordReset(resetEntity);
			throw new OtpVerificationException("Invalid OTP code! (" + (MAX_ATTEMPTS - attempts) + " attempts remaining)");
		}

		// OTP is valid -> Consume OTP row; AuthController records verifiedResetEmail in session
		otpRepo.deletePasswordReset(email);
	}

	@Transactional
	@Override
	public void completeForgotPasswordReset(String email, String newPassword, String confirmPassword) {
		if (newPassword == null || newPassword.length() < 8 || newPassword.length() > 25) {
			throw new RuntimeException("Password must be between 8 and 25 characters!");
		}
		if (!newPassword.equals(confirmPassword)) {
			throw new RuntimeException("New password and confirm password do not match!");
		}
		UserEntity user = userRepo.getByEmail(email);
		if (user == null) {
			throw new RuntimeException("No User Found!");
		}
		user.setPassword(passwordEncoder.encode(newPassword));
		userRepo.updateUser(user);
	}

}
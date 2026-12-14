package com.classroom.service;

import com.classroom.model.UserModel;
import com.classroom.model.usermanagement.ChangePasswordModel;
import com.classroom.model.usermanagement.RegisterModel;

public interface OtpService {

    void initiateSignupOtp(RegisterModel registerModel);

    UserModel verifySignupOtp(String email, String otpCode);

    void initiatePasswordChangeOtp(String userId, ChangePasswordModel passwordModel);

    void verifyPasswordChangeOtp(String email, String otpCode);

    void initiateForgotPasswordOtp(String email);

    void verifyForgotPasswordOtp(String email, String otpCode);

    void completeForgotPasswordReset(String email, String newPassword, String confirmPassword);

    void resendOtp(String email, String purpose);

}
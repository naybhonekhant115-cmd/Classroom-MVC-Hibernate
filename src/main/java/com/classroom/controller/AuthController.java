package com.classroom.controller;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.classroom.model.UserModel;
import com.classroom.model.usermanagement.LoginModel;
import com.classroom.model.usermanagement.RegisterModel;
import com.classroom.service.OtpService;
import com.classroom.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final OtpService otpService;

    // 1. Show Login Popup Page
    @GetMapping("/login")
    public String showLoginPage(
            @org.springframework.web.bind.annotation.RequestParam(value = "banned", required = false) String banned,
            Model model) {
        if (!model.containsAttribute("loginModel")) {
            model.addAttribute("loginModel", new LoginModel());
        }
        if ("1".equals(banned)) {
            if (!model.containsAttribute("errorMessage")) {
                model.addAttribute("errorMessage", "Your account has been suspended by an administrator.");
            }
            model.addAttribute("isBannedError", true);
        }
        return "auth/login-modal";
    }

    // 2. Handle Login Submission
    @PostMapping("/login")
    public String processLogin(
            @Valid @ModelAttribute("loginModel") LoginModel loginModel,
            BindingResult result,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("errorMessage", result.getAllErrors().get(0).getDefaultMessage());
            return "auth/login-modal";
        }

        try {
            UserModel loggedInUser = userService.loginUser(loginModel);
            session.setAttribute("currentUser", loggedInUser);
            String pendingInvite = (String) session.getAttribute("pendingInviteHash");
            if (pendingInvite != null) {
                session.removeAttribute("pendingInviteHash");
                return "redirect:/classrooms/invite/" + pendingInvite;
            }
            if (loggedInUser.getRole() == com.classroom.model.Role.ADMIN) {
                return "redirect:/control-hub";
            }
            return "redirect:/classrooms/my";
        } catch (RuntimeException e) {
            String errMsg = e.getMessage();
            model.addAttribute("errorMessage", errMsg);
            if (errMsg != null && errMsg.toLowerCase().contains("suspended")) {
                model.addAttribute("isBannedError", true);
            }
            return "auth/login-modal";
        }
    }

    // 3. Show Sign-Up Popup Page
    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        if (!model.containsAttribute("registerModel")) {
            model.addAttribute("registerModel", new RegisterModel());
        }
        return "auth/signup-modal";
    }

    // 4. Handle Sign-Up Submission -> Save to email_verifications & Send Email OTP
    @PostMapping("/register")
    public String processRegister(
            @Valid @ModelAttribute("registerModel") RegisterModel registerModel,
            BindingResult result,
            HttpSession session,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("errorMessage", result.getAllErrors().get(0).getDefaultMessage());
            return "auth/signup-modal";
        }

        try {
            otpService.initiateSignupOtp(registerModel);
            session.setAttribute("pendingOtpEmail", registerModel.getEmail());
            return "redirect:/auth/verify-otp?purpose=SIGNUP";
        } catch (RuntimeException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "auth/signup-modal";
        }
    }

    // 5. Show 6-Digit Email OTP Verification Page
    @GetMapping("/verify-otp")
    public String showVerifyOtpPage(
            @RequestParam(value = "purpose", defaultValue = "SIGNUP") String purpose,
            @RequestParam(value = "email", required = false) String email,
            HttpSession session,
            Model model) {

        String targetEmail = (email != null && !email.isEmpty())
                ? email
                : (String) session.getAttribute("pendingOtpEmail");

        model.addAttribute("otpPurpose", purpose);
        model.addAttribute("otpEmail", targetEmail);
        return "auth/otp-verification-modal";
    }

    // 6. Verify 6-Digit OTP for SIGNUP, CHANGE_PASSWORD, or FORGOT_PASSWORD
    @PostMapping("/verify-otp")
    public String processVerifyOtp(
            @RequestParam("purpose") String purpose,
            @RequestParam("email") String email,
            @RequestParam("otpCode") String otpCode,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            if ("CHANGE_PASSWORD".equalsIgnoreCase(purpose)) {
                otpService.verifyPasswordChangeOtp(email, otpCode);
                session.removeAttribute("pendingOtpEmail");
                redirectAttributes.addFlashAttribute("successMessage", "Password updated and verified via Email OTP!");
                return "redirect:/profile/settings";
            } else if ("FORGOT_PASSWORD".equalsIgnoreCase(purpose)) {
                otpService.verifyForgotPasswordOtp(email, otpCode);
                session.removeAttribute("pendingOtpEmail");
                session.setAttribute("verifiedResetEmail", email);
                return "redirect:/auth/reset-password";
            } else {
                UserModel newUser = otpService.verifySignupOtp(email, otpCode);
                session.removeAttribute("pendingOtpEmail");
                session.setAttribute("currentUser", newUser);
                String pendingInvite = (String) session.getAttribute("pendingInviteHash");
                if (pendingInvite != null) {
                    session.removeAttribute("pendingInviteHash");
                    return "redirect:/classrooms/invite/" + pendingInvite;
                }
                return "redirect:/classrooms/my";
            }
        } catch (RuntimeException e) {
            model.addAttribute("otpPurpose", purpose);
            model.addAttribute("otpEmail", email);
            model.addAttribute("errorMessage", e.getMessage());
            return "auth/otp-verification-modal";
        }
    }

    // 7. Resend a Fresh 6-Digit OTP Code
    @PostMapping("/resend-otp")
    public String resendOtp(
            @RequestParam("purpose") String purpose,
            @RequestParam("email") String email,
            RedirectAttributes redirectAttributes) {

        try {
            otpService.resendOtp(email, purpose);
            redirectAttributes.addFlashAttribute("successMessage", "A new 6-digit OTP code has been sent to " + email);
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        redirectAttributes.addAttribute("purpose", purpose);
        redirectAttributes.addAttribute("email", email);
        return "redirect:/auth/verify-otp";
    }

    // 7b. Forgot Password (Request Reset OTP -> Verify OTP -> Set New Password)
    @GetMapping("/forgot-password")
    public String showForgotPasswordPage() {
        return "auth/forgot-password-modal";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(
            @RequestParam("email") String email,
            HttpSession session,
            Model model) {

        try {
            String cleanEmail = email != null ? email.trim() : "";
            otpService.initiateForgotPasswordOtp(cleanEmail);
            session.setAttribute("pendingOtpEmail", cleanEmail);
            return "redirect:/auth/verify-otp?purpose=FORGOT_PASSWORD";
        } catch (RuntimeException e) {
            model.addAttribute("enteredEmail", email);
            model.addAttribute("errorMessage", e.getMessage());
            return "auth/forgot-password-modal";
        }
    }

    @GetMapping("/reset-password")
    public String showResetPasswordPage(HttpSession session, Model model) {
        String verifiedEmail = (String) session.getAttribute("verifiedResetEmail");
        if (verifiedEmail == null || verifiedEmail.isEmpty()) {
            return "redirect:/auth/forgot-password";
        }
        model.addAttribute("resetEmail", verifiedEmail);
        return "auth/reset-password-modal";
    }

    @PostMapping("/reset-password")
    public String processResetPassword(
            @RequestParam("newPassword") String newPassword,
            @RequestParam("confirmPassword") String confirmPassword,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        String verifiedEmail = (String) session.getAttribute("verifiedResetEmail");
        if (verifiedEmail == null || verifiedEmail.isEmpty()) {
            return "redirect:/auth/forgot-password";
        }

        try {
            otpService.completeForgotPasswordReset(verifiedEmail, newPassword, confirmPassword);
            session.removeAttribute("verifiedResetEmail");
            if (session.getAttribute("currentUser") != null) {
                redirectAttributes.addFlashAttribute("successMessage", "Password reset successful! Your login password has been updated.");
                return "redirect:/profile/settings";
            }
            redirectAttributes.addFlashAttribute("successMessage", "Password reset successful! You can now log in with your new password.");
            return "redirect:/auth/login";
        } catch (RuntimeException e) {
            model.addAttribute("resetEmail", verifiedEmail);
            model.addAttribute("errorMessage", e.getMessage());
            return "auth/reset-password-modal";
        }
    }

    // 8. Log Out
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/explore";
    }

}
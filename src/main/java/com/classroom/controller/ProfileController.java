package com.classroom.controller;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.classroom.config.FileUploadUtil;
import com.classroom.config.FileUploadUtil.UploadedFileInfo;
import com.classroom.model.ClassroomMemberModel;
import com.classroom.model.ClassroomModel;
import com.classroom.model.ClassroomRole;
import com.classroom.model.UserModel;
import com.classroom.model.usermanagement.ChangePasswordModel;
import com.classroom.model.usermanagement.ChangeProfileModel;
import com.classroom.service.AssignmentService;
import com.classroom.service.ClassroomService;
import com.classroom.service.OtpService;
import com.classroom.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;
    private final OtpService otpService;
    private final ClassroomService classroomService;
    private final AssignmentService assignmentService;

    private void populateSidebar(UserModel currentUser, Model model) {
        if (currentUser != null) {
            List<ClassroomModel> teaching = classroomService.getUserClassroomsByRole(currentUser.getId(), ClassroomRole.TEACHER);
            List<ClassroomModel> enrolled = classroomService.getUserClassroomsByRole(currentUser.getId(), ClassroomRole.STUDENT);
            model.addAttribute("teachingClassrooms", teaching);
            model.addAttribute("enrolledClassrooms", enrolled);
            model.addAttribute("teachingCount", teaching.size());
            model.addAttribute("enrolledCount", enrolled.size());
        }
    }

    private String renderUnifiedProfilePage(UserModel targetUser, UserModel currentUser, HttpSession session, Model model) {
        boolean isOwnProfile = currentUser != null && currentUser.getId().equals(targetUser.getId());
        if (isOwnProfile) {
            session.setAttribute("currentUser", targetUser);
        }
        populateSidebar(currentUser, model);
        model.addAttribute("user", targetUser);
        if (Boolean.TRUE.equals(targetUser.getBanned())) {
            model.addAttribute("isOwnProfile", false);
            return "profile/profile-settings";
        }
        model.addAttribute("isOwnProfile", isOwnProfile);
        List<ClassroomMemberModel> allCerts = classroomService.getCompletedCertificatesByUser(targetUser.getId());
        if (isOwnProfile) {
            model.addAttribute("completedCertificates", allCerts);
        } else {
            List<ClassroomMemberModel> publicCerts = new ArrayList<>();
            for (ClassroomMemberModel c : allCerts) {
                if (c.getCertificatePublic() == null || Boolean.TRUE.equals(c.getCertificatePublic())) {
                    publicCerts.add(c);
                }
            }
            model.addAttribute("completedCertificates", publicCerts);
        }
        List<ClassroomModel> teachingClassrooms = classroomService.getUserClassroomsByRole(targetUser.getId(), ClassroomRole.TEACHER);
        if (!isOwnProfile) {
            List<ClassroomModel> publicTeaching = new ArrayList<>();
            for (ClassroomModel tc : teachingClassrooms) {
                if (!"PRIVATE".equalsIgnoreCase(tc.getVisibility())) {
                    publicTeaching.add(tc);
                }
            }
            teachingClassrooms = publicTeaching;
        }
        model.addAttribute("profileTeachingClassrooms", teachingClassrooms);
        model.addAttribute("profileEnrolledClassrooms", classroomService.getUserClassroomsByRole(targetUser.getId(), ClassroomRole.STUDENT));
        String viewerId = currentUser != null ? currentUser.getId() : null;
        model.addAttribute("userCommunityPosts", assignmentService.getPublicCommunityPostsByAuthor(targetUser.getId(), viewerId));
        return "profile/profile-settings";
    }

    // 1. Show Logged-In User's Profile & Settings Page (LinkedIn-style clean layout)
    @GetMapping({"", "/settings"})
    public String showProfileSettings(HttpSession session, Model model) {
        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        UserModel freshUser = userService.getById(currentUser.getId());
        return renderUnifiedProfilePage(freshUser, freshUser, session, model);
    }

    // 1b. View Any User's Profile using the Same Unified Profile Page (/profile/{userId})
    @GetMapping("/{userId}")
    public String showUserProfileById(
            @PathVariable("userId") String userId,
            HttpSession session,
            javax.servlet.http.HttpServletResponse response,
            Model model) throws Exception {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser != null && currentUser.getId().equals(userId)) {
            return "redirect:/profile/settings";
        }
        try {
            UserModel targetUser = userService.getById(userId);
            if (targetUser == null) {
                response.sendError(javax.servlet.http.HttpServletResponse.SC_NOT_FOUND);
                return null;
            }
            return renderUnifiedProfilePage(targetUser, currentUser, session, model);
        } catch (RuntimeException e) {
            response.sendError(javax.servlet.http.HttpServletResponse.SC_NOT_FOUND);
            return null;
        }
    }

    // 2. Update Individual Profile Field via Popup Modal (Name, Email, Bio, or Photo one by one)
    @PostMapping("/update")
    public String updateProfile(
            @RequestParam(value = "userName", required = false) String userName,
            @RequestParam(value = "email", required = false) String email,
            @RequestParam(value = "bio", required = false) String bio,
            @RequestParam(value = "photoFile", required = false) MultipartFile photoFile,
            @RequestParam(value = "profilePhoto", required = false) String profilePhotoUrl,
            @RequestParam(value = "coverFile", required = false) MultipartFile coverFile,
            @RequestParam(value = "removeCoverPhoto", defaultValue = "false") boolean removeCoverPhoto,
            HttpServletRequest request,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }

        try {
            UserModel existing = userService.getById(currentUser.getId());

            String nextName = (userName != null) ? userName.trim() : existing.getUserName();
            if (nextName == null || nextName.length() < 4 || nextName.length() > 25) {
                throw new RuntimeException("Full Name / Username must be between 4 and 25 characters.");
            }

            String nextEmail = (email != null && !email.trim().isEmpty()) ? email.trim() : existing.getEmail();
            String nextBio = (bio != null) ? bio.trim() : existing.getBio();

            ChangeProfileModel profileModel = new ChangeProfileModel();
            profileModel.setUserName(nextName);
            profileModel.setEmail(nextEmail);
            profileModel.setBio(nextBio);

            if (photoFile != null && !photoFile.isEmpty()) {
                String contentType = photoFile.getContentType();
                if (contentType == null || !contentType.startsWith("image/")) {
                    throw new RuntimeException("Please upload a valid image file (PNG, JPG, GIF, WEBP) for your profile photo.");
                }
                UploadedFileInfo info = FileUploadUtil.saveFile(photoFile, request);
                if (info != null) {
                    profileModel.setProfilePhoto(info.getFileUrl());
                }
            } else if (profilePhotoUrl != null && !profilePhotoUrl.trim().isEmpty()) {
                profileModel.setProfilePhoto(profilePhotoUrl.trim());
            }

            if (removeCoverPhoto) {
                profileModel.setRemoveCoverPhoto(true);
            } else if (coverFile != null && !coverFile.isEmpty()) {
                String coverContentType = coverFile.getContentType();
                if (coverContentType == null || !coverContentType.startsWith("image/")) {
                    throw new RuntimeException("Please upload a valid image file (PNG, JPG, GIF, WEBP) for your profile background.");
                }
                UploadedFileInfo coverInfo = FileUploadUtil.saveFile(coverFile, request);
                if (coverInfo != null) {
                    profileModel.setCoverPhoto(coverInfo.getFileUrl());
                }
            }

            userService.updateProfile(currentUser.getId(), profileModel);
            UserModel updatedUser = userService.getById(currentUser.getId());
            session.setAttribute("currentUser", updatedUser);
            redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/profile/settings";
    }

    // 2b. Toggle Certificate Public / Private Visibility
    @PostMapping("/certificates/{memberId}/visibility")
    public String toggleCertificateVisibility(
            @PathVariable("memberId") String memberId,
            @RequestParam("isPublic") boolean isPublic,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            classroomService.toggleCertificateVisibility(memberId, currentUser.getId(), isPublic);
            redirectAttributes.addFlashAttribute("successMessage",
                    isPublic ? "Certificate is now Public and visible on your profile."
                             : "Certificate is now Private and hidden from other users.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/profile/settings";
    }

    // 3. Direct Change Password (No Email OTP required when user knows their current password)
    @PostMapping("/change-password")
    public String changePasswordDirectly(
            @RequestParam("oldPassword") String oldPassword,
            @RequestParam("newPassword") String newPassword,
            @RequestParam("confirmPassword") String confirmPassword,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }

        try {
            if (newPassword == null || newPassword.length() < 8 || newPassword.length() > 25) {
                throw new RuntimeException("New password must be between 8 and 25 characters.");
            }
            if (!newPassword.equals(confirmPassword)) {
                throw new RuntimeException("New password and confirm password do not match!");
            }

            ChangePasswordModel passwordModel = new ChangePasswordModel();
            passwordModel.setId(currentUser.getId());
            passwordModel.setOldPassword(oldPassword);
            passwordModel.setNewPassword(newPassword);
            passwordModel.setConfirmPassword(confirmPassword);

            userService.changePassword(passwordModel);
            redirectAttributes.addFlashAttribute("successMessage", "Your password has been updated!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/profile/settings";
    }

    // 4. Forgot Password from Change Password Modal -> Sends Reset OTP to user's email
    @PostMapping("/forgot-password-otp")
    public String triggerForgotPasswordFromSettings(
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }

        try {
            otpService.initiateForgotPasswordOtp(currentUser.getEmail());
            session.setAttribute("pendingOtpEmail", currentUser.getEmail());
            return "redirect:/auth/verify-otp?purpose=FORGOT_PASSWORD";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/profile/settings";
        }
    }

}

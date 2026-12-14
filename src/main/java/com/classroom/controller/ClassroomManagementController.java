package com.classroom.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.classroom.config.FileUploadUtil;
import com.classroom.config.FileUploadUtil.UploadedFileInfo;
import com.classroom.model.AssignmentModel;
import com.classroom.model.ClassroomMaterialModel;
import com.classroom.model.ClassroomMemberModel;
import com.classroom.model.ClassroomModel;
import com.classroom.model.ClassroomRole;
import com.classroom.model.ClassworkItemModel;
import com.classroom.model.CommentTargetType;
import com.classroom.model.PostModel;
import com.classroom.model.PostStatus;
import com.classroom.model.PostVisibility;
import com.classroom.model.StreamFeedItemModel;
import com.classroom.model.StudentRankModel;
import com.classroom.model.UserModel;
import com.classroom.service.AssignmentService;
import com.classroom.service.ClassroomService;
import com.classroom.service.SupportService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ClassroomManagementController {

    private final ClassroomService classroomService;
    private final AssignmentService assignmentService;
    private final SupportService supportService;
    private final ClassroomViewHelper viewHelper;


    // 2. My Classrooms Dashboard (Main Page after Login!)
    @GetMapping("/classrooms/my")
    public String showMyClassrooms(HttpSession session, Model model) {
        viewHelper.populateSidebarClassrooms(session, model);
        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser != null) {
            String uid = currentUser.getId();
            model.addAttribute("pendingGradingCount", assignmentService.getPendingGradingCount(uid));
            model.addAttribute("enrolledAssignmentsCount", assignmentService.getEnrolledActiveAssignmentCount(uid));
            model.addAttribute("myEnrollmentRequests", supportService.getStudentPaymentRequests(uid));
            model.addAttribute("myCertificates", classroomService.getCompletedCertificatesByUser(uid));
            int archivedTotal = classroomService.getArchivedClassrooms(uid).size()
                    + assignmentService.getArchivedPosts(uid).size()
                    + assignmentService.getArchivedAssignments(uid).size();
            model.addAttribute("archivedTotalCount", archivedTotal);
        }
        return "classroom/my-classrooms";
    }
    // 3. Create New Classroom Form
    @GetMapping("/classrooms/create")
    public String showCreateClassroom(HttpSession session, Model model) {
        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        viewHelper.populateSidebarClassrooms(session, model);
        ClassroomModel cm = new ClassroomModel();
        cm.setClassCode(classroomService.generateNewClassCode());
        model.addAttribute("classroomModel", cm);
        model.addAttribute("categories", supportService.getCategories());
        return "classroom/create-classroom";
    }
    // 4. Process Create Classroom -> Redirect to Teacher Workspace
    @PostMapping("/classrooms/create")
    public String processCreateClassroom(
            @ModelAttribute("classroomModel") ClassroomModel classroomModel,
            @RequestParam(value = "coverFile", required = false) MultipartFile coverFile,
            @RequestParam(value = "enrollDeadlineStr", required = false) String enrollDeadlineStr,
            @RequestParam(value = "action", defaultValue = "PUBLISH") String action,
            HttpServletRequest request,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        if (Boolean.TRUE.equals(classroomModel.getEnrollDurationEnabled())
                && enrollDeadlineStr != null && !enrollDeadlineStr.trim().isEmpty()) {
            try {
                LocalDateTime parsed = LocalDateTime.parse(enrollDeadlineStr.trim());
                if (parsed.isBefore(LocalDateTime.now())) {
                    classroomModel.setEnrollDeadline(null);
                    classroomModel.setEnrollDurationEnabled(false);
                } else {
                    classroomModel.setEnrollDeadline(parsed);
                }
            } catch (Exception ignored) {
                classroomModel.setEnrollDeadline(null);
                classroomModel.setEnrollDurationEnabled(false);
            }
        } else {
            classroomModel.setEnrollDeadline(null);
        }
        try {
            UploadedFileInfo coverInfo = FileUploadUtil.saveFile(coverFile, request);
            if (coverInfo != null) {
                classroomModel.setCoverPhoto(coverInfo.getFileUrl());
            }
            String newClassroomId = classroomService.createClassroom(classroomModel, currentUser.getId());
            if ("DRAFT".equalsIgnoreCase(action)) {
                classroomService.setClassroomArchived(newClassroomId, currentUser.getId(), true);
                redirectAttributes.addFlashAttribute("successMessage", "Classroom saved in Archive as a draft. Restore it whenever you're ready to publish.");
                return "redirect:/classrooms/archive";
            }
            return "redirect:/classrooms/" + newClassroomId + "/stream";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/classrooms/create";
        }
    }
    // 5. Join with Class Code Modal Page
    @GetMapping("/classrooms/join")
    public String showJoinClassroomModal(HttpSession session, Model model) {
        if (session.getAttribute("currentUser") == null) {
            return "redirect:/auth/login";
        }
        viewHelper.populateSidebarClassrooms(session, model);
        return "classroom/join-class-code-modal";
    }
    // 6. Process Join with Class Code -> Redirect to Student Workspace
    @PostMapping("/classrooms/join")
    public String processJoinClassroom(
            @RequestParam("classCode") String classCode,
            HttpSession session,
            Model model) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            ClassroomModel joined = classroomService.joinClassroomByCode(classCode, currentUser.getId());
            if (joined.getRole() == ClassroomRole.TEACHER) {
                return "redirect:/classrooms/" + joined.getId() + "/stream";
            }
            return "redirect:/classrooms/" + joined.getId() + "/student";
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().startsWith("PAYMENT_REQUIRED:")) {
                String cid = e.getMessage().substring("PAYMENT_REQUIRED:".length());
                return "redirect:/explore/classrooms/" + cid + "/checkout";
            }
            viewHelper.populateSidebarClassrooms(session, model);
            model.addAttribute("errorMessage", e.getMessage());
            return "classroom/join-class-code-modal";
        }
    }
    // 6b. Join via Hashed Invite Link (/classrooms/invite/{inviteHash}) — GET shows confirmation form
    @GetMapping("/classrooms/invite/{inviteHash}")
    public String joinClassroomByInviteLink(
            @PathVariable("inviteHash") String inviteHash,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        ClassroomModel target = classroomService.getClassroomByInviteHash(inviteHash);
        if (target == null || Boolean.TRUE.equals(target.getArchived())) {
            viewHelper.populateSidebarClassrooms(session, model);
            model.addAttribute("errorMessage",
                    "This invite link is invalid or has expired because the teacher changed the class code.");
            return "classroom/join-class-code-modal";
        }

        if (currentUser == null) {
            session.setAttribute("pendingInviteHash", inviteHash);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Log in or sign up to join \"" + target.getClassName() + "\" via invite link.");
            return "redirect:/auth/login";
        }

        ClassroomModel existing = classroomService.getClassroomMembership(target.getId(), currentUser.getId());
        if (existing != null) {
            if (existing.getRole() == ClassroomRole.TEACHER) {
                return "redirect:/classrooms/" + existing.getId() + "/stream";
            }
            return "redirect:/classrooms/" + existing.getId() + "/student";
        }

        if (("PAID".equalsIgnoreCase(target.getPricingType()) && target.getTuitionFee() != null && target.getTuitionFee() > 0)
                || Boolean.TRUE.equals(target.getRequirementEnabled())) {
            return "redirect:/explore/classrooms/" + target.getId() + "/checkout";
        }

        viewHelper.populateSidebarClassrooms(session, model);
        model.addAttribute("targetClassroom", target);
        model.addAttribute("inviteHash", inviteHash);
        return "classroom/join-invite-confirm";
    }
    // 6c. Confirm Join via Hashed Invite Link (POST)
    @PostMapping("/classrooms/invite/{inviteHash}")
    public String confirmJoinClassroomByInviteLink(
            @PathVariable("inviteHash") String inviteHash,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            session.setAttribute("pendingInviteHash", inviteHash);
            return "redirect:/auth/login";
        }

        try {
            ClassroomModel joined = classroomService.joinClassroomByInviteHash(inviteHash, currentUser.getId());
            if (joined.getRole() == ClassroomRole.TEACHER) {
                return "redirect:/classrooms/" + joined.getId() + "/stream";
            }
            return "redirect:/classrooms/" + joined.getId() + "/student";
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().startsWith("PAYMENT_REQUIRED:")) {
                String cid = e.getMessage().substring("PAYMENT_REQUIRED:".length());
                return "redirect:/explore/classrooms/" + cid + "/checkout";
            }
            ClassroomModel target = classroomService.getClassroomByInviteHash(inviteHash);
            viewHelper.populateSidebarClassrooms(session, model);
            model.addAttribute("errorMessage", e.getMessage());
            if (target != null && !Boolean.TRUE.equals(target.getArchived())) {
                model.addAttribute("targetClassroom", target);
                model.addAttribute("inviteHash", inviteHash);
                return "classroom/join-invite-confirm";
            }
            return "classroom/join-class-code-modal";
        }
    }
    // 8. Reset / Change Class Code (Teacher only - invalidates leaked code immediately)
    @PostMapping("/classrooms/{id}/regenerate-code")
    public String regenerateClassCode(
            @PathVariable("id") String id,
            @RequestParam(value = "newCode", required = false) String newCode,
            @RequestParam(value = "redirect", required = false) String redirect,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            classroomService.regenerateOrChangeClassCode(id, currentUser.getId(), newCode);
            redirectAttributes.addFlashAttribute("successMessage", "Class code updated successfully!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        if ("settings".equals(redirect)) {
            return "redirect:/classrooms/" + id + "/settings";
        }
        if ("people".equals(redirect)) {
            return "redirect:/classrooms/" + id + "/people";
        }
        return "redirect:/classrooms/" + id + "/materials";
    }
    @GetMapping("/classrooms/{id}/leaderboard")
    public String showClassroomLeaderboardView(
            @PathVariable("id") String id,
            HttpSession session,
            Model model) {

        viewHelper.populateSidebarClassrooms(session, model);
        model.addAttribute("activeTab", "leaderboard");
        if (!"demo".equals(id)) {
            UserModel currentUser = (UserModel) session.getAttribute("currentUser");
            String uid = currentUser != null ? currentUser.getId() : null;
            viewHelper.populateClassroomHeroStats(id, session, model);

            @SuppressWarnings("unchecked")
            List<ClassroomMemberModel> members = (List<ClassroomMemberModel>) model.getAttribute("members");
            if (uid != null && members != null) {
                for (ClassroomMemberModel m : members) {
                    if (uid.equals(m.getUserId())) {
                        model.addAttribute("myMembership", m);
                        break;
                    }
                }
            }

            List<StudentRankModel> ranks = assignmentService.getClassroomLeaderboard(id);
            model.addAttribute("studentRanks", ranks);
            Object asgCount = model.getAttribute("assignmentsCount");
            model.addAttribute("totalAssignments", asgCount != null ? asgCount : 0);

            long totalCohortPoints = 0;
            long totalGradedCount = 0;
            for (StudentRankModel sr : ranks) {
                totalCohortPoints += sr.getTotalScore();
                totalGradedCount += sr.getGradedCount();
                if (uid != null && uid.equals(sr.getStudentId())) {
                    model.addAttribute("myRank", sr);
                }
            }
            model.addAttribute("totalCohortPoints", totalCohortPoints);
            model.addAttribute("totalGradedCount", totalGradedCount);
        }
        return "classroom/classroom-leaderboard-reviews";
    }
    // 12b. Classroom People (Teachers & Enrolled Students Directory + Member Management)
    @GetMapping("/classrooms/{id}/people")
    public String showClassroomPeopleView(
            @PathVariable("id") String id,
            HttpSession session,
            Model model) {

        viewHelper.populateSidebarClassrooms(session, model);
        model.addAttribute("activeTab", "people");
        if (!"demo".equals(id)) {
            viewHelper.populateClassroomHeroStats(id, session, model);
            @SuppressWarnings("unchecked")
            List<ClassroomMemberModel> members = (List<ClassroomMemberModel>) model.getAttribute("members");
            List<ClassroomMemberModel> teachers = new ArrayList<>();
            List<ClassroomMemberModel> students = new ArrayList<>();
            if (members != null) {
                for (ClassroomMemberModel m : members) {
                    if (m.getRole() == ClassroomRole.TEACHER) {
                        teachers.add(m);
                    } else {
                        students.add(m);
                    }
                }
            }
            model.addAttribute("teachers", teachers);
            model.addAttribute("students", students);
            model.addAttribute("enrollmentRequests", supportService.getClassroomEnrollmentRequests(id));
        }
        return "classroom/classroom-people";
    }
    @PostMapping("/classrooms/{id}/leave")
    public String leaveClassroom(
            @PathVariable("id") String id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            classroomService.leaveClassroom(id, currentUser.getId());
            redirectAttributes.addFlashAttribute("successMessage", "You have left the classroom.");
            return "redirect:/classrooms/my";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/classrooms/" + id + "/student";
        }
    }
    @PostMapping("/classrooms/{id}/people/{memberId}/remove")
    public String removeClassroomMember(
            @PathVariable("id") String id,
            @PathVariable("memberId") String memberId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            classroomService.removeMemberFromClassroom(id, currentUser.getId(), memberId);
            redirectAttributes.addFlashAttribute("successMessage", "Member removed from classroom.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/classrooms/" + id + "/people";
    }
    @PostMapping("/classrooms/{id}/people/{memberId}/promote")
    public String promoteSingleStudentToTeacher(
            @PathVariable("id") String id,
            @PathVariable("memberId") String memberId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            List<String> ids = new ArrayList<>();
            ids.add(memberId);
            classroomService.promoteStudentsToTeachers(id, currentUser.getId(), ids);
            redirectAttributes.addFlashAttribute("successMessage", "Promoted student to Teacher!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/classrooms/" + id + "/people";
    }
    @PostMapping("/classrooms/{id}/people/{memberId}/revoke")
    public String revokeTeacherRole(
            @PathVariable("id") String id,
            @PathVariable("memberId") String memberId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            classroomService.revokeTeacherRole(id, currentUser.getId(), memberId);
            redirectAttributes.addFlashAttribute("successMessage", "Revoked Teacher role — member is now a Student.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/classrooms/" + id + "/people";
    }
    @PostMapping("/classrooms/{id}/people/promote")
    public String promoteMultipleStudentsToTeachers(
            @PathVariable("id") String id,
            @RequestParam(value = "memberIds", required = false) List<String> memberIds,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        if (memberIds != null && !memberIds.isEmpty()) {
            try {
                classroomService.promoteStudentsToTeachers(id, currentUser.getId(), memberIds);
                redirectAttributes.addFlashAttribute("successMessage", "Promoted " + memberIds.size() + " student(s) to Teacher!");
            } catch (RuntimeException e) {
                redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            }
        }
        return "redirect:/classrooms/" + id + "/people";
    }
    @PostMapping("/classrooms/{id}/people/{memberId}/complete")
    public String markSingleStudentCompleted(
            @PathVariable("id") String id,
            @PathVariable("memberId") String memberId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            List<String> ids = new ArrayList<>();
            ids.add(memberId);
            classroomService.markStudentsCompleted(id, currentUser.getId(), ids);
            redirectAttributes.addFlashAttribute("successMessage", "Marked student as completed and awarded badge & certificate!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/classrooms/" + id + "/people";
    }
    @PostMapping("/classrooms/{id}/people/complete")
    public String markMultipleStudentsCompleted(
            @PathVariable("id") String id,
            @RequestParam(value = "memberIds", required = false) List<String> memberIds,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            if (memberIds != null && !memberIds.isEmpty()) {
                classroomService.markStudentsCompleted(id, currentUser.getId(), memberIds);
                redirectAttributes.addFlashAttribute("successMessage", "Awarded completion badges & certificates to " + memberIds.size() + " student(s)!");
            }
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/classrooms/" + id + "/people";
    }
    @PostMapping("/classrooms/{id}/people/requests/{requestId}/review")
    public String reviewStudentRequirementRequest(
            @PathVariable("id") String id,
            @PathVariable("requestId") String requestId,
            @RequestParam("action") String action,
            @RequestParam(value = "rejectReason", required = false) String rejectReason,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            boolean approve = "APPROVE".equalsIgnoreCase(action);
            supportService.reviewRequirementRequest(requestId, currentUser.getId(), approve, rejectReason);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    approve ? "Requirement approved! (Paid enrollments now unlock for Admin payment confirmation)."
                            : "Requirement rejected. If the student submitted payment, a refund request has been triggered.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/classrooms/" + id + "/people";
    }
    @GetMapping("/certificates/{certificateCode}")
    public String showCertificatePage(
            @PathVariable("certificateCode") String certificateCode,
            HttpSession session,
            HttpServletResponse response,
            Model model) throws Exception {

        viewHelper.populateSidebarClassrooms(session, model);
        ClassroomMemberModel cert = classroomService.getCertificateByCode(certificateCode);
        if (cert == null || !Boolean.TRUE.equals(cert.getCompleted())) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return null;
        }
        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        boolean isPublic = cert.getCertificatePublic() == null || Boolean.TRUE.equals(cert.getCertificatePublic());
        boolean isOwnerOrAdmin = currentUser != null && (currentUser.getId().equals(cert.getUserId())
                || currentUser.getRole() == com.classroom.model.Role.ADMIN);
        if (!isPublic && !isOwnerOrAdmin) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return null;
        }
        model.addAttribute("certificate", cert);
        return "classroom/certificate-view";
    }
    // 12c. Classroom Settings (Update Name, Description, Class Code & Archive)
    @GetMapping("/classrooms/{id}/settings")
    public String showClassroomSettingsView(
            @PathVariable("id") String id,
            HttpSession session,
            Model model) {

        viewHelper.populateSidebarClassrooms(session, model);
        if (!"demo".equals(id)) {
            viewHelper.populateClassroomHeroStats(id, session, model);
        }
        model.addAttribute("categories", supportService.getCategories());
        return "classroom/classroom-settings";
    }
    @PostMapping("/classrooms/{id}/settings")
    public String updateClassroomSettings(
            @PathVariable("id") String id,
            @RequestParam("className") String className,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "visibility", required = false) String visibility,
            @RequestParam(value = "pricingType", defaultValue = "FREE") String pricingType,
            @RequestParam(value = "tuitionFee", required = false) Long tuitionFee,
            @RequestParam(value = "requirementEnabled", defaultValue = "false") Boolean requirementEnabled,
            @RequestParam(value = "requirementDescription", required = false) String requirementDescription,
            @RequestParam(value = "enrollLimitEnabled", defaultValue = "false") Boolean enrollLimitEnabled,
            @RequestParam(value = "maxStudents", required = false) Integer maxStudents,
            @RequestParam(value = "enrollDurationEnabled", defaultValue = "false") Boolean enrollDurationEnabled,
            @RequestParam(value = "enrollDeadlineStr", required = false) String enrollDeadlineStr,
            @RequestParam(value = "coverFile", required = false) MultipartFile coverFile,
            @RequestParam(value = "removeCoverPhoto", defaultValue = "false") boolean removeCoverPhoto,
            HttpServletRequest request,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        LocalDateTime parsedDeadline = null;
        if (Boolean.TRUE.equals(enrollDurationEnabled) && enrollDeadlineStr != null && !enrollDeadlineStr.trim().isEmpty()) {
            try {
                LocalDateTime candidate = LocalDateTime.parse(enrollDeadlineStr.trim());
                if (candidate.isAfter(LocalDateTime.now())) {
                    parsedDeadline = candidate;
                }
            } catch (Exception ignored) {
                parsedDeadline = null;
            }
        }
        try {
            UploadedFileInfo coverInfo = FileUploadUtil.saveFile(coverFile, request);
            String coverPhotoUrl = coverInfo != null ? coverInfo.getFileUrl() : null;
            classroomService.updateClassroomDetails(
                    id, currentUser.getId(), className, description, category, visibility, pricingType, tuitionFee, coverPhotoUrl, removeCoverPhoto,
                    requirementEnabled, requirementDescription, enrollLimitEnabled, maxStudents, enrollDurationEnabled, parsedDeadline);
            redirectAttributes.addFlashAttribute("successMessage", "Classroom settings saved!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/classrooms/" + id + "/settings";
    }
    // 16. Archive & Restore Classroom
    @PostMapping("/classrooms/{id}/archive")
    public String archiveClassroom(
            @PathVariable("id") String id,
            HttpSession session) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        classroomService.setClassroomArchived(id, currentUser.getId(), true);
        return "redirect:/classrooms/my";
    }
    @PostMapping("/classrooms/{id}/restore")
    public String restoreClassroom(
            @PathVariable("id") String id,
            HttpSession session) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        classroomService.setClassroomArchived(id, currentUser.getId(), false);
        return "redirect:/classrooms/archive";
    }
    // 17. Sidebar Archive Page (Archived Classrooms, Posts & Assignments)
    @GetMapping("/classrooms/archive")
    public String showArchivePage(HttpSession session, Model model) {
        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        viewHelper.populateSidebarClassrooms(session, model);
        model.addAttribute("archivedClassrooms", classroomService.getArchivedClassrooms(currentUser.getId()));
        model.addAttribute("archivedPosts", assignmentService.getArchivedPosts(currentUser.getId()));
        model.addAttribute("archivedAssignments", assignmentService.getArchivedAssignments(currentUser.getId()));
        return "classroom/archive";
    }
}

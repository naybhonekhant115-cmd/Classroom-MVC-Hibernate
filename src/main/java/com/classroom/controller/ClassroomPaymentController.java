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
public class ClassroomPaymentController {

    private final ClassroomService classroomService;
    private final AssignmentService assignmentService;
    private final SupportService supportService;
    private final ClassroomViewHelper viewHelper;


    // 1. Root & Explore Page (Supports search ?q=...)
    @GetMapping({"/", "/explore"})
    public String showExplorePage(
            @RequestParam(value = "q", required = false) String query,
            HttpSession session,
            Model model) {

        viewHelper.populateSidebarClassrooms(session, model);
        List<ClassroomModel> publicClassrooms = classroomService.searchPublicClassrooms(query);
        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser != null) {
            Map<String, ClassroomRole> myRoles = new LinkedHashMap<>();
            @SuppressWarnings("unchecked")
            List<ClassroomModel> enrolledList = (List<ClassroomModel>) model.getAttribute("enrolledClassrooms");
            if (enrolledList != null) {
                for (ClassroomModel sc : enrolledList) {
                    myRoles.put(sc.getId(), ClassroomRole.STUDENT);
                }
            }
            @SuppressWarnings("unchecked")
            List<ClassroomModel> teachingList = (List<ClassroomModel>) model.getAttribute("teachingClassrooms");
            if (teachingList != null) {
                for (ClassroomModel tc : teachingList) {
                    myRoles.put(tc.getId(), ClassroomRole.TEACHER);
                }
            }
            for (ClassroomModel cls : publicClassrooms) {
                ClassroomRole role = myRoles.get(cls.getId());
                if (role != null) {
                    cls.setRole(role);
                } else if (cls.getOwnerId() != null && cls.getOwnerId().equals(currentUser.getId())) {
                    cls.setRole(ClassroomRole.TEACHER);
                }
            }
        }
        model.addAttribute("publicClassrooms", publicClassrooms);
        model.addAttribute("categories", supportService.getCategories());
        model.addAttribute("trendingPosts", assignmentService.getPublicCommunityPosts(null));
        return "explore/explore-classrooms";
    }
    // 1b. Public Classroom Overview & Direct Enrollment (/explore/classrooms/{id})
    @GetMapping("/explore/classrooms/{id}")
    public String showPublicClassroomOverview(
            @PathVariable("id") String id,
            HttpSession session,
            HttpServletResponse response,
            Model model) throws Exception {

        viewHelper.populateSidebarClassrooms(session, model);
        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        String uid = currentUser != null ? currentUser.getId() : null;
        ClassroomModel classroom = classroomService.getPublicClassroomOverview(id, uid);
        if (classroom == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return null;
        }
        model.addAttribute("classroom", classroom);
        model.addAttribute("classroomReviews", classroomService.getClassroomReviews(id));
        model.addAttribute("materialsCount", assignmentService.getClassroomMaterials(id).size());
        model.addAttribute("assignmentsCount", assignmentService.getAssignmentsByClassroom(id).size());
        model.addAttribute("postsCount", assignmentService.getClassroomPosts(id).size());
        if (uid != null) {
            model.addAttribute("latestPaymentRequest", supportService.getLatestPaymentRequest(id, uid));
            for (ClassroomMemberModel m : classroomService.getClassroomMembers(id)) {
                if (uid.equals(m.getUserId())) {
                    model.addAttribute("myMembership", m);
                    break;
                }
            }
        }
        return "explore/public-classroom-overview";
    }
    @PostMapping("/classrooms/{id}/review")
    public String submitClassroomReview(
            @PathVariable("id") String id,
            @RequestParam("rating") Integer rating,
            @RequestParam(value = "feedback", required = false) String feedback,
            @RequestParam(value = "redirectTo", defaultValue = "student") String redirectTo,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            classroomService.submitClassroomReview(id, currentUser.getId(), rating, feedback);
            redirectAttributes.addFlashAttribute("successMessage", "Thank you! Your rating (" + rating + " ★) and feedback have been saved.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        if ("overview".equalsIgnoreCase(redirectTo)) {
            return "redirect:/explore/classrooms/" + id;
        }
        if ("leaderboard".equalsIgnoreCase(redirectTo)) {
            return "redirect:/classrooms/" + id + "/leaderboard";
        }
        return "redirect:/classrooms/" + id + "/student";
    }
    @PostMapping("/explore/classrooms/{id}/enroll")
    public String enrollInPublicClassroom(
            @PathVariable("id") String id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            redirectAttributes.addFlashAttribute("successMessage", "Please log in or sign up to enroll in this classroom.");
            return "redirect:/auth/login";
        }
        try {
            ClassroomModel enrolled = classroomService.enrollInPublicClassroom(id, currentUser.getId());
            if (enrolled.getRole() == ClassroomRole.TEACHER) {
                return "redirect:/classrooms/" + id + "/stream";
            }
            return "redirect:/classrooms/" + id + "/student";
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().startsWith("PAYMENT_REQUIRED:")) {
                return "redirect:/explore/classrooms/" + id + "/checkout";
            }
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/explore/classrooms/" + id;
        }
    }
    // 1c. Paid Classroom Checkout & Payment Confirmation (MMK)
    @GetMapping("/explore/classrooms/{id}/checkout")
    public String showPaidClassroomCheckout(
            @PathVariable("id") String id,
            HttpSession session,
            HttpServletResponse response,
            RedirectAttributes redirectAttributes,
            Model model) throws Exception {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            redirectAttributes.addFlashAttribute("successMessage", "Please log in or sign up to complete enrollment and payment.");
            return "redirect:/auth/login";
        }
        viewHelper.populateSidebarClassrooms(session, model);
        ClassroomModel classroom = classroomService.getClassroomForCheckout(id, currentUser.getId());
        if (classroom == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return null;
        }
        if (classroom.getRole() == ClassroomRole.TEACHER) {
            return "redirect:/classrooms/" + id + "/stream";
        }
        if (classroom.getRole() == ClassroomRole.STUDENT) {
            return "redirect:/classrooms/" + id + "/student";
        }
        if (!("PAID".equalsIgnoreCase(classroom.getPricingType()) && classroom.getTuitionFee() != null && classroom.getTuitionFee() > 0)
                && !Boolean.TRUE.equals(classroom.getRequirementEnabled())) {
            ClassroomModel enrolled = classroomService.enrollInPublicClassroom(id, currentUser.getId());
            return "redirect:/classrooms/" + enrolled.getId() + "/student";
        }
        model.addAttribute("classroom", classroom);
        model.addAttribute("materialsCount", assignmentService.getClassroomMaterials(id).size());
        model.addAttribute("assignmentsCount", assignmentService.getAssignmentsByClassroom(id).size());
        model.addAttribute("postsCount", assignmentService.getClassroomPosts(id).size());
        model.addAttribute("latestPaymentRequest", supportService.getLatestPaymentRequest(id, currentUser.getId()));
        return "explore/paid-classroom-enrollment";
    }
    @PostMapping({"/explore/classrooms/{id}/checkout", "/classrooms/enroll"})
    public String processPaidClassroomCheckout(
            @PathVariable(value = "id", required = false) String pathId,
            @RequestParam(value = "classroomId", required = false) String paramClassroomId,
            @RequestParam(value = "paymentMethod", defaultValue = "KBZPAY") String paymentMethod,
            @RequestParam(value = "walletAccountName", required = false) String walletAccountName,
            @RequestParam(value = "paymentReference", required = false) String paymentReference,
            @RequestParam(value = "cardholderName", required = false) String cardholderName,
            @RequestParam(value = "cardNumber", required = false) String cardNumber,
            @RequestParam(value = "requirementProofText", required = false) String requirementProofText,
            @RequestParam(value = "requirementFile", required = false) MultipartFile requirementFile,
            HttpServletRequest request,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            redirectAttributes.addFlashAttribute("successMessage", "Please log in or sign up to complete enrollment.");
            return "redirect:/auth/login";
        }
        String cid = (pathId != null && !pathId.isEmpty()) ? pathId : paramClassroomId;
        if (cid == null || cid.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid classroom selected for enrollment.");
            return "redirect:/explore";
        }
        String accountName = (walletAccountName != null && !walletAccountName.trim().isEmpty())
                ? walletAccountName.trim()
                : (cardholderName != null ? cardholderName.trim() : currentUser.getUserName());
        String lastSix = (paymentReference != null && !paymentReference.trim().isEmpty())
                ? paymentReference.trim()
                : "";
        if (lastSix.isEmpty() && cardNumber != null) {
            String digits = cardNumber.replaceAll("[^0-9]", "");
            lastSix = digits.length() >= 6 ? digits.substring(digits.length() - 6) : digits;
        }
        try {
            UploadedFileInfo reqFileInfo = FileUploadUtil.saveFile(requirementFile, request);
            supportService.submitClassroomPaymentRequest(
                    cid,
                    currentUser.getId(),
                    paymentMethod,
                    accountName,
                    lastSix,
                    requirementProofText,
                    reqFileInfo != null ? reqFileInfo.getFileName() : null,
                    reqFileInfo != null ? reqFileInfo.getFileUrl() : null);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Enrollment application submitted! Track your requirement and payment status in My Classrooms.");
            return "redirect:/classrooms/my";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/explore/classrooms/" + cid;
        }
    }
    @PostMapping("/classrooms/requests/{requestId}/refund-info")
    public String submitStudentRefundInfo(
            @PathVariable("requestId") String requestId,
            @RequestParam("refundAccountInfo") String refundAccountInfo,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            supportService.submitRefundPaymentInfo(requestId, currentUser.getId(), refundAccountInfo);
            redirectAttributes.addFlashAttribute("successMessage", "Refund payment details submitted to Admin for refund processing.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/classrooms/my";
    }
}

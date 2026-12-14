package com.classroom.controller;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.classroom.config.FileUploadUtil;
import com.classroom.config.FileUploadUtil.UploadedFileInfo;
import com.classroom.model.AssignmentModel;
import com.classroom.model.AssignmentSubmissionModel;
import com.classroom.model.ClassroomMaterialModel;
import com.classroom.model.ClassroomModel;
import com.classroom.model.ClassroomRole;
import com.classroom.model.ClassworkItemModel;
import com.classroom.model.ClassworkResponseModel;
import com.classroom.model.NotificationModel;
import com.classroom.model.PaymentRequestModel;
import com.classroom.model.PostModel;
import com.classroom.model.Role;
import com.classroom.model.TaxonomyRequestModel;
import com.classroom.model.ToDoItemModel;
import com.classroom.model.ToReviewItemModel;
import com.classroom.model.UserModel;
import com.classroom.model.WithdrawalRequestModel;
import com.classroom.service.AssignmentService;
import com.classroom.service.ClassroomService;
import com.classroom.service.SupportService;
import com.classroom.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ControlHubController {

    private final UserService userService;
    private final ClassroomService classroomService;
    private final SupportService supportService;
    private final AssignmentService assignmentService;

    private void populateSidebarClassrooms(HttpSession session, Model model) {
        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser != null) {
            List<ClassroomModel> teaching = classroomService.getUserClassroomsByRole(currentUser.getId(), ClassroomRole.TEACHER);
            List<ClassroomModel> enrolled = classroomService.getUserClassroomsByRole(currentUser.getId(), ClassroomRole.STUDENT);
            model.addAttribute("teachingClassrooms", teaching);
            model.addAttribute("enrolledClassrooms", enrolled);
            model.addAttribute("teachingCount", teaching.size());
            model.addAttribute("enrolledCount", enrolled.size());
        }
    }

    // =========================================================================
    // 1. ADMIN DASHBOARD (/control-hub — no /admin/ in URL for security)
    // =========================================================================

    @GetMapping("/control-hub")
    public String showControlHub(
            @RequestParam(value = "tab", defaultValue = "users") String tab,
            @RequestParam(value = "threadUserId", required = false) String threadUserId,
            HttpSession session,
            Model model) {

        populateSidebarClassrooms(session, model);
        List<UserModel> allUsers = userService.getAllUsers();
        List<ClassroomModel> allClassrooms = supportService.getAllClassroomsForAdmin();
        List<TaxonomyRequestModel> allRequests = supportService.getAllTaxonomyRequests();
        List<PaymentRequestModel> allPayments = supportService.getAllPaymentRequests();
        List<WithdrawalRequestModel> allWithdrawals = supportService.getAllWithdrawals();

        long bannedUsersCount = 0;
        for (UserModel u : allUsers) {
            if (Boolean.TRUE.equals(u.getBanned())) {
                bannedUsersCount++;
            }
        }
        long bannedClassroomsCount = 0;
        for (ClassroomModel c : allClassrooms) {
            if (Boolean.TRUE.equals(c.getBanned())) {
                bannedClassroomsCount++;
            }
        }
        long pendingRequestsCount = 0;
        for (TaxonomyRequestModel r : allRequests) {
            if ("PENDING".equalsIgnoreCase(r.getStatus())) {
                pendingRequestsCount++;
            }
        }
        long pendingPaymentsCount = 0;
        long totalEnrollmentCommission = 0;
        for (PaymentRequestModel p : allPayments) {
            if ("PENDING".equalsIgnoreCase(p.getStatus())) {
                pendingPaymentsCount++;
            }
            if ("CONFIRMED".equalsIgnoreCase(p.getStatus()) && p.getAdminCommissionAmount() != null) {
                totalEnrollmentCommission += p.getAdminCommissionAmount();
            }
        }
        long pendingWithdrawalsCount = 0;
        long totalWithdrawalFees = 0;
        for (WithdrawalRequestModel w : allWithdrawals) {
            if ("PENDING".equalsIgnoreCase(w.getStatus())) {
                pendingWithdrawalsCount++;
            }
            if ("COMPLETED".equalsIgnoreCase(w.getStatus()) && w.getTransactionFee() != null) {
                totalWithdrawalFees += w.getTransactionFee();
            }
        }
        long totalAdminCommission = totalEnrollmentCommission + totalWithdrawalFees;
        List<PostModel> reportedPosts = assignmentService.getReportedPostsForAdmin();
        List<PostModel> criticalReportedPosts = new ArrayList<>();
        for (PostModel rp : reportedPosts) {
            if (rp.getReportCount() >= 10) {
                criticalReportedPosts.add(rp);
            }
        }

        List<UserModel> threadUsers = supportService.getSupportThreadUsers();
        // Also allow admin to start/open a chat thread with any non-admin user
        String activeThreadId = threadUserId;
        if ((activeThreadId == null || activeThreadId.isEmpty()) && !threadUsers.isEmpty()) {
            activeThreadId = threadUsers.get(0).getId();
        }
        if (activeThreadId != null && !activeThreadId.isEmpty()) {
            try {
                model.addAttribute("activeThreadUser", userService.getById(activeThreadId));
                model.addAttribute("threadMessages", supportService.getMessagesForThread(activeThreadId));
            } catch (RuntimeException ignored) {
            }
        }

        model.addAttribute("activeTab", tab);
        model.addAttribute("allUsers", allUsers);
        model.addAttribute("allClassrooms", allClassrooms);
        model.addAttribute("categories", supportService.getCategories());
        model.addAttribute("tags", supportService.getTags());
        model.addAttribute("taxonomyRequests", allRequests);
        model.addAttribute("paymentRequests", allPayments);
        model.addAttribute("allWithdrawals", allWithdrawals);
        model.addAttribute("pendingWithdrawalsCount", pendingWithdrawalsCount);
        model.addAttribute("totalAdminCommission", totalAdminCommission);
        model.addAttribute("threadUsers", threadUsers);
        model.addAttribute("bannedUsersCount", bannedUsersCount);
        model.addAttribute("bannedClassroomsCount", bannedClassroomsCount);
        model.addAttribute("pendingRequestsCount", pendingRequestsCount);
        model.addAttribute("pendingPaymentsCount", pendingPaymentsCount);
        model.addAttribute("reportedPosts", reportedPosts);
        model.addAttribute("criticalReportedPosts", criticalReportedPosts);
        model.addAttribute("reportedPostsCount", reportedPosts.size());
        model.addAttribute("criticalReportsCount", criticalReportedPosts.size());
        return "admin/control-hub";
    }

    @PostMapping("/control-hub/reports/{postId}/dismiss")
    public String dismissPostReports(
            @PathVariable("postId") String postId,
            RedirectAttributes redirectAttributes) {
        try {
            assignmentService.dismissPostReports(postId);
            redirectAttributes.addFlashAttribute("successMessage", "Cleared reports for post.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/control-hub?tab=reports";
    }

    @PostMapping("/control-hub/reports/{postId}/delete")
    public String deleteReportedPost(
            @PathVariable("postId") String postId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser != null) {
            try {
                assignmentService.deletePost(postId, currentUser.getId());
                redirectAttributes.addFlashAttribute("successMessage", "Reported post has been permanently deleted.");
            } catch (RuntimeException e) {
                redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            }
        }
        return "redirect:/control-hub?tab=reports";
    }

    @PostMapping("/control-hub/payments/{paymentId}/confirm")
    public String confirmPayment(
            @PathVariable("paymentId") String paymentId,
            @RequestParam(value = "adminNote", required = false) String adminNote,
            RedirectAttributes redirectAttributes) {

        try {
            supportService.confirmPaymentRequest(paymentId, adminNote);
            redirectAttributes.addFlashAttribute("successMessage", "Payment confirmed! Student has been enrolled into the classroom.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/control-hub?tab=payments";
    }

    @PostMapping("/control-hub/withdrawals/{withdrawalId}/review")
    public String reviewWithdrawal(
            @PathVariable("withdrawalId") String withdrawalId,
            @RequestParam("approve") boolean approve,
            @RequestParam(value = "adminRemarks", required = false) String adminRemarks,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser != null) {
            try {
                supportService.reviewWithdrawalRequest(withdrawalId, currentUser.getId(), approve, adminRemarks);
                redirectAttributes.addFlashAttribute("successMessage",
                        approve ? "Withdrawal marked as COMPLETED & paid!" : "Withdrawal DECLINED and credit refunded to teacher.");
            } catch (RuntimeException e) {
                redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            }
        }
        return "redirect:/control-hub?tab=withdrawals";
    }

    @PostMapping("/control-hub/payments/{paymentId}/decline")
    public String declinePayment(
            @PathVariable("paymentId") String paymentId,
            @RequestParam("declineReason") String declineReason,
            @RequestParam(value = "adminNote", required = false) String adminNote,
            RedirectAttributes redirectAttributes) {
        try {
            supportService.declinePaymentRequest(paymentId, declineReason, adminNote);
            redirectAttributes.addFlashAttribute("successMessage", "Payment declined (" + declineReason + ").");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/control-hub?tab=payments";
    }

    @PostMapping("/control-hub/payments/{paymentId}/refund")
    public String markPaymentRefunded(
            @PathVariable("paymentId") String paymentId,
            @RequestParam(value = "adminNote", required = false) String adminNote,
            RedirectAttributes redirectAttributes) {
        try {
            supportService.markPaymentRefunded(paymentId, adminNote);
            redirectAttributes.addFlashAttribute("successMessage", "Marked student payment as REFUNDED.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/control-hub?tab=payments";
    }

    @PostMapping("/control-hub/users/{userId}/ban")
    public String banUser(
            @PathVariable("userId") String userId,
            @RequestParam("banReason") String banReason,
            @RequestParam(value = "customBanReason", required = false) String customBanReason,
            @RequestParam(value = "banMessage", required = false) String banMessage,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser != null && currentUser.getId().equals(userId)) {
            redirectAttributes.addFlashAttribute("errorMessage", "You cannot ban your own administrator account.");
            return "redirect:/control-hub?tab=users";
        }
        String effectiveReason = resolveBanReason(banReason, customBanReason);
        try {
            supportService.setUserBanStatus(userId, true, effectiveReason, banMessage);
            redirectAttributes.addFlashAttribute("successMessage", "User has been banned (" + effectiveReason + ").");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/control-hub?tab=users";
    }

    @PostMapping("/control-hub/users/{userId}/unban")
    public String unbanUser(
            @PathVariable("userId") String userId,
            RedirectAttributes redirectAttributes) {
        try {
            supportService.setUserBanStatus(userId, false, null, null);
            redirectAttributes.addFlashAttribute("successMessage", "User ban has been lifted.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/control-hub?tab=users";
    }

    @PostMapping("/control-hub/classrooms/{classroomId}/ban")
    public String banClassroom(
            @PathVariable("classroomId") String classroomId,
            @RequestParam("banReason") String banReason,
            @RequestParam(value = "customBanReason", required = false) String customBanReason,
            @RequestParam(value = "banMessage", required = false) String banMessage,
            RedirectAttributes redirectAttributes) {
        String effectiveReason = resolveBanReason(banReason, customBanReason);
        try {
            supportService.setClassroomBanStatus(classroomId, true, effectiveReason, banMessage);
            redirectAttributes.addFlashAttribute("successMessage", "Classroom has been banned (" + effectiveReason + ").");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/control-hub?tab=classrooms";
    }

    private String resolveBanReason(String banReason, String customBanReason) {
        if ("OTHER".equalsIgnoreCase(banReason) || banReason == null || banReason.trim().isEmpty()) {
            if (customBanReason != null && !customBanReason.trim().isEmpty()) {
                return customBanReason.trim();
            }
            return "Policy Violation";
        }
        return banReason.trim();
    }

    @PostMapping("/control-hub/classrooms/{classroomId}/unban")
    public String unbanClassroom(
            @PathVariable("classroomId") String classroomId,
            RedirectAttributes redirectAttributes) {
        try {
            supportService.setClassroomBanStatus(classroomId, false, null, null);
            redirectAttributes.addFlashAttribute("successMessage", "Classroom ban has been lifted.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/control-hub?tab=classrooms";
    }

    @PostMapping("/control-hub/taxonomy/create")
    public String createTaxonomy(
            @RequestParam("name") String name,
            @RequestParam("type") String type,
            RedirectAttributes redirectAttributes) {
        try {
            supportService.createTaxonomyItem(name, type);
            redirectAttributes.addFlashAttribute("successMessage", "Created new " + type.toLowerCase() + ": " + name);
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/control-hub?tab=taxonomy";
    }

    @PostMapping("/control-hub/taxonomy/{id}/delete")
    public String deleteTaxonomy(
            @PathVariable("id") String id,
            RedirectAttributes redirectAttributes) {
        try {
            supportService.deleteTaxonomyItem(id);
            redirectAttributes.addFlashAttribute("successMessage", "Removed item from directory.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/control-hub?tab=taxonomy";
    }

    @PostMapping("/control-hub/requests/{requestId}/review")
    public String reviewTaxonomyRequest(
            @PathVariable("requestId") String requestId,
            @RequestParam("action") String action,
            @RequestParam(value = "adminNote", required = false) String adminNote,
            RedirectAttributes redirectAttributes) {
        try {
            boolean accept = "ACCEPT".equalsIgnoreCase(action);
            supportService.reviewTaxonomyRequest(requestId, accept, adminNote);
            redirectAttributes.addFlashAttribute("successMessage",
                    accept ? "Request accepted and added to active categories/tags!" : "Request declined.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/control-hub?tab=requests";
    }

    @PostMapping("/control-hub/messages/send")
    public String sendAdminSupportMessage(
            @RequestParam("threadUserId") String threadUserId,
            @RequestParam("content") String content,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser != null) {
            try {
                supportService.sendSupportMessage(threadUserId, currentUser.getId(), true, content);
            } catch (RuntimeException e) {
                redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            }
        }
        redirectAttributes.addAttribute("tab", "support");
        redirectAttributes.addAttribute("threadUserId", threadUserId);
        return "redirect:/control-hub";
    }

    // =========================================================================
    // 2. USER & ADMIN SUPPORT CENTER (/support-center)
    // =========================================================================

    @GetMapping("/support-center")
    public String showSupportCenter(
            @RequestParam(value = "threadUserId", required = false) String threadUserId,
            HttpSession session,
            Model model) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        populateSidebarClassrooms(session, model);

        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        model.addAttribute("categories", supportService.getCategories());
        model.addAttribute("tags", supportService.getTags());

        if (isAdmin) {
            model.addAttribute("allRequests", supportService.getAllTaxonomyRequests());
            List<UserModel> threadUsers = supportService.getSupportThreadUsers();
            model.addAttribute("threadUsers", threadUsers);
            model.addAttribute("allUsers", userService.getAllUsers());

            String activeThreadId = threadUserId;
            if ((activeThreadId == null || activeThreadId.isEmpty()) && !threadUsers.isEmpty()) {
                activeThreadId = threadUsers.get(0).getId();
            }
            if (activeThreadId != null && !activeThreadId.isEmpty()) {
                try {
                    model.addAttribute("activeThreadUser", userService.getById(activeThreadId));
                    model.addAttribute("chatMessages", supportService.getMessagesForThread(activeThreadId));
                } catch (RuntimeException ignored) {
                }
            }
        } else {
            model.addAttribute("myRequests", supportService.getUserTaxonomyRequests(currentUser.getId()));
            model.addAttribute("chatMessages", supportService.getMessagesForThread(currentUser.getId()));
        }

        model.addAttribute("bannedClassrooms", supportService.getBannedClassroomsForUser(currentUser.getId()));
        if (isAdmin && threadUserId != null && !threadUserId.isEmpty()) {
            model.addAttribute("threadUserBannedClassrooms", supportService.getBannedClassroomsForUser(threadUserId));
        }

        return "support/support-center";
    }

    @PostMapping("/support-center/requests")
    public String submitCustomTaxonomyRequest(
            @RequestParam("name") String name,
            @RequestParam("type") String type,
            @RequestParam(value = "note", required = false) String note,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            supportService.submitTaxonomyRequest(currentUser.getId(), name, type, note);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Your request for \"" + name + "\" (" + type + ") has been sent to the Admin team!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/support-center";
    }

    @PostMapping("/support-center/messages")
    public String sendSupportCenterMessage(
            @RequestParam("content") String content,
            @RequestParam(value = "threadUserId", required = false) String threadUserId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        String targetThreadUserId = (isAdmin && threadUserId != null && !threadUserId.isEmpty())
                ? threadUserId
                : currentUser.getId();
        try {
            supportService.sendSupportMessage(targetThreadUserId, currentUser.getId(), isAdmin, content);
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        if (isAdmin && targetThreadUserId != null) {
            redirectAttributes.addAttribute("threadUserId", targetThreadUserId);
        }
        return "redirect:/support-center";
    }

    // =========================================================================
    // 3. PEER-TO-PEER DIRECT MESSAGING (/messages — Everyone <-> Everyone)
    // =========================================================================

    @GetMapping("/messages")
    public String showDirectMessagesPage(
            @RequestParam(value = "userId", required = false) String partnerId,
            HttpSession session,
            Model model) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        populateSidebarClassrooms(session, model);

        List<UserModel> contacts = supportService.getMessageableContacts(currentUser.getId());

        String activePartnerId = partnerId;
        if ((activePartnerId == null || activePartnerId.isEmpty()) && !contacts.isEmpty()) {
            activePartnerId = contacts.get(0).getId();
        }

        if (activePartnerId != null && !activePartnerId.isEmpty() && !activePartnerId.equals(currentUser.getId())) {
            try {
                UserModel activePartner = userService.getById(activePartnerId);
                boolean alreadyInList = false;
                for (UserModel c : contacts) {
                    if (c.getId().equals(activePartner.getId())) {
                        alreadyInList = true;
                        break;
                    }
                }
                if (!alreadyInList) {
                    contacts.add(0, activePartner);
                }
                model.addAttribute("activePartner", activePartner);
                model.addAttribute("directMessages",
                        supportService.getDirectMessagesBetween(currentUser.getId(), activePartnerId));
            } catch (RuntimeException ignored) {
            }
        }

        model.addAttribute("contacts", contacts);
        return "support/direct-messages";
    }

    @PostMapping("/messages/send")
    public String sendDirectMessage(
            @RequestParam("receiverId") String receiverId,
            @RequestParam(value = "content", required = false) String content,
            @RequestParam(value = "file", required = false) MultipartFile file,
            HttpServletRequest request,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            UploadedFileInfo fileInfo = FileUploadUtil.saveFile(file, request);
            supportService.sendDirectMessage(
                    currentUser.getId(),
                    receiverId,
                    content,
                    fileInfo != null ? fileInfo.getFileName() : null,
                    fileInfo != null ? fileInfo.getFileUrl() : null,
                    fileInfo != null ? fileInfo.getFileType() : null);
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        redirectAttributes.addAttribute("userId", receiverId);
        return "redirect:/messages";
    }

    // =========================================================================
    // 4. TEACHER CREDIT WALLET & WITHDRAWAL REDEMPTION (/wallet)
    // =========================================================================

    @GetMapping("/wallet")
    public String showTeacherWallet(HttpSession session, Model model) {
        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        UserModel freshUser = userService.getById(currentUser.getId());
        session.setAttribute("currentUser", freshUser);
        populateSidebarClassrooms(session, model);

        List<PaymentRequestModel> earnings = supportService.getTeacherConfirmedEarnings(freshUser.getId());
        List<WithdrawalRequestModel> withdrawals = supportService.getTeacherWithdrawals(freshUser.getId());

        long totalEarnedCredits = 0;
        for (PaymentRequestModel e : earnings) {
            if (e.getTeacherCreditAmount() != null) {
                totalEarnedCredits += e.getTeacherCreditAmount();
            }
        }
        long totalWithdrawnAmount = 0;
        long pendingWithdrawnAmount = 0;
        for (WithdrawalRequestModel w : withdrawals) {
            if ("COMPLETED".equalsIgnoreCase(w.getStatus()) && w.getRequestedAmount() != null) {
                totalWithdrawnAmount += w.getRequestedAmount();
            } else if ("PENDING".equalsIgnoreCase(w.getStatus()) && w.getRequestedAmount() != null) {
                pendingWithdrawnAmount += w.getRequestedAmount();
            }
        }

        model.addAttribute("activeNav", "wallet");
        model.addAttribute("walletUser", freshUser);
        model.addAttribute("earnings", earnings);
        model.addAttribute("withdrawals", withdrawals);
        model.addAttribute("totalEarnedCredits", totalEarnedCredits);
        model.addAttribute("totalWithdrawnAmount", totalWithdrawnAmount);
        model.addAttribute("pendingWithdrawnAmount", pendingWithdrawnAmount);
        return "wallet/teacher-wallet";
    }

    @PostMapping("/wallet/withdraw")
    public String submitWithdrawal(
            @RequestParam("requestedAmount") Long requestedAmount,
            @RequestParam("paymentMethod") String paymentMethod,
            @RequestParam("accountName") String accountName,
            @RequestParam("accountNumber") String accountNumber,
            @RequestParam(value = "notes", required = false) String notes,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            WithdrawalRequestModel wr = supportService.submitWithdrawalRequest(
                    currentUser.getId(), requestedAmount, paymentMethod, accountName, accountNumber, notes);
            session.setAttribute("currentUser", userService.getById(currentUser.getId()));
            redirectAttributes.addFlashAttribute("successMessage",
                    "Withdrawal request submitted (" + wr.getNetAmount() + " MMK net after 3% fee). Status: PENDING.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/wallet";
    }

    // =========================================================================
    // 5. TO CHECK ACTION INBOX (/to-check) & NOTIFICATIONS (/notifications/**)
    // =========================================================================

    private static boolean isAfterCleared(LocalDateTime itemTime, LocalDateTime clearedAt) {
        return clearedAt == null || (itemTime != null && itemTime.isAfter(clearedAt));
    }

    private static <T> List<T> filterAfterCleared(List<T> items, LocalDateTime clearedAt,
                                                  java.util.function.Function<T, LocalDateTime> tsFn) {
        if (clearedAt == null || items == null) {
            return items;
        }
        List<T> out = new ArrayList<>();
        for (T item : items) {
            if (isAfterCleared(tsFn.apply(item), clearedAt)) {
                out.add(item);
            }
        }
        return out;
    }

    @GetMapping("/to-check")
    public String showToCheckPage(HttpSession session, Model model) {
        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        populateSidebarClassrooms(session, model);
        String uid = currentUser.getId();
        LocalDateTime clearedAt = (LocalDateTime) session.getAttribute("toCheckClearedAt");

        List<PaymentRequestModel> pendingJoinRequests = filterAfterCleared(
                supportService.getPendingRequirementRequestsForOwner(uid), clearedAt, PaymentRequestModel::getCreatedAt);
        List<AssignmentSubmissionModel> ungradedSubmissions = filterAfterCleared(
                assignmentService.getUngradedSubmissionsForTeacher(uid), clearedAt, AssignmentSubmissionModel::getSubmittedAt);
        List<PaymentRequestModel> myStudentRequests = filterAfterCleared(
                supportService.getStudentPaymentRequests(uid), clearedAt, PaymentRequestModel::getCreatedAt);

        List<PaymentRequestModel> studentActionNeeded = new ArrayList<>();
        List<PaymentRequestModel> studentPendingTracking = new ArrayList<>();
        for (PaymentRequestModel pr : myStudentRequests) {
            boolean needsRefund = "REJECTED".equalsIgnoreCase(pr.getRequirementStatus())
                    && pr.getAmount() != null && pr.getAmount() > 0
                    && !"REFUNDED".equalsIgnoreCase(pr.getStatus());
            boolean needsResubmit = "DECLINED".equalsIgnoreCase(pr.getStatus());
            boolean isPending = "PENDING".equalsIgnoreCase(pr.getStatus())
                    || "PENDING".equalsIgnoreCase(pr.getRequirementStatus());
            if (needsRefund || needsResubmit) {
                studentActionNeeded.add(pr);
            } else if (isPending) {
                studentPendingTracking.add(pr);
            }
        }

        model.addAttribute("activeNav", "to-check");
        model.addAttribute("pendingJoinRequests", pendingJoinRequests);
        model.addAttribute("ungradedSubmissions", ungradedSubmissions);
        model.addAttribute("ungradedQuestionResponses", filterAfterCleared(
                assignmentService.getUngradedQuestionResponsesForTeacher(uid), clearedAt, ClassworkResponseModel::getSubmittedAt));
        model.addAttribute("manualQuizzesToReveal", filterAfterCleared(
                assignmentService.getPendingManualQuizzesForTeacher(uid), clearedAt, ClassworkItemModel::getCreatedAt));
        model.addAttribute("nearDeadlineAssignments", filterAfterCleared(
                assignmentService.getNearDeadlineAssignmentsForStudent(uid), clearedAt, AssignmentModel::getCreatedAt));
        model.addAttribute("nearDeadlineClasswork", filterAfterCleared(
                assignmentService.getNearDeadlineClassworkForStudent(uid), clearedAt, ClassworkItemModel::getCreatedAt));
        model.addAttribute("recentAssignments", filterAfterCleared(
                assignmentService.getRecentAssignmentsForStudent(uid), clearedAt, AssignmentModel::getCreatedAt));
        model.addAttribute("recentClasswork", filterAfterCleared(
                assignmentService.getRecentClassworkForStudent(uid), clearedAt, ClassworkItemModel::getCreatedAt));
        model.addAttribute("recentMaterials", filterAfterCleared(
                assignmentService.getRecentMaterialsForStudent(uid), clearedAt, ClassroomMaterialModel::getUploadedAt));
        model.addAttribute("studentActionNeeded", studentActionNeeded);
        model.addAttribute("studentPendingTracking", studentPendingTracking);
        model.addAttribute("bannedClassroomsForUser", filterAfterCleared(
                supportService.getBannedClassroomsForUser(uid), clearedAt, ClassroomModel::getUpdatedAt));

        if (currentUser.getRole() == Role.ADMIN) {
            List<PaymentRequestModel> adminPaymentsToVerify = new ArrayList<>();
            List<PaymentRequestModel> adminRefundsToProcess = new ArrayList<>();
            for (PaymentRequestModel p : supportService.getAllPaymentRequests()) {
                if (!isAfterCleared(p.getCreatedAt(), clearedAt)) {
                    continue;
                }
                if ("PENDING".equalsIgnoreCase(p.getStatus()) && !"PENDING".equalsIgnoreCase(p.getRequirementStatus())) {
                    adminPaymentsToVerify.add(p);
                } else if ("REFUND_REQUESTED".equalsIgnoreCase(p.getStatus())) {
                    adminRefundsToProcess.add(p);
                }
            }
            List<WithdrawalRequestModel> adminPendingWithdrawals = new ArrayList<>();
            for (WithdrawalRequestModel w : supportService.getAllWithdrawals()) {
                if ("PENDING".equalsIgnoreCase(w.getStatus()) && isAfterCleared(w.getCreatedAt(), clearedAt)) {
                    adminPendingWithdrawals.add(w);
                }
            }
            List<TaxonomyRequestModel> adminPendingTaxonomy = new ArrayList<>();
            for (TaxonomyRequestModel tr : supportService.getAllTaxonomyRequests()) {
                if ("PENDING".equalsIgnoreCase(tr.getStatus()) && isAfterCleared(tr.getCreatedAt(), clearedAt)) {
                    adminPendingTaxonomy.add(tr);
                }
            }
            List<PostModel> adminCriticalReports = new ArrayList<>();
            for (PostModel rp : assignmentService.getReportedPostsForAdmin()) {
                if (rp.getReportCount() >= 10 && isAfterCleared(rp.getCreatedAt(), clearedAt)) {
                    adminCriticalReports.add(rp);
                }
            }
            model.addAttribute("adminPaymentsToVerify", adminPaymentsToVerify);
            model.addAttribute("adminRefundsToProcess", adminRefundsToProcess);
            model.addAttribute("adminPendingWithdrawals", adminPendingWithdrawals);
            model.addAttribute("adminPendingTaxonomy", adminPendingTaxonomy);
            model.addAttribute("adminCriticalReports", adminCriticalReports);
        }

        return "support/to-check";
    }

    @PostMapping("/to-check/clear")
    public String clearToCheck(HttpSession session, RedirectAttributes redirectAttributes) {
        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        session.setAttribute("toCheckClearedAt", LocalDateTime.now());
        redirectAttributes.addFlashAttribute("successMessage", "To Check cleared! New pending items will appear here.");
        return "redirect:/to-check";
    }

    @GetMapping("/to-do")
    public String showToDoPage(
            @RequestParam(value = "status", defaultValue = "ASSIGNED") String status,
            @RequestParam(value = "classroomId", required = false) String classroomId,
            HttpSession session,
            Model model) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        populateSidebarClassrooms(session, model);
        String uid = currentUser.getId();
        String normStatus = (status != null && !status.trim().isEmpty()) ? status.trim().toUpperCase() : "ASSIGNED";
        String normCid = (classroomId != null && !classroomId.trim().isEmpty()) ? classroomId.trim() : "";

        List<ToDoItemModel> allItems = assignmentService.getToDoItemsForStudent(uid, normCid);
        long assignedCount = 0L;
        long missingCount = 0L;
        long doneCount = 0L;
        List<ToDoItemModel> filteredItems = new ArrayList<>();
        for (ToDoItemModel item : allItems) {
            if ("ASSIGNED".equalsIgnoreCase(item.getStatus())) {
                assignedCount++;
            } else if ("MISSING".equalsIgnoreCase(item.getStatus())) {
                missingCount++;
            } else if ("DONE".equalsIgnoreCase(item.getStatus())) {
                doneCount++;
            }
            if ("ALL".equals(normStatus) || normStatus.equalsIgnoreCase(item.getStatus())) {
                filteredItems.add(item);
            }
        }

        model.addAttribute("activeNav", "to-do");
        model.addAttribute("activeStatus", normStatus);
        model.addAttribute("selectedClassroomId", normCid);
        model.addAttribute("todoItems", filteredItems);
        model.addAttribute("assignedCount", assignedCount);
        model.addAttribute("missingCount", missingCount);
        model.addAttribute("doneCount", doneCount);
        model.addAttribute("totalTodoCount", allItems.size());
        return "support/to-do";
    }

    @GetMapping("/to-review")
    public String showToReviewPage(
            @RequestParam(value = "status", defaultValue = "TO_REVIEW") String status,
            @RequestParam(value = "classroomId", required = false) String classroomId,
            HttpSession session,
            Model model) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        populateSidebarClassrooms(session, model);
        String uid = currentUser.getId();
        String normStatus = (status != null && !status.trim().isEmpty()) ? status.trim().toUpperCase() : "TO_REVIEW";
        String normCid = (classroomId != null && !classroomId.trim().isEmpty()) ? classroomId.trim() : "";

        List<ToReviewItemModel> allItems = assignmentService.getToReviewItemsForTeacher(uid, normCid);
        long toReviewCount = 0L;
        long reviewedCount = 0L;
        List<ToReviewItemModel> filteredItems = new ArrayList<>();
        for (ToReviewItemModel item : allItems) {
            if ("TO_REVIEW".equalsIgnoreCase(item.getStatus())) {
                toReviewCount++;
            } else if ("REVIEWED".equalsIgnoreCase(item.getStatus())) {
                reviewedCount++;
            }
            if ("ALL".equals(normStatus) || normStatus.equalsIgnoreCase(item.getStatus())) {
                filteredItems.add(item);
            }
        }

        model.addAttribute("activeNav", "to-review");
        model.addAttribute("activeStatus", normStatus);
        model.addAttribute("selectedClassroomId", normCid);
        model.addAttribute("reviewItems", filteredItems);
        model.addAttribute("toReviewCount", toReviewCount);
        model.addAttribute("reviewedCount", reviewedCount);
        model.addAttribute("totalReviewCount", allItems.size());
        return "support/to-review";
    }

    @GetMapping("/calendar")
    public String showCalendarPage(
            @RequestParam(value = "week", required = false) String weekStr,
            @RequestParam(value = "classroomId", required = false) String classroomId,
            HttpSession session,
            Model model) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        populateSidebarClassrooms(session, model);
        String uid = currentUser.getId();
        String normCid = (classroomId != null && !classroomId.trim().isEmpty()) ? classroomId.trim() : "";

        LocalDate today = LocalDate.now();
        LocalDate anchorDate = today;
        if (weekStr != null && !weekStr.trim().isEmpty()) {
            try {
                anchorDate = LocalDate.parse(weekStr.trim());
            } catch (Exception ignored) {
                anchorDate = today;
            }
        }
        LocalDate weekStart = anchorDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekEnd = weekStart.plusDays(6);

        DateTimeFormatter dayNameFmt = DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH);
        DateTimeFormatter monthShortFmt = DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH);
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);

        Map<LocalDate, List<Map<String, Object>>> eventsByDay = new LinkedHashMap<>();
        for (int i = 0; i < 7; i++) {
            eventsByDay.put(weekStart.plusDays(i), new ArrayList<>());
        }

        List<ToDoItemModel> studentItems = assignmentService.getToDoItemsForStudent(uid, normCid);
        for (ToDoItemModel item : studentItems) {
            if (item.getDueDate() == null) {
                continue;
            }
            LocalDate d = item.getDueDate().toLocalDate();
            if (!d.isBefore(weekStart) && !d.isAfter(weekEnd)) {
                Map<String, Object> ev = new LinkedHashMap<>();
                ev.put("id", item.getId());
                ev.put("title", item.getTitle());
                ev.put("itemType", item.getItemType());
                ev.put("classroomId", item.getClassroomId());
                ev.put("classroomName", item.getClassroomName());
                ev.put("dueDate", item.getDueDate());
                ev.put("dueTime", item.getDueDate().format(timeFmt));
                ev.put("status", item.getStatus());
                ev.put("role", "STUDENT");
                ev.put("linkUrl", item.getLinkUrl());
                eventsByDay.get(d).add(ev);
            }
        }

        List<ToReviewItemModel> teacherItems = assignmentService.getToReviewItemsForTeacher(uid, normCid);
        for (ToReviewItemModel item : teacherItems) {
            if (item.getDueDate() == null) {
                continue;
            }
            LocalDate d = item.getDueDate().toLocalDate();
            if (!d.isBefore(weekStart) && !d.isAfter(weekEnd)) {
                Map<String, Object> ev = new LinkedHashMap<>();
                ev.put("id", item.getId());
                ev.put("title", item.getTitle());
                ev.put("itemType", item.getItemType());
                ev.put("classroomId", item.getClassroomId());
                ev.put("classroomName", item.getClassroomName());
                ev.put("dueDate", item.getDueDate());
                ev.put("dueTime", item.getDueDate().format(timeFmt));
                ev.put("status", item.getStatus());
                ev.put("turnedInCount", item.getTurnedInCount());
                ev.put("assignedCount", item.getAssignedCount());
                ev.put("role", "TEACHER");
                ev.put("linkUrl", item.getLinkUrl());
                eventsByDay.get(d).add(ev);
            }
        }

        int weekEventCount = 0;
        List<Map<String, Object>> calendarDays = new ArrayList<>();
        for (Map.Entry<LocalDate, List<Map<String, Object>>> entry : eventsByDay.entrySet()) {
            LocalDate d = entry.getKey();
            List<Map<String, Object>> dayEvents = entry.getValue();
            dayEvents.sort(Comparator.comparing(e -> (LocalDateTime) e.get("dueDate")));
            weekEventCount += dayEvents.size();

            Map<String, Object> dayMap = new LinkedHashMap<>();
            dayMap.put("dateIso", d.toString());
            dayMap.put("dayName", d.format(dayNameFmt).toUpperCase(Locale.ENGLISH));
            dayMap.put("dayNumber", d.getDayOfMonth());
            dayMap.put("monthShort", d.format(monthShortFmt));
            dayMap.put("today", d.equals(today));
            dayMap.put("events", dayEvents);
            calendarDays.add(dayMap);
        }

        String weekRangeLabel;
        if (weekStart.getYear() == weekEnd.getYear()) {
            if (weekStart.getMonth() == weekEnd.getMonth()) {
                weekRangeLabel = weekStart.format(monthShortFmt) + " " + weekStart.getDayOfMonth()
                        + " - " + weekEnd.getDayOfMonth() + ", " + weekEnd.getYear();
            } else {
                weekRangeLabel = weekStart.format(monthShortFmt) + " " + weekStart.getDayOfMonth()
                        + " - " + weekEnd.format(monthShortFmt) + " " + weekEnd.getDayOfMonth()
                        + ", " + weekEnd.getYear();
            }
        } else {
            weekRangeLabel = weekStart.format(monthShortFmt) + " " + weekStart.getDayOfMonth() + ", " + weekStart.getYear()
                    + " - " + weekEnd.format(monthShortFmt) + " " + weekEnd.getDayOfMonth() + ", " + weekEnd.getYear();
        }

        model.addAttribute("activeNav", "calendar");
        model.addAttribute("selectedClassroomId", normCid);
        model.addAttribute("currentWeekIso", weekStart.toString());
        model.addAttribute("prevWeekIso", weekStart.minusWeeks(1).toString());
        model.addAttribute("nextWeekIso", weekStart.plusWeeks(1).toString());
        model.addAttribute("todayIso", today.toString());
        model.addAttribute("weekRangeLabel", weekRangeLabel);
        model.addAttribute("calendarDays", calendarDays);
        model.addAttribute("weekEventCount", weekEventCount);
        return "support/calendar";
    }

    @PostMapping("/to-check/requests/{requestId}/review")
    public String reviewJoinRequestFromToCheck(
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
            redirectAttributes.addFlashAttribute("successMessage",
                    approve ? "Join requirement approved!" : "Join requirement rejected.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/to-check";
    }

    @GetMapping("/notifications/{notificationId}/open")
    public String openNotification(
            @PathVariable("notificationId") String notificationId,
            HttpSession session) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        NotificationModel n = supportService.getNotificationById(notificationId);
        supportService.markNotificationRead(notificationId, currentUser.getId());
        if (n != null && currentUser.getId().equals(n.getUserId())
                && n.getLinkUrl() != null && !n.getLinkUrl().trim().isEmpty()) {
            String target = n.getLinkUrl().trim();
            if (target.startsWith("/") && !target.startsWith("//")) {
                return "redirect:" + target;
            }
        }
        return "redirect:/to-check";
    }

    @PostMapping("/notifications/read-all")
    public String markAllNotificationsRead(HttpServletRequest request, HttpSession session) {
        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        supportService.markAllNotificationsRead(currentUser.getId());
        return redirectBackToReferer(request, "/to-check");
    }

    @PostMapping("/notifications/clear")
    public String clearUserNotifications(HttpServletRequest request, HttpSession session) {
        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        supportService.clearUserNotifications(currentUser.getId());
        return redirectBackToReferer(request, "/to-check");
    }

    private String redirectBackToReferer(HttpServletRequest request, String fallbackPath) {
        String referer = request.getHeader("Referer");
        if (referer != null && !referer.trim().isEmpty()) {
            try {
                java.net.URI refUri = java.net.URI.create(referer.trim());
                String reqHost = request.getServerName();
                String ctx = request.getContextPath();
                if ((refUri.getHost() == null || refUri.getHost().equalsIgnoreCase(reqHost))
                        && refUri.getPath() != null) {
                    String relPath = refUri.getPath();
                    if (ctx != null && !ctx.isEmpty() && relPath.startsWith(ctx)) {
                        relPath = relPath.substring(ctx.length());
                    }
                    if (relPath.startsWith("/") && !relPath.startsWith("//")) {
                        String q = refUri.getRawQuery() != null ? "?" + refUri.getRawQuery() : "";
                        return "redirect:" + relPath + q;
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return "redirect:" + fallbackPath;
    }

}

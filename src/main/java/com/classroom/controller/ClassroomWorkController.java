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
public class ClassroomWorkController {

    private final ClassroomService classroomService;
    private final AssignmentService assignmentService;
    private final ClassroomViewHelper viewHelper;


    // 7. Classroom Workspace Views (Stream Announcements vs Learning Materials)
    @GetMapping({"/classrooms/{id}", "/classrooms/{id}/stream"})
    public String showClassroomStreamView(
            @PathVariable("id") String id,
            HttpSession session,
            Model model) {

        viewHelper.populateSidebarClassrooms(session, model);
        model.addAttribute("activeTab", "stream");
        if (!"demo".equals(id)) {
            viewHelper.populateClassroomHeroStats(id, session, model);
        }
        return "classroom/classroom-teacher-view";
    }
    @GetMapping("/classrooms/{id}/materials")
    public String showClassroomMaterialsView(
            @PathVariable("id") String id,
            HttpSession session,
            Model model) {

        viewHelper.populateSidebarClassrooms(session, model);
        model.addAttribute("activeTab", "materials");
        if (!"demo".equals(id)) {
            viewHelper.populateClassroomHeroStats(id, session, model);
        }
        return "classroom/classroom-teacher-view";
    }
    // 7a. Upload a Classroom Learning Material (Direct File Upload)
    @PostMapping("/classrooms/{id}/materials/upload")
    public String uploadClassroomMaterial(
            @PathVariable("id") String id,
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "specificStudentsEnabled", defaultValue = "false") boolean specificStudentsEnabled,
            @RequestParam(value = "assignedStudentIds", required = false) List<String> assignedStudentIds,
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request,
            HttpSession session) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        UploadedFileInfo info = FileUploadUtil.saveFile(file, request);
        if (info != null) {
            List<String> targetStudents = specificStudentsEnabled ? assignedStudentIds : null;
            assignmentService.uploadClassroomMaterial(
                    id, currentUser.getId(), title, description, targetStudents,
                    info.getFileName(), info.getFileUrl(), info.getFileType());
        }
        return "redirect:/classrooms/" + id + "/materials";
    }
    @PostMapping("/classrooms/{id}/materials/{materialId}/audience")
    public String updateMaterialAudience(
            @PathVariable("id") String id,
            @PathVariable("materialId") String materialId,
            @RequestParam(value = "specificStudentsEnabled", defaultValue = "false") boolean specificStudentsEnabled,
            @RequestParam(value = "assignedStudentIds", required = false) List<String> assignedStudentIds,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            List<String> targetStudents = specificStudentsEnabled ? assignedStudentIds : null;
            assignmentService.updateMaterialAudience(materialId, currentUser.getId(), targetStudents);
            redirectAttributes.addFlashAttribute("successMessage", "Material audience updated!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/classrooms/" + id + "/materials";
    }
    @PostMapping("/classrooms/{id}/materials/{materialId}/delete")
    public String deleteClassroomMaterial(
            @PathVariable("id") String id,
            @PathVariable("materialId") String materialId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            assignmentService.deleteClassroomMaterial(materialId, currentUser.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Material deleted.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/classrooms/" + id + "/materials";
    }
    @PostMapping("/classrooms/{id}/assignments/{assignmentId}/audience")
    public String updateAssignmentAudience(
            @PathVariable("id") String id,
            @PathVariable("assignmentId") String assignmentId,
            @RequestParam(value = "specificStudentsEnabled", defaultValue = "false") boolean specificStudentsEnabled,
            @RequestParam(value = "assignedStudentIds", required = false) List<String> assignedStudentIds,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            List<String> targetStudents = specificStudentsEnabled ? assignedStudentIds : null;
            assignmentService.updateAssignmentAudience(assignmentId, currentUser.getId(), targetStudents);
            redirectAttributes.addFlashAttribute("successMessage", "Assignment audience updated!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/classrooms/" + id + "/assignments/" + assignmentId;
    }
    @PostMapping({"/classrooms/{id}/quizzes/{itemId}/audience", "/classrooms/{id}/questions/{itemId}/audience"})
    public String updateClassworkAudience(
            @PathVariable("id") String id,
            @PathVariable("itemId") String itemId,
            @RequestParam(value = "specificStudentsEnabled", defaultValue = "false") boolean specificStudentsEnabled,
            @RequestParam(value = "assignedStudentIds", required = false) List<String> assignedStudentIds,
            HttpServletRequest request,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        String baseSegment = request.getRequestURI().contains("/questions/") ? "questions" : "quizzes";
        try {
            List<String> targetStudents = specificStudentsEnabled ? assignedStudentIds : null;
            assignmentService.updateClassworkAudience(itemId, currentUser.getId(), targetStudents);
            redirectAttributes.addFlashAttribute("successMessage", "Visibility audience updated!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/classrooms/" + id + "/" + baseSegment + "/" + itemId;
    }
    @PostMapping("/classrooms/{id}/assignments/{assignmentId}/due-date")
    public String updateAssignmentDueDate(
            @PathVariable("id") String id,
            @PathVariable("assignmentId") String assignmentId,
            @RequestParam(value = "dueDateStr", required = false) String dueDateStr,
            @RequestParam(value = "allowLateSubmission", required = false) Boolean allowLateSubmission,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            LocalDateTime dueDate = (dueDateStr != null && !dueDateStr.trim().isEmpty())
                    ? LocalDateTime.parse(dueDateStr.trim())
                    : null;
            assignmentService.updateAssignmentDueDate(assignmentId, currentUser.getId(), dueDate, allowLateSubmission);
            redirectAttributes.addFlashAttribute("successMessage",
                    dueDate != null ? "Assignment due date updated!" : "Assignment due date cleared.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/classrooms/" + id + "/assignments/" + assignmentId;
    }
    @PostMapping({"/classrooms/{id}/quizzes/{itemId}/due-date", "/classrooms/{id}/questions/{itemId}/due-date"})
    public String updateClassworkDueDate(
            @PathVariable("id") String id,
            @PathVariable("itemId") String itemId,
            @RequestParam(value = "dueDateStr", required = false) String dueDateStr,
            HttpServletRequest request,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        String baseSegment = request.getRequestURI().contains("/questions/") ? "questions" : "quizzes";
        try {
            LocalDateTime dueDate = (dueDateStr != null && !dueDateStr.trim().isEmpty())
                    ? LocalDateTime.parse(dueDateStr.trim())
                    : null;
            assignmentService.updateClassworkDueDate(itemId, currentUser.getId(), dueDate);
            redirectAttributes.addFlashAttribute("successMessage",
                    dueDate != null ? "Due date updated!" : "Due date cleared.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/classrooms/" + id + "/" + baseSegment + "/" + itemId;
    }
    // 7b. Create a Classroom Stream Announcement Post (with optional Direct File Upload, Schedule, or Draft)
    @PostMapping("/classrooms/{id}/posts")
    public String createClassroomPost(
            @PathVariable("id") String id,
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam(value = "actionMode", defaultValue = "PUBLISH") String actionMode,
            @RequestParam(value = "scheduledAtStr", required = false) String scheduledAtStr,
            @RequestParam(value = "file", required = false) MultipartFile file,
            HttpServletRequest request,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            PostStatus status = PostStatus.PUBLISHED;
            LocalDateTime scheduledAt = null;
            if ("DRAFT".equalsIgnoreCase(actionMode)) {
                status = PostStatus.DRAFT;
            } else if ("SCHEDULE".equalsIgnoreCase(actionMode)) {
                status = PostStatus.SCHEDULED;
                if (scheduledAtStr != null && !scheduledAtStr.trim().isEmpty()) {
                    scheduledAt = LocalDateTime.parse(scheduledAtStr.trim());
                }
            }
            UploadedFileInfo info = FileUploadUtil.saveFile(file, request);
            assignmentService.createClassroomPost(
                    id,
                    currentUser.getId(),
                    title,
                    content,
                    status,
                    scheduledAt,
                    info != null ? info.getFileName() : null,
                    info != null ? info.getFileUrl() : null,
                    info != null ? info.getFileType() : null);
            if (status == PostStatus.DRAFT) {
                redirectAttributes.addFlashAttribute("successMessage", "Announcement saved to Drafts & Scheduled!");
            } else if (status == PostStatus.SCHEDULED) {
                redirectAttributes.addFlashAttribute("successMessage", "Announcement scheduled for " + scheduledAtStr + "!");
            } else {
                redirectAttributes.addFlashAttribute("successMessage", "Announcement published to classroom stream!");
            }
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/classrooms/" + id + "/stream";
    }
    @GetMapping("/classrooms/{id}/student")
    public String showClassroomStudentView(
            @PathVariable("id") String id,
            HttpSession session,
            Model model) {

        viewHelper.populateSidebarClassrooms(session, model);
        model.addAttribute("activeTab", "stream");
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
            if (uid != null) {
                for (StudentRankModel sr : ranks) {
                    if (uid.equals(sr.getStudentId())) {
                        model.addAttribute("myRank", sr);
                        break;
                    }
                }
            }
        }
        return "classroom/classroom-student-view";
    }
    // 9. View Classroom Assignments & Active Assignment Submissions
    @GetMapping({"/classrooms/{id}/assignments", "/classrooms/{id}/assignments/{assignmentId}"})
    public String showClassroomAssignmentsView(
            @PathVariable("id") String id,
            @PathVariable(value = "assignmentId", required = false) String assignmentId,
            HttpSession session,
            Model model) {

        viewHelper.populateSidebarClassrooms(session, model);
        if (!"demo".equals(id)) {
            UserModel currentUser = (UserModel) session.getAttribute("currentUser");
            String uid = currentUser != null ? currentUser.getId() : null;
            ClassroomModel classroom = viewHelper.populateClassroomHeroStats(id, session, model);

            @SuppressWarnings("unchecked")
            List<AssignmentModel> assignments = (List<AssignmentModel>) model.getAttribute("assignments");

            AssignmentModel active = null;
            if (assignmentId != null && !assignmentId.trim().isEmpty()) {
                AssignmentModel candidate = assignmentService.getAssignmentById(assignmentId);
                if (candidate != null && id.equals(candidate.getClassroomId())) {
                    boolean visible = classroom.getRole() == ClassroomRole.TEACHER
                            || !candidate.isSpecificStudentsOnly()
                            || (uid != null && candidate.getAssignedStudentIds().contains(uid));
                    if (visible) {
                        active = candidate;
                    }
                }
            }

            if (active != null) {
                model.addAttribute("activeAssignment", active);
                if (classroom.getRole() == ClassroomRole.TEACHER) {
                    model.addAttribute("submissions", assignmentService.getSubmissionsForAssignment(active.getId()));
                } else if (uid != null) {
                    model.addAttribute("mySubmission", assignmentService.getStudentSubmission(active.getId(), uid));
                }
            }
        }
        return "classroom/classroom-assignments-grading";
    }
    // 10. Teacher Creates an Assignment (with optional Direct File Upload & Optional Specific Students)
    @PostMapping("/classrooms/{id}/assignments/create")
    public String createAssignment(
            @PathVariable("id") String id,
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam(value = "maxScore", defaultValue = "100") Integer maxScore,
            @RequestParam(value = "dueDateStr", required = false) String dueDateStr,
            @RequestParam(value = "allowLateSubmission", defaultValue = "true") boolean allowLateSubmission,
            @RequestParam(value = "specificStudentsEnabled", defaultValue = "false") boolean specificStudentsEnabled,
            @RequestParam(value = "assignedStudentIds", required = false) List<String> assignedStudentIds,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "redirectTo", required = false) String redirectTo,
            HttpServletRequest request,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            LocalDateTime dueDate = (dueDateStr != null && !dueDateStr.trim().isEmpty())
                    ? LocalDateTime.parse(dueDateStr.trim())
                    : null;
            if (dueDate != null && dueDate.isBefore(LocalDateTime.now())) {
                throw new RuntimeException("Assignment due date cannot be in the past. Please choose a future date and time.");
            }
            List<String> targetStudents = specificStudentsEnabled ? assignedStudentIds : null;
            UploadedFileInfo info = FileUploadUtil.saveFile(file, request);
            String newAsgId = assignmentService.createAssignment(
                    id,
                    currentUser.getId(),
                    title,
                    description,
                    maxScore,
                    dueDate,
                    allowLateSubmission,
                    targetStudents,
                    info != null ? info.getFileName() : null,
                    info != null ? info.getFileUrl() : null,
                    info != null ? info.getFileType() : null);
            if ("stream".equalsIgnoreCase(redirectTo)) {
                redirectAttributes.addFlashAttribute("successMessage", "Assignment created and posted to Stream!");
                return "redirect:/classrooms/" + id + "/stream";
            }
            return "redirect:/classrooms/" + id + "/assignments/" + newAsgId;
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            if ("stream".equalsIgnoreCase(redirectTo)) {
                return "redirect:/classrooms/" + id + "/stream";
            }
            return "redirect:/classrooms/" + id + "/assignments";
        }
    }
    // =========================================================================
    // 10c. Classroom Quizzes (Multiple-Choice with 3 Reveal Modes)
    // =========================================================================
    @GetMapping({"/classrooms/{id}/quizzes", "/classrooms/{id}/quizzes/{itemId}"})
    public String showClassroomQuizzesView(
            @PathVariable("id") String id,
            @PathVariable(value = "itemId", required = false) String itemId,
            HttpSession session,
            Model model) {

        viewHelper.populateSidebarClassrooms(session, model);
        model.addAttribute("activeTab", "quizzes");
        model.addAttribute("classworkMode", "QUIZ");
        if (!"demo".equals(id)) {
            UserModel currentUser = (UserModel) session.getAttribute("currentUser");
            String uid = currentUser != null ? currentUser.getId() : null;
            ClassroomModel classroom = viewHelper.populateClassroomHeroStats(id, session, model);

            if (itemId != null && !itemId.trim().isEmpty()) {
                ClassworkItemModel activeItem = assignmentService.getClassworkItemById(itemId);
                if (activeItem != null && "QUIZ".equalsIgnoreCase(activeItem.getItemType())
                        && id.equals(activeItem.getClassroomId())) {
                    boolean visible = classroom.getRole() == ClassroomRole.TEACHER
                            || !activeItem.isSpecificStudentsOnly()
                            || (uid != null && activeItem.getAssignedStudentIds().contains(uid));
                    if (visible) {
                        if (classroom.getRole() != ClassroomRole.TEACHER && !activeItem.isResultsVisibleToStudent()) {
                            activeItem.setCorrectOptionIndex(null);
                        }
                        model.addAttribute("activeItem", activeItem);
                        if (classroom.getRole() == ClassroomRole.TEACHER) {
                            model.addAttribute("responses", assignmentService.getClassworkResponses(activeItem.getId()));
                        } else if (uid != null) {
                            com.classroom.model.ClassworkResponseModel myResp = assignmentService.getStudentClassworkResponse(activeItem.getId(), uid);
                            if (myResp != null && !activeItem.isResultsVisibleToStudent()) {
                                myResp.setCorrect(false);
                                myResp.setScore(null);
                            }
                            model.addAttribute("myResponse", myResp);
                        }
                    }
                }
            }
        }
        return "classroom/classroom-classwork";
    }
    @PostMapping("/classrooms/{id}/quizzes/create")
    public String createQuiz(
            @PathVariable("id") String id,
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "options", required = false) List<String> options,
            @RequestParam(value = "correctOptionIndex", defaultValue = "0") Integer correctOptionIndex,
            @RequestParam(value = "maxScore", defaultValue = "10") Integer maxScore,
            @RequestParam(value = "revealType", defaultValue = "IMMEDIATE") String revealType,
            @RequestParam(value = "dueDateStr", required = false) String dueDateStr,
            @RequestParam(value = "specificStudentsEnabled", defaultValue = "false") boolean specificStudentsEnabled,
            @RequestParam(value = "assignedStudentIds", required = false) List<String> assignedStudentIds,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "redirectTo", required = false) String redirectTo,
            HttpServletRequest request,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            LocalDateTime dueDate = (dueDateStr != null && !dueDateStr.trim().isEmpty())
                    ? LocalDateTime.parse(dueDateStr.trim())
                    : null;
            List<String> targetStudents = specificStudentsEnabled ? assignedStudentIds : null;
            UploadedFileInfo info = FileUploadUtil.saveFile(file, request);
            String newId = assignmentService.createQuiz(
                    id,
                    currentUser.getId(),
                    title,
                    description,
                    options,
                    correctOptionIndex,
                    maxScore,
                    revealType,
                    dueDate,
                    targetStudents,
                    info != null ? info.getFileName() : null,
                    info != null ? info.getFileUrl() : null,
                    info != null ? info.getFileType() : null);
            redirectAttributes.addFlashAttribute("successMessage", "Quiz created successfully!");
            if ("stream".equalsIgnoreCase(redirectTo)) {
                return "redirect:/classrooms/" + id + "/stream";
            }
            return "redirect:/classrooms/" + id + "/quizzes/" + newId;
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            if ("stream".equalsIgnoreCase(redirectTo)) {
                return "redirect:/classrooms/" + id + "/stream";
            }
            return "redirect:/classrooms/" + id + "/quizzes";
        }
    }
    @PostMapping("/classrooms/{id}/quizzes/{itemId}/submit")
    public String submitQuizAnswer(
            @PathVariable("id") String id,
            @PathVariable("itemId") String itemId,
            @RequestParam("selectedOptionIndex") Integer selectedOptionIndex,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            assignmentService.submitQuizAnswer(itemId, currentUser.getId(), selectedOptionIndex);
            redirectAttributes.addFlashAttribute("successMessage", "Your quiz answer has been recorded!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/classrooms/" + id + "/quizzes/" + itemId;
    }
    @PostMapping("/classrooms/{id}/quizzes/{itemId}/reveal")
    public String revealQuizResults(
            @PathVariable("id") String id,
            @PathVariable("itemId") String itemId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            assignmentService.revealQuizResults(itemId, currentUser.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Quiz answer revealed and student scores awarded!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/classrooms/" + id + "/quizzes/" + itemId;
    }
    @PostMapping("/classrooms/{id}/quizzes/{itemId}/delete")
    public String deleteQuiz(
            @PathVariable("id") String id,
            @PathVariable("itemId") String itemId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            assignmentService.deleteClassworkItem(itemId, currentUser.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Quiz deleted.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/classrooms/" + id + "/quizzes";
    }
    // =========================================================================
    // 10d. Classroom Questions (Open-Ended Written Answer + Teacher Grading)
    // =========================================================================
    @GetMapping({"/classrooms/{id}/questions", "/classrooms/{id}/questions/{itemId}"})
    public String showClassroomQuestionsView(
            @PathVariable("id") String id,
            @PathVariable(value = "itemId", required = false) String itemId,
            HttpSession session,
            Model model) {

        viewHelper.populateSidebarClassrooms(session, model);
        model.addAttribute("activeTab", "questions");
        model.addAttribute("classworkMode", "QUESTION");
        if (!"demo".equals(id)) {
            UserModel currentUser = (UserModel) session.getAttribute("currentUser");
            String uid = currentUser != null ? currentUser.getId() : null;
            ClassroomModel classroom = viewHelper.populateClassroomHeroStats(id, session, model);

            if (itemId != null && !itemId.trim().isEmpty()) {
                ClassworkItemModel activeItem = assignmentService.getClassworkItemById(itemId);
                if (activeItem != null && "QUESTION".equalsIgnoreCase(activeItem.getItemType())
                        && id.equals(activeItem.getClassroomId())) {
                    boolean visible = classroom.getRole() == ClassroomRole.TEACHER
                            || !activeItem.isSpecificStudentsOnly()
                            || (uid != null && activeItem.getAssignedStudentIds().contains(uid));
                    if (visible) {
                        model.addAttribute("activeItem", activeItem);
                        if (classroom.getRole() == ClassroomRole.TEACHER) {
                            model.addAttribute("responses", assignmentService.getClassworkResponses(activeItem.getId()));
                        } else if (uid != null) {
                            model.addAttribute("myResponse", assignmentService.getStudentClassworkResponse(activeItem.getId(), uid));
                        }
                    }
                }
            }
        }
        return "classroom/classroom-classwork";
    }
    @PostMapping("/classrooms/{id}/questions/create")
    public String createQuestion(
            @PathVariable("id") String id,
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "maxScore", defaultValue = "10") Integer maxScore,
            @RequestParam(value = "dueDateStr", required = false) String dueDateStr,
            @RequestParam(value = "specificStudentsEnabled", defaultValue = "false") boolean specificStudentsEnabled,
            @RequestParam(value = "assignedStudentIds", required = false) List<String> assignedStudentIds,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "redirectTo", required = false) String redirectTo,
            HttpServletRequest request,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            LocalDateTime dueDate = (dueDateStr != null && !dueDateStr.trim().isEmpty())
                    ? LocalDateTime.parse(dueDateStr.trim())
                    : null;
            List<String> targetStudents = specificStudentsEnabled ? assignedStudentIds : null;
            UploadedFileInfo info = FileUploadUtil.saveFile(file, request);
            String newId = assignmentService.createQuestion(
                    id,
                    currentUser.getId(),
                    title,
                    description,
                    maxScore,
                    dueDate,
                    targetStudents,
                    info != null ? info.getFileName() : null,
                    info != null ? info.getFileUrl() : null,
                    info != null ? info.getFileType() : null);
            redirectAttributes.addFlashAttribute("successMessage", "Question created successfully!");
            if ("stream".equalsIgnoreCase(redirectTo)) {
                return "redirect:/classrooms/" + id + "/stream";
            }
            return "redirect:/classrooms/" + id + "/questions/" + newId;
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            if ("stream".equalsIgnoreCase(redirectTo)) {
                return "redirect:/classrooms/" + id + "/stream";
            }
            return "redirect:/classrooms/" + id + "/questions";
        }
    }
    @PostMapping("/classrooms/{id}/questions/{itemId}/submit")
    public String submitQuestionAnswer(
            @PathVariable("id") String id,
            @PathVariable("itemId") String itemId,
            @RequestParam("answerText") String answerText,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            assignmentService.submitQuestionAnswer(itemId, currentUser.getId(), answerText);
            redirectAttributes.addFlashAttribute("successMessage", "Your answer has been submitted!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/classrooms/" + id + "/questions/" + itemId;
    }
    @PostMapping("/classrooms/{id}/questions/{itemId}/grade")
    public String gradeQuestionResponse(
            @PathVariable("id") String id,
            @PathVariable("itemId") String itemId,
            @RequestParam("responseId") String responseId,
            @RequestParam("score") Integer score,
            @RequestParam(value = "feedback", required = false) String feedback,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            assignmentService.gradeQuestionResponse(responseId, currentUser.getId(), score, feedback);
            redirectAttributes.addFlashAttribute("successMessage", "Answer graded and score saved!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/classrooms/" + id + "/questions/" + itemId;
    }
    @PostMapping("/classrooms/{id}/questions/{itemId}/delete")
    public String deleteQuestion(
            @PathVariable("id") String id,
            @PathVariable("itemId") String itemId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            assignmentService.deleteClassworkItem(itemId, currentUser.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Question deleted.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/classrooms/" + id + "/questions";
    }
    // 10b. Teacher Attaches an Additional Starter Material File to an Existing Assignment
    @PostMapping("/classrooms/{id}/assignments/{assignmentId}/materials")
    public String addAssignmentMaterial(
            @PathVariable("id") String id,
            @PathVariable("assignmentId") String assignmentId,
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            ClassroomModel mem = classroomService.getClassroomMembership(id, currentUser.getId());
            if (mem == null || mem.getRole() != ClassroomRole.TEACHER) {
                throw new RuntimeException("Only classroom teachers can attach assignment materials.");
            }
            AssignmentModel asg = assignmentService.getAssignmentById(assignmentId);
            if (asg == null || !id.equals(asg.getClassroomId())) {
                throw new RuntimeException("Assignment not found in this classroom.");
            }
            if (asg.getCreatedById() != null && !asg.getCreatedById().equals(currentUser.getId())) {
                throw new RuntimeException("Only the teacher who created this assignment can attach materials.");
            }
            UploadedFileInfo info = FileUploadUtil.saveFile(file, request);
            if (info != null) {
                assignmentService.addMaterialToAssignment(
                        assignmentId, info.getFileName(), info.getFileUrl(), info.getFileType());
                redirectAttributes.addFlashAttribute("successMessage", "Starter material attached!");
            }
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/classrooms/" + id + "/assignments/" + assignmentId;
    }
    // 11. Student Submits Assignment Work (Text + optional Direct File Upload)
    @PostMapping("/classrooms/{id}/assignments/{assignmentId}/submit")
    public String submitAssignment(
            @PathVariable("id") String id,
            @PathVariable("assignmentId") String assignmentId,
            @RequestParam("submissionText") String submissionText,
            @RequestParam(value = "file", required = false) MultipartFile file,
            HttpServletRequest request,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            UploadedFileInfo info = FileUploadUtil.saveFile(file, request);
            assignmentService.submitAssignment(
                    assignmentId,
                    currentUser.getId(),
                    submissionText,
                    info != null ? info.getFileName() : null,
                    info != null ? info.getFileUrl() : null);
            redirectAttributes.addFlashAttribute("successMessage", "Assignment submitted successfully!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/classrooms/" + id + "/assignments/" + assignmentId;
    }
    // 12. Teacher Grades a Student Submission (Only the Teacher who created the assignment)
    @PostMapping("/classrooms/{id}/assignments/{assignmentId}/grade")
    public String gradeSubmission(
            @PathVariable("id") String id,
            @PathVariable("assignmentId") String assignmentId,
            @RequestParam("submissionId") String submissionId,
            @RequestParam("score") Integer score,
            @RequestParam(value = "feedback", required = false) String feedback,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            assignmentService.gradeSubmission(submissionId, currentUser.getId(), score, feedback);
            redirectAttributes.addFlashAttribute("successMessage", "Grade saved!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/classrooms/" + id + "/assignments/" + assignmentId;
    }
    // 13. Add a Comment to a Post, Assignment, or Classroom Material
    @PostMapping("/classrooms/{id}/comments")
    public String addComment(
            @PathVariable("id") String id,
            @RequestParam("targetType") CommentTargetType targetType,
            @RequestParam("targetId") String targetId,
            @RequestParam("content") String content,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            assignmentService.addComment(currentUser.getId(), targetType, targetId, content);
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        if (targetType == CommentTargetType.ASSIGNMENT) {
            return "redirect:/classrooms/" + id + "/assignments/" + targetId;
        }
        if (targetType == CommentTargetType.CLASSROOM_MATERIAL) {
            return "redirect:/classrooms/" + id + "/materials";
        }
        ClassroomModel mem = classroomService.getClassroomMembership(id, currentUser.getId());
        if (mem != null && mem.getRole() == ClassroomRole.STUDENT) {
            return "redirect:/classrooms/" + id + "/student";
        }
        return "redirect:/classrooms/" + id + "/stream";
    }
    @PostMapping("/classrooms/{id}/comments/{commentId}/delete")
    public String deleteComment(
            @PathVariable("id") String id,
            @PathVariable("commentId") String commentId,
            @RequestParam(value = "targetType", required = false) CommentTargetType targetType,
            @RequestParam(value = "targetId", required = false) String targetId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            assignmentService.deleteComment(commentId, currentUser.getId());
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        if (targetType == CommentTargetType.ASSIGNMENT && targetId != null) {
            return "redirect:/classrooms/" + id + "/assignments/" + targetId;
        }
        if (targetType == CommentTargetType.CLASSROOM_MATERIAL) {
            return "redirect:/classrooms/" + id + "/materials";
        }
        ClassroomModel mem = classroomService.getClassroomMembership(id, currentUser.getId());
        if (mem != null && mem.getRole() == ClassroomRole.STUDENT) {
            return "redirect:/classrooms/" + id + "/student";
        }
        return "redirect:/classrooms/" + id + "/stream";
    }
    // 14. Archive, Restore & Delete Posts
    @PostMapping("/classrooms/{id}/posts/{postId}/archive")
    public String archivePost(
            @PathVariable("id") String id,
            @PathVariable("postId") String postId,
            HttpSession session) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        assignmentService.setPostArchived(postId, currentUser.getId(), true);
        return "redirect:/classrooms/" + id + "/stream";
    }
    @PostMapping("/classrooms/{id}/posts/{postId}/restore")
    public String restorePost(
            @PathVariable("id") String id,
            @PathVariable("postId") String postId,
            HttpSession session) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        assignmentService.setPostArchived(postId, currentUser.getId(), false);
        return "redirect:/classrooms/archive";
    }
    @PostMapping("/classrooms/{id}/posts/{postId}/delete")
    public String deletePost(
            @PathVariable("id") String id,
            @PathVariable("postId") String postId,
            @RequestParam(value = "redirect", required = false) String redirect,
            HttpSession session) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        assignmentService.deletePost(postId, currentUser.getId());
        if ("archive".equals(redirect)) {
            return "redirect:/classrooms/archive";
        }
        return "redirect:/classrooms/" + id + "/stream";
    }
    // 15. Archive, Restore & Delete Assignments
    @PostMapping("/classrooms/{id}/assignments/{assignmentId}/archive")
    public String archiveAssignment(
            @PathVariable("id") String id,
            @PathVariable("assignmentId") String assignmentId,
            HttpSession session) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        assignmentService.setAssignmentArchived(assignmentId, currentUser.getId(), true);
        return "redirect:/classrooms/" + id + "/assignments";
    }
    @PostMapping("/classrooms/{id}/assignments/{assignmentId}/restore")
    public String restoreAssignment(
            @PathVariable("id") String id,
            @PathVariable("assignmentId") String assignmentId,
            HttpSession session) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        assignmentService.setAssignmentArchived(assignmentId, currentUser.getId(), false);
        return "redirect:/classrooms/archive";
    }
    @PostMapping("/classrooms/{id}/assignments/{assignmentId}/delete")
    public String deleteAssignment(
            @PathVariable("id") String id,
            @PathVariable("assignmentId") String assignmentId,
            @RequestParam(value = "redirect", required = false) String redirect,
            HttpSession session) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        assignmentService.deleteAssignment(assignmentId, currentUser.getId());
        if ("archive".equals(redirect)) {
            return "redirect:/classrooms/archive";
        }
        return "redirect:/classrooms/" + id + "/assignments";
    }
}

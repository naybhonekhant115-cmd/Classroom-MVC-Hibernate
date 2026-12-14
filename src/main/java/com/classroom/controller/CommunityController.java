package com.classroom.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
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
import com.classroom.model.ClassroomModel;
import com.classroom.model.ClassroomRole;
import com.classroom.model.CommentTargetType;
import com.classroom.model.PostModel;
import com.classroom.model.PostStatus;
import com.classroom.model.PostVisibility;
import com.classroom.model.UserModel;
import com.classroom.service.AssignmentService;
import com.classroom.service.ClassroomService;
import com.classroom.service.SupportService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class CommunityController {

    private final ClassroomService classroomService;
    private final AssignmentService assignmentService;
    private final SupportService supportService;
    private final ClassroomViewHelper viewHelper;


    // 18. Global Community Feed (Public Feed, Post Creation, File Upload, Comments, Archive & Delete)
    @GetMapping("/community")
    public String showCommunityFeed(
            @RequestParam(value = "q", required = false) String query,
            @RequestParam(value = "tag", required = false) String tagFilter,
            @RequestParam(value = "sort", defaultValue = "hot") String sort,
            HttpSession session,
            Model model) {

        viewHelper.populateSidebarClassrooms(session, model);
        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        String currentUserId = currentUser != null ? currentUser.getId() : null;
        List<PostModel> posts = assignmentService.getPublicCommunityPosts(query, tagFilter, sort, currentUserId);
        model.addAttribute("posts", posts);
        model.addAttribute("activeSort", sort != null ? sort.toLowerCase() : "hot");
        model.addAttribute("activeTag", tagFilter != null ? tagFilter.trim() : "");

        // Build taggable classrooms list with the current user's role (TEACHER, STUDENT, or null if not joined)
        Map<String, ClassroomModel> taggableMap = new LinkedHashMap<>();
        if (currentUser != null) {
            for (ClassroomModel tc : classroomService.getUserClassroomsByRole(currentUser.getId(), ClassroomRole.TEACHER)) {
                taggableMap.put(tc.getId(), tc);
            }
            for (ClassroomModel sc : classroomService.getUserClassroomsByRole(currentUser.getId(), ClassroomRole.STUDENT)) {
                taggableMap.putIfAbsent(sc.getId(), sc);
            }
        }
        for (ClassroomModel pc : classroomService.getAllPublicClassrooms()) {
            taggableMap.putIfAbsent(pc.getId(), pc);
        }
        model.addAttribute("taggableClassrooms", new ArrayList<>(taggableMap.values()));
        model.addAttribute("availableTags", supportService.getTags());

        Map<String, Integer> contributorCounts = new LinkedHashMap<>();
        for (PostModel p : posts) {
            if (p.getAuthorName() != null) {
                contributorCounts.put(p.getAuthorName(), contributorCounts.getOrDefault(p.getAuthorName(), 0) + 1);
            }
        }
        model.addAttribute("topContributors", contributorCounts);
        return "community/community-feed";
    }
    @PostMapping("/community/posts")
    public String createCommunityPost(
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam(value = "visibility", defaultValue = "PUBLIC") PostVisibility visibility,
            @RequestParam(value = "status", defaultValue = "PUBLISHED") PostStatus status,
            @RequestParam(value = "statusOverride", required = false) String statusOverride,
            @RequestParam(value = "taggedClassroomId", required = false) String taggedClassroomId,
            @RequestParam(value = "customTag", required = false) String customTag,
            @RequestParam(value = "customTags", required = false) List<String> customTags,
            @RequestParam(value = "file", required = false) MultipartFile file,
            HttpServletRequest request,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        String combinedTags = customTag;
        if (customTags != null && !customTags.isEmpty()) {
            List<String> cleanTags = new ArrayList<>();
            for (String tg : customTags) {
                if (tg != null && !tg.trim().isEmpty() && !cleanTags.contains(tg.trim())) {
                    cleanTags.add(tg.trim());
                }
            }
            if (!cleanTags.isEmpty()) {
                combinedTags = String.join(", ", cleanTags);
            }
        }
        try {
            PostStatus finalStatus = "DRAFT".equalsIgnoreCase(statusOverride) ? PostStatus.DRAFT : status;
            UploadedFileInfo info = FileUploadUtil.saveFile(file, request);
            assignmentService.createCommunityPost(
                    currentUser.getId(),
                    title,
                    content,
                    visibility,
                    finalStatus,
                    taggedClassroomId,
                    combinedTags,
                    info != null ? info.getFileName() : null,
                    info != null ? info.getFileUrl() : null,
                    info != null ? info.getFileType() : null);

            if (finalStatus == PostStatus.DRAFT || finalStatus == PostStatus.SCHEDULED) {
                return "redirect:/classrooms/drafts";
            }
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/community";
    }
    @PostMapping("/community/posts/{postId}/comments")
    public String addCommunityPostComment(
            @PathVariable("postId") String postId,
            @RequestParam("content") String content,
            HttpSession session) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        assignmentService.addComment(currentUser.getId(), CommentTargetType.POST, postId, content);
        return "redirect:/community";
    }
    @PostMapping("/community/posts/{postId}/comments/{commentId}/delete")
    public String deleteCommunityPostComment(
            @PathVariable("postId") String postId,
            @PathVariable("commentId") String commentId,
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
        return "redirect:/community";
    }
    @PostMapping("/community/posts/{postId}/archive")
    public String archiveCommunityPost(
            @PathVariable("postId") String postId,
            HttpSession session) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        assignmentService.setPostArchived(postId, currentUser.getId(), true);
        return "redirect:/community";
    }
    @PostMapping("/community/posts/{postId}/delete")
    public String deleteCommunityPost(
            @PathVariable("postId") String postId,
            HttpSession session) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        assignmentService.deletePost(postId, currentUser.getId());
        return "redirect:/community";
    }
    @PostMapping("/community/posts/{postId}/vote")
    public String voteCommunityPost(
            @PathVariable("postId") String postId,
            @RequestParam("vote") int vote,
            @RequestParam(value = "sort", defaultValue = "hot") String sort,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            assignmentService.votePost(postId, currentUser.getId(), vote);
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        redirectAttributes.addAttribute("sort", sort);
        return "redirect:/community";
    }
    @PostMapping("/community/posts/{postId}/report")
    public String reportCommunityPost(
            @PathVariable("postId") String postId,
            @RequestParam("reason") String reason,
            @RequestParam(value = "details", required = false) String details,
            @RequestParam(value = "sort", defaultValue = "hot") String sort,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        try {
            long count = assignmentService.reportPost(postId, currentUser.getId(), reason, details);
            if (count >= 10) {
                redirectAttributes.addFlashAttribute(
                        "successMessage",
                        "Report submitted (" + count + " reports). High-priority warning alert has been triggered for the Admin!");
            } else {
                redirectAttributes.addFlashAttribute(
                        "successMessage",
                        "Thank you for your report. Our moderation team will review this post.");
            }
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        redirectAttributes.addAttribute("sort", sort);
        return "redirect:/community";
    }
    // 19. Drafts & Scheduled Posts Page
    @GetMapping("/classrooms/drafts")
    public String showDraftsPage(HttpSession session, Model model) {
        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        viewHelper.populateSidebarClassrooms(session, model);
        model.addAttribute("draftItems", assignmentService.getUserDraftPosts(currentUser.getId()));
        return "community/drafts-scheduled";
    }
    @PostMapping("/classrooms/drafts/{postId}/publish")
    public String publishDraftPost(
            @PathVariable("postId") String postId,
            HttpSession session) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        assignmentService.publishPost(postId, currentUser.getId());
        return "redirect:/community";
    }
    @PostMapping("/classrooms/drafts/{postId}/delete")
    public String deleteDraftPost(
            @PathVariable("postId") String postId,
            HttpSession session) {

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/auth/login";
        }
        assignmentService.deletePost(postId, currentUser.getId());
        return "redirect:/classrooms/drafts";
    }
}

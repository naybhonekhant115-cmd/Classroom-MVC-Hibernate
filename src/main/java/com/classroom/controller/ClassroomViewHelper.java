package com.classroom.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

import com.classroom.model.AssignmentModel;
import com.classroom.model.ClassroomMaterialModel;
import com.classroom.model.ClassroomMemberModel;
import com.classroom.model.ClassroomModel;
import com.classroom.model.ClassroomRole;
import com.classroom.model.ClassworkItemModel;
import com.classroom.model.PostModel;
import com.classroom.model.StreamFeedItemModel;
import com.classroom.model.UserModel;
import com.classroom.service.AssignmentService;
import com.classroom.service.ClassroomService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ClassroomViewHelper {

    private final ClassroomService classroomService;
    private final AssignmentService assignmentService;


    public void populateSidebarClassrooms(HttpSession session, Model model) {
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
    public ClassroomModel populateClassroomHeroStats(String classroomId, HttpSession session, Model model) {
        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        String uid = currentUser != null ? currentUser.getId() : null;
        ClassroomModel classroom = classroomService.getClassroomForUser(classroomId, uid);
        if (classroom.getInviteHash() == null || classroom.getInviteHash().isEmpty()) {
            classroom.setInviteHash(classroomService.ensureInviteHash(classroomId));
        }
        List<PostModel> posts = assignmentService.getClassroomPosts(classroomId);
        List<ClassroomMaterialModel> materials = assignmentService.getClassroomMaterialsForUser(classroomId, uid, classroom.getRole());
        List<AssignmentModel> assignments = assignmentService.getAssignmentsByClassroomForUser(classroomId, uid, classroom.getRole());
        List<ClassworkItemModel> quizzes = assignmentService.getClassworkItemsForUser(classroomId, "QUIZ", uid, classroom.getRole());
        List<ClassworkItemModel> questions = assignmentService.getClassworkItemsForUser(classroomId, "QUESTION", uid, classroom.getRole());
        List<ClassroomMemberModel> members = classroomService.getClassroomMembers(classroomId);

        List<StreamFeedItemModel> streamFeed = new ArrayList<>();
        for (PostModel p : posts) {
            StreamFeedItemModel item = new StreamFeedItemModel();
            item.setItemType("POST");
            item.setSortTime(p.getCreatedAt());
            item.setPost(p);
            streamFeed.add(item);
        }
        for (ClassroomMaterialModel mat : materials) {
            StreamFeedItemModel item = new StreamFeedItemModel();
            item.setItemType("MATERIAL");
            item.setSortTime(mat.getUploadedAt());
            item.setMaterial(mat);
            streamFeed.add(item);
        }
        for (AssignmentModel asg : assignments) {
            StreamFeedItemModel item = new StreamFeedItemModel();
            item.setItemType("ASSIGNMENT");
            item.setSortTime(asg.getCreatedAt());
            item.setAssignment(asg);
            streamFeed.add(item);
        }
        for (ClassworkItemModel qz : quizzes) {
            StreamFeedItemModel item = new StreamFeedItemModel();
            item.setItemType("QUIZ");
            item.setSortTime(qz.getCreatedAt());
            item.setClasswork(qz);
            streamFeed.add(item);
        }
        for (ClassworkItemModel qs : questions) {
            StreamFeedItemModel item = new StreamFeedItemModel();
            item.setItemType("QUESTION");
            item.setSortTime(qs.getCreatedAt());
            item.setClasswork(qs);
            streamFeed.add(item);
        }
        streamFeed.sort((a, b) -> {
            LocalDateTime ta = a.getSortTime() != null ? a.getSortTime() : LocalDateTime.MIN;
            LocalDateTime tb = b.getSortTime() != null ? b.getSortTime() : LocalDateTime.MIN;
            return tb.compareTo(ta);
        });

        long teacherCount = 0;
        long studentCount = 0;
        for (ClassroomMemberModel m : members) {
            if (m.getRole() == ClassroomRole.TEACHER) {
                teacherCount++;
            } else {
                studentCount++;
            }
        }

        model.addAttribute("classroom", classroom);
        model.addAttribute("classroomReviews", classroomService.getClassroomReviews(classroomId));
        model.addAttribute("classroomPosts", posts);
        model.addAttribute("materials", materials);
        model.addAttribute("assignments", assignments);
        model.addAttribute("quizzes", quizzes);
        model.addAttribute("questions", questions);
        model.addAttribute("streamFeed", streamFeed);
        model.addAttribute("streamTotalCount", streamFeed.size());
        model.addAttribute("members", members);
        model.addAttribute("postsCount", posts.size());
        model.addAttribute("materialsCount", materials.size());
        model.addAttribute("assignmentsCount", assignments.size());
        model.addAttribute("quizzesCount", quizzes.size());
        model.addAttribute("questionsCount", questions.size());
        model.addAttribute("peopleCount", members.size());
        model.addAttribute("teacherCount", teacherCount);
        model.addAttribute("studentCount", studentCount);
        return classroom;
    }
}

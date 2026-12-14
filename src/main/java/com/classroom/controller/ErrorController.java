package com.classroom.controller;

import java.util.List;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.classroom.model.ClassroomModel;
import com.classroom.model.ClassroomRole;
import com.classroom.model.UserModel;
import com.classroom.service.ClassroomService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ErrorController {

    private final ClassroomService classroomService;

    @RequestMapping({"/error", "/error/error"})
    public String handleError(
            @RequestParam(value = "code", required = false) Integer paramCode,
            HttpServletRequest request,
            Model model) {

        HttpSession session = request.getSession(false);
        UserModel currentUser = (session != null) ? (UserModel) session.getAttribute("currentUser") : null;
        if (currentUser != null) {
            try {
                List<ClassroomModel> teaching = classroomService.getUserClassroomsByRole(currentUser.getId(), ClassroomRole.TEACHER);
                List<ClassroomModel> enrolled = classroomService.getUserClassroomsByRole(currentUser.getId(), ClassroomRole.STUDENT);
                model.addAttribute("teachingClassrooms", teaching);
                model.addAttribute("enrolledClassrooms", enrolled);
                model.addAttribute("teachingCount", teaching.size());
                model.addAttribute("enrolledCount", enrolled.size());
            } catch (RuntimeException ignored) {
            }
        }

        Object statusObj = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Object uriObj = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        Object exceptionObj = request.getAttribute(RequestDispatcher.ERROR_EXCEPTION);

        int code = 404;
        if (paramCode != null && paramCode == 500) {
            code = 500;
        } else if (statusObj != null) {
            int statusCode = Integer.parseInt(statusObj.toString());
            if (statusCode >= 500) {
                code = 500;
            }
        } else if (exceptionObj != null) {
            code = 500;
        }

        model.addAttribute("errorCode", code);
        model.addAttribute("requestUri", uriObj != null ? uriObj.toString() : request.getRequestURI());
        return "error/error";
    }

}
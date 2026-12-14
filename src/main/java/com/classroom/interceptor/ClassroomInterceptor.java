package com.classroom.interceptor;

import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import com.classroom.model.ClassroomModel;
import com.classroom.model.ClassroomRole;
import com.classroom.model.UserModel;
import com.classroom.service.ClassroomService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ClassroomInterceptor implements HandlerInterceptor {

    private final ClassroomService classroomService;

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {

        // 1. Block logged-out users
        HttpSession session = request.getSession(false);
        UserModel currentUser = (session != null) ? (UserModel) session.getAttribute("currentUser") : null;
        if (currentUser == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return false;
        }

        // 2. Resolve classroom {id} from path variables or URI path
        String classroomId = extractClassroomId(request);
        if (classroomId == null || classroomId.trim().isEmpty()) {
            return true;
        }

        // 3. Block logged-in users who do NOT belong to this specific classroom
        ClassroomModel membership = classroomService.getClassroomMembership(classroomId, currentUser.getId());
        if (membership == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return false;
        }

        String path = getRelativePath(request);
        boolean isTeacher = membership.getRole() == ClassroomRole.TEACHER;

        // 4. Block access to banned classrooms (unless currentUser is ADMIN)
        if (Boolean.TRUE.equals(membership.getBanned()) && currentUser.getRole() != com.classroom.model.Role.ADMIN) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return false;
        }

        // 5. Archived classrooms are strictly read-only: allow GET viewing for all members, block mutations (except owner /restore)
        if (Boolean.TRUE.equals(membership.getArchived())) {
            if (!"GET".equalsIgnoreCase(request.getMethod()) && !path.endsWith("/restore")) {
                String referer = request.getHeader("Referer");
                if (referer != null && !referer.trim().isEmpty()) {
                    response.sendRedirect(referer);
                } else {
                    String fallback = isTeacher ? "/classrooms/" + classroomId + "/stream" : "/classrooms/" + classroomId + "/student";
                    response.sendRedirect(request.getContextPath() + fallback);
                }
                return false;
            }
        }

        if (!isTeacher && isTeacherOnlyEndpoint(path)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return false;
        }

        return true;
    }

    @SuppressWarnings("unchecked")
    private String extractClassroomId(HttpServletRequest request) {
        Object attr = request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        if (attr instanceof Map<?, ?>) {
            Map<String, String> vars = (Map<String, String>) attr;
            String id = vars.get("id");
            if (id != null && !id.isEmpty()) {
                return id;
            }
        }

        String path = getRelativePath(request);
        if (path.startsWith("/classrooms/")) {
            String remainder = path.substring("/classrooms/".length());
            int slash = remainder.indexOf('/');
            String firstSegment = (slash >= 0) ? remainder.substring(0, slash) : remainder;
            if (!firstSegment.isEmpty()
                    && !"my".equals(firstSegment)
                    && !"create".equals(firstSegment)
                    && !"join".equals(firstSegment)
                    && !"invite".equals(firstSegment)
                    && !"archive".equals(firstSegment)
                    && !"drafts".equals(firstSegment)
                    && !"community".equals(firstSegment)
                    && !"enroll".equals(firstSegment)
                    && !"requests".equals(firstSegment)) {
                return firstSegment;
            }
        }
        return null;
    }

    private String getRelativePath(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String ctx = request.getContextPath();
        String path = (ctx != null && !ctx.isEmpty() && uri.startsWith(ctx))
                ? uri.substring(ctx.length())
                : uri;
        while (path.length() > 1 && path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        return path;
    }

    private boolean isTeacherOnlyEndpoint(String path) {
        return path.endsWith("/settings")
                || path.endsWith("/archive")
                || path.endsWith("/restore")
                || (path.endsWith("/delete") && !path.contains("/comments/"))
                || path.endsWith("/regenerate-code")
                || path.endsWith("/materials/upload")
                || path.endsWith("/posts")
                || path.endsWith("/assignments/create")
                || path.endsWith("/quizzes/create")
                || path.endsWith("/questions/create")
                || path.endsWith("/reveal")
                || path.endsWith("/grade")
                || path.endsWith("/remove")
                || path.endsWith("/promote")
                || path.endsWith("/revoke")
                || path.endsWith("/complete")
                || (path.contains("/people/requests/") && path.endsWith("/review"))
                || (path.contains("/assignments/") && path.endsWith("/materials"));
    }
}

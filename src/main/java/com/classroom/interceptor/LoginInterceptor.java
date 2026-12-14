package com.classroom.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.classroom.model.UserModel;
import com.classroom.service.UserService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class LoginInterceptor implements HandlerInterceptor {

    private final UserService userService;

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {

        HttpSession session = request.getSession(false);
        String uri = request.getRequestURI();
        String ctx = request.getContextPath();
        String path = (ctx != null && !ctx.isEmpty() && uri.startsWith(ctx))
                ? uri.substring(ctx.length())
                : uri;
        while (path.length() > 1 && path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        boolean isGet = "GET".equalsIgnoreCase(request.getMethod());

        if (session == null || session.getAttribute("currentUser") == null) {
            if ("/classrooms/create".equals(path) || "/classrooms/join".equals(path)) {
                response.sendRedirect(request.getContextPath() + "/auth/login");
                return false;
            }
            boolean isPublicExploreOrCommunity = isGet && (
                    "/".equals(path)
                    || "/explore".equals(path)
                    || (path.startsWith("/explore/") && !path.endsWith("/checkout"))
                    || "/community".equals(path));
            if (isPublicExploreOrCommunity) {
                return true;
            }
            if (path.startsWith("/explore/") || path.startsWith("/community/")) {
                response.sendRedirect(request.getContextPath() + "/auth/login");
                return false;
            }
            boolean isPublicProfileView = isGet && path.startsWith("/profile/")
                    && !"/profile/settings".equals(path)
                    && !"/profile/update".equals(path)
                    && !"/profile/change-password".equals(path)
                    && !"/profile/forgot-password-otp".equals(path)
                    && !path.startsWith("/profile/certificates/");
            if (isPublicProfileView) {
                return true;
            }
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return false;
        }

        UserModel currentUser = (UserModel) session.getAttribute("currentUser");
        try {
            UserModel freshUser = userService.getById(currentUser.getId());
            if (freshUser == null || Boolean.TRUE.equals(freshUser.getBanned())) {
                boolean wasBanned = freshUser != null && Boolean.TRUE.equals(freshUser.getBanned());
                session.invalidate();
                response.sendRedirect(request.getContextPath() + "/auth/login" + (wasBanned ? "?banned=1" : ""));
                return false;
            }
            session.setAttribute("currentUser", freshUser);
        } catch (RuntimeException e) {
            session.invalidate();
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return false;
        }

        return true;
    }

}

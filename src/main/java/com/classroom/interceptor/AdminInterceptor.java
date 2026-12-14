package com.classroom.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.classroom.model.Role;
import com.classroom.model.UserModel;

@Component
public class AdminInterceptor implements HandlerInterceptor{
	
	@Override
	public boolean preHandle(
			HttpServletRequest request,
			HttpServletResponse response,
			Object handler) throws Exception{
		
		HttpSession session = request.getSession(false);
		if(session == null || session.getAttribute("currentUser") == null) {
			
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
			return false;
		}
		
		UserModel user = (UserModel) session.getAttribute("currentUser");
		
		Role role = user.getRole();
		if(role != Role.ADMIN) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
			return false;
		}
		
		return true;
		
	
	}
}

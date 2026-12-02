package com.example.backcore.security;

import com.example.backcore.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Resolves the local user id once per API request and stores it as a request
 * attribute. Keeping it here means every endpoint (including the ones that do
 * not use the id) provisions the Keycloak-to-local-user mapping on first use.
 */
public class CurrentUserInterceptor implements HandlerInterceptor {

	public static final String USER_ID_ATTRIBUTE = CurrentUserInterceptor.class.getName() + ".userId";

	private final UserService userService;

	public CurrentUserInterceptor(UserService userService) {
		this.userService = userService;
	}

	@Override
	public boolean preHandle(
			HttpServletRequest request,
			HttpServletResponse response,
			Object handler) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication instanceof JwtAuthenticationToken jwtAuthentication) {
			long userId = userService.resolveId(jwtAuthentication.getToken().getSubject());
			request.setAttribute(USER_ID_ATTRIBUTE, userId);
		}

		return true;
	}

}

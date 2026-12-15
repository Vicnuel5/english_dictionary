package com.example.backcore.config.web;

import org.springframework.core.MethodParameter;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * Resolves {@link UserId}-annotated controller parameters from the
 * {@code user_id} claim of the Keycloak access token.
 *
 * <p>IAM resolves the Keycloak subject to the sequential application user id
 * when the token is issued, so this resolver never queries a database or calls
 * IAM while handling a request.
 */
public class UserIdArgumentResolver implements HandlerMethodArgumentResolver {

	private static final String USER_ID_CLAIM = "user_id";

	@Override
	public boolean supportsParameter(MethodParameter parameter) {
		return parameter.hasParameterAnnotation(UserId.class)
				&& parameter.getParameterType() == long.class;
	}

	@Override
	public Object resolveArgument(
			MethodParameter parameter,
			ModelAndViewContainer mavContainer,
			NativeWebRequest webRequest,
			WebDataBinderFactory binderFactory) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication instanceof JwtAuthenticationToken jwtAuthentication) {
			Object claim = jwtAuthentication.getToken().getClaim(USER_ID_CLAIM);

			if (claim instanceof Long userId) {
				return userId;
			}
		}

		throw new InsufficientAuthenticationException("The access token does not contain a valid user_id claim.");
	}

}

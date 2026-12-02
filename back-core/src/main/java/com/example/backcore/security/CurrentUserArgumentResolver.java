package com.example.backcore.security;

import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * Resolves parameters annotated with {@link CurrentUser} from the id stored by
 * {@link CurrentUserInterceptor}.
 */
public class CurrentUserArgumentResolver implements HandlerMethodArgumentResolver {

	@Override
	public boolean supportsParameter(MethodParameter parameter) {
		return parameter.hasParameterAnnotation(CurrentUser.class)
				&& (parameter.getParameterType() == long.class
						|| parameter.getParameterType() == Long.class);
	}

	@Override
	public Object resolveArgument(
			MethodParameter parameter,
			ModelAndViewContainer mavContainer,
			NativeWebRequest webRequest,
			WebDataBinderFactory binderFactory) {
		Object userId = webRequest.getAttribute(
				CurrentUserInterceptor.USER_ID_ATTRIBUTE,
				RequestAttributes.SCOPE_REQUEST);

		if (userId instanceof Long id) {
			return id;
		}

		throw new IllegalStateException("Current user is not available for this request.");
	}

}

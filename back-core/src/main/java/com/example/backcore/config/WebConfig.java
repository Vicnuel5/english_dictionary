package com.example.backcore.config;

import com.example.backcore.security.CurrentUserArgumentResolver;
import com.example.backcore.security.CurrentUserInterceptor;
import com.example.backcore.service.UserService;
import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.HandlerTypePredicate;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Registers the {@code /api} prefix, the current-user interceptor and the
 * {@code @CurrentUser} argument resolver.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

	private final UserService userService;

	public WebConfig(UserService userService) {
		this.userService = userService;
	}

	@Override
	public void configurePathMatch(PathMatchConfigurer configurer) {
		configurer.addPathPrefix(
				"/api",
				HandlerTypePredicate.forBasePackage("com.example.backcore.controller"));
	}

	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(new CurrentUserInterceptor(userService))
				.addPathPatterns("/api/**");
	}

	@Override
	public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
		resolvers.add(new CurrentUserArgumentResolver());
	}

}

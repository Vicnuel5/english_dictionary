package com.example.backcore.config.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Secures the API with access tokens issued by Keycloak.
 *
 * The backend is a stateless OAuth2 resource server: every request must carry
 * a valid Bearer token. Tokens are validated against Keycloak's JWKS endpoint
 * and must have been issued by the configured realm.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfigurer {

	/**
	 * Configures the stateless filter chain: validates Keycloak access tokens
	 * and authorizes each endpoint by realm role. Roles from
	 * {@code realm_access.roles} are mapped to {@code ROLE_*} authorities by
	 * the JWT converter configured in {@code application.properties}.
	 */
	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			.csrf(csrf -> csrf.disable())
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authorizeHttpRequests(authorize -> authorize
				.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
				.requestMatchers("/error").permitAll()
				.requestMatchers(HttpMethod.GET, "/api/word-types", "/api/word-types/**").hasAnyRole("user", "linguist")
				.requestMatchers("/api/word-types", "/api/word-types/**").hasRole("linguist")
				.requestMatchers("/api/word-factory", "/api/word-factory/**").hasRole("user")
				.requestMatchers("/api/word-search", "/api/word-search/**").hasRole("user")
				.anyRequest().denyAll())
			.oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));

		return http.build();
	}

	/**
	 * Builds the decoder from the JWKS endpoint instead of discovering it from
	 * the issuer. This keeps application startup independent from Keycloak;
	 * the keys are downloaded lazily on the first token validation.
	 */
	@Bean
	JwtDecoder jwtDecoder(
			@Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}") String issuerUri,
			@Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri}") String jwkSetUri) {
		NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();
		decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(issuerUri));
		return decoder;
	}

}

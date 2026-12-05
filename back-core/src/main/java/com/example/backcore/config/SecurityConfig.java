package com.example.backcore.config;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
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
public class SecurityConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
				.csrf(csrf -> csrf.disable())
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(authorize -> authorize
						.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
						.requestMatchers("/error").permitAll()
						// Word factory needs the list to fill its type selector, so
						// reading word types is available to both roles. Managing
						// types remains a linguist-only operation.
						.requestMatchers(HttpMethod.GET, "/api/word-types", "/api/word-types/**")
								.hasAnyRole("user", "linguist")
						.requestMatchers("/api/word-types", "/api/word-types/**").hasRole("linguist")
						// Word creation/editing and word search are user features.
						.requestMatchers(
								"/api/word-factory", "/api/word-factory/**",
								"/api/word-search", "/api/word-search/**")
								.hasRole("user")
						.requestMatchers("/api/**").hasRole("user")
						.anyRequest().authenticated())
				.oauth2ResourceServer(oauth2 -> oauth2.jwt(
						jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));

		return http.build();
	}

	/**
	 * Maps Keycloak realm roles (`realm_access.roles`) to Spring Security
	 * authorities with the conventional `ROLE_` prefix.
	 */
	private JwtAuthenticationConverter jwtAuthenticationConverter() {
		JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
		converter.setJwtGrantedAuthoritiesConverter(jwt -> {
			Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
			if (realmAccess == null) {
				return List.of();
			}

			Object roles = realmAccess.get("roles");
			if (!(roles instanceof Collection<?> roleNames)) {
				return List.of();
			}

			return roleNames.stream()
					.filter(String.class::isInstance)
					.map(String.class::cast)
					.<GrantedAuthority>map(role -> new SimpleGrantedAuthority("ROLE_" + role))
					.toList();
		});
		return converter;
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

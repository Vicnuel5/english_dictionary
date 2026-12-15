package com.example.backcore;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

@SpringBootTest
class BackCoreApplicationTests {

	@Autowired
	private JwtAuthenticationConverter jwtAuthenticationConverter;

	@Test
	void contextLoads() {
	}

	@Test
	void mapsKeycloakRealmRolesToAuthorities() {
		Jwt jwt = Jwt.withTokenValue("token")
				.header("alg", "none")
				.claim("realm_access", Map.of("roles", List.of("user", "linguist")))
				.build();

		Set<String> authorities = jwtAuthenticationConverter.convert(jwt)
				.getAuthorities()
				.stream()
				.map(authority -> authority.getAuthority())
				.filter(authority -> authority.startsWith("ROLE_"))
				.collect(Collectors.toSet());

		assertEquals(Set.of("ROLE_user", "ROLE_linguist"), authorities);
	}

}

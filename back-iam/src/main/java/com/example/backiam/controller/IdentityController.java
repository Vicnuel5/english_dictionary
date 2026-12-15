package com.example.backiam.controller;

import com.example.backiam.dto.IdentityRequestDTO;
import com.example.backiam.dto.IdentityResponseDTO;
import com.example.backiam.service.IdentityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Internal endpoint used by the Keycloak protocol mapper.
 *
 * <p>Keycloak never calls this endpoint from the browser. The mapper resolves
 * the Keycloak subject to the sequential application user id and copies it
 * into the {@code user_id} claim of the access token.
 */
@Slf4j
@RestController
@RequestMapping("/internal/identity")
@RequiredArgsConstructor
public class IdentityController {

	private final IdentityService identityService;

	/**
	 * Resolves a Keycloak identity, creating the application user on first use.
	 *
	 * @param request Keycloak id
	 * @return the stable sequential application user id for that identity
	 */
	@PostMapping
	public IdentityResponseDTO resolve(@Valid @RequestBody IdentityRequestDTO request) {
		log.info("Resolving identity for keycloakId='{}'", request.getKeycloakId());
		return identityService.resolve(request);
	}

}

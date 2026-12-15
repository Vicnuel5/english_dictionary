package com.example.backiam.service;

import com.example.backiam.dto.IdentityRequestDTO;
import com.example.backiam.dto.IdentityResponseDTO;
import com.example.backiam.repository.IdentityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Resolves Keycloak identities to the sequential application user id owned by IAM.
 */
@Service
@RequiredArgsConstructor
public class IdentityService {

	private final IdentityRepository identityRepository;

	/**
	 * Returns the application user id for the supplied Keycloak identity,
	 * creating the identity on first use.
	 *
	 * @param request Keycloak identity
	 * @return stable sequential application user id
	 */
	public IdentityResponseDTO resolve(IdentityRequestDTO request) {
		String keycloakId = request.getKeycloakId();

		if (!identityRepository.exists(keycloakId)) {
			identityRepository.insert(keycloakId);
		}

		long userId = identityRepository.find(keycloakId)
			.orElseThrow(() -> new IllegalStateException(
				"Could not resolve the application user_id."));
		return new IdentityResponseDTO(userId);
	}

}

package com.example.backcore.service;

import com.example.backcore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Resolves the local user id from the Keycloak subject carried by the access
 * token.
 */
@Service
@RequiredArgsConstructor
public class UserService {

	private final UserRepository userRepository;

	public long resolveId(String keycloakId) {
		if (keycloakId == null || keycloakId.isBlank()) {
			throw new IllegalStateException("The authenticated token has no subject.");
		}

		return userRepository.findOrCreateId(keycloakId);
	}

}

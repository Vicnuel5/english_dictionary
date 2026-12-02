package com.example.backcore.service;

import com.example.backcore.repository.UserRepository;

/**
 * Resolves the local user id from the Keycloak subject carried by the access
 * token.
 */
@org.springframework.stereotype.Service
public class UserService {

	private final UserRepository userRepository;

	public UserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	public long resolveId(String keycloakId) {
		if (keycloakId == null || keycloakId.isBlank()) {
			throw new IllegalStateException("The authenticated token has no subject.");
		}

		return userRepository.findOrCreateId(keycloakId);
	}

}

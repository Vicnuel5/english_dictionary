package com.example.backcore.repository;

import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Maps the unique Keycloak identifier (`sub`) to the local user id used by the
 * dictionary tables.
 */
@org.springframework.stereotype.Repository
public class UserRepository {

	private final JdbcClient jdbcClient;

	public UserRepository(JdbcClient jdbcClient) {
		this.jdbcClient = jdbcClient;
	}

	/**
	 * Returns the local id for the given Keycloak subject, creating the mapping
	 * on the first request.
	 *
	 * The insert uses `ON CONFLICT DO NOTHING` so two concurrent first requests
	 * cannot fail on the unique constraint. The following select returns the row
	 * whether this request inserted it or another one did.
	 */
	public long findOrCreateId(String keycloakId) {
		Optional<Long> existing = findId(keycloakId);
		if (existing.isPresent()) {
			return existing.get();
		}

		jdbcClient.sql("""
				INSERT INTO users (keycloak_id)
				VALUES (:keycloakId)
				ON CONFLICT (keycloak_id) DO NOTHING
				""")
				.param("keycloakId", keycloakId)
				.update();

		return findId(keycloakId)
				.orElseThrow(() -> new IllegalStateException("Could not resolve the user."));
	}

	private Optional<Long> findId(String keycloakId) {
		return jdbcClient.sql("""
				SELECT id
				FROM users
				WHERE keycloak_id = :keycloakId
				""")
				.param("keycloakId", keycloakId)
				.query(Long.class)
				.optional();
	}

}

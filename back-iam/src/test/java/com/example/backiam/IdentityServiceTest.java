package com.example.backiam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.backiam.dto.IdentityRequestDTO;
import com.example.backiam.dto.IdentityResponseDTO;
import com.example.backiam.repository.IdentityRepository;
import com.example.backiam.service.IdentityService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class IdentityServiceTest {

	private static final long USER_ID = 42L;

	private final IdentityRepository repository = mock(IdentityRepository.class);
	private final IdentityService service = new IdentityService(repository);

	@Test
	void returnsTheIdOfAnExistingIdentity() {
		when(repository.exists("keycloak-id")).thenReturn(true);
		when(repository.find("keycloak-id")).thenReturn(Optional.of(USER_ID));

		IdentityResponseDTO response = service.resolve(
				new IdentityRequestDTO("keycloak-id"));

		assertEquals(USER_ID, response.getUserId());
		verify(repository).exists("keycloak-id");
		verify(repository, never()).insert("keycloak-id");
		verify(repository).find("keycloak-id");
	}

	@Test
	void createsTheIdentityWhenItDoesNotExist() {
		when(repository.exists("keycloak-id")).thenReturn(false);
		when(repository.find("keycloak-id")).thenReturn(Optional.of(USER_ID));

		IdentityResponseDTO response = service.resolve(
				new IdentityRequestDTO("keycloak-id"));

		assertEquals(USER_ID, response.getUserId());
		verify(repository).exists("keycloak-id");
		verify(repository).insert("keycloak-id");
		verify(repository).find("keycloak-id");
	}

	@Test
	void failsWhenTheIdentityCannotBeResolved() {
		when(repository.exists("keycloak-id")).thenReturn(true);
		when(repository.find("keycloak-id")).thenReturn(Optional.empty());

		assertThrows(
				IllegalStateException.class,
				() -> service.resolve(new IdentityRequestDTO("keycloak-id")));
	}

}

package com.example.backcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.backcore.repository.UserRepository;
import com.example.backcore.service.UserService;
import org.junit.jupiter.api.Test;

class UserServiceTest {

	private final UserRepository repository = mock(UserRepository.class);
	private final UserService service = new UserService(repository);

	@Test
	void returnsTheLocalIdForAKeycloakSubject() {
		when(repository.findOrCreateId("keycloak-subject")).thenReturn(7L);

		assertEquals(7L, service.resolveId("keycloak-subject"));
	}

	@Test
	void rejectsATokenWithoutSubject() {
		assertThrows(IllegalStateException.class, () -> service.resolveId(" "));
		verifyNoInteractions(repository);
	}

}

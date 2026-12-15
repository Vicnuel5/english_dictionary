package com.example.backiam;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.backiam.controller.IdentityController;
import com.example.backiam.dto.IdentityRequestDTO;
import com.example.backiam.dto.IdentityResponseDTO;
import com.example.backiam.service.IdentityService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = IdentityController.class)
class IdentityControllerTest {

	private static final long USER_ID = 42L;

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private IdentityService identityService;

	@Test
	void resolvesAnIdentity() throws Exception {
		when(identityService.resolve(any(IdentityRequestDTO.class)))
				.thenReturn(new IdentityResponseDTO(USER_ID));

		mockMvc.perform(post("/identity")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "keycloakId": "keycloak-id"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.userId").value(USER_ID));
	}

	@Test
	void rejectsAnIdentityWithoutRequiredFields() throws Exception {
		mockMvc.perform(post("/identity")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "keycloakId": " "
								}
								"""))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(identityService);
	}

}

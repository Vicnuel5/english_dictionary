package com.example.backcore;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.backcore.config.security.SecurityConfigurer;
import com.example.backcore.config.web.WebConfigurer;
import com.example.backcore.controller.WordSearchController;
import com.example.backcore.controller.WordFactoryController;
import com.example.backcore.controller.WordTypesController;
import com.example.backcore.dto.SearchRequestDTO;
import com.example.backcore.dto.WordResponseDTO;
import com.example.backcore.dto.SerachResponseDTO;
import com.example.backcore.dto.WordRequestDTO;
import com.example.backcore.dto.WordTypeResponseDTO;
import com.example.backcore.service.WordSearchService;
import com.example.backcore.service.WordFactoryService;
import com.example.backcore.service.WordTypesService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = {
		WordFactoryController.class,
		WordSearchController.class,
		WordTypesController.class
})
@Import({ SecurityConfigurer.class, WebConfigurer.class })
class SecurityConfigTest {

	private static final SimpleGrantedAuthority USER = new SimpleGrantedAuthority("ROLE_user");
	private static final SimpleGrantedAuthority LINGUIST = new SimpleGrantedAuthority("ROLE_linguist");
	private static final long LOCAL_USER_ID = 42L;
	private static final long WORD_ID = 3L;

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private WordFactoryService wordFactoryService;

	@MockitoBean
	private WordSearchService wordSearchService;

	@MockitoBean
	private WordTypesService wordTypesService;

	@MockitoBean
	private JwtDecoder jwtDecoder;

	@Test
	void rejectsRequestsWithoutAccessToken() throws Exception {
		mockMvc.perform(get("/api/word-types"))
				.andExpect(status().isUnauthorized())
				.andExpect(header().string("WWW-Authenticate", containsString("Bearer")));
	}

	@Test
	void rejectsUsersWithoutRoles() throws Exception {
		mockMvc.perform(get("/api/word-types").with(jwt()))
				.andExpect(status().isForbidden());
	}

	@Test
	void allowsUsersToReadWordTypes() throws Exception {
		when(wordTypesService.getAll()).thenReturn(List.of(new WordTypeResponseDTO((short) 1, "noun")));

		mockMvc.perform(get("/api/word-types").with(jwt().authorities(USER)))
				.andExpect(status().isOk())
				.andExpect(content().json("""
						[
						  {"id": 1, "wordType": "noun"}
						]
						"""));
	}

	@Test
	void allowsLinguistsToReadWordTypes() throws Exception {
		when(wordTypesService.getAll()).thenReturn(List.of(new WordTypeResponseDTO((short) 1, "noun")));

		mockMvc.perform(get("/api/word-types").with(jwt().authorities(LINGUIST)))
				.andExpect(status().isOk());
	}

	@Test
	void rejectsUsersFromChangingWordTypes() throws Exception {
		mockMvc.perform(post("/api/word-types")
						.with(jwt().authorities(USER))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"wordType\": \"noun\"}"))
				.andExpect(status().isForbidden());
	}

	@Test
	void allowsLinguistsToChangeWordTypes() throws Exception {
		mockMvc.perform(post("/api/word-types")
						.with(jwt().authorities(LINGUIST))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"wordType\": \"noun\"}"))
				.andExpect(status().isNoContent());
	}

	@Test
	void rejectsBlankWordPayloads() throws Exception {
		mockMvc.perform(post("/api/word-factory")
						.with(userJwt())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "word": " ",
								  "translation": "hola",
								  "wordTypeId": 1
								}
								"""))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(wordFactoryService);
	}

	@Test
	void rejectsBlankWordTypeNames() throws Exception {
		mockMvc.perform(post("/api/word-types")
						.with(jwt().authorities(LINGUIST))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"wordType\": \"  \"}"))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(wordTypesService);
	}

	@Test
	void allowsUsersToSearchWordsWithTheTokenUserId() throws Exception {
		when(wordSearchService.search(eq(LOCAL_USER_ID), any(SearchRequestDTO.class)))
				.thenReturn(new SerachResponseDTO<>(List.of(), 1, 20, 0, 0));

		mockMvc.perform(post("/api/word-search")
						.with(userJwt())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "query": "app",
								  "page": 1,
								  "size": 20
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(content().json("""
						{
						  "content": [],
						  "page": 1,
						  "size": 20,
						  "totalElements": 0,
						  "totalPages": 0
						}
						"""));

		ArgumentCaptor<SearchRequestDTO> request = ArgumentCaptor.forClass(SearchRequestDTO.class);
		verify(wordSearchService).search(eq(LOCAL_USER_ID), request.capture());
		assertEquals("app", request.getValue().getQuery());
		assertEquals(1, request.getValue().getPage());
		assertEquals(20, request.getValue().getSize());
	}

	@Test
	void allowsUsersToSearchWithoutAQuery() throws Exception {
		when(wordSearchService.search(eq(LOCAL_USER_ID), any(SearchRequestDTO.class)))
				.thenReturn(new SerachResponseDTO<>(List.of(), 0, 20, 0, 0));

		mockMvc.perform(post("/api/word-search")
						.with(userJwt())
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"page\": 0, \"size\": 20}"))
				.andExpect(status().isOk());

		ArgumentCaptor<SearchRequestDTO> request = ArgumentCaptor.forClass(SearchRequestDTO.class);
		verify(wordSearchService).search(eq(LOCAL_USER_ID), request.capture());
		assertNull(request.getValue().getQuery());
		assertEquals(0, request.getValue().getPage());
		assertEquals(20, request.getValue().getSize());
	}

	@Test
	void rejectsSearchWithoutABody() throws Exception {
		mockMvc.perform(post("/api/word-search")
						.with(userJwt()))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(wordSearchService);
	}

	@Test
	void rejectsSearchWithoutPaginationValues() throws Exception {
		mockMvc.perform(post("/api/word-search")
						.with(userJwt())
						.contentType(MediaType.APPLICATION_JSON)
						.content("{}"))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(wordSearchService);
	}

	@Test
	void rejectsSearchWithNullPaginationValues() throws Exception {
		mockMvc.perform(post("/api/word-search")
						.with(userJwt())
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"page\": null, \"size\": null}"))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(wordSearchService);
	}

	@Test
	void rejectsSearchPagesBelowZero() throws Exception {
		mockMvc.perform(post("/api/word-search")
						.with(userJwt())
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"page\": -1, \"size\": 20}"))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(wordSearchService);
	}

	@Test
	void rejectsSearchSizesOutsideTheAllowedRange() throws Exception {
		mockMvc.perform(post("/api/word-search")
						.with(userJwt())
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"page\": 0, \"size\": 0}"))
				.andExpect(status().isBadRequest());

		mockMvc.perform(post("/api/word-search")
						.with(userJwt())
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"page\": 0, \"size\": 101}"))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(wordSearchService);
	}

	@Test
	void allowsUsersToLoadAWordForEditing() throws Exception {
		when(wordFactoryService.get(LOCAL_USER_ID, WORD_ID))
				.thenReturn(new WordResponseDTO(WORD_ID, "hello", "hola", (short) 1, "noun"));

		mockMvc.perform(get("/api/word-factory/{id}", WORD_ID)
						.with(userJwt()))
				.andExpect(status().isOk())
				.andExpect(content().json("""
						{
						  "id": 3,
						  "word": "hello",
						  "translation": "hola",
						  "wordTypeId": 1,
						  "wordType": "noun"
						}
						"""));
	}

	@Test
	void passesTheTokenUserIdWhenAddingWords() throws Exception {
		mockMvc.perform(post("/api/word-factory")
						.with(userJwt())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "word": "hello",
								  "translation": "hola",
								  "wordTypeId": 1
								}
								"""))
				.andExpect(status().isNoContent());

		verify(wordFactoryService).add(eq(LOCAL_USER_ID), any(WordRequestDTO.class));
	}

	@Test
	void updatesAWordForTheUser() throws Exception {
		mockMvc.perform(put("/api/word-factory/{id}", WORD_ID)
						.with(userJwt())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "word": "hello",
								  "translation": "hola",
								  "wordTypeId": 1
								}
								"""))
				.andExpect(status().isNoContent());

		verify(wordFactoryService).update(
				eq(LOCAL_USER_ID), eq(WORD_ID), any(WordRequestDTO.class));
	}

	@Test
	void allowsUsersToDeleteTheirWords() throws Exception {
		mockMvc.perform(delete("/api/word-factory/{id}", WORD_ID)
						.with(userJwt()))
				.andExpect(status().isNoContent());

		verify(wordFactoryService).delete(LOCAL_USER_ID, WORD_ID);
	}

	@Test
	void rejectsTokensWithoutTheApplicationUserId() throws Exception {
		mockMvc.perform(post("/api/word-search")
						.with(jwt().authorities(USER))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"page\": 0, \"size\": 20}"))
				.andExpect(status().isUnauthorized());

		verifyNoInteractions(wordSearchService);
	}

	@Test
	void rejectsTokensWithAnInvalidApplicationUserId() throws Exception {
		mockMvc.perform(post("/api/word-search")
						.with(jwt()
								.jwt(token -> token.claim("user_id", "not-a-number"))
								.authorities(USER))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"page\": 0, \"size\": 20}"))
				.andExpect(status().isUnauthorized());

		verifyNoInteractions(wordSearchService);
	}

	@Test
	void rejectsLinguistsFromSearch() throws Exception {
		mockMvc.perform(post("/api/word-search").with(jwt().authorities(LINGUIST)))
				.andExpect(status().isForbidden());
	}

	@Test
	void rejectsLinguistsFromWordFactory() throws Exception {
		mockMvc.perform(post("/api/word-factory")
						.with(jwt().authorities(LINGUIST))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "word": "hello",
								  "translation": "hola",
								  "wordTypeId": 1
								}
								"""))
				.andExpect(status().isForbidden());
	}

	private static JwtRequestPostProcessor userJwt() {
		return jwt()
				.jwt(token -> token.claim("user_id", LOCAL_USER_ID))
				.authorities(USER);
	}

}

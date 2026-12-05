package com.example.backcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.backcore.dto.SearchRequestDTO;
import com.example.backcore.dto.WordResponseDTO;
import com.example.backcore.dto.SerachResponseDTO;
import com.example.backcore.repository.WordSearchRepository;
import com.example.backcore.service.WordSearchService;
import java.util.List;
import org.junit.jupiter.api.Test;

class WordSearchServiceTest {

	private static final long USER_ID = 42L;

	private final WordSearchRepository wordSearchRepository = mock(WordSearchRepository.class);
	private final WordSearchService service = new WordSearchService(wordSearchRepository);

	@Test
	void searchesOnlyTheCurrentUsersWords() {
		when(wordSearchRepository.countAll(USER_ID)).thenReturn(0L);
		when(wordSearchRepository.findAll(USER_ID, 20, 0)).thenReturn(List.of());

		SerachResponseDTO<WordResponseDTO> response =
				service.search(USER_ID, request("", 0, 20));

		assertEquals(0, response.getTotalElements());
		verify(wordSearchRepository).countAll(USER_ID);
		verify(wordSearchRepository).findAll(USER_ID, 20, 0);
	}

	@Test
	void searchesAllWordsWhenTheQueryIsNull() {
		when(wordSearchRepository.countAll(USER_ID)).thenReturn(0L);
		when(wordSearchRepository.findAll(USER_ID, 20, 0)).thenReturn(List.of());

		service.search(USER_ID, request(null, 0, 20));

		verify(wordSearchRepository).countAll(USER_ID);
		verify(wordSearchRepository).findAll(USER_ID, 20, 0);
	}

	@Test
	void filtersByTheTrimmedQuery() {
		when(wordSearchRepository.countByContaining(USER_ID, "app")).thenReturn(1L);
		when(wordSearchRepository.findByContaining(USER_ID, "app", 20, 0))
				.thenReturn(List.of(new WordResponseDTO(1L, "apple", "manzana", (short) 1, "noun")));

		SerachResponseDTO<WordResponseDTO> response =
				service.search(USER_ID, request("  app  ", 0, 20));

		assertEquals(1, response.getTotalElements());
		assertEquals("apple", response.getContent().get(0).getWord());
		verify(wordSearchRepository).countByContaining(USER_ID, "app");
		verify(wordSearchRepository).findByContaining(USER_ID, "app", 20, 0);
	}

	private static SearchRequestDTO request(String query, int page, int size) {
		SearchRequestDTO request = new SearchRequestDTO();
		request.setQuery(query);
		request.setPage(page);
		request.setSize(size);
		return request;
	}

}

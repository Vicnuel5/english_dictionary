package com.example.backcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.backcore.dto.WordDTO;
import com.example.backcore.dto.PageResponseDTO;
import com.example.backcore.repository.SearchRepository;
import com.example.backcore.service.SearchService;
import java.util.List;
import org.junit.jupiter.api.Test;

class SearchServiceTest {

	private static final long USER_ID = 42L;

	private final SearchRepository searchRepository = mock(SearchRepository.class);
	private final SearchService service = new SearchService(searchRepository);

	@Test
	void searchesOnlyTheCurrentUsersWords() {
		when(searchRepository.countAll(USER_ID)).thenReturn(0L);
		when(searchRepository.findAll(USER_ID, 20, 0)).thenReturn(List.of());

		PageResponseDTO<WordDTO> response = service.searchWords(USER_ID, "", 0, 20);

		assertEquals(0, response.getTotalElements());
		verify(searchRepository).countAll(USER_ID);
		verify(searchRepository).findAll(USER_ID, 20, 0);
	}

}

package com.example.backcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyShort;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.backcore.dto.WordResponseDTO;
import com.example.backcore.dto.WordRequestDTO;
import com.example.backcore.repository.WordSearchRepository;
import com.example.backcore.repository.WordFactoryRepository;
import com.example.backcore.repository.WordTypesRepository;
import com.example.backcore.service.WordFactoryService;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class WordFactoryServiceTest {

	private static final long USER_ID = 42L;
	private static final long WORD_ID = 7L;
	private static final short WORD_TYPE_ID = 1;
	private static final WordResponseDTO ENTRY = new WordResponseDTO(
			WORD_ID, "hello", "hola", WORD_TYPE_ID, "noun");
	private static final WordRequestDTO REQUEST = new WordRequestDTO("hello", "hola", WORD_TYPE_ID);

	private final WordFactoryRepository wordFactoryRepository = mock(WordFactoryRepository.class);
	private final WordSearchRepository wordSearchRepository = mock(WordSearchRepository.class);
	private final WordTypesRepository wordTypesRepository = mock(WordTypesRepository.class);
	private final WordFactoryService service = new WordFactoryService(
			wordFactoryRepository, wordSearchRepository, wordTypesRepository);

	@Test
	void addsAWordForTheCurrentUser() {
		service.add(USER_ID, REQUEST);

		verify(wordFactoryRepository).save(USER_ID, "hello", "hola", WORD_TYPE_ID);
	}

	@Test
	void readsAWordScopedToTheCurrentUser() {
		when(wordSearchRepository.findById(USER_ID, WORD_ID)).thenReturn(Optional.of(ENTRY));

		assertEquals(ENTRY, service.get(USER_ID, WORD_ID));
	}

	@Test
	void rejectsAWordOwnedByAnotherUser() {
		when(wordSearchRepository.exists(USER_ID, WORD_ID)).thenReturn(false);

		assertThrows(
				NoSuchElementException.class,
				() -> service.update(USER_ID, WORD_ID, REQUEST));

		verify(wordFactoryRepository, never())
				.update(anyLong(), anyLong(), anyString(), anyString(), anyShort());
	}

	@Test
	void updatesAWordWhenTheTypeExists() {
		when(wordSearchRepository.exists(USER_ID, WORD_ID)).thenReturn(true);
		when(wordTypesRepository.exists(WORD_TYPE_ID)).thenReturn(true);

		service.update(USER_ID, WORD_ID, REQUEST);

		verify(wordFactoryRepository).update(
				USER_ID, WORD_ID, "hello", "hola", WORD_TYPE_ID);
	}

	@Test
	void rejectsAnUnknownWordType() {
		when(wordSearchRepository.exists(USER_ID, WORD_ID)).thenReturn(true);
		when(wordTypesRepository.exists(WORD_TYPE_ID)).thenReturn(false);

		assertThrows(
				IllegalArgumentException.class,
				() -> service.update(USER_ID, WORD_ID, REQUEST));

		verify(wordFactoryRepository, never())
				.update(anyLong(), anyLong(), anyString(), anyString(), anyShort());
	}

	@Test
	void deletesAWordScopedToTheCurrentUser() {
		when(wordSearchRepository.exists(USER_ID, WORD_ID)).thenReturn(true);

		service.delete(USER_ID, WORD_ID);

		verify(wordFactoryRepository).delete(USER_ID, WORD_ID);
	}

}

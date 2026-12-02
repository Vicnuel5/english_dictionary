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

import com.example.backcore.dto.DictionaryEntryDTO;
import com.example.backcore.dto.PageResponseDTO;
import com.example.backcore.dto.WordRequestDTO;
import com.example.backcore.repository.Repository;
import com.example.backcore.service.Service;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ServiceTest {

	private static final long USER_ID = 42L;
	private static final long WORD_ID = 7L;
	private static final DictionaryEntryDTO ENTRY = new DictionaryEntryDTO(
			WORD_ID, "hello", "hola", (short) 1, "noun");
	private static final WordRequestDTO REQUEST = new WordRequestDTO("hello", "hola", (short) 1);

	private final Repository repository = mock(Repository.class);
	private final Service service = new Service(repository);

	@Test
	void searchesOnlyTheCurrentUsersWords() {
		when(repository.countAll(USER_ID)).thenReturn(0L);
		when(repository.findAll(USER_ID, 20, 0)).thenReturn(List.of());

		PageResponseDTO<DictionaryEntryDTO> response = service.searchWords(USER_ID, "", 0, 20);

		assertEquals(0, response.totalElements());
		verify(repository).countAll(USER_ID);
		verify(repository).findAll(USER_ID, 20, 0);
	}

	@Test
	void readsAWordScopedToTheCurrentUser() {
		when(repository.findById(USER_ID, WORD_ID)).thenReturn(Optional.of(ENTRY));

		assertEquals(ENTRY, service.getWord(USER_ID, WORD_ID));
	}

	@Test
	void rejectsAWordOwnedByAnotherUser() {
		when(repository.existsWord(USER_ID, WORD_ID)).thenReturn(false);

		assertThrows(
				NoSuchElementException.class,
				() -> service.updateWord(USER_ID, WORD_ID, REQUEST));

		verify(repository, never())
				.updateWord(anyLong(), anyLong(), anyString(), anyString(), anyShort());
	}

}

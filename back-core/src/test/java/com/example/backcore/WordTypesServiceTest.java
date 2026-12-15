package com.example.backcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyShort;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.backcore.dto.WordTypeResponseDTO;
import com.example.backcore.dto.WordTypeRequestDTO;
import com.example.backcore.repository.WordTypesRepository;
import com.example.backcore.service.WordTypesService;
import java.util.List;
import org.junit.jupiter.api.Test;

class WordTypesServiceTest {

	private static final short WORD_TYPE_ID = 1;

	private final WordTypesRepository wordTypesRepository = mock(WordTypesRepository.class);
	private final WordTypesService service = new WordTypesService(wordTypesRepository);

	@Test
	void listsAllWordTypes() {
		when(wordTypesRepository.findAll())
				.thenReturn(List.of(new WordTypeResponseDTO(WORD_TYPE_ID, "noun")));

		List<WordTypeResponseDTO> wordTypes = service.getAll();

		assertEquals(1, wordTypes.size());
		assertEquals(WORD_TYPE_ID, wordTypes.get(0).getId());
		assertEquals("noun", wordTypes.get(0).getWordType());
	}

	@Test
	void trimsTheNameWhenAddingAWordType() {
		service.add(new WordTypeRequestDTO("  noun  "));

		verify(wordTypesRepository).insert("noun");
	}

	@Test
	void rejectsRenamingToADuplicateName() {
		when(wordTypesRepository.exists(WORD_TYPE_ID)).thenReturn(true);
		when(wordTypesRepository.exists(WORD_TYPE_ID, "noun")).thenReturn(true);

		assertThrows(
				IllegalStateException.class,
				() -> service.update(WORD_TYPE_ID, new WordTypeRequestDTO("noun")));

		verify(wordTypesRepository, never()).update(anyShort(), anyString());
	}

	@Test
	void rejectsDeletingAWordTypeInUse() {
		when(wordTypesRepository.exists(WORD_TYPE_ID)).thenReturn(true);
		when(wordTypesRepository.existsInDictionary(WORD_TYPE_ID)).thenReturn(true);

		assertThrows(
				IllegalStateException.class,
				() -> service.delete(WORD_TYPE_ID));

		verify(wordTypesRepository, never()).delete(anyShort());
	}

}

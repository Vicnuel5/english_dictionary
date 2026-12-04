package com.example.backcore.service;

import com.example.backcore.dto.WordTypeDTO;
import com.example.backcore.dto.WordTypeRequestDTO;
import com.example.backcore.repository.WordTypesRepository;
import java.util.List;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Business logic for the shared word-type catalogue.
 *
 * <p>Word types are common to all users; authorization for changing them is
 * enforced by the security configuration and the controller.
 */
@Service
@RequiredArgsConstructor
public class WordTypesService {

	private final WordTypesRepository wordTypesRepository;

	/**
	 * Returns all word types available for classifying words.
	 *
	 * @return all word types ordered by name
	 */
	public List<WordTypeDTO> listWordTypes() {
		return wordTypesRepository.findAllWordTypes();
	}

	/**
	 * Creates a new word type.
	 *
	 * <p>The name is trimmed before it is stored.
	 *
	 * @param request word type to create
	 */
	public void addWordType(WordTypeRequestDTO request) {
		wordTypesRepository.saveWordType(request.getWordType().trim());
	}

	/**
	 * Renames an existing word type.
	 *
	 * <p>The name is trimmed before it is stored. The duplicate check is
	 * case-insensitive and excludes the type being renamed.
	 *
	 * @param id word type identifier
	 * @param request new word type name
	 * @throws NoSuchElementException if the word type does not exist
	 * @throws IllegalStateException if another word type already uses that name
	 */
	public void updateWordType(short id, WordTypeRequestDTO request) {
		if (!wordTypesRepository.existsWordType(id)) {
			throw new NoSuchElementException("Word type not found.");
		}

		String wordType = request.getWordType().trim();

		if (wordTypesRepository.existsWordTypeName(wordType, id)) {
			throw new IllegalStateException("Word type already exists.");
		}

		wordTypesRepository.updateWordType(id, wordType);
	}

	/**
	 * Deletes a word type.
	 *
	 * <p>A word type that is still referenced by dictionary entries cannot be
	 * deleted.
	 *
	 * @param id word type identifier
	 * @throws NoSuchElementException if the word type does not exist
	 * @throws IllegalStateException if the word type is still in use
	 */
	public void deleteWordType(short id) {
		if (!wordTypesRepository.existsWordType(id)) {
			throw new NoSuchElementException("Word type not found.");
		}

		if (wordTypesRepository.isWordTypeInUse(id)) {
			throw new IllegalStateException("Word type is in use.");
		}

		wordTypesRepository.deleteWordType(id);
	}

}

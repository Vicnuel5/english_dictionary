package com.example.backcore.service;

import com.example.backcore.dto.WordDTO;
import com.example.backcore.dto.WordRequestDTO;
import com.example.backcore.repository.SearchRepository;
import com.example.backcore.repository.WordFactoryRepository;
import com.example.backcore.repository.WordTypesRepository;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Business logic for creating, editing, reading and deleting the words owned
 * by a user.
 *
 * <p>Every operation receives the local user id resolved from the access token
 * and delegates to the user-scoped repository methods, so a user cannot read
 * or modify another user's words.
 */
@Service
@RequiredArgsConstructor
public class WordFactoryService {

	private final WordFactoryRepository wordFactoryRepository;
	private final SearchRepository searchRepository;
	private final WordTypesRepository wordTypesRepository;

	/**
	 * Stores a new word for the given user.
	 *
	 * <p>The word and translation are trimmed before they are stored.
	 *
	 * @param userId local user id resolved from the access token
	 * @param request word data to store
	 */
	public void addWord(long userId, WordRequestDTO request) {
		wordFactoryRepository.save(
				userId,
				request.getWord().trim(),
				request.getTranslation().trim(),
				request.getWordTypeId());
	}

	/**
	 * Updates a word owned by the given user.
	 *
	 * <p>The word and translation are trimmed before they are stored. A word
	 * that does not exist or belongs to another user is reported as not found.
	 *
	 * @param userId local user id resolved from the access token
	 * @param wordId word identifier
	 * @param request new word data
	 * @throws NoSuchElementException if the word does not exist for the user
	 * @throws IllegalArgumentException if the word type does not exist
	 */
	public void updateWord(long userId, long wordId, WordRequestDTO request) {
		if (!searchRepository.exists(userId, wordId)) {
			throw new NoSuchElementException("Word not found.");
		}

		if (!wordTypesRepository.existsWordType(request.getWordTypeId())) {
			throw new IllegalArgumentException("Word type not found.");
		}

		wordFactoryRepository.update(
				userId,
				wordId,
				request.getWord().trim(),
				request.getTranslation().trim(),
				request.getWordTypeId());
	}

	/**
	 * Returns a word owned by the given user.
	 *
	 * @param userId local user id resolved from the access token
	 * @param wordId word identifier
	 * @return the requested word
	 * @throws NoSuchElementException if the word does not exist for the user
	 */
	public WordDTO getWord(long userId, long wordId) {
		return searchRepository.findById(userId, wordId)
				.orElseThrow(() -> new NoSuchElementException("Word not found."));
	}

	/**
	 * Deletes a word owned by the given user.
	 *
	 * @param userId local user id resolved from the access token
	 * @param wordId word identifier
	 * @throws NoSuchElementException if the word does not exist for the user
	 */
	public void deleteWord(long userId, long wordId) {
		if (!searchRepository.exists(userId, wordId)) {
			throw new NoSuchElementException("Word not found.");
		}

		wordFactoryRepository.delete(userId, wordId);
	}

}

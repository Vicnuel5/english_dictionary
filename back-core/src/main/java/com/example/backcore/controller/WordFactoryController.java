package com.example.backcore.controller;

import com.example.backcore.dto.DictionaryEntryDTO;
import com.example.backcore.dto.WordRequestDTO;
import com.example.backcore.security.CurrentUser;
import com.example.backcore.service.Service;
import java.util.NoSuchElementException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints used by the word factory to create, edit and delete the
 * authenticated user's words.
 *
 * <p>Every operation is scoped to the user resolved from the access token;
 * the request body cannot choose the owner. Requires the {@code user} role.
 */
@RestController
@RequestMapping("/word-factory")
public class WordFactoryController {

	private static final Logger log = LoggerFactory.getLogger(WordFactoryController.class);

	private final Service service;

	public WordFactoryController(Service service) {
		this.service = service;
	}

	/**
	 * Returns one word owned by the authenticated user so it can be loaded into
	 * the edit form.
	 *
	 * <p>A word owned by another user is reported as not found, so the response
	 * does not reveal whether that identifier exists.
	 *
	 * @param userId local user id resolved from the access token
	 * @param id word identifier
	 * @return 200 with the word when it exists and belongs to the current user,
	 *         or 404 when it does not exist or belongs to another user
	 */
	@GetMapping("/{id}")
	public ResponseEntity<DictionaryEntryDTO> getWord(
			@CurrentUser long userId,
			@PathVariable long id) {
		try {
			return ResponseEntity.ok(service.getWord(userId, id));
		} catch (NoSuchElementException exception) {
			return ResponseEntity.notFound().build();
		}
	}

	/**
	 * Adds a word to the authenticated user's dictionary.
	 *
	 * <p>Word, translation and word type are required.
	 *
	 * @param userId local user id resolved from the access token
	 * @param request word data to store
	 * @return 204 on success, or 400 when the payload is invalid or the word
	 *         type does not exist
	 */
	@PostMapping
	public ResponseEntity<Void> addWord(
			@CurrentUser long userId,
			@RequestBody WordRequestDTO request) {
		log.info("Word received: userId='{}', word='{}', translation='{}', wordTypeId='{}'",
				userId, request.word(), request.translation(), request.wordTypeId());

		try {
			service.addWord(userId, request);
			return ResponseEntity.noContent().build();
		} catch (IllegalArgumentException exception) {
			return ResponseEntity.badRequest().build();
		} catch (DataIntegrityViolationException exception) {
			return ResponseEntity.badRequest().build();
		}
	}

	/**
	 * Updates a word owned by the authenticated user.
	 *
	 * <p>A word that does not exist or belongs to another user is reported as
	 * not found, preserving the same isolation as reads.
	 *
	 * @param userId local user id resolved from the access token
	 * @param id word identifier
	 * @param request new word data
	 * @return 204 on success, 400 when the payload is invalid or the word type
	 *         does not exist, or 404 when the word does not belong to the
	 *         current user
	 */
	@PutMapping("/{id}")
	public ResponseEntity<Void> updateWord(
			@CurrentUser long userId,
			@PathVariable long id,
			@RequestBody WordRequestDTO request) {
		log.info("Word update received: userId='{}', id='{}', word='{}', translation='{}', wordTypeId='{}'",
				userId, id, request.word(), request.translation(), request.wordTypeId());

		try {
			service.updateWord(userId, id, request);
			return ResponseEntity.noContent().build();
		} catch (IllegalArgumentException exception) {
			return ResponseEntity.badRequest().build();
		} catch (NoSuchElementException exception) {
			return ResponseEntity.notFound().build();
		} catch (DataIntegrityViolationException exception) {
			return ResponseEntity.badRequest().build();
		}
	}

	/**
	 * Deletes a word owned by the authenticated user.
	 *
	 * @param userId local user id resolved from the access token
	 * @param id word identifier
	 * @return 204 on success, or 404 when the word does not exist or belongs to
	 *         another user
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteWord(
			@CurrentUser long userId,
			@PathVariable long id) {
		log.info("Word delete received: userId='{}', id='{}'", userId, id);

		try {
			service.deleteWord(userId, id);
			return ResponseEntity.noContent().build();
		} catch (NoSuchElementException exception) {
			return ResponseEntity.notFound().build();
		}
	}

}

package com.example.backcore.controller;

import com.example.backcore.dto.WordDTO;
import com.example.backcore.dto.WordRequestDTO;
import com.example.backcore.security.CurrentUser;
import com.example.backcore.service.WordFactoryService;
import jakarta.validation.Valid;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
@RestController
@RequestMapping("/word-factory")
@RequiredArgsConstructor
public class WordFactoryController {

	private final WordFactoryService wordFactoryService;

	/**
	 * Returns one word owned by the authenticated user so it can be loaded into
	 * the edit form.
	 *
	 * <p>A word owned by another user is reported as not found, so the response
	 * does not reveal whether that identifier exists.
	 *
	 * @param uid local user id resolved from the access token
	 * @param id word identifier
	 * @return 200 with the word when it exists and belongs to the current user,
	 *         or 404 when it does not exist or belongs to another user
	 */
	@GetMapping("/{id}")
	public ResponseEntity<WordDTO> getWord(
			@CurrentUser long uid,
			@PathVariable long id) {
		try {
			return ResponseEntity.ok(wordFactoryService.getWord(uid, id));
		} catch (NoSuchElementException exception) {
			return ResponseEntity.notFound().build();
		}
	}

	/**
	 * Adds a word to the authenticated user's dictionary.
	 *
	 * <p>Word, translation and word type are required.
	 *
	 * @param uid local user id resolved from the access token
	 * @param request word data to store
	 * @return 204 on success, or 400 when the payload is invalid or the word
	 *         type does not exist
	 */
	@PostMapping
	public ResponseEntity<Void> addWord(
			@CurrentUser long uid,
			@Valid @RequestBody WordRequestDTO request) {
		log.info("Word received: uid='{}', word='{}', translation='{}', wordTypeId='{}'",
				uid, request.getWord(), request.getTranslation(), request.getWordTypeId());

		try {
			wordFactoryService.addWord(uid, request);
			return ResponseEntity.noContent().build();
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
	 * @param uid local user id resolved from the access token
	 * @param id word identifier
	 * @param request new word data
	 * @return 204 on success, 400 when the payload is invalid or the word type
	 *         does not exist, or 404 when the word does not belong to the
	 *         current user
	 */
	@PutMapping("/{id}")
	public ResponseEntity<Void> updateWord(
			@CurrentUser long uid,
			@PathVariable long id,
			@Valid @RequestBody WordRequestDTO request) {
		log.info("Word update received: uid='{}', id='{}', word='{}', translation='{}', wordTypeId='{}'",
				uid, id, request.getWord(), request.getTranslation(), request.getWordTypeId());

		try {
			wordFactoryService.updateWord(uid, id, request);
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
	 * @param uid local user id resolved from the access token
	 * @param id word identifier
	 * @return 204 on success, or 404 when the word does not exist or belongs to
	 *         another user
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteWord(
			@CurrentUser long uid,
			@PathVariable long id) {
		log.info("Word delete received: uid='{}', id='{}'", uid, id);

		try {
			wordFactoryService.deleteWord(uid, id);
			return ResponseEntity.noContent().build();
		} catch (NoSuchElementException exception) {
			return ResponseEntity.notFound().build();
		}
	}

}

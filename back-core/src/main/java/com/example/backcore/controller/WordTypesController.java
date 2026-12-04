package com.example.backcore.controller;

import com.example.backcore.dto.WordTypeDTO;
import com.example.backcore.dto.WordTypeRequestDTO;
import com.example.backcore.service.Service;
import java.util.List;
import java.util.NoSuchElementException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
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
 * Endpoints for reading and managing the shared word-type catalogue.
 *
 * <p>Reading is available to both {@code user} and {@code linguist} roles
 * because the word form needs the list to populate its type selector.
 * Creating, renaming and deleting types require the {@code linguist} role.
 */
@RestController
@RequestMapping("/word-types")
public class WordTypesController {

	private static final Logger log = LoggerFactory.getLogger(WordTypesController.class);

	private final Service service;

	public WordTypesController(Service service) {
		this.service = service;
	}

	/**
	 * Returns all word types available for classifying words.
	 *
	 * <p>Both {@code user} and {@code linguist} roles may call this endpoint.
	 *
	 * @return all word types ordered by name
	 */
	@GetMapping
	public List<WordTypeDTO> listWordTypes() {
		return service.listWordTypes();
	}

	/**
	 * Creates a new word type.
	 *
	 * <p>Requires the {@code linguist} role.
	 *
	 * @param request word type to create
	 * @return 204 on success, 400 when the name is blank, or 409 when the word
	 *         type already exists
	 */
	@PostMapping
	public ResponseEntity<Void> addWordType(@RequestBody WordTypeRequestDTO request) {
		try {
			service.addWordType(request);
			return ResponseEntity.noContent().build();
		} catch (IllegalArgumentException exception) {
			return ResponseEntity.badRequest().build();
		} catch (DuplicateKeyException exception) {
			return ResponseEntity.status(HttpStatus.CONFLICT).build();
		}
	}

	/**
	 * Renames an existing word type.
	 *
	 * <p>Requires the {@code linguist} role.
	 *
	 * @param id word type identifier
	 * @param request new word type name
	 * @return 204 on success, 400 when the name is blank, 404 when the word type
	 *         does not exist, or 409 when another word type already uses that
	 *         name
	 */
	@PutMapping("/{id}")
	public ResponseEntity<Void> updateWordType(
			@PathVariable short id,
			@RequestBody WordTypeRequestDTO request) {
		log.info("Word type update received: id='{}', wordType='{}'", id, request.wordType());

		try {
			service.updateWordType(id, request);
			return ResponseEntity.noContent().build();
		} catch (IllegalArgumentException exception) {
			return ResponseEntity.badRequest().build();
		} catch (NoSuchElementException exception) {
			return ResponseEntity.notFound().build();
		} catch (IllegalStateException | DataIntegrityViolationException exception) {
			return ResponseEntity.status(HttpStatus.CONFLICT).build();
		}
	}

	/**
	 * Deletes a word type.
	 *
	 * <p>A word type that is still referenced by dictionary entries cannot be
	 * deleted. Requires the {@code linguist} role.
	 *
	 * @param id word type identifier
	 * @return 204 on success, 404 when the word type does not exist, or 409 when
	 *         it is still in use by at least one word
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteWordType(@PathVariable short id) {
		log.info("Word type delete received: id='{}'", id);

		try {
			service.deleteWordType(id);
			return ResponseEntity.noContent().build();
		} catch (NoSuchElementException exception) {
			return ResponseEntity.notFound().build();
		} catch (IllegalStateException | DataIntegrityViolationException exception) {
			return ResponseEntity.status(HttpStatus.CONFLICT).build();
		}
	}

}

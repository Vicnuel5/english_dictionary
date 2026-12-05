package com.example.backcore.controller;

import com.example.backcore.dto.SearchRequestDTO;
import com.example.backcore.dto.WordResponseDTO;
import com.example.backcore.dto.SerachResponseDTO;
import com.example.backcore.security.CurrentUser;
import com.example.backcore.service.WordSearchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints used by the word-search section to find the authenticated user's words.
 *
 * <p>Results are always scoped to the user resolved from the access token;
 * words owned by another user are never returned. Requires the {@code user}
 * role.
 */
@RestController
@RequestMapping("/word-search")
@RequiredArgsConstructor
public class WordSearchController {

	private final WordSearchService wordSearchService;

	/**
	 * Returns a page of words owned by the authenticated user.
	 *
	 * <p>The request body is required and must include {@code page} and
	 * {@code size}. If {@code query} is missing, null or blank, every word is
	 * included; otherwise only words containing it are returned, using a
	 * case-insensitive match. Pagination is zero-based; {@code page} must be
	 * zero or greater and {@code size} between 1 and 100. Results never include
	 * words owned by another user.
	 *
	 * @param userId local user id resolved from the access token
	 * @param request search filter and pagination
	 * @return a page with the matching words and its pagination metadata
	 */
	@PostMapping
	public SerachResponseDTO<WordResponseDTO> search(
			@CurrentUser long userId,
			@Valid @RequestBody SearchRequestDTO request) {
		return wordSearchService.search(userId, request);
	}

}

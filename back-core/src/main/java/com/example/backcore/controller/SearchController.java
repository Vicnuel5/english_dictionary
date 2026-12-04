package com.example.backcore.controller;

import com.example.backcore.dto.DictionaryEntryDTO;
import com.example.backcore.dto.PageResponseDTO;
import com.example.backcore.security.CurrentUser;
import com.example.backcore.service.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints used by the search section to find the authenticated user's words.
 *
 * <p>Results are always scoped to the user resolved from the access token;
 * words owned by another user are never returned. Requires the {@code user}
 * role.
 */
@RestController
@RequestMapping("/search")
public class SearchController {

	private final Service service;

	public SearchController(Service service) {
		this.service = service;
	}

	/**
	 * Returns a page of words owned by the authenticated user.
	 *
	 * <p>If {@code query} is not blank, only words containing it are returned;
	 * the match is case-insensitive. Results never include words owned by
	 * another user. Pagination is zero-based, the default page size is 20 and
	 * the maximum is 100.
	 *
	 * @param userId local user id resolved from the access token
	 * @param query optional case-insensitive word filter; blank returns all words
	 * @param page zero-based page number; negative values are treated as zero
	 * @param size requested page size; values below 1 use 20 and values above 100 are capped
	 * @return a page with the matching words and its pagination metadata
	 */
	@GetMapping
	public PageResponseDTO<DictionaryEntryDTO> searchWords(
			@CurrentUser long userId,
			@RequestParam(name = "q", defaultValue = "") String query,
			@RequestParam(name = "page", defaultValue = "0") int page,
			@RequestParam(name = "size", defaultValue = "20") int size) {
		return service.searchWords(userId, query, page, size);
	}

}

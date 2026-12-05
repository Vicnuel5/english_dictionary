package com.example.backcore.service;

import com.example.backcore.dto.SearchRequestDTO;
import com.example.backcore.dto.WordResponseDTO;
import com.example.backcore.dto.SerachResponseDTO;
import com.example.backcore.repository.WordSearchRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Business logic for searching the words owned by a user.
 *
 * <p>Results are scoped to the supplied user id and never include words owned
 * by another user. Pagination parameters are normalized before querying the
 * repository.
 */
@Service
@RequiredArgsConstructor
public class WordSearchService {

	private final WordSearchRepository wordSearchRepository;

	/**
	 * Returns a page of words owned by the given user.
	 *
	 * <p>If the request {@code query} is null or blank, every word is included;
	 * otherwise only words containing it are returned, using a case-insensitive
	 * match. Pagination values are validated by {@link SearchRequestDTO} before
	 * this method is called.
	 *
	 * @param userId local user id resolved from the access token
	 * @param request search filter and pagination
	 * @return a page with the matching words and its pagination metadata
	 */
	public SerachResponseDTO<WordResponseDTO> search(long userId, SearchRequestDTO request) {
		String trimmedQuery = request.getQuery() == null ? "" : request.getQuery().trim();
		int pageNumber = request.getPage();
		int pageSize = request.getSize();

		long totalElements = trimmedQuery.isEmpty()
				? wordSearchRepository.countAll(userId)
				: wordSearchRepository.countByContaining(userId, trimmedQuery);

		int totalPages = (int) ((totalElements + pageSize - 1) / pageSize);
		long offset = (long) pageNumber * pageSize;

		List<WordResponseDTO> content = trimmedQuery.isEmpty()
				? wordSearchRepository.findAll(userId, pageSize, offset)
				: wordSearchRepository.findByContaining(userId, trimmedQuery, pageSize, offset);

		return new SerachResponseDTO<>(content, pageNumber, pageSize, totalElements, totalPages);
	}

}

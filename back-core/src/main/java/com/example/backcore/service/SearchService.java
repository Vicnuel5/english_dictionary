package com.example.backcore.service;

import com.example.backcore.dto.WordDTO;
import com.example.backcore.dto.PageResponseDTO;
import com.example.backcore.repository.SearchRepository;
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
public class SearchService {

	private static final int DEFAULT_PAGE_SIZE = 20;
	private static final int MAX_PAGE_SIZE = 100;

	private final SearchRepository searchRepository;

	/**
	 * Returns a page of words owned by the given user.
	 *
	 * <p>If {@code query} is null or blank, every word is included; otherwise
	 * only words containing it are returned, using a case-insensitive match.
	 * Negative page numbers are treated as zero. A size below 1 uses the default
	 * of 20 and a size above 100 is capped at 100.
	 *
	 * @param userId local user id resolved from the access token
	 * @param query optional case-insensitive word filter; blank returns all words
	 * @param page zero-based page number
	 * @param size requested page size
	 * @return a page with the matching words and its pagination metadata
	 */
	public PageResponseDTO<WordDTO> searchWords(
			long userId,
			String query,
			int page,
			int size) {
		int pageSize = size <= 0 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);
		int pageNumber = Math.max(page, 0);
		String trimmedQuery = query == null ? "" : query.trim();

		long totalElements = trimmedQuery.isEmpty()
				? searchRepository.countAll(userId)
				: searchRepository.countByWordContaining(userId, trimmedQuery);

		int totalPages = (int) ((totalElements + pageSize - 1) / pageSize);
		long offset = (long) pageNumber * pageSize;

		List<WordDTO> content = trimmedQuery.isEmpty()
				? searchRepository.findAll(userId, pageSize, offset)
				: searchRepository.findByWordContaining(userId, trimmedQuery, pageSize, offset);

		return new PageResponseDTO<>(content, pageNumber, pageSize, totalElements, totalPages);
	}

}

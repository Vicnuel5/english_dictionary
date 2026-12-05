package com.example.backcore.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Generic paginated response returned by list endpoints.
 *
 * <p>Used by the search endpoint to return one page of results together with
 * the metadata needed to render pagination controls. {@code page} is
 * zero-based, {@code size} is the effective page size after normalization and
 * {@code totalPages} is derived from {@code totalElements}.
 *
 * @param <T> type of the items contained in the page
 */
@Getter
@AllArgsConstructor
public class SerachResponseDTO<T> {

	private List<T> content;
	private int page;
	private int size;
	private long totalElements;
	private int totalPages;

}

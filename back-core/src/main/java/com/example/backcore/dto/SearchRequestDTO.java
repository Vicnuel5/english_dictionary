package com.example.backcore.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request payload used to search the authenticated user's words.
 *
 * <p>The request body is required and both pagination values must be present.
 * {@code query} is optional: when it is missing, null or blank, all words are
 * returned; otherwise only words containing it are returned, using a
 * case-insensitive match. Bean Validation keeps the page non-negative and the
 * size between 1 and 100 before the controller delegates to the service. The
 * owner is resolved from the access token and is never read from this payload.
 */
@Getter
@Setter
@NoArgsConstructor
public class SearchRequestDTO {

	private String query;

	@NotNull(message = "Page is required.")
	@PositiveOrZero(message = "Page must be zero or greater.")
	private Integer page;

	@NotNull(message = "Size is required.")
	@Min(value = 1, message = "Size must be at least 1.")
	@Max(value = 100, message = "Size must be at most 100.")
	private Integer size;

}

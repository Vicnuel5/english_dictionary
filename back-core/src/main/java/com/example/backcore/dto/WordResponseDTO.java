package com.example.backcore.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Read model for one word returned to clients.
 *
 * <p>Used by the word-factory edit endpoint and by search results. The word
 * type name is included so the client can render the entry without a second
 * request. The owner is deliberately absent: every query is scoped to the
 * authenticated user.
 */
@Getter
@AllArgsConstructor
public class WordResponseDTO {

	private Long id;
	private String word;
	private String translation;
	private Short wordTypeId;
	private String wordType;

}

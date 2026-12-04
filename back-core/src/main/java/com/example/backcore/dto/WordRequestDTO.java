package com.example.backcore.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request payload used to create or update a word.
 *
 * <p>Contains only the data supplied by the client: the word, its translation
 * and the selected word type. The owner is resolved from the access token and
 * is never read from this payload. Bean Validation runs before the controller
 * delegates to the service.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WordRequestDTO {

	@NotBlank(message = "Word is required.")
	private String word;

	@NotBlank(message = "Translation is required.")
	private String translation;

	@NotNull(message = "Word type is required.")
	private Short wordTypeId;

}

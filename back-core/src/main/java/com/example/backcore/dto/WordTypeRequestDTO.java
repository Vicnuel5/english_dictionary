package com.example.backcore.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request payload used to create or rename a word type.
 *
 * <p>Only the name is supplied by the client; when renaming, the identifier
 * comes from the path. The service trims the name and enforces a
 * case-insensitive uniqueness check. Bean Validation runs before the
 * controller delegates to the service.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WordTypeRequestDTO {

	@NotBlank(message = "Word type is required.")
	@Size(max = 64, message = "Word type must be at most 64 characters.")
	private String wordType;

}

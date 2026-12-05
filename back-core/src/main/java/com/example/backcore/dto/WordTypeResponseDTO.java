package com.example.backcore.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Read model for one entry in the shared word-type catalogue.
 *
 * <p>Returned by the word-types listing endpoint and consumed by the word form
 * to populate its type selector. Word types are shared by all users.
 */
@Getter
@AllArgsConstructor
public class WordTypeResponseDTO {

	private short id;
	private String wordType;

}

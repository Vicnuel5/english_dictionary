package com.example.backiam.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Stable application identity returned to the Keycloak mapper.
 *
 * <p>The mapper writes this sequential value into the {@code user_id} claim of
 * the token. Business services never need to query IAM while handling a
 * request.
 */
@Getter
@AllArgsConstructor
public class IdentityResponseDTO {

	private long userId;

}

package com.example.backiam.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Keycloak identity sent by the protocol mapper.
 *
 * <p>The Keycloak subject uniquely identifies the account. IAM maps it to a
 * sequential application user id.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class IdentityRequestDTO {

	@NotBlank(message = "Keycloak id is required.")
	private String keycloakId;

}

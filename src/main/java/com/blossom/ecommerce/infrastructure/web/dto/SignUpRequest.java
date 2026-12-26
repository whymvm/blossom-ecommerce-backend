package com.blossom.ecommerce.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.NonNull;

public record SignUpRequest(
		@Schema(example = "Ana")
		@NotBlank @Size(max = 255) @Pattern(regexp = NO_NULL_CHARACTER, message = NOT_ALLOWED) String name,
		@Schema(example = "ana@example.com")
		@NotBlank @Size(max = 255) @Pattern(regexp = NO_NULL_CHARACTER, message = NOT_ALLOWED) String email,
		@Schema(example = "my-password-123") @NotBlank String password) {

	/** PostgreSQL cannot save the character with code 0 in a text. */
	static final String NO_NULL_CHARACTER = "[^\\x00]*";

	static final String NOT_ALLOWED = "has a character that is not allowed";

	@Override
	public @NonNull String toString() {
		return "SignUpRequest[name=%s, email=%s]".formatted(name, email);
	}

}

package com.blossom.ecommerce.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.NonNull;

public record RegisterRequest(@NotBlank @Size(max = 255) @Pattern(regexp = NO_NULL_CHARACTER, message = NOT_ALLOWED) String name,
							  @NotBlank @Size(max = 255) @Pattern(regexp = NO_NULL_CHARACTER, message = NOT_ALLOWED) String email,
							  @NotBlank String password) {

	/** PostgreSQL cannot save the character with code 0 in a text. */
	static final String NO_NULL_CHARACTER = "[^\\x00]*";

	static final String NOT_ALLOWED = "has a character that is not allowed";

	@Override
	public @NonNull String toString() {
		return "RegisterRequest[name=%s, email=%s]".formatted(name, email);
	}

}

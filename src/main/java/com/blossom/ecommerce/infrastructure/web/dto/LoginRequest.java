package com.blossom.ecommerce.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.jspecify.annotations.NonNull;

public record LoginRequest(
		@NotBlank @Pattern(regexp = RegisterRequest.NO_NULL_CHARACTER, message = RegisterRequest.NOT_ALLOWED) String email,
		@NotBlank String password) {

	@Override
	public @NonNull String toString() {
		return "LoginRequest[email=%s]".formatted(email);
	}

}

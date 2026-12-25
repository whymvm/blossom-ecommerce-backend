package com.blossom.ecommerce.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.jspecify.annotations.NonNull;

public record SignInRequest(
		@NotBlank @Pattern(regexp = SignUpRequest.NO_NULL_CHARACTER, message = SignUpRequest.NOT_ALLOWED) String email,
		@NotBlank String password) {

	@Override
	public @NonNull String toString() {
		return "SignInRequest[email=%s]".formatted(email);
	}

}

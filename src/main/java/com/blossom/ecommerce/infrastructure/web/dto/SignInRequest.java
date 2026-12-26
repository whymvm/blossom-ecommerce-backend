package com.blossom.ecommerce.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.jspecify.annotations.NonNull;

public record SignInRequest(
		@Schema(example = "ana@example.com")
		@NotBlank @Pattern(regexp = SignUpRequest.NO_NULL_CHARACTER, message = SignUpRequest.NOT_ALLOWED) String email,
		@Schema(example = "my-password-123") @NotBlank String password) {

	@Override
	public @NonNull String toString() {
		return "SignInRequest[email=%s]".formatted(email);
	}

}

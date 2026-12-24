package com.blossom.ecommerce.domain.model.user;

import com.blossom.ecommerce.domain.exception.InvalidFieldException;
import java.nio.charset.StandardCharsets;

public record Password(String value) {

	private static final int MIN_LENGTH = 8;

	private static final int MAX_BYTES = 72;

	public Password {
		if (value == null || value.isBlank()) {
			throw new InvalidFieldException("password", "is required");
		}
		if (value.length() < MIN_LENGTH) {
			throw new InvalidFieldException("password", "must have at least %d characters".formatted(MIN_LENGTH));
		}
		if (value.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
			throw new InvalidFieldException("password", "is too long");
		}
	}

	/** Hides the value, so that it never reaches the logs. */
	@Override
	public String toString() {
		return "Password[hidden]";
	}

}

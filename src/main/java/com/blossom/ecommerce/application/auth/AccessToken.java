package com.blossom.ecommerce.application.auth;

import java.time.Instant;
import org.jspecify.annotations.NonNull;

/** What a user gets after login, to call the API until it expires. */
public record AccessToken(String value, Instant expiresAt) {

	/** Hides the value, so that it never reaches the logs. */
	@Override
	public @NonNull String toString() {
		return "AccessToken[expiresAt=%s]".formatted(expiresAt);
	}

}

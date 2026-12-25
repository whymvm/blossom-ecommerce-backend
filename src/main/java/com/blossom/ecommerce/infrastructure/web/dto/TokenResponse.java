package com.blossom.ecommerce.infrastructure.web.dto;

import com.blossom.ecommerce.infrastructure.security.adapter.AccessToken;
import java.time.Instant;
import org.jspecify.annotations.NonNull;

public record TokenResponse(String accessToken, String tokenType, Instant expiresAt) {

	public static final String BEARER = "Bearer";

	public static TokenResponse from(AccessToken token) {
		return new TokenResponse(token.value(), BEARER, token.expiresAt());
	}

	@Override
	public @NonNull String toString() {
		return "TokenResponse[expiresAt=%s]".formatted(expiresAt);
	}

}

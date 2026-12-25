package com.blossom.ecommerce.infrastructure.security.adapter;

import java.time.Instant;

public record AccessToken(String value, Instant expiresAt) {

	@Override
	public String toString() {
		return "AccessToken[expiresAt=%s]".formatted(expiresAt);
	}

}

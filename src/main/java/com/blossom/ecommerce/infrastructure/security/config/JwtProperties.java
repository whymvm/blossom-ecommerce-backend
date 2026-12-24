package com.blossom.ecommerce.infrastructure.security.config;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("blossom.jwt")
public record JwtProperties(String secret, @DefaultValue("1h") Duration expiration) {

	public static final String ROLE_CLAIM = "role";

	private static final int MIN_SECRET_BYTES = 32;

	public JwtProperties {
		if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
			throw new IllegalArgumentException(
					"Set JWT_SECRET to a random text of %d characters or more".formatted(MIN_SECRET_BYTES));
		}
		if (!expiration.isPositive()) {
			throw new IllegalArgumentException("The JWT expiration must be more than 0");
		}
	}

	SecretKey secretKey() {
		return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
	}

	/** Hides the secret, so that it never reaches the logs. */
	@Override
	public @NonNull String toString() {
		return "JwtProperties[expiration=%s]".formatted(expiration);
	}

}

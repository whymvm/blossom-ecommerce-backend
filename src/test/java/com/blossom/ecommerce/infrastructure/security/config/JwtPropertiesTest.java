package com.blossom.ecommerce.infrastructure.security.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class JwtPropertiesTest {

	private static final String SECRET = "a-secret-with-more-than-32-characters";

	private static final Duration ONE_HOUR = Duration.ofHours(1);

	/** The last value is what Spring gives when the variable does not exist. */
	@ParameterizedTest
	@NullSource
	@ValueSource(strings = { "", "short", "${JWT_SECRET}" })
	void needsALongSecret(String secret) {
		assertThatIllegalArgumentException().isThrownBy(() -> new JwtProperties(secret, ONE_HOUR))
			.withMessageContaining("JWT_SECRET");
	}

	@Test
	void needsAPositiveExpiration() {
		assertThatIllegalArgumentException().isThrownBy(() -> new JwtProperties(SECRET, Duration.ZERO));
	}

	@Test
	void theSecretIsNotInTheLogs() {
		assertThat(new JwtProperties(SECRET, ONE_HOUR).toString()).doesNotContain(SECRET);
	}

}

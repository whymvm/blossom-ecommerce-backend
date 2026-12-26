package com.blossom.ecommerce.infrastructure.security.adapter;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class AccessTokenTest {

	@Test
	void theTokenIsNotInTheLogs() {
		assertThat(new AccessToken("secret-token", Instant.EPOCH).toString()).doesNotContain("secret-token");
	}

}

package com.blossom.ecommerce.infrastructure.web;

import com.blossom.ecommerce.domain.model.user.User;
import com.blossom.ecommerce.infrastructure.security.config.JwtProperties;
import java.time.Instant;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

/** Creates tokens for users that are not in the database, and tokens that are too old. */
record TestTokens(JwtEncoder encoder, JwtProperties properties) {

	String of(User user, Instant issuedAt) {
		JwtClaimsSet claims = JwtClaimsSet.builder()
			.subject(user.id().toString())
			.claim(JwtProperties.ROLE_CLAIM, user.role().name())
			.issuedAt(issuedAt)
			.expiresAt(issuedAt.plus(properties.expiration()))
			.build();
		return encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
	}

}

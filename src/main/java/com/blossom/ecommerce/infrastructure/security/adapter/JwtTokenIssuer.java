package com.blossom.ecommerce.infrastructure.security.adapter;

import com.blossom.ecommerce.application.auth.AccessToken;
import com.blossom.ecommerce.application.port.TokenIssuer;
import com.blossom.ecommerce.domain.model.user.User;
import com.blossom.ecommerce.infrastructure.security.config.JwtProperties;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

/** The subject of the token is the id of the user. */
@Component
@RequiredArgsConstructor
class JwtTokenIssuer implements TokenIssuer {

	private final JwtEncoder encoder;

	private final JwtProperties properties;

	@Override
	public AccessToken issue(User user, Instant now) {
		Instant expiresAt = now.plus(properties.expiration());
		JwtClaimsSet claims = JwtClaimsSet.builder()
			.subject(user.id().toString())
			.claim(JwtProperties.ROLE_CLAIM, user.role().name())
			.issuedAt(now)
			.expiresAt(expiresAt)
			.build();
		String token = encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
		return new AccessToken(token, expiresAt);
	}

}

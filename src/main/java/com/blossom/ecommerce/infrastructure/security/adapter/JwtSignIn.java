package com.blossom.ecommerce.infrastructure.security.adapter;

import com.blossom.ecommerce.domain.auth.SignIn;
import com.blossom.ecommerce.domain.exception.InvalidCredentialsException;
import com.blossom.ecommerce.domain.model.user.User;
import com.blossom.ecommerce.domain.repository.UserRepository;
import com.blossom.ecommerce.infrastructure.security.config.JwtProperties;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

@Component
class JwtSignIn implements SignIn<AccessToken> {

	private final UserRepository users;

	private final PasswordEncoder passwordEncoder;

	private final JwtEncoder jwtEncoder;

	private final JwtProperties properties;

	private final Clock clock;

	private final String unknownUserHash;

	JwtSignIn(UserRepository users, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder, JwtProperties properties,
			Clock clock) {
		this.users = users;
		this.passwordEncoder = passwordEncoder;
		this.jwtEncoder = jwtEncoder;
		this.properties = properties;
		this.clock = clock;
		this.unknownUserHash = passwordEncoder.encode(UUID.randomUUID().toString());
	}

	@Override
	public AccessToken signIn(String email, String password) {
		Optional<User> user = users.findByEmail(email);
		String passwordHash = user.map(User::passwordHash).orElse(unknownUserHash);
		boolean passwordMatches = passwordEncoder.matches(password, passwordHash);
		return user.filter(_ -> passwordMatches).map(this::createToken).orElseThrow(InvalidCredentialsException::new);
	}

	private AccessToken createToken(User user) {
		Instant now = clock.instant();
		Instant expiresAt = now.plus(properties.expiration());
		JwtClaimsSet claims = JwtClaimsSet.builder()
			.subject(user.id().toString())
			.claim(JwtProperties.ROLE_CLAIM, user.role().name())
			.issuedAt(now)
			.expiresAt(expiresAt)
			.build();
		return new AccessToken(jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue(), expiresAt);
	}

}

package com.blossom.ecommerce.infrastructure.security.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.blossom.ecommerce.domain.exception.InvalidCredentialsException;
import com.blossom.ecommerce.domain.model.user.Admin;
import com.blossom.ecommerce.domain.repository.UserRepository;
import com.blossom.ecommerce.infrastructure.security.config.JwtProperties;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

@ExtendWith(MockitoExtension.class)
class JwtSignInTest {

	private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");

	private static final Instant ONE_HOUR_LATER = Instant.parse("2026-01-01T11:00:00Z");

	private static final String SECRET = "a-secret-with-more-than-32-characters";

	private static final String EMAIL = "luis@shop.com";

	private final Admin admin = Admin.create("Luis", EMAIL, "hash", NOW);

	@Mock
	private UserRepository users;

	@Mock
	private PasswordEncoder passwordEncoder;

	private JwtSignIn signIn;

	@BeforeEach
	void createSignIn() {
		SecretKey key = new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
		JwtEncoder jwtEncoder = NimbusJwtEncoder.withSecretKey(key).build();
		JwtProperties properties = new JwtProperties(SECRET, Duration.ofHours(1));
		when(passwordEncoder.encode(any())).thenReturn("unknown-user-hash");
		signIn = new JwtSignIn(users, passwordEncoder, jwtEncoder, properties, Clock.fixed(NOW, ZoneOffset.UTC));
	}

	@Test
	void theTokenSaysWhoTheUserIsAndWhenItExpires() throws ParseException {
		when(users.findByEmail(EMAIL)).thenReturn(Optional.of(admin));
		when(passwordEncoder.matches("right", "hash")).thenReturn(true);

		AccessToken token = signIn.signIn(EMAIL, "right");

		JWTClaimsSet claims = SignedJWT.parse(token.value()).getJWTClaimsSet();
		assertThat(claims.getSubject()).isEqualTo(admin.id().toString());
		assertThat(claims.getStringClaim("role")).isEqualTo("ADMIN");
		assertThat(claims.getIssueTime()).isEqualTo(NOW);
		assertThat(claims.getExpirationTime()).isEqualTo(ONE_HOUR_LATER);
		assertThat(token.expiresAt()).isEqualTo(ONE_HOUR_LATER);
	}

	@Test
	void rejectsAWrongPassword() {
		when(users.findByEmail(EMAIL)).thenReturn(Optional.of(admin));

		assertThatThrownBy(() -> signIn.signIn(EMAIL, "wrong")).isInstanceOf(InvalidCredentialsException.class);
	}

	@Test
	void checksAHashEvenWhenTheEmailDoesNotExist() {
		when(users.findByEmail(EMAIL)).thenReturn(Optional.empty());
		when(passwordEncoder.matches("any", "unknown-user-hash")).thenReturn(true);

		assertThatThrownBy(() -> signIn.signIn(EMAIL, "any")).isInstanceOf(InvalidCredentialsException.class);
		verify(passwordEncoder).matches("any", "unknown-user-hash");
	}

}

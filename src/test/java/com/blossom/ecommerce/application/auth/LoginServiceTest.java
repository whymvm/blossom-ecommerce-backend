package com.blossom.ecommerce.application.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.blossom.ecommerce.application.port.PasswordHasher;
import com.blossom.ecommerce.application.port.TokenIssuer;
import com.blossom.ecommerce.domain.exception.InvalidCredentialsException;
import com.blossom.ecommerce.domain.model.user.Customer;
import com.blossom.ecommerce.domain.repository.UserRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LoginServiceTest {

	private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");

	private static final String EMAIL = "ana@shop.com";

	private final Customer customer = Customer.register("Ana", EMAIL, "hash", NOW);

	@Mock
	private UserRepository users;

	@Mock
	private PasswordHasher passwordHasher;

	@Mock
	private TokenIssuer tokenIssuer;

	private LoginService service;

	@BeforeEach
	void createService() {
		when(passwordHasher.hash(any())).thenReturn("unknown-user-hash");
		service = new LoginService(users, passwordHasher, tokenIssuer, Clock.fixed(NOW, ZoneOffset.UTC));
	}

	@Test
	void givesATokenForTheRightPassword() {
		AccessToken token = new AccessToken("token", NOW.plusSeconds(60));
		when(users.findByEmail(EMAIL)).thenReturn(Optional.of(customer));
		when(passwordHasher.matches("right", "hash")).thenReturn(true);
		when(tokenIssuer.issue(customer, NOW)).thenReturn(token);

		assertThat(service.login(EMAIL, "right")).isEqualTo(token);
	}

	@Test
	void rejectsAWrongPassword() {
		when(users.findByEmail(EMAIL)).thenReturn(Optional.of(customer));

		assertRejected("wrong");
	}

	@Test
	void checksAHashEvenWhenTheEmailDoesNotExist() {
		when(users.findByEmail(EMAIL)).thenReturn(Optional.empty());
		when(passwordHasher.matches("any", "unknown-user-hash")).thenReturn(true);

		assertRejected("any");
		verify(passwordHasher).matches("any", "unknown-user-hash");
	}

	@Test
	void theTokenIsNotInTheLogs() {
		assertThat(new AccessToken("secret-token", NOW).toString()).doesNotContain("secret-token");
	}

	private void assertRejected(String password) {
		assertThatThrownBy(() -> service.login(EMAIL, password)).isInstanceOf(InvalidCredentialsException.class);
		verifyNoInteractions(tokenIssuer);
	}

}

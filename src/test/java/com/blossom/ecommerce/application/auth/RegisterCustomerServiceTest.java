package com.blossom.ecommerce.application.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.blossom.ecommerce.application.port.PasswordHasher;
import com.blossom.ecommerce.domain.exception.EmailAlreadyInUseException;
import com.blossom.ecommerce.domain.model.user.Customer;
import com.blossom.ecommerce.domain.model.user.Password;
import com.blossom.ecommerce.domain.model.user.User;
import com.blossom.ecommerce.domain.repository.UserRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RegisterCustomerServiceTest {

	private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");

	@Mock
	private UserRepository users;

	@Mock
	private PasswordHasher passwordHasher;

	private RegisterCustomerService service;

	@BeforeEach
	void createService() {
		service = new RegisterCustomerService(users, passwordHasher, Clock.fixed(NOW, ZoneOffset.UTC));
		when(passwordHasher.hash(new Password("password-1"))).thenReturn("hash");
	}

	@Test
	void savesACustomerWithAHashedPassword() {
		when(users.save(any())).thenAnswer(call -> call.getArgument(0));

		User user = service.register("Ana", "ANA@shop.com", "password-1");

		assertThat(user).isInstanceOf(Customer.class);
		assertThat(user.email()).isEqualTo("ana@shop.com");
		assertThat(user.passwordHash()).isEqualTo("hash");
		assertThat(user.createdAt()).isEqualTo(NOW);
	}

	@Test
	void rejectsAnEmailThatIsInUse() {
		when(users.existsByEmail("ana@shop.com")).thenReturn(true);

		assertThatThrownBy(() -> service.register("Ana", "ana@shop.com", "password-1"))
			.isInstanceOf(EmailAlreadyInUseException.class);
		verify(users, never()).save(any());
	}

}

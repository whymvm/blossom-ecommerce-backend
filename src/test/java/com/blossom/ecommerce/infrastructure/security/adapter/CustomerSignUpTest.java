package com.blossom.ecommerce.infrastructure.security.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.blossom.ecommerce.domain.model.user.Customer;
import com.blossom.ecommerce.domain.model.user.User;
import com.blossom.ecommerce.domain.repository.UserRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class CustomerSignUpTest {

	private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");

	@Mock
	private UserRepository users;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Test
	void savesACustomerWithAHashedPassword() {
		CustomerSignUp signUp = new CustomerSignUp(users, passwordEncoder,
				Clock.fixed(NOW, ZoneOffset.UTC));
		when(passwordEncoder.encode("password-1")).thenReturn("hash");
		when(users.save(any())).thenAnswer(call -> call.getArgument(0));

		User user = signUp.signUp("Ana", "ANA@shop.com", "password-1");

		assertThat(user).isInstanceOf(Customer.class);
		assertThat(user.email()).isEqualTo("ana@shop.com");
		assertThat(user.passwordHash()).isEqualTo("hash");
		assertThat(user.createdAt()).isEqualTo(NOW);
	}

}

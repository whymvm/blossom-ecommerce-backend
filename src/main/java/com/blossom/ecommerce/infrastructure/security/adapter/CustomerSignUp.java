package com.blossom.ecommerce.infrastructure.security.adapter;

import com.blossom.ecommerce.domain.auth.SignUp;
import com.blossom.ecommerce.domain.model.user.Customer;
import com.blossom.ecommerce.domain.model.user.Password;
import com.blossom.ecommerce.domain.model.user.User;
import com.blossom.ecommerce.domain.repository.UserRepository;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class CustomerSignUp implements SignUp {

	private final UserRepository users;

	private final PasswordEncoder passwordEncoder;

	private final Clock clock;

	/** The repository rejects an email that is already in use. */
	@Override
	public User signUp(String name, String email, String password) {
		String passwordHash = passwordEncoder.encode(new Password(password).value());
		return users.save(Customer.signUp(name, email, passwordHash, clock.instant()));
	}

}

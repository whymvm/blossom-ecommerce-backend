package com.blossom.ecommerce.application.auth;

import com.blossom.ecommerce.application.port.PasswordHasher;
import com.blossom.ecommerce.domain.exception.EmailAlreadyInUseException;
import com.blossom.ecommerce.domain.model.user.Customer;
import com.blossom.ecommerce.domain.model.user.Password;
import com.blossom.ecommerce.domain.model.user.User;
import com.blossom.ecommerce.domain.repository.UserRepository;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RegisterCustomerService {

	private final UserRepository users;

	private final PasswordHasher passwordHasher;

	private final Clock clock;

	/** A new user is always a customer. */
	@Transactional
	public User register(String name, String email, String password) {
		String passwordHash = passwordHasher.hash(new Password(password));
		Customer customer = Customer.register(name, email, passwordHash, clock.instant());
		if (users.existsByEmail(customer.email())) {
			throw new EmailAlreadyInUseException();
		}
		return users.save(customer);
	}

}

package com.blossom.ecommerce.application.auth;

import com.blossom.ecommerce.application.port.PasswordHasher;
import com.blossom.ecommerce.application.port.TokenIssuer;
import com.blossom.ecommerce.domain.exception.InvalidCredentialsException;
import com.blossom.ecommerce.domain.model.user.Password;
import com.blossom.ecommerce.domain.model.user.User;
import com.blossom.ecommerce.domain.repository.UserRepository;
import java.time.Clock;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoginService {

	private final UserRepository users;

	private final PasswordHasher passwordHasher;

	private final TokenIssuer tokenIssuer;

	private final Clock clock;

	private final String unknownUserHash;

	public LoginService(UserRepository users, PasswordHasher passwordHasher, TokenIssuer tokenIssuer, Clock clock) {
		this.users = users;
		this.passwordHasher = passwordHasher;
		this.tokenIssuer = tokenIssuer;
		this.clock = clock;
		this.unknownUserHash = passwordHasher.hash(new Password(UUID.randomUUID().toString()));
	}

	@Transactional(readOnly = true)
	public AccessToken login(String email, String password) {
		Optional<User> user = users.findByEmail(email);
		boolean passwordMatches = checkPassword(user, password);
		return user.filter(_ -> passwordMatches)
			.map(found -> tokenIssuer.issue(found, clock.instant()))
			.orElseThrow(InvalidCredentialsException::new);
	}

	private boolean checkPassword(Optional<User> user, String password) {
		String passwordHash = user.map(User::passwordHash).orElse(unknownUserHash);
		return passwordHasher.matches(password, passwordHash);
	}

}

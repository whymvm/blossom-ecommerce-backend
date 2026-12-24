package com.blossom.ecommerce.infrastructure.security.adapter;

import com.blossom.ecommerce.application.port.PasswordHasher;
import com.blossom.ecommerce.domain.model.user.Password;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class SpringPasswordHasher implements PasswordHasher {

	private final PasswordEncoder encoder;

	@Override
	public String hash(Password password) {
		return encoder.encode(password.value());
	}

	@Override
	public boolean matches(String password, String passwordHash) {
		return encoder.matches(password, passwordHash);
	}

}

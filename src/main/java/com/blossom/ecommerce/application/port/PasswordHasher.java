package com.blossom.ecommerce.application.port;

import com.blossom.ecommerce.domain.model.user.Password;

public interface PasswordHasher {

	String hash(Password password);

	boolean matches(String password, String passwordHash);

}

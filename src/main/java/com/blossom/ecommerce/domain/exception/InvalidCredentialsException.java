package com.blossom.ecommerce.domain.exception;

public final class InvalidCredentialsException extends DomainException {

	public InvalidCredentialsException() {
		super("The email or password is wrong");
	}

	@Override
	public String code() {
		return "INVALID_CREDENTIALS";
	}

}

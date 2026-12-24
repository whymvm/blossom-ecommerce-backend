package com.blossom.ecommerce.domain.exception;

/** Each email can have only one account. */
public final class EmailAlreadyInUseException extends DomainException {

	public EmailAlreadyInUseException() {
		super("This email is already in use");
	}

	@Override
	public String code() {
		return "EMAIL_ALREADY_IN_USE";
	}

}

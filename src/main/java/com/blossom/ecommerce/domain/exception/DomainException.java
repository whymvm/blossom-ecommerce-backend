package com.blossom.ecommerce.domain.exception;

/** A business rule was broken. */
public abstract sealed class DomainException extends RuntimeException
		permits InvalidFieldException, InsufficientStockException, InvalidOrderStatusException {

	DomainException(String message) {
		super(message);
	}

	/** Stable identifier for API clients. */
	public abstract String code();

}

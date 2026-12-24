package com.blossom.ecommerce.domain.exception;

/** A value is missing or not allowed. */
public final class InvalidFieldException extends DomainException {

	private final String field;

	public InvalidFieldException(String field, String problem) {
		super(field + " " + problem);
		this.field = field;
	}

	public String field() {
		return field;
	}

	@Override
	public String code() {
		return "INVALID_FIELD";
	}

}

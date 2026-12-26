package com.blossom.ecommerce.domain.exception;

/** The same order came twice at the same time. Only the first one is saved. */
public final class DuplicateOrderException extends DomainException {

	public DuplicateOrderException() {
		super("This order was sent twice at the same time. Send it again with the same key to get the order");
	}

	@Override
	public String code() {
		return "DUPLICATE_ORDER";
	}

}

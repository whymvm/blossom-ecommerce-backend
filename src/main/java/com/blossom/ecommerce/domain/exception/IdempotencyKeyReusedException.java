package com.blossom.ecommerce.domain.exception;

import java.util.UUID;

/** One key is for one order. Different products need a new key. */
public final class IdempotencyKeyReusedException extends DomainException {

	public IdempotencyKeyReusedException(UUID idempotencyKey) {
		super("The key %s was used for an order with other products or quantities".formatted(idempotencyKey));
	}

	@Override
	public String code() {
		return "IDEMPOTENCY_KEY_REUSED";
	}

}

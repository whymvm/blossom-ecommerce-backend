package com.blossom.ecommerce.domain.exception;

import java.util.UUID;

/** Someone asked for more units than the product has. */
public final class InsufficientStockException extends DomainException {

	public InsufficientStockException(UUID productId, int requested, int available) {
		super("Product %s has %d units, but %d were requested".formatted(productId, available, requested));
	}

	@Override
	public String code() {
		return "INSUFFICIENT_STOCK";
	}

}

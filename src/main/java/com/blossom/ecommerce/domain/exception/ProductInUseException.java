package com.blossom.ecommerce.domain.exception;

import java.util.UUID;

/** A product that is in an order cannot be deleted. */
public final class ProductInUseException extends DomainException {

	public ProductInUseException(UUID productId) {
		super("Product %s is in an order, so it cannot be deleted".formatted(productId));
	}

	@Override
	public String code() {
		return "PRODUCT_IN_USE";
	}

}

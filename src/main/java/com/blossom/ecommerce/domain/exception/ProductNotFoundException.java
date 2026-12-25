package com.blossom.ecommerce.domain.exception;

import java.util.UUID;

public final class ProductNotFoundException extends DomainException {

	public ProductNotFoundException(UUID productId) {
		super("Product %s does not exist".formatted(productId));
	}

	@Override
	public String code() {
		return "PRODUCT_NOT_FOUND";
	}

}

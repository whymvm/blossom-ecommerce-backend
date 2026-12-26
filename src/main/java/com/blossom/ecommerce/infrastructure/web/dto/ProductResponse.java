package com.blossom.ecommerce.infrastructure.web.dto;

import com.blossom.ecommerce.domain.model.product.Category;
import com.blossom.ecommerce.domain.model.product.Product;
import java.math.BigDecimal;
import java.util.UUID;

public record ProductResponse(UUID id, String name, String description, BigDecimal price, Category category,
		int stock, String imageUrl) {

	public static ProductResponse from(Product product) {
		return new ProductResponse(product.id(), product.name(), product.description(), product.price(),
				product.category(), product.stock(), product.imageUrl());
	}

}

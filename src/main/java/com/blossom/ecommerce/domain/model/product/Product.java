package com.blossom.ecommerce.domain.model.product;

import com.blossom.ecommerce.domain.exception.InsufficientStockException;
import com.blossom.ecommerce.domain.exception.InvalidFieldException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Something the shop sells. The description is optional and never null. */
public record Product(UUID id, String name, String description, BigDecimal price, Category category, int stock,
		Instant createdAt, Instant updatedAt) {

	public Product {
		if (name == null || name.isBlank()) {
			throw new InvalidFieldException("name", "is required");
		}
		if (price == null || price.signum() <= 0) {
			throw new InvalidFieldException("price", "must be more than 0");
		}
		if (category == null) {
			throw new InvalidFieldException("category", "is required");
		}
		if (stock < 0) {
			throw new InvalidFieldException("stock", "cannot be less than 0");
		}
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(createdAt, "createdAt");
		Objects.requireNonNull(updatedAt, "updatedAt");
		name = name.strip();
		description = description == null ? "" : description.strip();
	}

	public static Product create(String name, String description, BigDecimal price, Category category, int stock,
			Instant now) {
		return new Product(UUID.randomUUID(), name, description, price, category, stock, now, now);
	}

	public Product updateDetails(String name, String description, BigDecimal price, Category category,
			Instant now) {
		return new Product(id, name, description, price, category, stock, createdAt, now);
	}

	public boolean hasStock(int quantity) {
		return quantity <= stock;
	}

	public Product decreaseStock(int quantity, Instant now) {
		requirePositive(quantity);
		if (!hasStock(quantity)) {
			throw new InsufficientStockException(id, quantity, stock);
		}
		return withStock(stock - quantity, now);
	}

	public Product increaseStock(int quantity, Instant now) {
		requirePositive(quantity);
		if (quantity > Integer.MAX_VALUE - stock) {
			throw new InvalidFieldException("quantity", "is too large");
		}
		return withStock(stock + quantity, now);
	}

	private Product withStock(int newStock, Instant now) {
		return new Product(id, name, description, price, category, newStock, createdAt, now);
	}

	private static void requirePositive(int quantity) {
		if (quantity <= 0) {
			throw new InvalidFieldException("quantity", "must be more than 0");
		}
	}

}

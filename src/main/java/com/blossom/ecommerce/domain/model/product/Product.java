package com.blossom.ecommerce.domain.model.product;

import com.blossom.ecommerce.domain.exception.InsufficientStockException;
import com.blossom.ecommerce.domain.exception.InvalidFieldException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record Product(UUID id, String name, String description, BigDecimal price, Category category, int stock,
		String imageUrl, Instant createdAt, Instant updatedAt) {

	private static final int MAX_IMAGE_URL_LENGTH = 2048;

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
		if (imageUrl != null && !isImageUrl(imageUrl)) {
			throw new InvalidFieldException("imageUrl",
					"must be an https URL or a path that starts with one /, with 2048 characters or less");
		}
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(createdAt, "createdAt");
		Objects.requireNonNull(updatedAt, "updatedAt");
		name = name.strip();
		description = description == null ? "" : description.strip();
	}

	public static Product create(String name, String description, BigDecimal price, Category category, int stock,
			String imageUrl, Instant now) {
		return new Product(UUID.randomUUID(), name, description, price, category, stock, imageUrl, now, now);
	}

	public Product update(String name, String description, BigDecimal price, Category category, int stock,
			String imageUrl, Instant now) {
		return new Product(id, name, description, price, category, stock, imageUrl, createdAt, now);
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
		return new Product(id, name, description, price, category, newStock, imageUrl, createdAt, now);
	}

	private static boolean isImageUrl(String value) {
		if (value.length() > MAX_IMAGE_URL_LENGTH) {
			return false;
		}
		try {
			URI uri = new URI(value);
			return isPath(value) || isHttps(uri);
		}
		catch (URISyntaxException _) {
			return false;
		}
	}

	/** Browsers read two slashes as the address of another site. */
	private static boolean isPath(String value) {
		return value.startsWith("/") && !value.startsWith("//");
	}

	private static boolean isHttps(URI uri) {
		return "https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null;
	}

	private static void requirePositive(int quantity) {
		if (quantity <= 0) {
			throw new InvalidFieldException("quantity", "must be more than 0");
		}
	}

}

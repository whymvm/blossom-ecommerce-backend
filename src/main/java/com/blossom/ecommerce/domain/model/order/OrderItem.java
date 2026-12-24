package com.blossom.ecommerce.domain.model.order;

import com.blossom.ecommerce.domain.exception.InvalidFieldException;
import com.blossom.ecommerce.domain.model.product.Product;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

/** One line of an order. It keeps the product name and price from the time of the order. */
public record OrderItem(UUID productId, String productName, BigDecimal unitPrice, int quantity) {

	public OrderItem {
		Objects.requireNonNull(productId, "productId");
		if (productName == null || productName.isBlank()) {
			throw new InvalidFieldException("productName", "is required");
		}
		if (unitPrice == null || unitPrice.signum() <= 0) {
			throw new InvalidFieldException("unitPrice", "must be more than 0");
		}
		if (quantity <= 0) {
			throw new InvalidFieldException("quantity", "must be more than 0");
		}
	}

	/** Does not check or change the stock. {@link Product#decreaseStock} does that. */
	public static OrderItem of(Product product, int quantity) {
		return new OrderItem(product.id(), product.name(), product.price(), quantity);
	}

	public BigDecimal subtotal() {
		return unitPrice.multiply(BigDecimal.valueOf(quantity));
	}

}

package com.blossom.ecommerce.domain.model.order;

import com.blossom.ecommerce.domain.exception.InvalidFieldException;
import com.blossom.ecommerce.domain.exception.InvalidOrderStatusException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** A purchase of one customer. */
public record Order(UUID id, UUID customerId, List<OrderItem> items, OrderStatus status, Instant createdAt,
		Instant updatedAt) {

	public Order {
		if (items == null || items.isEmpty()) {
			throw new InvalidFieldException("items", "must have at least one item");
		}
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(customerId, "customerId");
		Objects.requireNonNull(status, "status");
		Objects.requireNonNull(createdAt, "createdAt");
		Objects.requireNonNull(updatedAt, "updatedAt");
		items = List.copyOf(items);
	}

	public static Order create(UUID customerId, List<OrderItem> items, Instant now) {
		return new Order(UUID.randomUUID(), customerId, items, OrderStatus.PENDING, now, now);
	}

	public BigDecimal total() {
		return items.stream().map(OrderItem::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	public Order markAsPaid(Instant now) {
		return changeStatus(OrderStatus.PAID, now);
	}

	public Order cancel(Instant now) {
		return changeStatus(OrderStatus.CANCELLED, now);
	}

	public boolean belongsTo(UUID customerId) {
		return this.customerId.equals(customerId);
	}

	private Order changeStatus(OrderStatus next, Instant now) {
		if (!status.canChangeTo(next)) {
			throw new InvalidOrderStatusException(status, next);
		}
		return new Order(id, customerId, items, next, createdAt, now);
	}

}

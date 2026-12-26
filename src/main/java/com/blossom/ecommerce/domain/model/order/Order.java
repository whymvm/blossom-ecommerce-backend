package com.blossom.ecommerce.domain.model.order;

import com.blossom.ecommerce.domain.exception.InvalidFieldException;
import com.blossom.ecommerce.domain.exception.InvalidOrderStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * A purchase of one customer.
 */
public record Order(UUID id, UUID customerId, List<OrderItem> items, OrderStatus status, UUID idempotencyKey,
                    Instant createdAt, Instant updatedAt) {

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
        return create(customerId, items, null, now);
    }

    public static Order create(UUID customerId, List<OrderItem> items, UUID idempotencyKey, Instant now) {
        return new Order(UUID.randomUUID(), customerId, items, OrderStatus.PENDING, idempotencyKey, now, now);
    }

    public BigDecimal total() {
        return items.stream().map(OrderItem::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Adds the quantities when the same product is in two items.
     */
    public Map<UUID, Long> quantityByProduct() {
        return items.stream().collect(Collectors.groupingBy(OrderItem::productId, Collectors.summingLong(OrderItem::quantity)));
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
        return new Order(id, customerId, items, next, idempotencyKey, createdAt, now);
    }

}

package com.blossom.ecommerce.infrastructure.persistence.entity;

import com.blossom.ecommerce.domain.model.order.Order;
import com.blossom.ecommerce.domain.model.order.OrderItem;
import com.blossom.ecommerce.domain.model.order.OrderStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.IntStream;

@Entity
@Table(name = "orders", indexes = @Index(columnList = "customer_id"),
		uniqueConstraints = @UniqueConstraint(name = "orders_customer_idempotency_key",
				columnNames = { "customer_id", "idempotency_key" }))
public class OrderJpaEntity {

	@Id
	private UUID id;

	/** An order cannot be paid and cancelled at the same time. */
	@Version
	private Long version;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "customer_id", nullable = false, updatable = false)
	private UserJpaEntity customer;

	@OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("position")
	private List<OrderItemJpaEntity> items = new ArrayList<>();

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private OrderStatus status;

	/** Null in the orders without a key. PostgreSQL accepts many nulls in a unique constraint. */
	@Column(updatable = false)
	private UUID idempotencyKey;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@Column(nullable = false)
	private Instant updatedAt;

	protected OrderJpaEntity() {
	}

	/** The entity needs the rows that it points to, so the caller gives the functions that find them by id. */
	public static OrderJpaEntity fromDomain(Order order, Function<UUID, UserJpaEntity> userById,
			Function<UUID, ProductJpaEntity> productById) {
		OrderJpaEntity entity = new OrderJpaEntity();
		entity.id = order.id();
		entity.customer = userById.apply(order.customerId());
		entity.idempotencyKey = order.idempotencyKey();
		entity.createdAt = order.createdAt();
		entity.items.addAll(itemsFrom(order.items(), entity, productById));
		entity.updateFrom(order);
		return entity;
	}

	/** Only the status changes after the order is created. The customer and the items stay the same. */
	public void updateFrom(Order order) {
		status = order.status();
		updatedAt = order.updatedAt();
	}

	public Order toDomain() {
		List<OrderItem> domainItems = items.stream().map(OrderItemJpaEntity::toDomain).toList();
		return new Order(id, customer.getId(), domainItems, status, idempotencyKey, createdAt, updatedAt);
	}

	private static List<OrderItemJpaEntity> itemsFrom(List<OrderItem> items, OrderJpaEntity order,
			Function<UUID, ProductJpaEntity> productById) {
		return IntStream.range(0, items.size())
				.mapToObj(position ->
						getOrderItemJpaEntity(items, order, productById, position)).toList();
	}

	private static OrderItemJpaEntity getOrderItemJpaEntity(List<OrderItem> items,
															OrderJpaEntity order,
															Function<UUID, ProductJpaEntity> productById, int position) {
		OrderItem item = items.get(position);
		ProductJpaEntity product = productById.apply(item.productId());
		return OrderItemJpaEntity.fromDomain(item, order, product, position);
	}
}

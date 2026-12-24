package com.blossom.ecommerce.infrastructure.persistence.entity;

import com.blossom.ecommerce.domain.model.order.OrderItem;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;

/** The domain item has no id, so only the database knows this one. */
@Entity
@Table(name = "order_items", indexes = { @Index(columnList = "order_id"), @Index(columnList = "product_id") })
class OrderItemJpaEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "order_id", nullable = false, updatable = false)
	private OrderJpaEntity order;

	/** Keeps the items in the same order as in the domain. */
	@Column(nullable = false, updatable = false)
	private int position;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "product_id", nullable = false, updatable = false)
	private ProductJpaEntity product;

	/** The name and price from the time of the order. The product can change later. */
	@Column(nullable = false, updatable = false)
	private String productName;

	@Column(nullable = false, updatable = false, columnDefinition = "numeric")
	private BigDecimal unitPrice;

	@Column(nullable = false, updatable = false)
	private int quantity;

	protected OrderItemJpaEntity() {
	}

	static OrderItemJpaEntity fromDomain(OrderItem item, OrderJpaEntity order, ProductJpaEntity product,
			int position) {
		OrderItemJpaEntity entity = new OrderItemJpaEntity();
		entity.order = order;
		entity.position = position;
		entity.product = product;
		entity.productName = item.productName();
		entity.unitPrice = item.unitPrice();
		entity.quantity = item.quantity();
		return entity;
	}

	OrderItem toDomain() {
		return new OrderItem(product.getId(), productName, unitPrice, quantity);
	}

}

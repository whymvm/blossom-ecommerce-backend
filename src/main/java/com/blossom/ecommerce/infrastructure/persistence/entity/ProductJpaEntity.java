package com.blossom.ecommerce.infrastructure.persistence.entity;

import com.blossom.ecommerce.domain.model.product.Category;
import com.blossom.ecommerce.domain.model.product.Product;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "products")
public class ProductJpaEntity {

	@Id
	private UUID id;

	/** Two orders cannot sell the same last unit: the second one fails, because the version changed. */
	@Version
	private Long version;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false, columnDefinition = "text")
	private String description;

	@Column(nullable = false, columnDefinition = "numeric")
	private BigDecimal price;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Category category;

	@Column(nullable = false)
	private int stock;

	@Column(length = 2048)
	private String imageUrl;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@Column(nullable = false)
	private Instant updatedAt;

	protected ProductJpaEntity() {
	}

	public UUID getId() {
		return id;
	}

	public static ProductJpaEntity fromDomain(Product product) {
		ProductJpaEntity entity = new ProductJpaEntity();
		entity.id = product.id();
		entity.createdAt = product.createdAt();
		entity.updateFrom(product);
		return entity;
	}

	public void updateFrom(Product product) {
		name = product.name();
		description = product.description();
		price = product.price();
		category = product.category();
		stock = product.stock();
		imageUrl = product.imageUrl();
		updatedAt = product.updatedAt();
	}

	public Product toDomain() {
		return new Product(id, name, description, price, category, stock, imageUrl, createdAt, updatedAt);
	}

}

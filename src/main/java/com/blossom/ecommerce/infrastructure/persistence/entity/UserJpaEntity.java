package com.blossom.ecommerce.infrastructure.persistence.entity;

import com.blossom.ecommerce.domain.model.user.Admin;
import com.blossom.ecommerce.domain.model.user.Customer;
import com.blossom.ecommerce.domain.model.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

/** Customers and admins share one table. The role says which one each row is. */
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "role", length = 255)
public abstract class UserJpaEntity {

	@Id
	protected UUID id;

	@Version
	private Long version;

	@Column(nullable = false)
	protected String name;

	@Column(nullable = false, unique = true)
	protected String email;

	@Column(nullable = false)
	protected String passwordHash;

	@Column(nullable = false, updatable = false)
	protected Instant createdAt;

	@Column(nullable = false)
	protected Instant updatedAt;

	protected UserJpaEntity() {
	}

	public UUID getId() {
		return id;
	}

	public static UserJpaEntity fromDomain(User user) {
		UserJpaEntity entity = switch (user) {
			case Customer _ -> new CustomerJpaEntity();
			case Admin _ -> new AdminJpaEntity();
		};
		entity.id = user.id();
		entity.createdAt = user.createdAt();
		entity.updateFrom(user);
		return entity;
	}

	public void updateFrom(User user) {
		name = user.name();
		email = user.email();
		passwordHash = user.passwordHash();
		updatedAt = user.updatedAt();
	}

	public abstract User toDomain();

}

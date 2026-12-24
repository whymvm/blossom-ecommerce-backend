package com.blossom.ecommerce.infrastructure.persistence.entity;

import com.blossom.ecommerce.domain.model.user.Admin;
import com.blossom.ecommerce.domain.model.user.Customer;
import com.blossom.ecommerce.domain.model.user.Role;
import com.blossom.ecommerce.domain.model.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

/** Customers and admins share one table. The role says which one each row is. */
@Entity
@Table(name = "users")
public class UserJpaEntity {

	@Id
	private UUID id;

	@Version
	private Long version;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false, unique = true)
	private String email;

	@Column(nullable = false)
	private String passwordHash;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, updatable = false)
	private Role role;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@Column(nullable = false)
	private Instant updatedAt;

	protected UserJpaEntity() {
	}

	public UUID getId() {
		return id;
	}

	public static UserJpaEntity fromDomain(User user) {
		UserJpaEntity entity = new UserJpaEntity();
		entity.id = user.id();
		entity.role = user.role();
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

	public User toDomain() {
		return switch (role) {
			case CUSTOMER -> new Customer(id, name, email, passwordHash, createdAt, updatedAt);
			case ADMIN -> new Admin(id, name, email, passwordHash, createdAt, updatedAt);
		};
	}

}

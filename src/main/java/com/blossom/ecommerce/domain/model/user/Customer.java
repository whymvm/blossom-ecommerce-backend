package com.blossom.ecommerce.domain.model.user;

import java.time.Instant;
import java.util.UUID;

/** A user who buys products. */
public final class Customer extends User {

	public Customer(UUID id, String name, String email, String passwordHash, Instant createdAt, Instant updatedAt) {
		super(id, name, email, passwordHash, createdAt, updatedAt);
	}

	public static Customer signUp(String name, String email, String passwordHash, Instant now) {
		return new Customer(UUID.randomUUID(), name, email, passwordHash, now, now);
	}

	@Override
	public Role role() {
		return Role.CUSTOMER;
	}

	@Override
	public boolean canManageProducts() {
		return false;
	}

	@Override
	public Customer rename(String newName, Instant now) {
		return new Customer(id(), newName, email(), passwordHash(), createdAt(), now);
	}

}

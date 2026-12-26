package com.blossom.ecommerce.domain.model.user;

import java.time.Instant;
import java.util.UUID;

/** A user who manages the products of the shop. */
public final class Admin extends User {

	public Admin(UUID id, String name, String email, String passwordHash, Instant createdAt, Instant updatedAt) {
		super(id, name, email, passwordHash, createdAt, updatedAt);
	}

	public static Admin create(String name, String email, String passwordHash, Instant now) {
		return new Admin(UUID.randomUUID(), name, email, passwordHash, now, now);
	}

	@Override
	public Role role() {
		return Role.ADMIN;
	}

	@Override
	public boolean canManageProducts() {
		return true;
	}

	@Override
	public Admin rename(String newName, Instant now) {
		return new Admin(id(), newName, email(), passwordHash(), createdAt(), now);
	}

}

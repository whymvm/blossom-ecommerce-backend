package com.blossom.ecommerce.domain.model.user;

import com.blossom.ecommerce.domain.model.order.Order;
import com.blossom.ecommerce.domain.model.order.OrderItem;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** A user who buys products. */
public final class Customer extends User {

	public Customer(UUID id, String name, String email, String passwordHash, Instant createdAt, Instant updatedAt) {
		super(id, name, email, passwordHash, createdAt, updatedAt);
	}

	public static Customer register(String name, String email, String passwordHash, Instant now) {
		return new Customer(UUID.randomUUID(), name, email, passwordHash, now, now);
	}

	public Order placeOrder(List<OrderItem> items, Instant now) {
		return Order.create(id(), items, now);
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

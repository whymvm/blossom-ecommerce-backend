package com.blossom.ecommerce.domain.model.user;

import com.blossom.ecommerce.domain.exception.InvalidFieldException;
import com.blossom.ecommerce.domain.model.order.Order;
import com.blossom.ecommerce.domain.model.order.OrderItem;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * A person with an account.
 */
public abstract sealed class User permits Customer, Admin {

	private static final Pattern EMAIL_PATTERN = Pattern.compile("[^@\\s]++@[^@\\s.]++(\\.[^@\\s.]++)++");

	private final UUID id;

	private final String name;

	private final String email;

	private final String passwordHash;

	private final Instant createdAt;

	private final Instant updatedAt;

	User(UUID id, String name, String email, String passwordHash, Instant createdAt, Instant updatedAt) {
		if (name == null || name.isBlank()) {
			throw new InvalidFieldException("name", "is required");
		}
		if (email == null || !EMAIL_PATTERN.matcher(email.strip()).matches()) {
			throw new InvalidFieldException("email", "is not valid");
		}
		if (passwordHash == null || passwordHash.isBlank()) {
			throw new InvalidFieldException("passwordHash", "is required");
		}
		this.id = Objects.requireNonNull(id, "id");
		this.name = name.strip();
		this.email = normalizeEmail(email);
		this.passwordHash = passwordHash;
		this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
		this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
	}

	/** The form in which emails are stored. Use it before you search a user by email. */
	public static String normalizeEmail(String email) {
		return email.strip().toLowerCase(Locale.ROOT);
	}

	public abstract Role role();

	public abstract boolean canManageProducts();

	public abstract User rename(String newName, Instant now);

	public Order placeOrder(List<OrderItem> items, Instant now) {
		return Order.create(id, items, now);
	}

	public UUID id() {
		return id;
	}

	public String name() {
		return name;
	}

	public String email() {
		return email;
	}

	public String passwordHash() {
		return passwordHash;
	}

	public Instant createdAt() {
		return createdAt;
	}

	public Instant updatedAt() {
		return updatedAt;
	}

	@Override
	public final boolean equals(Object other) {
		return other instanceof User user && id.equals(user.id);
	}

	@Override
	public final int hashCode() {
		return id.hashCode();
	}

	/** Leaves the password hash out, so that it never reaches the logs. */
	@Override
	public final String toString() {
		return "%s[id=%s, name=%s, email=%s]".formatted(getClass().getSimpleName(), id, name, email);
	}

}

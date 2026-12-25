package com.blossom.ecommerce.domain.model.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.blossom.ecommerce.domain.exception.InvalidFieldException;
import com.blossom.ecommerce.domain.model.order.Order;
import com.blossom.ecommerce.domain.model.order.OrderItem;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class UserTest {

	private static final Instant CREATED_AT = Instant.parse("2026-01-01T10:00:00Z");

	private static final Instant LATER = Instant.parse("2026-01-02T10:00:00Z");

	private final Customer customer = Customer.signUp(" Ana ", " Ana@Shop.COM ", "hash", CREATED_AT);

	private final Admin admin = Admin.create("Luis", "luis@shop.com", "hash", CREATED_AT);

	@Test
	void signUpCleansTheNameAndEmail() {
		assertThat(customer.name()).isEqualTo("Ana");
		assertThat(customer.email()).isEqualTo("ana@shop.com");
		assertThat(customer.passwordHash()).isEqualTo("hash");
		assertThat(customer.createdAt()).isEqualTo(CREATED_AT);
		assertThat(customer.updatedAt()).isEqualTo(CREATED_AT);
	}

	@Test
	void eachTypeHasItsOwnRoleAndPermissions() {
		assertThat(customer.role()).isEqualTo(Role.CUSTOMER);
		assertThat(customer.canManageProducts()).isFalse();
		assertThat(admin.role()).isEqualTo(Role.ADMIN);
		assertThat(admin.canManageProducts()).isTrue();
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = { "", "  " })
	void requiresEveryField(String empty) {
		assertInvalidField("name", () -> Customer.signUp(empty, "ana@shop.com", "hash", CREATED_AT));
		assertInvalidField("email", () -> Customer.signUp("Ana", empty, "hash", CREATED_AT));
		assertInvalidField("passwordHash", () -> Admin.create("Ana", "ana@shop.com", empty, CREATED_AT));
	}

	@ParameterizedTest
	@ValueSource(strings = { "ana", "ana@shop", "@shop.com", "ana@shop.", "a na@shop.com", "ana@@shop.com" })
	void rejectsAnInvalidEmail(String email) {
		assertInvalidField("email", () -> Customer.signUp("Ana", email, "hash", CREATED_AT));
	}

	@Test
	void checksAVeryLongEmailWithoutAStackOverflow() {
		String email = "ana@shop" + ".com".repeat(100_000);

		assertThat(Customer.signUp("Ana", email, "hash", CREATED_AT).email()).isEqualTo(email);
	}

	@Test
	void renameReturnsANewObjectForTheSameUser() {
		Customer renamed = customer.rename("Eva", LATER);

		assertThat(renamed.name()).isEqualTo("Eva");
		assertThat(customer.name()).isEqualTo("Ana");
		assertThat(renamed).isEqualTo(customer).hasSameHashCodeAs(customer);
		assertThat(renamed.createdAt()).isEqualTo(CREATED_AT);
		assertThat(renamed.updatedAt()).isEqualTo(LATER);
		Admin renamedAdmin = admin.rename("Leo", LATER);
		assertThat(renamedAdmin.name()).isEqualTo("Leo");
		assertThat(renamedAdmin.updatedAt()).isEqualTo(LATER);
		assertInvalidField("name", () -> admin.rename(" ", LATER));
	}

	@Test
	void differentUsersAreNotEqual() {
		assertThat(customer).isNotEqualTo(admin);
	}

	@Test
	void everyUserPlacesAnOrderInTheirName() {
		OrderItem item = new OrderItem(UUID.randomUUID(), "Lamp", BigDecimal.TEN, 1);

		Order order = customer.placeOrder(List.of(item), LATER);

		assertThat(order.belongsTo(customer.id())).isTrue();
		assertThat(admin.placeOrder(List.of(item), LATER).belongsTo(admin.id())).isTrue();
		assertThat(order.createdAt()).isEqualTo(LATER);
		assertInvalidField("items", () -> customer.placeOrder(List.of(), LATER));
	}

	@Test
	void toStringHidesThePasswordHash() {
		Customer user = Customer.signUp("Ana", "ana@shop.com", "secret-hash", CREATED_AT);

		assertThat(user.toString()).contains("ana@shop.com").doesNotContain("secret-hash");
	}

	private static void assertInvalidField(String field, ThrowingCallable action) {
		assertThatThrownBy(action).isInstanceOfSatisfying(InvalidFieldException.class,
				error -> assertThat(error.field()).isEqualTo(field));
	}

}

package com.blossom.ecommerce.domain.model.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.blossom.ecommerce.domain.exception.InvalidFieldException;
import com.blossom.ecommerce.domain.exception.InvalidOrderStatusException;
import com.blossom.ecommerce.domain.model.product.Category;
import com.blossom.ecommerce.domain.model.product.Product;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;

class OrderTest {

	private static final Instant CREATED_AT = Instant.parse("2026-01-01T10:00:00Z");

	private static final Instant LATER = Instant.parse("2026-01-02T10:00:00Z");

	private final UUID customerId = UUID.randomUUID();

	private final Product lamp = Product.create("Lamp", "", new BigDecimal("19.90"), Category.HOME, 5, null, CREATED_AT);

	private final OrderItem twoLamps = OrderItem.of(lamp, 2);

	private final Order order = Order.create(customerId, List.of(twoLamps), CREATED_AT);

	@Test
	void newOrderIsPending() {
		assertThat(order.status()).isEqualTo(OrderStatus.PENDING);
		assertThat(order.createdAt()).isEqualTo(CREATED_AT);
		assertThat(order.updatedAt()).isEqualTo(CREATED_AT);
		assertThat(order.belongsTo(customerId)).isTrue();
		assertThat(order.belongsTo(UUID.randomUUID())).isFalse();
	}

	@Test
	void needsAtLeastOneItem() {
		assertInvalidField("items", () -> Order.create(customerId, List.of(), CREATED_AT));
		assertInvalidField("items", () -> Order.create(customerId, null, CREATED_AT));
	}

	@Test
	void totalAddsTheSubtotals() {
		OrderItem book = new OrderItem(UUID.randomUUID(), "Book", new BigDecimal("5.05"), 3);

		assertThat(twoLamps.subtotal()).isEqualByComparingTo("39.80");
		assertThat(Order.create(customerId, List.of(twoLamps, book), CREATED_AT).total())
			.isEqualByComparingTo("54.95");
	}

	@Test
	void addsTheQuantitiesOfTheSameProduct() {
		Order created = Order.create(customerId, List.of(twoLamps, OrderItem.of(lamp, 1)), CREATED_AT);

		assertThat(created.quantityByProduct()).isEqualTo(Map.of(lamp.id(), 3L));
	}

	@Test
	void keepsTheIdempotencyKeyWhenTheStatusChanges() {
		UUID key = UUID.randomUUID();
		Order withKey = Order.create(customerId, List.of(twoLamps), key, CREATED_AT);

		assertThat(withKey.markAsPaid(LATER).idempotencyKey()).isEqualTo(key);
		assertThat(order.idempotencyKey()).isNull();
	}

	@Test
	void itemKeepsTheNameAndPriceFromTheTimeOfTheOrder() {
		lamp.update("New lamp", "", BigDecimal.TEN, Category.HOME, 5, null, LATER);

		assertThat(twoLamps.productId()).isEqualTo(lamp.id());
		assertThat(twoLamps.productName()).isEqualTo("Lamp");
		assertThat(twoLamps.unitPrice()).isEqualByComparingTo("19.90");
	}

	@Test
	void itemQuantityMustBeMoreThanZero() {
		assertInvalidField("quantity", () -> OrderItem.of(lamp, 0));
	}

	@Test
	void changingTheOriginalListDoesNotChangeTheOrder() {
		List<OrderItem> items = new ArrayList<>(List.of(twoLamps));
		Order created = Order.create(customerId, items, CREATED_AT);
		items.clear();

		assertThat(created.items()).containsExactly(twoLamps);
	}

	@Test
	void onlyAPendingOrderChangesStatus() {
		Order paid = order.markAsPaid(LATER);
		Order cancelled = order.cancel(LATER);

		assertThat(paid.status()).isEqualTo(OrderStatus.PAID);
		assertThat(cancelled.status()).isEqualTo(OrderStatus.CANCELLED);
		assertThat(paid.createdAt()).isEqualTo(CREATED_AT);
		assertThat(paid.updatedAt()).isEqualTo(LATER);
		assertThat(cancelled.updatedAt()).isEqualTo(LATER);
		assertThat(order.status()).isEqualTo(OrderStatus.PENDING);
		assertThatThrownBy(() -> paid.cancel(LATER)).isInstanceOf(InvalidOrderStatusException.class);
		assertThatThrownBy(() -> cancelled.markAsPaid(LATER)).isInstanceOf(InvalidOrderStatusException.class);
		assertThat(OrderStatus.PENDING.canChangeTo(OrderStatus.PENDING)).isFalse();
	}

	private static void assertInvalidField(String field, ThrowingCallable action) {
		assertThatThrownBy(action).isInstanceOfSatisfying(InvalidFieldException.class,
				error -> assertThat(error.field()).isEqualTo(field));
	}

}

package com.blossom.ecommerce.application.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.blossom.ecommerce.domain.exception.DomainException;
import com.blossom.ecommerce.domain.exception.IdempotencyKeyReusedException;
import com.blossom.ecommerce.domain.exception.InsufficientStockException;
import com.blossom.ecommerce.domain.exception.InvalidFieldException;
import com.blossom.ecommerce.domain.exception.ProductNotFoundException;
import com.blossom.ecommerce.domain.model.order.Order;
import com.blossom.ecommerce.domain.model.order.OrderItem;
import com.blossom.ecommerce.domain.model.order.OrderStatus;
import com.blossom.ecommerce.domain.model.product.Category;
import com.blossom.ecommerce.domain.model.product.Product;
import com.blossom.ecommerce.domain.repository.OrderRepository;
import com.blossom.ecommerce.domain.repository.ProductRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CreateOrderUseCaseTest {

	private static final Instant CREATED_AT = Instant.parse("2026-01-01T10:00:00Z");

	private static final Instant NOW = Instant.parse("2026-01-02T10:00:00Z");

	private final UUID customerId = UUID.randomUUID();

	private final UUID key = UUID.randomUUID();

	private final Product lamp = Product.create("Lamp", "", new BigDecimal("19.90"), Category.HOME, 5, null, CREATED_AT);

	private final Product novel = Product.create("Novel", "", new BigDecimal("5.05"), Category.BOOKS, 5, null, CREATED_AT);

	@Mock
	private OrderRepository orders;

	@Mock
	private ProductRepository products;

	private CreateOrderUseCase createOrder;

	@BeforeEach
	void createUseCase() {
		createOrder = new CreateOrderUseCase(orders, products, Clock.fixed(NOW, ZoneOffset.UTC));
	}

	@Test
	void savesTheOrderAndTheNewStockOfEachProduct() {
		when(products.findById(lamp.id())).thenReturn(Optional.of(lamp));
		when(products.findById(novel.id())).thenReturn(Optional.of(novel));
		when(orders.save(any())).thenAnswer(call -> call.getArgument(0));

		Order created = createOrder.run(customerId,
				List.of(new OrderLine(lamp.id(), 2), new OrderLine(novel.id(), 1)), key);

		List<OrderItem> items = List.of(OrderItem.of(lamp, 2), OrderItem.of(novel, 1));
		assertThat(created).isEqualTo(new Order(created.id(), customerId, items, OrderStatus.PENDING, key, NOW, NOW));
		verify(products).save(lamp.decreaseStock(2, NOW));
		verify(products).save(novel.decreaseStock(1, NOW));
	}

	@Test
	void aRepeatedKeyReturnsTheFirstOrderAndDoesNotTouchTheStock() {
		Order first = Order.create(customerId, List.of(OrderItem.of(lamp, 2), OrderItem.of(novel, 1)), key, CREATED_AT);
		when(orders.findByIdempotencyKey(customerId, key)).thenReturn(Optional.of(first));

		Order repeated = createOrder.run(customerId,
				List.of(new OrderLine(novel.id(), 1), new OrderLine(lamp.id(), 2)), key);

		assertThat(repeated).isEqualTo(first);
		verify(orders, never()).save(any());
		verifyNoInteractions(products);
	}

	@Test
	void aRepeatedKeyWithOtherProductsOrQuantitiesFails() {
		Order first = Order.create(customerId, List.of(OrderItem.of(lamp, 2)), key, CREATED_AT);
		when(orders.findByIdempotencyKey(customerId, key)).thenReturn(Optional.of(first));

		for (OrderLine other : List.of(new OrderLine(lamp.id(), 3), new OrderLine(novel.id(), 2))) {
			assertThatThrownBy(() -> createOrder.run(customerId, List.of(other), key))
				.isInstanceOf(IdempotencyKeyReusedException.class);
		}
		verify(orders, never()).save(any());
		verifyNoInteractions(products);
	}

	@Test
	void failsWhenThereIsNotEnoughStock() {
		when(products.findById(lamp.id())).thenReturn(Optional.of(lamp));

		assertFails(List.of(new OrderLine(lamp.id(), 6)), InsufficientStockException.class);
	}

	@Test
	void failsWhenAProductDoesNotExist() {
		assertFails(List.of(new OrderLine(UUID.randomUUID(), 1)), ProductNotFoundException.class);
	}

	@Test
	void failsWithoutProducts() {
		assertFails(List.of(), InvalidFieldException.class);
	}

	private void assertFails(List<OrderLine> lines, Class<? extends DomainException> error) {
		assertThatThrownBy(() -> createOrder.run(customerId, lines, null)).isInstanceOf(error);
		verifyNoInteractions(orders);
	}

}

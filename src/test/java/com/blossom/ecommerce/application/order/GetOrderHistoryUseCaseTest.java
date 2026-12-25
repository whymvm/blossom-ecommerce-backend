package com.blossom.ecommerce.application.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.blossom.ecommerce.domain.model.order.Order;
import com.blossom.ecommerce.domain.model.order.OrderItem;
import com.blossom.ecommerce.domain.repository.OrderRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GetOrderHistoryUseCaseTest {

	private final UUID customerId = UUID.randomUUID();

	private final OrderItem book = new OrderItem(UUID.randomUUID(), "Novel", BigDecimal.TEN, 1);

	private final Order order = Order.create(customerId, List.of(book), Instant.EPOCH);

	@Mock
	private OrderRepository orders;

	@InjectMocks
	private GetOrderHistoryUseCase getOrderHistory;

	@Test
	void returnsTheOrdersOfTheCustomer() {
		when(orders.findByCustomerId(customerId)).thenReturn(List.of(order));

		assertThat(getOrderHistory.run(customerId)).containsExactly(order);
	}

}

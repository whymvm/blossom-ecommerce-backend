package com.blossom.ecommerce.application.order;

import com.blossom.ecommerce.domain.model.order.Order;
import com.blossom.ecommerce.domain.repository.OrderRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetOrderHistoryUseCase {

	private final OrderRepository orders;

	public List<Order> run(UUID customerId) {
		return orders.findByCustomerId(customerId);
	}

}

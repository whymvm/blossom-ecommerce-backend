package com.blossom.ecommerce.application.order;

import com.blossom.ecommerce.domain.exception.ProductNotFoundException;
import com.blossom.ecommerce.domain.model.order.Order;
import com.blossom.ecommerce.domain.model.order.OrderItem;
import com.blossom.ecommerce.domain.model.product.Product;
import com.blossom.ecommerce.domain.repository.OrderRepository;
import com.blossom.ecommerce.domain.repository.ProductRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateOrderUseCase {

	private final OrderRepository orders;

	private final ProductRepository products;

	private final Clock clock;

	public Order run(UUID customerId, List<OrderLine> lines) {
		Instant now = clock.instant();
		List<OrderItem> items = lines.stream().map(line -> takeFromStock(line, now)).toList();
		return orders.save(Order.create(customerId, items, now));
	}

	private OrderItem takeFromStock(OrderLine line, Instant now) {
		Product product = products.findById(line.productId())
			.orElseThrow(() -> new ProductNotFoundException(line.productId()));
		products.save(product.decreaseStock(line.quantity(), now));
		return OrderItem.of(product, line.quantity());
	}

}

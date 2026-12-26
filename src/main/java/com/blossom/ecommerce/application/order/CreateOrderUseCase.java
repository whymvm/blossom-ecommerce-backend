package com.blossom.ecommerce.application.order;

import com.blossom.ecommerce.domain.exception.IdempotencyKeyReusedException;
import com.blossom.ecommerce.domain.exception.ProductNotFoundException;
import com.blossom.ecommerce.domain.model.order.Order;
import com.blossom.ecommerce.domain.model.order.OrderItem;
import com.blossom.ecommerce.domain.model.product.Product;
import com.blossom.ecommerce.domain.repository.OrderRepository;
import com.blossom.ecommerce.domain.repository.ProductRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateOrderUseCase {

	private final OrderRepository orders;

	private final ProductRepository products;

	private final Clock clock;

	/** The key can be null. With a key that was used before, it returns the first order and the stock stays the same. */
	public Order run(UUID customerId, List<OrderLine> lines, UUID idempotencyKey) {
		return Optional.ofNullable(idempotencyKey)
			.flatMap(key -> orders.findByIdempotencyKey(customerId, key))
			.map(firstOrder -> checkSameProducts(firstOrder, lines))
			.orElseGet(() -> create(customerId, lines, idempotencyKey));
	}

	private Order create(UUID customerId, List<OrderLine> lines, UUID idempotencyKey) {
		Instant now = clock.instant();
		List<OrderItem> items = lines.stream().map(line -> takeFromStock(line, now)).toList();
		return orders.save(Order.create(customerId, items, idempotencyKey, now));
	}

	private OrderItem takeFromStock(OrderLine line, Instant now) {
		Product product = products.findById(line.productId())
			.orElseThrow(() -> new ProductNotFoundException(line.productId()));
		products.save(product.decreaseStock(line.quantity(), now));
		return OrderItem.of(product, line.quantity());
	}

	private static Order checkSameProducts(Order firstOrder, List<OrderLine> lines) {
		if (!firstOrder.quantityByProduct().equals(quantityByProduct(lines))) {
			throw new IdempotencyKeyReusedException(firstOrder.idempotencyKey());
		}
		return firstOrder;
	}

	private static Map<UUID, Long> quantityByProduct(List<OrderLine> lines) {
		return lines.stream()
			.collect(Collectors.groupingBy(OrderLine::productId, Collectors.summingLong(OrderLine::quantity)));
	}

}

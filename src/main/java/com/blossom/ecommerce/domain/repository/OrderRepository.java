package com.blossom.ecommerce.domain.repository;

import com.blossom.ecommerce.domain.model.order.Order;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {

	Order save(Order order);

	Optional<Order> findById(UUID id);

	Optional<Order> findByIdempotencyKey(UUID customerId, UUID idempotencyKey);

	List<Order> findByCustomerId(UUID customerId);

}

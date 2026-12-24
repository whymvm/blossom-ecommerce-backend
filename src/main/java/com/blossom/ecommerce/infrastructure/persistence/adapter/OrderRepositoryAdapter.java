package com.blossom.ecommerce.infrastructure.persistence.adapter;

import com.blossom.ecommerce.domain.model.order.Order;
import com.blossom.ecommerce.domain.repository.OrderRepository;
import com.blossom.ecommerce.infrastructure.persistence.entity.OrderJpaEntity;
import com.blossom.ecommerce.infrastructure.persistence.repository.OrderJpaRepository;
import com.blossom.ecommerce.infrastructure.persistence.repository.ProductJpaRepository;
import com.blossom.ecommerce.infrastructure.persistence.repository.UserJpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
class OrderRepositoryAdapter implements OrderRepository {

	private final OrderJpaRepository orders;

	private final UserJpaRepository users;

	private final ProductJpaRepository products;

	/** getReferenceById only points to the row, without a query. The foreign keys check that it exists. */
	@Override
	@Transactional
	public Order save(Order order) {
		OrderJpaEntity entity = orders.findById(order.id())
			.orElseGet(() -> OrderJpaEntity.fromDomain(order, users::getReferenceById, products::getReferenceById));
		entity.updateFrom(order);
		return orders.save(entity).toDomain();
	}

	@Override
	public Optional<Order> findById(UUID id) {
		return orders.findById(id).map(OrderJpaEntity::toDomain);
	}

	@Override
	public List<Order> findByCustomerId(UUID customerId) {
		return orders.findByCustomerIdOrderByCreatedAtDesc(customerId)
			.stream()
			.map(OrderJpaEntity::toDomain)
			.toList();
	}

}

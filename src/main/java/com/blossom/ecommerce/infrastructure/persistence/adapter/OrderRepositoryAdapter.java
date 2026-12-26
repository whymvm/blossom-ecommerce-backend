package com.blossom.ecommerce.infrastructure.persistence.adapter;

import com.blossom.ecommerce.domain.exception.DuplicateOrderException;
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
import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.exception.ConstraintViolationException.ConstraintKind;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
class OrderRepositoryAdapter implements OrderRepository {

	private final OrderJpaRepository orders;

	private final UserJpaRepository users;

	private final ProductJpaRepository products;

	@Override
	@Transactional
	public Order save(Order order) {
		OrderJpaEntity entity = orders.findById(order.id())
			.orElseGet(() -> OrderJpaEntity.fromDomain(order, users::getReferenceById, products::getReferenceById));
		entity.updateFrom(order);
		try {
			return orders.saveAndFlush(entity).toDomain();
		}
		catch (DataIntegrityViolationException error) {
			throw isDuplicate(error) ? new DuplicateOrderException() : error;
		}
	}

	@Override
	public Optional<Order> findById(UUID id) {
		return orders.findById(id).map(OrderJpaEntity::toDomain);
	}

	@Override
	public Optional<Order> findByIdempotencyKey(UUID customerId, UUID idempotencyKey) {
		return orders.findByCustomerIdAndIdempotencyKey(customerId, idempotencyKey).map(OrderJpaEntity::toDomain);
	}

	@Override
	public List<Order> findByCustomerId(UUID customerId) {
		return orders.findByCustomerIdOrderByCreatedAtDesc(customerId)
			.stream()
			.map(OrderJpaEntity::toDomain)
			.toList();
	}

	private static boolean isDuplicate(DataIntegrityViolationException error) {
		return error.getCause() instanceof ConstraintViolationException violation
				&& violation.getKind() == ConstraintKind.UNIQUE;
	}

}

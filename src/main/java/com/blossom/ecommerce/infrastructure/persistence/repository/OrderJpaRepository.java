package com.blossom.ecommerce.infrastructure.persistence.repository;

import com.blossom.ecommerce.infrastructure.persistence.entity.OrderJpaEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderJpaRepository extends JpaRepository<OrderJpaEntity, UUID> {

	/** Loads the items in the same query, not with one more query for each order. */
	@EntityGraph(attributePaths = "items")
	List<OrderJpaEntity> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);

	Optional<OrderJpaEntity> findByCustomerIdAndIdempotencyKey(UUID customerId, UUID idempotencyKey);

}

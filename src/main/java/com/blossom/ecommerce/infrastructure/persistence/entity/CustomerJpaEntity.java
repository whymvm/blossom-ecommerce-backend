package com.blossom.ecommerce.infrastructure.persistence.entity;

import com.blossom.ecommerce.domain.model.user.Customer;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("CUSTOMER")
public class CustomerJpaEntity extends UserJpaEntity {

	protected CustomerJpaEntity() {
	}

	@Override
	public Customer toDomain() {
		return new Customer(id, name, email, passwordHash, createdAt, updatedAt);
	}

}

package com.blossom.ecommerce.infrastructure.persistence.entity;

import com.blossom.ecommerce.domain.model.user.Admin;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ADMIN")
public class AdminJpaEntity extends UserJpaEntity {

	protected AdminJpaEntity() {
	}

	@Override
	public Admin toDomain() {
		return new Admin(id, name, email, passwordHash, createdAt, updatedAt);
	}

}

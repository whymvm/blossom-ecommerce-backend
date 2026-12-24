package com.blossom.ecommerce.infrastructure.persistence.repository;

import com.blossom.ecommerce.infrastructure.persistence.entity.ProductJpaEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProductJpaRepository
		extends JpaRepository<ProductJpaEntity, UUID>, JpaSpecificationExecutor<ProductJpaEntity> {

}

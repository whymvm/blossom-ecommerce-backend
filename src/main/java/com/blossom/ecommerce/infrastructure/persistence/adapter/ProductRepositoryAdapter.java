package com.blossom.ecommerce.infrastructure.persistence.adapter;

import static com.blossom.ecommerce.infrastructure.persistence.specification.ProductSpecifications.whenPresent;

import com.blossom.ecommerce.domain.model.product.Category;
import com.blossom.ecommerce.domain.model.product.Product;
import com.blossom.ecommerce.domain.repository.ProductRepository;
import com.blossom.ecommerce.infrastructure.persistence.entity.ProductJpaEntity;
import com.blossom.ecommerce.infrastructure.persistence.repository.ProductJpaRepository;
import com.blossom.ecommerce.infrastructure.persistence.specification.ProductSpecifications;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
class ProductRepositoryAdapter implements ProductRepository {

	private final ProductJpaRepository products;

	/**
	 * To protect the stock, read and save the product in the same transaction. Then the version is the one
	 * that you read, and the save fails if another transaction changed the product.
	 */
	@Override
	@Transactional
	public Product save(Product product) {
		ProductJpaEntity entity = products.findById(product.id())
			.orElseGet(() -> ProductJpaEntity.fromDomain(product));
		entity.updateFrom(product);
		return products.save(entity).toDomain();
	}

	@Override
	public Optional<Product> findById(UUID id) {
		return products.findById(id).map(ProductJpaEntity::toDomain);
	}

	/** Ignores the filters that are null or blank. With no filters, it returns all the products. */
	@Override
	public List<Product> search(String name, Category category, BigDecimal minPrice, BigDecimal maxPrice) {
		Specification<ProductJpaEntity> filters = Specification.allOf(
				whenPresent(name, ProductSpecifications::nameContains),
				whenPresent(category, ProductSpecifications::hasCategory),
				whenPresent(minPrice, ProductSpecifications::priceAtLeast),
				whenPresent(maxPrice, ProductSpecifications::priceAtMost));
		return products.findAll(filters, Sort.by("name", "id")).stream().map(ProductJpaEntity::toDomain).toList();
	}

	@Override
	@Transactional
	public void deleteById(UUID id) {
		products.deleteById(id);
	}

}

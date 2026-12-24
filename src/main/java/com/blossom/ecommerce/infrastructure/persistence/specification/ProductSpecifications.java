package com.blossom.ecommerce.infrastructure.persistence.specification;

import com.blossom.ecommerce.domain.model.product.Category;
import com.blossom.ecommerce.infrastructure.persistence.entity.ProductJpaEntity;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.function.Function;
import org.springframework.data.jpa.domain.Specification;

/** One small function for each product filter. */
public final class ProductSpecifications {

	private ProductSpecifications() {
	}

	/** Uses the filter only when there is a value. Without a value, it accepts all the products. */
	public static <T> Specification<ProductJpaEntity> whenPresent(T value,
			Function<T, Specification<ProductJpaEntity>> filter) {
		return value == null ? Specification.unrestricted() : filter.apply(value);
	}

	/**
	 * Finds the text in any part of the name. A blank text is in every name. It uses "locate" and not "like",
	 * because "like" gives a special meaning to % and _.
	 */
	public static Specification<ProductJpaEntity> nameContains(String text) {
		String searched = text.strip().toLowerCase(Locale.ROOT);
		return (product, query, builder) -> builder
			.greaterThan(builder.locate(builder.lower(product.get("name")), searched), 0);
	}

	public static Specification<ProductJpaEntity> hasCategory(Category category) {
		return (product, query, builder) -> builder.equal(product.get("category"), category);
	}

	public static Specification<ProductJpaEntity> priceAtLeast(BigDecimal minPrice) {
		return (product, query, builder) -> builder.greaterThanOrEqualTo(product.get("price"), minPrice);
	}

	public static Specification<ProductJpaEntity> priceAtMost(BigDecimal maxPrice) {
		return (product, query, builder) -> builder.lessThanOrEqualTo(product.get("price"), maxPrice);
	}

}

package com.blossom.ecommerce.application.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.blossom.ecommerce.domain.model.product.Category;
import com.blossom.ecommerce.domain.model.product.Product;
import com.blossom.ecommerce.domain.repository.ProductRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SearchProductsUseCaseTest {

	private static final Instant CREATED_AT = Instant.parse("2026-01-01T10:00:00Z");

	private final Product lamp = Product.create("Lamp", "Warm light", BigDecimal.TEN, Category.HOME, 5, null, CREATED_AT);


	@Mock
	private ProductRepository products;

	private SearchProductsUseCase searchProducts;

	@BeforeEach
	void createUseCase() {
		searchProducts = new SearchProductsUseCase(products);
	}

	@Test
	void usesAllTheFilters() {
		when(products.search("lamp", Category.HOME, BigDecimal.ONE, BigDecimal.TEN)).thenReturn(List.of(lamp));

		assertThat(searchProducts.run("lamp", Category.HOME, BigDecimal.ONE, BigDecimal.TEN)).containsExactly(lamp);
	}

}

package com.blossom.ecommerce.application.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.blossom.ecommerce.domain.exception.ProductNotFoundException;
import com.blossom.ecommerce.domain.model.product.Category;
import com.blossom.ecommerce.domain.model.product.Product;
import com.blossom.ecommerce.domain.repository.ProductRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UpdateProductUseCaseTest {

	private static final Instant CREATED_AT = Instant.parse("2026-01-01T10:00:00Z");

	private static final Instant NOW = Instant.parse("2026-01-02T10:00:00Z");

	private static final BigDecimal PRICE = new BigDecimal("19.90");

	private final Product lamp = Product.create("Lamp", "Warm light", BigDecimal.TEN, Category.HOME, 5, null, CREATED_AT);

	private final UUID unknownId = UUID.randomUUID();


	@Mock
	private ProductRepository products;

	private UpdateProductUseCase updateProduct;

	@BeforeEach
	void createUseCase() {
		updateProduct = new UpdateProductUseCase(products, Clock.fixed(NOW, ZoneOffset.UTC));
	}

	@Test
	void savesTheSameProductWithTheNewData() {
		when(products.findById(lamp.id())).thenReturn(Optional.of(lamp));
		when(products.save(any())).thenAnswer(call -> call.getArgument(0));

		Product updated = updateProduct.run(lamp.id(), "Ball", "Red", PRICE, Category.SPORTS, 8, "/images/ball.jpg");

		assertThat(updated)
			.isEqualTo(new Product(lamp.id(), "Ball", "Red", PRICE, Category.SPORTS, 8, "/images/ball.jpg", CREATED_AT,
					NOW));
	}

	@Test
	void failsWhenTheProductDoesNotExist() {
		assertThatThrownBy(() -> updateProduct.run(unknownId, "Ball", "", PRICE, Category.SPORTS, 8, null))
			.isInstanceOf(ProductNotFoundException.class);
		verify(products, never()).save(any());
	}

}

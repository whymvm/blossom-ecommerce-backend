package com.blossom.ecommerce.application.product;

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
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DeleteProductUseCaseTest {

	private static final Instant CREATED_AT = Instant.parse("2026-01-01T10:00:00Z");

	private final Product lamp = Product.create("Lamp", "Warm light", BigDecimal.TEN, Category.HOME, 5, null, CREATED_AT);

	private final UUID unknownId = UUID.randomUUID();


	@Mock
	private ProductRepository products;

	private DeleteProductUseCase deleteProduct;

	@BeforeEach
	void createUseCase() {
		deleteProduct = new DeleteProductUseCase(products);
	}

	@Test
	void deletesTheProduct() {
		when(products.findById(lamp.id())).thenReturn(Optional.of(lamp));

		deleteProduct.run(lamp.id());

		verify(products).deleteById(lamp.id());
	}

	@Test
	void failsWhenTheProductDoesNotExist() {
		assertThatThrownBy(() -> deleteProduct.run(unknownId)).isInstanceOf(ProductNotFoundException.class);
		verify(products, never()).deleteById(any());
	}

}

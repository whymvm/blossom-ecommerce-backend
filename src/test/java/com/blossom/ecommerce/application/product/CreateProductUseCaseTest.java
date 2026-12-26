package com.blossom.ecommerce.application.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.blossom.ecommerce.domain.model.product.Category;
import com.blossom.ecommerce.domain.model.product.Product;
import com.blossom.ecommerce.domain.repository.ProductRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CreateProductUseCaseTest {

	private static final Instant NOW = Instant.parse("2026-01-02T10:00:00Z");

	private static final BigDecimal PRICE = new BigDecimal("19.90");


	@Mock
	private ProductRepository products;

	private CreateProductUseCase createProduct;

	@BeforeEach
	void createUseCase() {
		createProduct = new CreateProductUseCase(products, Clock.fixed(NOW, ZoneOffset.UTC));
	}

	@Test
	void savesANewProduct() {
		when(products.save(any())).thenAnswer(call -> call.getArgument(0));

		Product created = createProduct.run("Desk", "Oak", PRICE, Category.HOME, 3, "/images/desk.jpg");

		assertThat(created).isEqualTo(
				new Product(created.id(), "Desk", "Oak", PRICE, Category.HOME, 3, "/images/desk.jpg", NOW, NOW));
	}

}

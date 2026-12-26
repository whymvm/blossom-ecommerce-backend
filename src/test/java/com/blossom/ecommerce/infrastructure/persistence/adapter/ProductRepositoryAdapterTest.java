package com.blossom.ecommerce.infrastructure.persistence.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.blossom.ecommerce.domain.model.product.Category;
import com.blossom.ecommerce.domain.model.product.Product;
import com.blossom.ecommerce.domain.repository.ProductRepository;
import com.blossom.ecommerce.infrastructure.persistence.repository.ProductJpaRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import java.util.function.Consumer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

@RepositoryTest
class ProductRepositoryAdapterTest {

	private static final Instant CREATED_AT = Instant.parse("2026-01-01T10:00:00Z");

	private static final Instant LATER = Instant.parse("2026-01-02T10:00:00Z");

	private final Product lamp = Product.create("Desk Lamp", "Warm light", new BigDecimal("19.90"), Category.HOME, 1, null,
			CREATED_AT);

	private final Product book = Product.create("Java 100%", null, new BigDecimal("35.5"), Category.BOOKS, 5, null,
			CREATED_AT);

	private final Product ball = Product.create("Ball", "", new BigDecimal("10"), Category.SPORTS, 5, null, CREATED_AT);

	@Autowired
	private ProductRepository products;

	@Autowired
	private ProductJpaRepository table;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@AfterEach
	void clean() {
		table.deleteAll();
	}

	@Test
	void savesReadsUpdatesAndDeletesAProduct() {
		products.save(lamp);
		assertThat(products.findById(lamp.id())).contains(lamp);

		Product updated = lamp.update("Lamp", "Cold light", new BigDecimal("25.00"), Category.ELECTRONICS, 7,
				"/images/lamp.jpg", LATER);
		products.save(updated);
		assertThat(products.findById(lamp.id())).contains(updated);

		Product withoutImage = updated.update("Lamp", "Cold light", new BigDecimal("25.00"), Category.ELECTRONICS, 7,
				null, LATER);
		products.save(withoutImage);
		assertThat(products.findById(lamp.id())).contains(withoutImage);

		products.deleteById(lamp.id());
		assertThat(products.findById(lamp.id())).isEmpty();
	}

	@Test
	void searchWithNoFiltersReturnsAllTheProductsByName() {
		saveAll();

		assertThat(products.search(null, null, null, null)).containsExactly(ball, lamp, book);
		assertThat(products.search("  ", null, null, null)).containsExactly(ball, lamp, book);
	}

	@Test
	void searchByNameFindsAPartInAnyCase() {
		saveAll();

		assertThat(products.search(" lAMp ", null, null, null)).containsExactly(lamp);
		assertThat(products.search("%", null, null, null)).containsExactly(book);
		assertThat(products.search("_", null, null, null)).isEmpty();
	}

	@Test
	void searchByCategory() {
		saveAll();

		assertThat(products.search(null, Category.SPORTS, null, null)).containsExactly(ball);
	}

	@Test
	void searchByPriceIncludesTheLimits() {
		saveAll();

		assertThat(products.search(null, null, new BigDecimal("19.90"), null)).containsExactly(lamp, book);
		assertThat(products.search(null, null, null, new BigDecimal("19.90"))).containsExactly(ball, lamp);
	}

	@Test
	void searchUsesAllTheFiltersTogether() {
		saveAll();

		assertThat(products.search("a", Category.HOME, BigDecimal.ONE, new BigDecimal("20"))).containsExactly(lamp);
		assertThat(products.search("ball", Category.HOME, null, null)).isEmpty();
	}

	@Test
	void anOldProductVersionFails() {
		products.save(lamp);
		TransactionTemplate firstOrder = new TransactionTemplate(transactionManager);
		TransactionTemplate secondOrder = new TransactionTemplate(transactionManager);
		secondOrder.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

		Consumer<TransactionStatus> sellTheUnitThatAnotherOrderSells = first -> {
			Product read = products.findById(lamp.id()).orElseThrow();
			secondOrder.executeWithoutResult(second -> sellOne(lamp.id()));
			products.save(read.decreaseStock(1, LATER));
		};

		assertThatThrownBy(() -> firstOrder.executeWithoutResult(sellTheUnitThatAnotherOrderSells))
			.isInstanceOf(OptimisticLockingFailureException.class);

		assertThat(products.findById(lamp.id()).orElseThrow().stock()).isZero();
	}

	private void sellOne(UUID id) {
		Product read = products.findById(id).orElseThrow();
		products.save(read.decreaseStock(1, LATER));
	}

	private void saveAll() {
		products.save(lamp);
		products.save(book);
		products.save(ball);
	}

}

package com.blossom.ecommerce.infrastructure.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doAnswer;

import com.blossom.ecommerce.domain.model.product.Category;
import com.blossom.ecommerce.domain.model.product.Product;
import com.blossom.ecommerce.domain.model.user.Admin;
import com.blossom.ecommerce.domain.repository.ProductRepository;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.mockito.invocation.InvocationOnMock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

/** The repository is a spy, so that another person can change the product just after the API reads it. */
@ApiTest
class ProductConflictTest {

	private static final Instant NOW = Instant.now();

	private final Product lamp = Product.create("Lamp", "", BigDecimal.TEN, Category.HOME, 5, null, NOW);

	private final Admin admin = Admin.create("Luis", "luis@shop.com", "hash", NOW);

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private TestTokens tokens;

	@Autowired
	private JdbcTemplate database;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@MockitoSpyBean
	private ProductRepository products;

	@Test
	void twoChangesAtTheSameTimeGiveAConflict() {
		products.save(lamp);
		doAnswer(this::readAndThenSellOne).when(products).findById(lamp.id());

		MvcTestResult result = mvc.put()
			.uri("/api/v1/products/{id}", lamp.id())
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + tokens.of(admin, NOW))
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{"name": "Desk", "price": 20, "category": "HOME", "stock": 9}""")
			.exchange();

		assertThat(result).hasStatus(HttpStatus.CONFLICT)
			.hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
			.bodyJson()
			.extractingPath("$.code")
			.isEqualTo("VERSION_CONFLICT");
		assertThat(database.queryForObject("select stock from products", Integer.class)).isEqualTo(4);
	}

	private Object readAndThenSellOne(InvocationOnMock read) throws Throwable {
		Object product = read.callRealMethod();
		TransactionTemplate otherPerson = new TransactionTemplate(transactionManager);
		otherPerson.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
		otherPerson.executeWithoutResult(
				_ -> database.update("update products set stock = stock - 1, version = version + 1"));
		return product;
	}

}

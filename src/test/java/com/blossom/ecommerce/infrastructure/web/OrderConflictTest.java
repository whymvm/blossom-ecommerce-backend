package com.blossom.ecommerce.infrastructure.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doAnswer;

import com.blossom.ecommerce.domain.model.product.Category;
import com.blossom.ecommerce.domain.model.product.Product;
import com.blossom.ecommerce.domain.model.user.Customer;
import com.blossom.ecommerce.domain.repository.OrderRepository;
import com.blossom.ecommerce.domain.repository.ProductRepository;
import com.blossom.ecommerce.domain.repository.UserRepository;
import com.blossom.ecommerce.infrastructure.persistence.repository.OrderJpaRepository;
import com.blossom.ecommerce.infrastructure.persistence.repository.ProductJpaRepository;
import com.blossom.ecommerce.infrastructure.persistence.repository.UserJpaRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.invocation.InvocationOnMock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

/** The repository is a spy, so that an equal request can finish just after the API looks for the key. */
@ApiTest
class OrderConflictTest {

	private static final Instant NOW = Instant.now();

	private final Customer ana = Customer.signUp("Ana", "ana@conflict.com", "hash", NOW);

	private final Product lamp = Product.create("Lamp", "", BigDecimal.TEN, Category.HOME, 5, null, NOW);

	private final UUID key = UUID.randomUUID();

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private TestTokens tokens;

	@Autowired
	private UserRepository users;

	@Autowired
	private ProductRepository products;

	@MockitoSpyBean
	private OrderRepository orders;

	@Autowired
	private OrderJpaRepository orderTable;

	@Autowired
	private ProductJpaRepository productTable;

	@Autowired
	private UserJpaRepository userTable;

	@AfterEach
	void clean() {
		orderTable.deleteAll();
		productTable.deleteAll();
		userTable.deleteAll();
	}

	@Test
	void twoEqualRequestsAtTheSameTimeCreateOneOrder() {
		users.save(ana);
		products.save(lamp);
		doAnswer(this::findNothingAndThenSendTheSameOrder).doCallRealMethod()
			.when(orders)
			.findByIdempotencyKey(ana.id(), key);

		MvcTestResult slower = buyTwoLamps();

		assertThat(slower).hasStatus(HttpStatus.CONFLICT)
			.hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
			.bodyJson()
			.extractingPath("$.code")
			.isEqualTo("DUPLICATE_ORDER");
		assertThat(buyTwoLamps()).hasStatus(HttpStatus.CREATED);
		assertThat(orders.findByCustomerId(ana.id())).hasSize(1);
		assertThat(products.findById(lamp.id()).orElseThrow().stock()).isEqualTo(3);
	}

	/** The other request runs in another thread, so it has its own transaction. */
	private Object findNothingAndThenSendTheSameOrder(InvocationOnMock find) throws Throwable {
		Object nothing = find.callRealMethod();
		assertThat(CompletableFuture.supplyAsync(this::buyTwoLamps).join()).hasStatus(HttpStatus.CREATED);
		return nothing;
	}

	private MvcTestResult buyTwoLamps() {
		return mvc.post()
			.uri("/api/v1/orders")
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + tokens.of(ana, NOW))
			.header("Idempotency-Key", key)
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{"items": [{"productId": "%s", "quantity": 2}]}""".formatted(lamp.id()))
			.exchange();
	}

}

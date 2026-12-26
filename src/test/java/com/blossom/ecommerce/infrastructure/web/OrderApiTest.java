package com.blossom.ecommerce.infrastructure.web;

import static org.assertj.core.api.Assertions.assertThat;

import com.blossom.ecommerce.domain.model.order.OrderItem;
import com.blossom.ecommerce.domain.model.product.Category;
import com.blossom.ecommerce.domain.model.product.Product;
import com.blossom.ecommerce.domain.model.user.Admin;
import com.blossom.ecommerce.domain.model.user.Customer;
import com.blossom.ecommerce.domain.model.user.User;
import com.blossom.ecommerce.domain.repository.OrderRepository;
import com.blossom.ecommerce.domain.repository.ProductRepository;
import com.blossom.ecommerce.domain.repository.UserRepository;
import com.blossom.ecommerce.infrastructure.persistence.repository.OrderJpaRepository;
import com.blossom.ecommerce.infrastructure.persistence.repository.ProductJpaRepository;
import com.blossom.ecommerce.infrastructure.persistence.repository.UserJpaRepository;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@ApiTest
class OrderApiTest {

	private static final String ORDERS = "/api/v1/orders";

	private static final String KEY = "Idempotency-Key";

	private static final Instant NOW = Instant.now();

	private final Customer ana = Customer.signUp("Ana", "ana@orders.com", "hash", NOW);

	private final Customer eva = Customer.signUp("Eva", "eva@orders.com", "hash", NOW);

	private final Admin luis = Admin.create("Luis", "luis@orders.com", "hash", NOW);

	private final Product lamp = Product.create("Lamp", "", new BigDecimal("19.90"), Category.HOME, 5,
			"/images/lamp.jpg", NOW);

	private final Product novel = Product.create("Novel", "", new BigDecimal("5.05"), Category.BOOKS, 5, null, NOW);

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private TestTokens tokens;

	@Autowired
	private ProductRepository products;

	@Autowired
	private UserRepository users;

	@Autowired
	private OrderRepository orders;

	@Autowired
	private ProductJpaRepository productTable;

	@Autowired
	private UserJpaRepository userTable;

	@Autowired
	private OrderJpaRepository orderTable;

	@BeforeEach
	void saveUsersAndProducts() {
		users.save(ana);
		users.save(eva);
		users.save(luis);
		products.save(lamp);
		products.save(novel);
	}

	@AfterEach
	void clean() {
		orderTable.deleteAll();
		productTable.deleteAll();
		userTable.deleteAll();
	}

	@Test
	void aCustomerBuysTwoProductsAndTheStockGoesDown() {
		MvcTestResult created = createOrder(item(lamp.id(), 2) + "," + item(novel.id(), 1));

		assertThat(created).hasStatus(HttpStatus.CREATED).bodyJson().isLenientlyEqualTo("""
				{"status": "PENDING", "total": 44.85, "items": [
					{"productId": "%s", "productName": "Lamp", "unitPrice": 19.90, "quantity": 2, "subtotal": 39.80},
					{"productId": "%s", "productName": "Novel", "unitPrice": 5.05, "quantity": 1, "subtotal": 5.05}]}"""
			.formatted(lamp.id(), novel.id()));
		assertThat(orders.findByCustomerId(ana.id())).hasSize(1);
		assertStock(3, 4);
		assertThat(products.findById(lamp.id()).orElseThrow().imageUrl()).isEqualTo("/images/lamp.jpg");
	}

	@Test
	void anAdminBuysAndSeesOnlyTheirOwnOrder() {
		orders.save(ana.placeOrder(List.of(OrderItem.of(lamp, 1)), NOW));

		assertThat(post(luis, "{\"items\": [" + item(novel.id(), 1) + "]}")).hasStatus(HttpStatus.CREATED);

		assertThat(history(luis)).hasStatusOk()
			.bodyJson()
			.extractingPath("$[*].items[*].productName")
			.asArray()
			.containsExactly("Novel");
	}

	@Test
	void theSameProductInTwoItemsUsesTheSameStock() {
		assertError(createOrder(item(lamp.id(), 3) + "," + item(lamp.id(), 3)), HttpStatus.CONFLICT,
				"INSUFFICIENT_STOCK");
		assertThat(createOrder(item(lamp.id(), 3) + "," + item(lamp.id(), 2))).hasStatus(HttpStatus.CREATED);

		assertStock(0, 5);
	}

	@Test
	void whenOneProductFailsNothingIsSaved() {
		String twoLamps = item(lamp.id(), 2);

		assertError(createOrder(twoLamps + "," + item(novel.id(), 6)), HttpStatus.CONFLICT, "INSUFFICIENT_STOCK");
		assertError(createOrder(twoLamps + "," + item(UUID.randomUUID(), 1)), HttpStatus.NOT_FOUND,
				"PRODUCT_NOT_FOUND");

		assertThat(orders.findByCustomerId(ana.id())).isEmpty();
		assertStock(5, 5);
	}

	@Test
	void theSameOrderWithTheSameKeyIsCreatedOnce() throws UnsupportedEncodingException {
		String body = body(item(lamp.id(), 2));
		String key = UUID.randomUUID().toString();

		MvcTestResult first = post(ana, body, key);
		MvcTestResult second = post(ana, body, key);

		assertThat(first).hasStatus(HttpStatus.CREATED);
		assertThat(second).hasStatus(HttpStatus.CREATED)
			.bodyJson()
			.isStrictlyEqualTo(first.getResponse().getContentAsString());
		assertThat(orders.findByCustomerId(ana.id())).hasSize(1);
		assertStock(3, 5);
	}

	@Test
	void theSameKeyWithAnotherQuantityFails() {
		String key = UUID.randomUUID().toString();
		assertThat(post(ana, body(item(lamp.id(), 2)), key)).hasStatus(HttpStatus.CREATED);

		assertError(post(ana, body(item(lamp.id(), 1)), key), HttpStatus.UNPROCESSABLE_CONTENT,
				"IDEMPOTENCY_KEY_REUSED");

		assertThat(orders.findByCustomerId(ana.id())).hasSize(1);
		assertStock(3, 5);
	}

	@Test
	void twoCustomersCanUseTheSameKey() {
		String key = UUID.randomUUID().toString();

		assertThat(post(ana, body(item(lamp.id(), 1)), key)).hasStatus(HttpStatus.CREATED);
		assertThat(post(eva, body(item(lamp.id(), 1)), key)).hasStatus(HttpStatus.CREATED);

		assertThat(orders.findByCustomerId(ana.id())).hasSize(1);
		assertThat(orders.findByCustomerId(eva.id())).hasSize(1);
		assertStock(3, 5);
	}

	@Test
	void anOrderThatFailsLeavesTheKeyFree() {
		String key = UUID.randomUUID().toString();
		assertError(post(ana, body(item(lamp.id(), 6)), key), HttpStatus.CONFLICT, "INSUFFICIENT_STOCK");

		assertThat(post(ana, body(item(lamp.id(), 5)), key)).hasStatus(HttpStatus.CREATED);

		assertStock(0, 5);
	}

	@Test
	void withoutAKeyEachRequestIsANewOrder() {
		assertThat(createOrder(item(lamp.id(), 1))).hasStatus(HttpStatus.CREATED);
		assertThat(createOrder(item(lamp.id(), 1))).hasStatus(HttpStatus.CREATED);

		assertThat(orders.findByCustomerId(ana.id())).hasSize(2);
		assertStock(3, 5);
	}

	@Test
	void aKeyThatIsNotAUuidGivesABadRequest() {
		assertError(post(ana, body(item(lamp.id(), 1)), "my-key"), HttpStatus.BAD_REQUEST, "BAD_REQUEST");

		assertStock(5, 5);
	}

	@Test
	void theHistoryHasOnlyTheOrdersOfTheUserAndTheNewestComesFirst() {
		orders.save(ana.placeOrder(List.of(OrderItem.of(lamp, 1)), NOW.minusSeconds(60)));
		orders.save(ana.placeOrder(List.of(OrderItem.of(novel, 2)), NOW));
		orders.save(eva.placeOrder(List.of(OrderItem.of(lamp, 3)), NOW));

		assertThat(history(ana)).hasStatusOk()
			.bodyJson()
			.extractingPath("$[*].items[*].productName")
			.asArray()
			.containsExactly("Novel", "Lamp");
	}

	@Test
	void aUserWithoutOrdersGetsAnEmptyList() {
		assertThat(history(eva)).hasStatusOk().bodyJson().isStrictlyEqualTo("[]");
	}

	@ParameterizedTest
	@CsvSource(delimiter = '|', value = { "{} | items", "{\"items\": []} | items", "{\"items\": [null]} | items[0]",
			"{\"items\": [{\"quantity\": 1}]} | items[0].productId",
			"{\"items\": [{\"productId\": \"LAMP\"}]} | items[0].quantity",
			"{\"items\": [{\"productId\": \"LAMP\", \"quantity\": 0}]} | quantity" })
	void anInvalidFieldGivesABadRequest(String body, String field) {
		MvcTestResult result = post(ana, body.replace("LAMP", lamp.id().toString()));

		assertError(result, HttpStatus.BAD_REQUEST, "INVALID_FIELD");
		assertThat(result).bodyJson().extractingPath("$.errors").asMap().containsOnlyKeys(field);
	}

	@Test
	void eachEndpointIsInSwaggerWithoutTheToken() {
		assertThat(mvc.get().uri("/v3/api-docs").exchange()).bodyJson()
			.hasPathSatisfying("$.paths['/api/v1/orders']",
					methods -> methods.assertThat().asMap().containsOnlyKeys("get", "post"))
			.doesNotHavePath("$.paths['/api/v1/orders'].get.parameters")
			.hasPathSatisfying("$.paths['/api/v1/orders'].post.parameters",
					parameters -> parameters.assertThat().isEqualTo(List.of(Map.of("name", KEY, "in", "header",
							"required", false, "schema", Map.of("type", "string", "format", "uuid")))));
	}

	private static String item(UUID productId, int quantity) {
		return """
				{"productId": "%s", "quantity": %d}""".formatted(productId, quantity);
	}

	private MvcTestResult createOrder(String items) {
		return post(ana, body(items));
	}

	private static String body(String items) {
		return "{\"items\": [" + items + "]}";
	}

	private MvcTestResult post(User user, String body) {
		return request(user, body).exchange();
	}

	private MvcTestResult post(User user, String body, String key) {
		return request(user, body).header(KEY, key).exchange();
	}

	private MockMvcTester.MockMvcRequestBuilder request(User user, String body) {
		return mvc.post()
			.uri(ORDERS)
			.header(HttpHeaders.AUTHORIZATION, tokenOf(user))
			.contentType(MediaType.APPLICATION_JSON)
			.content(body);
	}

	private MvcTestResult history(User user) {
		return mvc.get().uri(ORDERS).header(HttpHeaders.AUTHORIZATION, tokenOf(user)).exchange();
	}

	private String tokenOf(User user) {
		return "Bearer " + tokens.of(user, NOW);
	}

	private void assertStock(int lamps, int novels) {
		assertThat(products.search(null, null, null, null)).extracting(Product::stock).containsExactly(lamps, novels);
	}

	private static void assertError(MvcTestResult result, HttpStatus status, String code) {
		assertThat(result).hasStatus(status)
			.hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
			.bodyJson()
			.extractingPath("$.code")
			.isEqualTo(code);
	}

}

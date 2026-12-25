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
import com.jayway.jsonpath.JsonPath;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@ApiTest
class ProductApiTest {

	private static final String PRODUCTS = "/api/v1/products";

	private static final String PRODUCT = "/api/v1/products/{id}";

	private static final String DESK = """
			{"name": "Desk", "description": "Oak", "price": 120.50, "category": "HOME", "stock": 3,
			"imageUrl": "/images/desk.jpg"}""";

	private static final Instant NOW = Instant.now();

	private final Admin admin = Admin.create("Luis", "luis@products.com", "hash", NOW);

	private final Customer customer = Customer.signUp("Eva", "eva@products.com", "hash", NOW);

	private final Product lamp = Product.create("Desk Lamp", "", new BigDecimal("19.90"), Category.HOME, 5, null, NOW);

	private final Product ball = Product.create("Ball", "", new BigDecimal("10.00"), Category.SPORTS, 5, null, NOW);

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

	@AfterEach
	void clean() {
		orderTable.deleteAll();
		productTable.deleteAll();
		userTable.deleteAll();
	}

	@Test
	void anAdminAddsAProductAndEveryoneCanSeeIt() throws UnsupportedEncodingException {
		MvcTestResult created = send(HttpMethod.POST, PRODUCTS, DESK);

		assertThat(created).hasStatus(HttpStatus.CREATED);
		String id = JsonPath.read(created.getResponse().getContentAsString(), "$.id");
		MvcTestResult found = mvc.get().uri(PRODUCT, id).exchange();
		assertThat(found).hasStatusOk().bodyJson().isStrictlyEqualTo("""
				{"id": "%s", "name": "Desk", "description": "Oak", "price": 120.50, "category": "HOME", "stock": 3,
				"imageUrl": "/images/desk.jpg"}"""
			.formatted(id));
	}

	@Test
	void anAdminChangesAProductAndItsStock() {
		products.save(lamp);

		MvcTestResult result = send(HttpMethod.PUT, PRODUCT, DESK, lamp.id());

		assertThat(result).hasStatusOk().bodyJson().extractingPath("$.stock").isEqualTo(3);
		Product saved = products.findById(lamp.id()).orElseThrow();
		assertThat(saved.name()).isEqualTo("Desk");
		assertThat(saved.stock()).isEqualTo(3);
	}

	@Test
	void anAdminChangesAndRemovesTheImage() {
		products.save(lamp);

		assertThat(send(HttpMethod.PUT, PRODUCT, DESK, lamp.id())).hasStatusOk()
			.bodyJson()
			.extractingPath("$.imageUrl")
			.isEqualTo("/images/desk.jpg");

		MvcTestResult removed = send(HttpMethod.PUT, PRODUCT, """
				{"name": "Desk", "price": 120.50, "category": "HOME", "stock": 3}""", lamp.id());
		assertThat(removed).hasStatusOk().bodyJson().extractingPath("$.imageUrl").isNull();
		assertThat(products.findById(lamp.id()).orElseThrow().imageUrl()).isNull();
	}

	@Test
	void anInvalidImageGivesABadRequest() {
		String body = DESK.replace("/images/desk.jpg", "http://example.com/desk.jpg");

		assertInvalidFields(send(HttpMethod.POST, PRODUCTS, body), "imageUrl");
	}

	@Test
	void anAdminDeletesAProduct() {
		products.save(lamp);

		assertThat(send(HttpMethod.DELETE, PRODUCT, "", lamp.id())).hasStatus(HttpStatus.NO_CONTENT);

		assertThat(products.findById(lamp.id())).isEmpty();
	}

	@Test
	void aProductInAnOrderCannotBeDeleted() {
		products.save(lamp);
		users.save(customer);
		orders.save(customer.placeOrder(List.of(OrderItem.of(lamp, 1)), NOW));

		assertError(send(HttpMethod.DELETE, PRODUCT, "", lamp.id()), HttpStatus.CONFLICT, "PRODUCT_IN_USE");

		assertThat(products.findById(lamp.id())).isPresent();
	}

	@Test
	void onlyAnAdminCanAddChangeAndDelete() {
		products.save(lamp);
		String token = tokenOf(customer);

		assertError(call(HttpMethod.POST, PRODUCTS, DESK, token), HttpStatus.FORBIDDEN, "FORBIDDEN");
		assertError(call(HttpMethod.PUT, PRODUCT, DESK, token, lamp.id()), HttpStatus.FORBIDDEN, "FORBIDDEN");
		assertError(call(HttpMethod.DELETE, PRODUCT, "", token, lamp.id()), HttpStatus.FORBIDDEN, "FORBIDDEN");
		assertError(mvc.delete().uri(PRODUCT, lamp.id()).exchange(), HttpStatus.UNAUTHORIZED, "UNAUTHORIZED");
		assertThat(products.search(null, null, null, null)).extracting(Product::name).containsExactly("Desk Lamp");
	}

	@Test
	void aProductThatDoesNotExistGivesNotFound() {
		UUID id = UUID.randomUUID();

		assertError(mvc.get().uri(PRODUCT, id).exchange(), HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND");
		assertError(send(HttpMethod.PUT, PRODUCT, DESK, id), HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND");
		assertError(send(HttpMethod.DELETE, PRODUCT, "", id), HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND");
	}

	@ParameterizedTest
	@CsvSource({ "'', 10, 1, name", "A\\u0000, 10, 1, name", "Desk, 0, 1, price", "Desk, 1.999, 1, price",
			"Desk, 1e999999, 1, price", "Desk, 10, -1, stock", "Desk, 10, null, stock" })
	void anInvalidFieldGivesABadRequest(String name, String price, String stock, String field) {
		String body = """
				{"name": "%s", "price": %s, "category": "HOME", "stock": %s}""".formatted(name, price, stock);

		assertInvalidFields(send(HttpMethod.POST, PRODUCTS, body), field);
	}

	@Test
	void showsAllTheInvalidFieldsTogether() {
		assertInvalidFields(send(HttpMethod.POST, PRODUCTS, """
				{"description": "A\\u0000"}"""), "name", "description", "price", "category", "stock");
	}

	@Test
	void anUnknownCategoryOrIdGivesABadRequest() {
		String body = DESK.replace("HOME", "OTHER");

		assertError(send(HttpMethod.POST, PRODUCTS, body), HttpStatus.BAD_REQUEST, "BAD_REQUEST");
		assertError(mvc.get().uri(PRODUCT, "1").exchange(), HttpStatus.BAD_REQUEST, "BAD_REQUEST");
	}

	@ParameterizedTest
	@CsvSource(
			value = { "'', Ball;Desk Lamp", "name=LAMP, Desk Lamp", "category=SPORTS, Ball", "minPrice=19.90, Desk Lamp",
					"maxPrice=10, Ball", "name=&category=&minPrice=&maxPrice=, Ball;Desk Lamp",
					"name=l&category=HOME&minPrice=15&maxPrice=20, Desk Lamp" })
	void everyoneCanSearchWithAnyFilter(String query, String names) {
		products.save(lamp);
		products.save(ball);

		MvcTestResult result = mvc.get().uri(PRODUCTS + "?" + query).exchange();

		assertThat(result).hasStatusOk()
			.bodyJson()
			.extractingPath("$[*].name")
			.asArray()
			.containsExactly((Object[]) names.split(";"));
	}

	@Test
	void aSearchWithNoResultsGivesAnEmptyList() {
		assertThat(mvc.get().uri(PRODUCTS).exchange()).hasStatusOk().bodyJson().isStrictlyEqualTo("[]");
	}

	@Test
	void anInvalidFilterGivesABadRequestWithoutJavaNames() throws UnsupportedEncodingException {
		MvcTestResult result = mvc.get()
			.uri(PRODUCTS)
			.param("name", "a\u0000")
			.param("category", "OTHER")
			.param("minPrice", "cheap")
			.exchange();

		assertInvalidFields(result, "category", "minPrice");
		assertThat(result.getResponse().getContentAsString()).doesNotContain("java");
		assertInvalidFields(mvc.get().uri(PRODUCTS).param("name", "a\u0000").exchange(), "name");
		assertInvalidFields(mvc.get().uri(PRODUCTS).param("maxPrice", "1e999999").exchange(), "maxPrice");
	}

	@Test
	void eachEndpointIsInSwagger() {
		MvcTestResult docs = mvc.get().uri("/v3/api-docs").exchange();

		assertThat(docs).bodyJson()
			.hasPathSatisfying("$.paths['/api/v1/products']",
					methods -> methods.assertThat().asMap().containsOnlyKeys("get", "post"))
			.hasPathSatisfying("$.paths['/api/v1/products/{id}']",
					methods -> methods.assertThat().asMap().containsOnlyKeys("get", "put", "delete"))
			.hasPathSatisfying("$.paths['/api/v1/products'].get.parameters[*].name",
					names -> names.assertThat()
						.asArray()
						.containsExactlyInAnyOrder("name", "category", "minPrice", "maxPrice"))
			.hasPath("$.components.schemas.ProductRequest.properties.imageUrl")
			.hasPath("$.components.schemas.ProductResponse.properties.imageUrl");
	}

	private MvcTestResult send(HttpMethod method, String path, String body, Object... pathVariables) {
		return call(method, path, body, tokenOf(admin), pathVariables);
	}

	private MvcTestResult call(HttpMethod method, String path, String body, String token, Object... pathVariables) {
		return mvc.method(method)
			.uri(path, pathVariables)
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
			.contentType(MediaType.APPLICATION_JSON)
			.content(body)
			.exchange();
	}

	private String tokenOf(User user) {
		return tokens.of(user, NOW);
	}

	private static void assertInvalidFields(MvcTestResult result, String... fields) {
		assertError(result, HttpStatus.BAD_REQUEST, "INVALID_FIELD");
		assertThat(result).bodyJson().extractingPath("$.errors").asMap().containsOnlyKeys(fields);
	}

	private static void assertError(MvcTestResult result, HttpStatus status, String code) {
		assertThat(result).hasStatus(status)
			.hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
			.bodyJson()
			.extractingPath("$.code")
			.isEqualTo(code);
	}

}

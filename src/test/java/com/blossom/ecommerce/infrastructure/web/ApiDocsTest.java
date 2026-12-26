package com.blossom.ecommerce.infrastructure.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

/** Checks the document that Swagger reads. */
@ApiTest
class ApiDocsTest {

	@Autowired
	private MockMvcTester mvc;

	@Test
	void showsTheTitleTheDescriptionAndTheVersion() {
		MvcTestResult docs = docs();

		assertThat(docs).bodyJson().extractingPath("$.info.title").isEqualTo("Blossom E-commerce API");
		assertThat(docs).bodyJson().extractingPath("$.info.description").asString().isNotBlank();
		assertThat(docs).bodyJson().extractingPath("$.info.version").asString().containsPattern("^\\d+\\.\\d+\\.\\d+");
	}

	@Test
	void sendsTheTokenAsABearerToken() {
		assertThat(docs()).bodyJson()
			.extractingPath("$.components.securitySchemes.bearerToken")
			.asMap()
			.containsEntry("type", "http")
			.containsEntry("scheme", "bearer");
	}

	@ParameterizedTest
	@CsvSource({ "post, /api/v1/products", "put, /api/v1/products/{id}", "delete, /api/v1/products/{id}",
			"get, /api/v1/orders", "post, /api/v1/orders" })
	void showsTheLockOnTheEndpointsThatNeedAToken(String method, String path) {
		assertThat(docs()).bodyJson()
			.extractingPath("$.paths['%s'].%s.security".formatted(path, method))
			.isEqualTo(List.of(Map.of("bearerToken", List.of())));
	}

	@ParameterizedTest
	@CsvSource({ "get, /api/v1/products", "get, /api/v1/products/{id}", "post, /api/v1/auth/sign-up",
			"post, /api/v1/auth/sign-in" })
	void showsNoLockOnTheOpenEndpoints(String method, String path) {
		assertThat(docs()).bodyJson()
			.extractingPath("$.paths['%s'].%s".formatted(path, method))
			.asMap()
			.isNotEmpty()
			.doesNotContainKey("security");
	}

	/** Without this, a global rule could close every endpoint and the test above would not see it. */
	@Test
	void hasNoLockForTheWholeApi() {
		assertThat(docs()).bodyJson().doesNotHavePath("$.security");
	}

	/** Without an example, Swagger fills the fields with random characters. */
	@ParameterizedTest
	@CsvSource({ "SignUpRequest, name, Ana", "SignUpRequest, email, ana@example.com",
			"SignUpRequest, password, my-password-123", "SignInRequest, email, ana@example.com",
			"SignInRequest, password, my-password-123", "ProductRequest, name, Desk lamp",
			"ProductRequest, description, A small lamp for your desk", "ProductRequest, price, 19.9",
			"ProductRequest, category, HOME", "ProductRequest, stock, 10",
			"ProductRequest, imageUrl, /images/products/desk-lamp.webp", "OrderItemRequest, quantity, 1" })
	void showsAClearExampleInTheRequests(String request, String field, String example) {
		assertThat(docs()).bodyJson()
			.extractingPath("$.components.schemas.%s.properties.%s.example".formatted(request, field))
			.hasToString(example);
	}

	private MvcTestResult docs() {
		return mvc.get().uri("/v3/api-docs").exchange();
	}

}

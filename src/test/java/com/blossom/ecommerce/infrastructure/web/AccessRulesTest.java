package com.blossom.ecommerce.infrastructure.web;

import static org.assertj.core.api.Assertions.assertThat;

import com.blossom.ecommerce.domain.model.user.Admin;
import com.blossom.ecommerce.domain.model.user.Customer;
import com.blossom.ecommerce.domain.model.user.User;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

/** A request that passes the security can still give 404, because this test does not need the controllers. */
@ApiTest
class AccessRulesTest {

	private static final Instant NOW = Instant.now();

	private final Customer customer = Customer.signUp("Ana", "ana@shop.com", "hash", NOW);

	private final Admin admin = Admin.create("Luis", "luis@shop.com", "hash", NOW);

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private TestTokens tokens;

	@ParameterizedTest
	@ValueSource(strings = { "/api/v1/products", "/api/v1/products/1", "/v3/api-docs", "/swagger-ui/index.html" })
	void everyoneCanReadProductsAndSwagger(String path) {
		assertAllowed(mvc.get().uri(path).exchange());
	}

	@Test
	void everyoneCanAskForTheHeadersOfProducts() {
		assertAllowed(mvc.head().uri("/api/v1/products").exchange());
		assertAllowed(mvc.head().uri("/api/v1/products/1").exchange());
	}

	@ParameterizedTest
	@CsvSource({ "POST, /api/v1/products", "PUT, /api/v1/products/1", "PATCH, /api/v1/products/1", "DELETE, /api/v1/products/1" })
	void onlyAnAdminCanChangeProducts(HttpMethod method, String path) {
		assertUnauthorized(mvc.method(method).uri(path).exchange());
		assertForbidden(call(method, path, tokenOf(customer)));
		assertAllowed(call(method, path, tokenOf(admin)));
	}

	@ParameterizedTest
	@CsvSource({ "GET, /api/v1/orders", "GET, /api/v1/orders/1" })
	void ordersNeedASignIn(HttpMethod method, String path) {
		assertUnauthorized(mvc.method(method).uri(path).exchange());
		assertAllowed(call(method, path, tokenOf(customer)));
		assertAllowed(call(method, path, tokenOf(admin)));
	}

	@Test
	void onlyACustomerCanCreateAnOrder() {
		assertUnauthorized(mvc.post().uri("/api/v1/orders").exchange());
		assertForbidden(call(HttpMethod.POST, "/api/v1/orders", tokenOf(admin)));
		assertAllowed(call(HttpMethod.POST, "/api/v1/orders", tokenOf(customer)));
	}

	@Test
	void aPathWithNoRuleIsClosed() {
		assertUnauthorized(mvc.get().uri("/api/v1/other").exchange());
		assertForbidden(call(HttpMethod.GET, "/api/v1/other", tokenOf(admin)));
	}

	@Test
	void rejectsAnExpiredToken() {
		String expired = tokens.of(admin, NOW.minus(Duration.ofHours(2)));

		assertUnauthorized(call(HttpMethod.GET, "/api/v1/orders", expired));
	}

	@Test
	void rejectsATokenWithAnotherSecret() throws JOSEException {
		JWTClaimsSet claims = new JWTClaimsSet.Builder().subject(admin.id().toString())
			.claim("role", "ADMIN")
			.expirationTime(Date.from(NOW.plus(Duration.ofHours(1))))
			.build();
		SignedJWT forged = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
		forged.sign(new MACSigner("another-secret-0123456789-0123456789"));

		assertUnauthorized(call(HttpMethod.GET, "/api/v1/orders", forged.serialize()));
		assertUnauthorized(call(HttpMethod.GET, "/api/v1/orders", "not-a-token"));
	}

	private String tokenOf(User user) {
		return tokens.of(user, NOW);
	}

	private MvcTestResult call(HttpMethod method, String path, String token) {
		return mvc.method(method).uri(path).header(HttpHeaders.AUTHORIZATION, "Bearer " + token).exchange();
	}

	private static void assertAllowed(MvcTestResult result) {
		assertThat(result.getResponse().getStatus()).isNotIn(401, 403);
	}

	private static void assertUnauthorized(MvcTestResult result) {
		assertError(result, HttpStatus.UNAUTHORIZED, "UNAUTHORIZED");
		assertThat(result).headers().hasHeaderSatisfying(HttpHeaders.WWW_AUTHENTICATE,
				values -> assertThat(values).first().asString().startsWith("Bearer"));
	}

	private static void assertForbidden(MvcTestResult result) {
		assertError(result, HttpStatus.FORBIDDEN, "FORBIDDEN");
	}

	private static void assertError(MvcTestResult result, HttpStatus status, String code) {
		assertThat(result).hasStatus(status)
			.hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
			.bodyJson()
			.extractingPath("$.code")
			.isEqualTo(code);
	}

}

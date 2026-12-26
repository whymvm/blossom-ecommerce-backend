package com.blossom.ecommerce.infrastructure.web;

import static org.assertj.core.api.Assertions.assertThat;

import com.blossom.ecommerce.domain.model.user.Admin;
import com.blossom.ecommerce.domain.model.user.User;
import com.blossom.ecommerce.domain.repository.UserRepository;
import com.blossom.ecommerce.infrastructure.persistence.repository.UserJpaRepository;
import com.blossom.ecommerce.infrastructure.web.dto.SignInRequest;
import com.blossom.ecommerce.infrastructure.web.dto.SignUpRequest;
import com.blossom.ecommerce.infrastructure.web.dto.TokenResponse;
import com.jayway.jsonpath.JsonPath;
import java.io.UnsupportedEncodingException;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@ApiTest
class AuthApiTest {

	private static final String SIGN_UP = "/api/v1/auth/sign-up";

	private static final String SIGN_IN = "/api/v1/auth/sign-in";

	private static final String ANA = """
			{"name": "Ana", "email": "Ana@shop.com", "password": "password-1"}""";

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private UserRepository users;

	@Autowired
	private UserJpaRepository table;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@BeforeEach
	void clean() {
		table.deleteAll();
	}

	@Test
	void signsUpACustomerAndNeverShowsThePassword() throws UnsupportedEncodingException {
		MvcTestResult result = post(SIGN_UP, ANA);

		assertThat(result).hasStatus(HttpStatus.CREATED).bodyJson().isLenientlyEqualTo("""
				{"email": "ana@shop.com", "role": "CUSTOMER"}""");
		assertThat(result.getResponse().getContentAsString()).doesNotContainIgnoringCase("password");
		User saved = users.findByEmail("ana@shop.com").orElseThrow();
		assertThat(saved.passwordHash()).startsWith("{bcrypt}").doesNotContain("password-1");
	}

	@Test
	void nobodyCanSignUpAsAnAdmin() {
		MvcTestResult result = post(SIGN_UP, """
				{"name": "Ana", "email": "ana@shop.com", "password": "password-1", "role": "ADMIN"}""");

		assertThat(result).bodyJson().extractingPath("$.role").isEqualTo("CUSTOMER");
	}

	@Test
	void theTokenOfTheSignInOpensTheOrders() throws UnsupportedEncodingException {
		post(SIGN_UP, ANA);

		MvcTestResult signIn = post(SIGN_IN, """
				{"email": "ana@shop.com", "password": "password-1"}""");

		assertThat(signIn).hasStatusOk()
			.bodyJson()
			.hasPathSatisfying("$.tokenType", type -> type.assertThat().isEqualTo("Bearer"))
			.hasPathSatisfying("$.expiresAt", expiresAt -> expiresAt.assertThat().isNotNull());
		String token = JsonPath.read(signIn.getResponse().getContentAsString(), "$.accessToken");
		MvcTestResult orders = mvc.get()
			.uri("/api/v1/orders")
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
			.exchange();
		assertThat(orders.getResponse().getStatus()).isNotIn(401, 403);
	}

	@Test
	void anAdminCanSignInAndChangeProducts() throws UnsupportedEncodingException {
		users.save(Admin.create("Luis", "luis@shop.com", passwordEncoder.encode("password-1"), Instant.now()));

		MvcTestResult signIn = post(SIGN_IN, """
				{"email": "luis@shop.com", "password": "password-1"}""");

		assertThat(signIn).hasStatusOk();
		String token = JsonPath.read(signIn.getResponse().getContentAsString(), "$.accessToken");
		MvcTestResult delete = mvc.delete()
			.uri("/api/v1/products/{id}", UUID.randomUUID())
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
			.exchange();
		assertError(delete, HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND");
	}

	@Test
	void aWrongEmailAndAWrongPasswordGiveTheSameError() throws UnsupportedEncodingException {
		post(SIGN_UP, ANA);

		MvcTestResult wrongPassword = post(SIGN_IN, """
				{"email": "ana@shop.com", "password": "password-2"}""");
		MvcTestResult wrongEmail = post(SIGN_IN, """
				{"email": "eva@shop.com", "password": "password-1"}""");

		assertError(wrongPassword, HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS");
		assertError(wrongEmail, HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS");
		assertThat(wrongEmail.getResponse().getContentAsString())
			.isEqualTo(wrongPassword.getResponse().getContentAsString());
	}

	@Test
	void aVeryLongPasswordIsOnlyAWrongPassword() {
		post(SIGN_UP, ANA);

		MvcTestResult result = post(SIGN_IN, """
				{"email": "ana@shop.com", "password": "%s"}""".formatted("a".repeat(100)));

		assertError(result, HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS");
	}

	@Test
	void theSameEmailGivesAConflict() {
		post(SIGN_UP, ANA);

		assertError(post(SIGN_UP, ANA), HttpStatus.CONFLICT, "EMAIL_ALREADY_IN_USE");
	}

	@ParameterizedTest
	@CsvSource({ "'', ana@shop.com, password-1, name", "Ana, '', password-1, email", "Ana, ana, password-1, email",
			"Ana, ana@shop.com, '', password", "Ana, ana@shop.com, short, password" })
	void anInvalidFieldGivesABadRequest(String name, String email, String password, String field) {
		MvcTestResult result = post(SIGN_UP, """
				{"name": "%s", "email": "%s", "password": "%s"}""".formatted(name, email, password));

		assertError(result, HttpStatus.BAD_REQUEST, "INVALID_FIELD");
		assertThat(result).bodyJson().extractingPath("$.errors").asMap().containsOnlyKeys(field);
	}

	@Test
	void showsAllTheMissingFieldsTogether() {
		MvcTestResult result = post(SIGN_UP, "{}");

		assertError(result, HttpStatus.BAD_REQUEST, "INVALID_FIELD");
		assertThat(result).bodyJson().extractingPath("$.errors").asMap().containsOnlyKeys("name", "email", "password");
	}

	/** PostgreSQL cannot save this character. */
	@Test
	void aNullCharacterGivesABadRequest() {
		MvcTestResult signUp = post(SIGN_UP, """
				{"name": "A\\u0000na", "email": "a\\u0000na@shop.com", "password": "password-1"}""");
		MvcTestResult signIn = post(SIGN_IN, """
				{"email": "a\\u0000na@shop.com", "password": "password-1"}""");

		assertError(signUp, HttpStatus.BAD_REQUEST, "INVALID_FIELD");
		assertThat(signUp).bodyJson().extractingPath("$.errors").asMap().containsOnlyKeys("name", "email");
		assertError(signIn, HttpStatus.BAD_REQUEST, "INVALID_FIELD");
		assertThat(signIn).bodyJson().extractingPath("$.errors").asMap().containsOnlyKeys("email");
	}

	@Test
	void aBrokenJsonGivesABadRequest() {
		assertThat(post(SIGN_IN, "{")).hasStatus(HttpStatus.BAD_REQUEST);
	}

	@Test
	void thePasswordAndTheTokenAreNotInTheLogs() {
		assertThat(new SignUpRequest("Ana", "ana@shop.com", "password-1").toString()).doesNotContain("password-1");
		assertThat(new SignInRequest("ana@shop.com", "password-1").toString()).doesNotContain("password-1");
		assertThat(new TokenResponse("secret-token", "Bearer", Instant.EPOCH).toString())
			.doesNotContain("secret-token");
	}

	private MvcTestResult post(String path, String body) {
		return mvc.post().uri(path).contentType(MediaType.APPLICATION_JSON).content(body).exchange();
	}

	private static void assertError(MvcTestResult result, HttpStatus status, String code) {
		assertThat(result).hasStatus(status)
			.hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
			.bodyJson()
			.extractingPath("$.code")
			.isEqualTo(code);
	}

}

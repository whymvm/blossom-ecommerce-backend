package com.blossom.ecommerce.infrastructure.web;

import static org.assertj.core.api.Assertions.assertThat;

import com.blossom.ecommerce.domain.model.user.User;
import com.blossom.ecommerce.domain.repository.UserRepository;
import com.blossom.ecommerce.infrastructure.persistence.repository.UserJpaRepository;
import com.blossom.ecommerce.infrastructure.web.dto.LoginRequest;
import com.blossom.ecommerce.infrastructure.web.dto.RegisterRequest;
import com.blossom.ecommerce.infrastructure.web.dto.TokenResponse;
import com.jayway.jsonpath.JsonPath;
import java.io.UnsupportedEncodingException;
import java.time.Instant;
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
class AuthApiTest {

	private static final String REGISTER = "/api/v1/auth/register";

	private static final String LOGIN = "/api/v1/auth/login";

	private static final String ANA = """
			{"name": "Ana", "email": "Ana@shop.com", "password": "password-1"}""";

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private UserRepository users;

	@Autowired
	private UserJpaRepository table;

	@BeforeEach
	void clean() {
		table.deleteAll();
	}

	@Test
	void registersACustomerAndNeverShowsThePassword() throws UnsupportedEncodingException {
		MvcTestResult result = post(REGISTER, ANA);

		assertThat(result).hasStatus(HttpStatus.CREATED);
		assertThat(result).bodyJson().extractingPath("$.email").isEqualTo("ana@shop.com");
		assertThat(result).bodyJson().extractingPath("$.role").isEqualTo("CUSTOMER");
		assertThat(result.getResponse().getContentAsString()).doesNotContainIgnoringCase("password");
		User saved = users.findByEmail("ana@shop.com").orElseThrow();
		assertThat(saved.passwordHash()).startsWith("{bcrypt}").doesNotContain("password-1");
	}

	@Test
	void nobodyCanRegisterAsAnAdmin() {
		MvcTestResult result = post(REGISTER, """
				{"name": "Ana", "email": "ana@shop.com", "password": "password-1", "role": "ADMIN"}""");

		assertThat(result).bodyJson().extractingPath("$.role").isEqualTo("CUSTOMER");
	}

	@Test
	void theTokenOfTheLoginOpensTheOrders() throws UnsupportedEncodingException {
		post(REGISTER, ANA);

		MvcTestResult login = post(LOGIN, """
				{"email": "ana@shop.com", "password": "password-1"}""");

		assertThat(login).hasStatusOk();
		assertThat(login).bodyJson().extractingPath("$.tokenType").isEqualTo("Bearer");
		assertThat(login).bodyJson().extractingPath("$.expiresAt").isNotNull();
		String token = JsonPath.read(login.getResponse().getContentAsString(), "$.accessToken");
		MvcTestResult orders = mvc.get()
			.uri("/api/v1/orders")
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
			.exchange();
		assertThat(orders.getResponse().getStatus()).isNotIn(401, 403);
	}

	@Test
	void aWrongEmailAndAWrongPasswordGiveTheSameError() throws UnsupportedEncodingException {
		post(REGISTER, ANA);

		MvcTestResult wrongPassword = post(LOGIN, """
				{"email": "ana@shop.com", "password": "password-2"}""");
		MvcTestResult wrongEmail = post(LOGIN, """
				{"email": "eva@shop.com", "password": "password-1"}""");

		assertError(wrongPassword, HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS");
		assertError(wrongEmail, HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS");
		assertThat(wrongEmail.getResponse().getContentAsString())
			.isEqualTo(wrongPassword.getResponse().getContentAsString());
	}

	@Test
	void aVeryLongPasswordIsOnlyAWrongPassword() {
		post(REGISTER, ANA);

		MvcTestResult result = post(LOGIN, """
				{"email": "ana@shop.com", "password": "%s"}""".formatted("a".repeat(100)));

		assertError(result, HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS");
	}

	@Test
	void theSameEmailGivesAConflict() {
		post(REGISTER, ANA);

		assertError(post(REGISTER, ANA), HttpStatus.CONFLICT, "EMAIL_ALREADY_IN_USE");
	}

	@ParameterizedTest
	@CsvSource({ "'', ana@shop.com, password-1, name", "Ana, '', password-1, email", "Ana, ana, password-1, email",
			"Ana, ana@shop.com, '', password", "Ana, ana@shop.com, short, password" })
	void anInvalidFieldGivesABadRequest(String name, String email, String password, String field) {
		MvcTestResult result = post(REGISTER, """
				{"name": "%s", "email": "%s", "password": "%s"}""".formatted(name, email, password));

		assertError(result, HttpStatus.BAD_REQUEST, "INVALID_FIELD");
		assertThat(result).bodyJson().extractingPath("$.errors").asMap().containsOnlyKeys(field);
	}

	@Test
	void showsAllTheMissingFieldsTogether() {
		MvcTestResult result = post(REGISTER, "{}");

		assertError(result, HttpStatus.BAD_REQUEST, "INVALID_FIELD");
		assertThat(result).bodyJson().extractingPath("$.errors").asMap().containsOnlyKeys("name", "email", "password");
	}

	/** PostgreSQL cannot save this character. */
	@Test
	void aNullCharacterGivesABadRequest() {
		MvcTestResult register = post(REGISTER, """
				{"name": "A\\u0000na", "email": "a\\u0000na@shop.com", "password": "password-1"}""");
		MvcTestResult login = post(LOGIN, """
				{"email": "a\\u0000na@shop.com", "password": "password-1"}""");

		assertError(register, HttpStatus.BAD_REQUEST, "INVALID_FIELD");
		assertThat(register).bodyJson().extractingPath("$.errors").asMap().containsOnlyKeys("name", "email");
		assertError(login, HttpStatus.BAD_REQUEST, "INVALID_FIELD");
		assertThat(login).bodyJson().extractingPath("$.errors").asMap().containsOnlyKeys("email");
	}

	@Test
	void aBrokenJsonGivesABadRequest() {
		assertThat(post(LOGIN, "{")).hasStatus(HttpStatus.BAD_REQUEST);
	}

	@Test
	void thePasswordAndTheTokenAreNotInTheLogs() {
		assertThat(new RegisterRequest("Ana", "ana@shop.com", "password-1").toString()).doesNotContain("password-1");
		assertThat(new LoginRequest("ana@shop.com", "password-1").toString()).doesNotContain("password-1");
		assertThat(new TokenResponse("secret-token", "Bearer", Instant.EPOCH).toString())
			.doesNotContain("secret-token");
	}

	private MvcTestResult post(String path, String body) {
		return mvc.post().uri(path).contentType(MediaType.APPLICATION_JSON).content(body).exchange();
	}

	private static void assertError(MvcTestResult result, HttpStatus status, String code) {
		assertThat(result).hasStatus(status).hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
		assertThat(result).bodyJson().extractingPath("$.code").isEqualTo(code);
	}

}

package com.blossom.ecommerce.infrastructure.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

import com.blossom.ecommerce.application.auth.LoginService;
import com.blossom.ecommerce.application.port.TokenIssuer;
import com.blossom.ecommerce.domain.model.user.Customer;
import java.io.UnsupportedEncodingException;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

/** The login service is a mock, so that a controller can fail in any way. */
@ApiTest
@ExtendWith(OutputCaptureExtension.class)
class ErrorHandlingTest {

	private static final String LOGIN = "/api/v1/auth/login";

	private static final String BODY = """
			{"email": "ana@shop.com", "password": "password-1"}""";

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private TokenIssuer tokenIssuer;

	@MockitoBean
	private LoginService loginService;

	@Test
	void anUnexpectedErrorGoesToTheLogAndNotToTheClient(CapturedOutput output) throws UnsupportedEncodingException {
		loginFailsWith(new IllegalStateException("secret detail"));

		MvcTestResult result = login(BODY);

		assertError(result, HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR");
		assertThat(result.getResponse().getContentAsString()).doesNotContain("secret detail");
		assertThat(output).contains("Unexpected error", "secret detail");
	}

	/** {@code @PreAuthorize} throws the same exception. */
	@Test
	void accessDeniedInAControllerGives403() {
		loginFailsWith(new AccessDeniedException("denied"));
		Customer customer = Customer.register("Ana", "ana@shop.com", "hash", Instant.now());
		String token = tokenIssuer.issue(customer, Instant.now()).value();

		MvcTestResult result = mvc.post()
			.uri(LOGIN)
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
			.contentType(MediaType.APPLICATION_JSON)
			.content(BODY)
			.exchange();

		assertError(result, HttpStatus.FORBIDDEN, "FORBIDDEN");
	}

	@Test
	void withoutALoginASecurityErrorInAControllerGives401() {
		loginFailsWith(new AccessDeniedException("denied"));
		assertError(login(BODY), HttpStatus.UNAUTHORIZED, "UNAUTHORIZED");

		loginFailsWith(new BadCredentialsException("bad"));
		assertError(login(BODY), HttpStatus.UNAUTHORIZED, "UNAUTHORIZED");
	}

	@Test
	void theErrorsOfSpringHaveACode() {
		assertError(login("{"), HttpStatus.BAD_REQUEST, "BAD_REQUEST");
		assertError(mvc.get().uri("/api/v1/products/a/b/c").exchange(), HttpStatus.NOT_FOUND, "NOT_FOUND");
		assertError(mvc.post().uri(LOGIN).contentType(MediaType.TEXT_PLAIN).content("text").exchange(),
				HttpStatus.UNSUPPORTED_MEDIA_TYPE, "UNSUPPORTED_MEDIA_TYPE");
	}

	private void loginFailsWith(RuntimeException error) {
		doThrow(error).when(loginService).login(any(), any());
	}

	private MvcTestResult login(String body) {
		return mvc.post().uri(LOGIN).contentType(MediaType.APPLICATION_JSON).content(body).exchange();
	}

	private static void assertError(MvcTestResult result, HttpStatus status, String code) {
		assertThat(result).hasStatus(status).hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
		assertThat(result).bodyJson().extractingPath("$.code").isEqualTo(code);
	}

}

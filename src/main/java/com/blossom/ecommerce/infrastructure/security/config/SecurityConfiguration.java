package com.blossom.ecommerce.infrastructure.security.config;

import com.blossom.ecommerce.domain.model.user.Role;
import com.blossom.ecommerce.infrastructure.security.handler.SecurityErrorHandler;
import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
class SecurityConfiguration {

	private static final String PRODUCTS = "/api/v1/products/**";

	private static final String ORDERS = "/api/v1/orders/**";

	private static final String[] AUTH = { "/api/v1/auth/sign-up", "/api/v1/auth/sign-in" };

	private static final String[] SWAGGER = { "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**",
			"/v3/api-docs.yaml" };

	/** CSRF is off because the API uses no cookies: a browser never sends the token by itself. */
	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationConverter jwtConverter,
			SecurityErrorHandler errorHandler) {
		return http.csrf(AbstractHttpConfigurer::disable)
			.logout(AbstractHttpConfigurer::disable)
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authorizeHttpRequests(SecurityConfiguration::accessRules)
			.oauth2ResourceServer(server -> server.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtConverter))
				.authenticationEntryPoint(errorHandler)
				.accessDeniedHandler(errorHandler))
			.exceptionHandling(errors -> errors.authenticationEntryPoint(errorHandler)
				.accessDeniedHandler(errorHandler))
			.build();
	}

	/** The first rule that matches wins. A path with no rule is closed. */
	private static void accessRules(
			AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry requests) {
		requests.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
			.requestMatchers(HttpMethod.POST, AUTH).permitAll()
			.requestMatchers(HttpMethod.GET, SWAGGER).permitAll()
			.requestMatchers(HttpMethod.GET, PRODUCTS).permitAll()
			.requestMatchers(HttpMethod.HEAD, PRODUCTS).permitAll()
			.requestMatchers(PRODUCTS).hasRole(Role.ADMIN.name())
			.requestMatchers(HttpMethod.POST, ORDERS).hasRole(Role.CUSTOMER.name())
			.requestMatchers(ORDERS).authenticated()
			.anyRequest().denyAll();
	}

	/** Uses BCrypt and writes the name of the algorithm in the hash, so that it can change later. */
	@Bean
	PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}

}
